package io.foundry.psyche.pending;

import io.foundry.psyche.domain.assessment_result.model.AssessmentResult;
import io.foundry.psyche.domain.assessment_result.service.AssessmentResultService;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Behavioral RED scaffold — every test here corresponds to a specific bug
 * fix on the Day-1/Day-2 plan. When the fix lands, that test goes green.
 *
 * Bar for inclusion: the assertion, when fired, must point at a real user
 * impact — not a stylistic preference. Where I list a test below, the
 * "what breaks in prod" column is what makes it earn its place.
 *
 *  | Task | Test                                            | What breaks in prod if this fires today    |
 *  |------|-------------------------------------------------|--------------------------------------------|
 *  | #3   | healthLiveAt_api_health_live                    | K8s liveness probe 404s; pod restart loops |
 *  | #4   | notFoundReturnsStructuredJsonWithErrorId         | Operators can't grep logs by errorId       |
 *  | #4   | uncaughtExceptionMustNotLeakStackTraceToClient   | Stack frames + schema names leaked to user |
 *  | #4   | malformedJsonReturnsStructuredErrorBody          | Frontend can't show a useful 400 message   |
 *  | #5   | blankAssessmentNameReturns400NotServerError      | DB constraint violation → 500 to client    |
 *  | #5   | oversizedFieldReturns400                          | DB column overflow → 500 + leaked schema   |
 *  | #5   | invalidEmailFormatReturns400                      | Garbage data persists, ownership broken    |
 *  | #5   | nullResponsesFieldRejected                        | NPE in engine → 500                        |
 *  | #6   | corsPreflightAllowsConfiguredOrigin              | Configured frontend can't call the API     |
 *  | #6   | corsPreflightRejectsUnknownOrigin                 | Wildcard CORS = token leakage              |
 *  | #13  | participantWithMixedCaseEmailFindsOwnResults     | Returning user sees empty history          |
 */
@QuarkusTest
class PendingFixesIT {

	@Inject AssessmentResultService resultService;

	// ── Task #3: health URL ──────────────────────────────────────────────────

	@Test
	void healthLiveAt_api_health_live() {
		// The K8s probe (k8s/psyche/Values.yaml:53) hits /api/health/live.
		// Today smallrye-health is misplaced under micrometer:, so Quarkus
		// uses defaults at /q/health/live. Once the YAML block moves under
		// quarkus: with root-path=/health, this path resolves and the
		// probe stops flapping.
		given().when().get("/health/live")
			.then().statusCode(200)
			.body("status", equalTo("UP"));
	}

	@Test
	void readinessAt_api_health_ready() {
		// Task #15: once #3 lands and we wire the built-in DB health check,
		// /health/ready must respond and include at least one check entry.
		// Today: 404 (same root-cause as live). After: 200 + checks list.
		given().when().get("/health/ready")
			.then().statusCode(200)
			.body("status", equalTo("UP"))
			.body("checks.size()", greaterThan(0));
	}

	// ── Task #4: exception mappers produce structured, leak-free responses ───

	private static final String UUID_REGEX =
		"^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void notFoundReturnsStructuredJsonWithErrorId() {
		// findByIdWithQuestions throws NotFoundException when id missing.
		// Today: Quarkus default HTML error page. After: JSON with a UUID
		// errorId that we can grep logs by.
		given().when().get("/assessment/no-such-id/with-questions")
			.then().statusCode(404)
			.contentType("application/json")
			.body("errorId", matchesPattern(UUID_REGEX))
			.body("message", notNullValue());
	}

	@Test
	void uncaughtExceptionMustNotLeakStackTraceToClient() {
		// Send malformed JSON to a permit-all endpoint. Today the response
		// body is empty (some Quarkus versions) or includes the Jackson
		// exception class name (others). The mapper's job is to return a
		// stable body with errorId and NO stack frame substrings.
		String body = given().contentType("application/json")
			.body("{\"unterminated\":")
			.when().post("/auth/login")
			.then().statusCode(400)
			.contentType("application/json")
			.extract().body().asString();

		// Stack-trace-style frames OR exception class names = leak.
		assertFalse(body.contains("at io.") || body.contains("at com.") || body.contains("at java."),
			"response body must not contain stack frames: " + body);
		assertFalse(body.contains("Exception") || body.contains("Throwable"),
			"response body must not contain exception class names: " + body);
		assertTrue(body.contains("errorId"),
			"response body must contain errorId for log correlation: " + body);
	}

	@Test
	void malformedJsonReturnsStructuredErrorBody() {
		given().contentType("application/json")
			.body("not json at all")
			.when().post("/auth/login")
			.then().statusCode(400)
			.contentType("application/json")
			.body("errorId", matchesPattern(UUID_REGEX));
	}

	// ── Task #5: validation matrix ───────────────────────────────────────────
	// One test per category of bad input. Each verifies that we return 400
	// (the spec) instead of letting Hibernate/Postgres throw 500.

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void blankAssessmentNameReturns400NotServerError() {
		// Today: missing name → Hibernate constraint violation → 500.
		// After @NotBlank: 400 before persistence.
		given().contentType("application/json")
			.body("{\"type\":\"ADHD\"}")
			.when().post("/assessment")
			.then().statusCode(400)
			.contentType("application/json")
			.body(not(equalTo("")));
	}

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void oversizedFieldReturns400() {
		// 10k-char name exceeds Assessment.name @Column(length=255).
		// Today: SQL value-too-long → 500. After @Size(max=255): 400.
		String huge = "A".repeat(10_000);
		given().contentType("application/json")
			.body("{\"name\":\"" + huge + "\",\"type\":\"ADHD\"}")
			.when().post("/assessment")
			.then().statusCode(400);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void invalidEmailFormatReturns400() {
		// /assessment-engine/start lets admins/clinicians pass an explicit
		// email. Garbage email should be rejected at the API edge, not
		// persisted as a literal "not-an-email" string.
		given().contentType("application/json")
			.body("""
				{
				  "assessmentId": "any",
				  "participantName": "Test",
				  "participantEmail": "not-an-email"
				}""")
			.when().post("/assessment-engine/start")
			.then().statusCode(400);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void nullResponsesFieldRejected() {
		// Today: evaluate gets a null List<Response> → NPE inside the
		// engine → broad catch → failure result with 422. We want 400 at
		// the validation layer instead, before the engine runs.
		given().contentType("application/json")
			.body("{\"assessmentId\":\"any\",\"responses\":null}")
			.when().post("/assessment-engine/evaluate")
			.then().statusCode(400);
	}

	// ── Task #6: CORS ─────────────────────────────────────────────────────────
	// We need TWO tests: one happy path, one negative. Without the negative
	// test, a misconfiguration that allows '*' would silently pass the
	// happy-path test.

	@Test
	void corsPreflightAllowsConfiguredOrigin() {
		given().header("Origin", "https://allowed.test.example.com")
			.header("Access-Control-Request-Method", "POST")
			.when().options("/auth/login")
			.then().statusCode(200)
			.header("Access-Control-Allow-Origin", "https://allowed.test.example.com")
			.header("Access-Control-Allow-Methods", notNullValue());
	}

	@Test
	void corsPreflightRejectsUnknownOrigin() {
		// Note: this test passes today vacuously (no CORS = no ACAO header
		// at all = null != evil, null != "*"). After task #6 lands, it
		// becomes meaningful: catches a regression where someone configures
		// `origins: "*"` (which would echo any origin AND include the
		// literal "*" — both forbidden once we're issuing bearer tokens).
		given().header("Origin", "https://evil.example.com")
			.header("Access-Control-Request-Method", "POST")
			.when().options("/auth/login")
			.then().header("Access-Control-Allow-Origin", not(equalTo("https://evil.example.com")))
			.header("Access-Control-Allow-Origin", not(equalTo("*")));
	}

	// ── Task #13: email case normalization ───────────────────────────────────

	@Test
	@TestTransaction
	@TestSecurity(user = "alice@psyche.io", roles = "psyche-participant")
	void participantWithMixedCaseEmailFindsOwnResults() {
		// Real-world: a participant registers as "Alice@Example.com" but
		// the IdP normalizes the token sub to lowercase. Today the
		// ownership check passes (equalsIgnoreCase) but the DB query
		// uses case-sensitive equality → empty result, user thinks they
		// have no history. After fix: lowercase at write + lowercase the
		// path param.
		AssessmentResult r = new AssessmentResult();
		r.setAssessmentId("test-assessment");
		r.setParticipantName("Alice");
		r.setParticipantEmail("Alice@Psyche.IO"); // mixed case at write time
		r.setStartTime(Instant.now());
		r.setStatus("COMPLETED");
		r.setTotalScore(10);
		r.setMaxPossibleScore(72);
		r.setInterpretation("MINIMAL");
		// Don't set ID/version — let @GeneratedValue + @Version do their thing.
		resultService.create(r);

		given().when().get("/assessment-result/participant/alice@psyche.io")
			.then().statusCode(200)
			.body("size()", greaterThan(0))
			.body("[0].participantEmail", equalTo("alice@psyche.io"));
	}
}
