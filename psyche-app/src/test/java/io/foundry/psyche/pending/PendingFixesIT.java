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
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * RED test scaffold for the Day-1/Day-2 ship plan. Every test in this file
 * is expected to FAIL against the current codebase. As we land each fix
 * tomorrow, the corresponding test should turn green — that's how we'll
 * validate the change rather than poking the running app by hand.
 *
 * When all tests here are green, delete the file (or fold them into the
 * existing suites) — they're scaffolding, not permanent regression tests.
 *
 *  Task # | Test                                                       | What goes green
 *  -------|------------------------------------------------------------|--------------------------------
 *   #3    | healthLiveShouldBeAt_api_health_live                       | YAML smallrye-health moved under quarkus:
 *   #4    | notFoundExceptionShouldReturnJsonBodyWithErrorId            | ExceptionMapper<NotFoundException>
 *   #4    | malformedJsonShouldNotLeakExceptionClassInBody              | ExceptionMapper<Throwable>
 *   #5    | postAssessmentWithBlankNameShouldReturn400                  | Bean Validation @NotBlank + ConstraintViolation mapper
 *   #6    | corsPreflightShouldReturnAllowOriginHeader                  | quarkus.http.cors block
 *   #13   | participantWithMixedCaseEmailFindsOwnResults                | lowercased email at write + path-param
 */
@QuarkusTest
class PendingFixesIT {

	@Inject AssessmentResultService resultService;

	// ── Task #3: Health URL ────────────────────────────────────────────────────

	@Test
	void healthLiveShouldBeAt_api_health_live() {
		// Today: smallrye-health is misplaced under `micrometer:` in
		// application.yaml, so the path resolves to /q/health/live, not
		// /health/live. The K8s probe currently fails permanently.
		given().when().get("/health/live")
			.then().statusCode(200);
	}

	// ── Task #4: Global exception mappers ──────────────────────────────────────

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void notFoundExceptionShouldReturnJsonBodyWithErrorId() {
		// AssessmentRestAPI.findByIdWithQuestions throws NotFoundException
		// when the id doesn't exist. Without a mapper, Quarkus returns
		// the default HTML page. We want JSON with an errorId.
		given().when().get("/assessment/no-such-id/with-questions")
			.then().statusCode(404)
			.contentType("application/json")
			.body("errorId", notNullValue());
	}

	@Test
	void malformedJsonShouldReturnStructuredErrorBody() {
		// /auth/login is @PermitAll, so we can hit it anonymously.
		// Today: Quarkus returns 400 with an EMPTY body — no info for the
		// client, no errorId for the operator to grep logs by.
		// After the global mapper lands: {errorId: uuid, message: "..."}.
		given().contentType("application/json")
			.body("not json at all")
			.when().post("/auth/login")
			.then().statusCode(400)
			.contentType("application/json")
			.body("errorId", notNullValue());
	}

	// ── Task #5: Bean Validation ───────────────────────────────────────────────

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void postAssessmentWithBlankNameShouldReturn400() {
		// Today: no @NotBlank → Hibernate constraint violation → 500.
		// After validation: @NotBlank fires before persistence → 400.
		given().contentType("application/json")
			.body("{}")
			.when().post("/assessment")
			.then().statusCode(400);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void postEvaluateWithBlankAssessmentIdShouldReturn400() {
		// Today: missing assessmentId reaches the engine which then
		// returns 422 with "Assessment not found: null".
		// After validation: @NotBlank → 400 before the engine runs.
		given().contentType("application/json")
			.body("{\"responses\":[]}")
			.when().post("/assessment-engine/evaluate")
			.then().statusCode(400);
	}

	// ── Task #6: CORS preflight ────────────────────────────────────────────────

	@Test
	void corsPreflightShouldReturnAllowOriginHeader() {
		// Today: no quarkus.http.cors config → no ACAO header on OPTIONS.
		// After config: ACAO mirrors the allowed origin we configured for
		// the test profile.
		given().header("Origin", "https://allowed.test.example.com")
			.header("Access-Control-Request-Method", "POST")
			.when().options("/auth/login")
			.then().statusCode(200)
			.header("Access-Control-Allow-Origin", "https://allowed.test.example.com");
	}

	// ── Task #13: Email case normalization ─────────────────────────────────────

	@Test
	@TestTransaction
	@TestSecurity(user = "alice@psyche.io", roles = "psyche-participant")
	void participantWithMixedCaseEmailFindsOwnResults() {
		// Token sub: alice@psyche.io (lowercase, from Keycloak).
		// Stored email: "Alice@psyche.io" (mixed case at registration).
		// Today: ownership check uses equalsIgnoreCase (passes) but DB
		// query is case-sensitive (returns empty).
		// After fix: store as lowercase + lowercase the path param.
		AssessmentResult r = new AssessmentResult();
		r.setAssessmentId("test-assessment");
		r.setParticipantName("Alice");
		r.setParticipantEmail("Alice@psyche.io"); // ← mixed case at write
		r.setStartTime(Instant.now());
		r.setStatus("COMPLETED");
		r.setTotalScore(10);
		r.setMaxPossibleScore(72);
		r.setInterpretation("MINIMAL");
		resultService.create(r);

		given().when().get("/assessment-result/participant/alice@psyche.io")
			.then().statusCode(200)
			.body("size()", greaterThan(0))
			.body("[0].participantEmail", equalTo("alice@psyche.io"));
	}

	// ── Task #4 follow-up: validation errors should be machine-readable ───────

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void validationErrorBodyShouldContainFieldNames() {
		// After Bean Validation + ConstraintViolation mapper land, the 400
		// body should include enough info to highlight bad fields on the
		// frontend. The exact shape is up to us — we just want it to NOT
		// be Quarkus' default html.
		given().contentType("application/json")
			.body("{}")
			.when().post("/assessment")
			.then().statusCode(400)
			.contentType("application/json")
			.body(not(containsString("<html>")));
	}
}
