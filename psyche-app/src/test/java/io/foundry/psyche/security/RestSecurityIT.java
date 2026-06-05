package io.foundry.psyche.security;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

/**
 * REST RBAC enforcement tests for task #3.
 *
 * The app uses `@RolesAllowed` on every resource method and
 * `quarkus.security.jaxrs.deny-unannotated-endpoints=true`, so missing or
 * wrong roles must return 401/403 *before* any DB call runs.
 *
 * `@TestSecurity` substitutes a synthetic SecurityIdentity for the OIDC
 * pipeline, so we test enforcement without needing Keycloak. OIDC is
 * disabled in src/test/resources/application.yaml.
 *
 * Roles in play:
 *   psyche-admin       — full access
 *   psyche-clinician   — read-only on results/responses, list assessments
 *   psyche-participant — take-assessment flows only
 */
@QuarkusTest
class RestSecurityIT {

	// ── Unauthenticated requests are rejected ─────────────────────────────────

	@Test
	void anonymousCannotListActiveAssessments() {
		given().when().get("/assessment/active")
			.then().statusCode(401);
	}

	@Test
	void anonymousCannotEvaluate() {
		given().contentType("application/json")
			.body("{\"assessmentId\":\"x\",\"responses\":[]}")
			.when().post("/assessment-engine/evaluate")
			.then().statusCode(401);
	}

	@Test
	void anonymousCannotReadResponses() {
		given().when().get("/response/some-id")
			.then().statusCode(401);
	}

	// ── PermitAll endpoints reachable without auth ────────────────────────────

	@Test
	void anonymousCanReachLoginEndpoint() {
		// 400 (validation) is fine — proves the endpoint is reached without auth.
		// 500 means OIDC unreachable but that's still past the security filter.
		given().contentType("application/json")
			.body("{}")
			.when().post("/auth/login")
			.then().statusCode(org.hamcrest.Matchers.anyOf(
				org.hamcrest.Matchers.is(400),
				org.hamcrest.Matchers.is(500)
			));
	}

	// (Removed `healthLiveIsPublic` — it asserted the current /q/health/live
	// path which task #3 will rename to /health/live. PendingFixesIT.health-
	// LiveAt_api_health_live covers the post-fix path with a stronger body
	// assertion.)

	// ── Participant role: blocked from admin/clinician routes ─────────────────

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCannotDeleteAssessment() {
		given().when().delete("/assessment/some-id")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCannotCreateAssessment() {
		given().contentType("application/json")
			.body("{\"name\":\"evil\",\"type\":\"ADHD\"}")
			.when().post("/assessment")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCannotListAssessmentResults() {
		given().when().get("/assessment/some-id/results")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCannotReadResponses() {
		given().when().get("/response/some-id")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCannotListResponsesByResult() {
		given().when().get("/response/result/some-id")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCannotListAllAssessments() {
		// GET /assessment is admin+clinician only (listAll exposes inactive too).
		given().when().get("/assessment")
			.then().statusCode(403);
	}

	// ── Clinician role: blocked from admin-only routes ────────────────────────

	@Test
	@TestSecurity(user = "clinician@psyche.io", roles = "psyche-clinician")
	void clinicianCannotCreateAssessment() {
		given().contentType("application/json")
			.body("{\"name\":\"x\",\"type\":\"ADHD\"}")
			.when().post("/assessment")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "clinician@psyche.io", roles = "psyche-clinician")
	void clinicianCannotDeleteAssessment() {
		given().when().delete("/assessment/some-id")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "clinician@psyche.io", roles = "psyche-clinician")
	void clinicianCannotDeleteResponses() {
		given().when().delete("/response/some-id")
			.then().statusCode(403);
	}

	@Test
	@TestSecurity(user = "clinician@psyche.io", roles = "psyche-clinician")
	void clinicianCannotBulkDeleteResponsesByResult() {
		given().when().delete("/response/result/some-id")
			.then().statusCode(403);
	}

	// ── Positive cases: correct role reaches the resource method ──────────────

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void adminCanListActiveAssessments() {
		given().when().get("/assessment/active")
			.then().statusCode(200)
			.body("$", notNullValue());
	}

	@Test
	@TestSecurity(user = "admin@psyche.io", roles = "psyche-admin")
	void adminCanListAllAssessments() {
		given().when().get("/assessment")
			.then().statusCode(200);
	}

	@Test
	@TestSecurity(user = "clinician@psyche.io", roles = "psyche-clinician")
	void clinicianCanListAllAssessments() {
		given().when().get("/assessment")
			.then().statusCode(200);
	}

	@Test
	@TestSecurity(user = "clinician@psyche.io", roles = "psyche-clinician")
	void clinicianCanReadResponseListByResult() {
		given().when().get("/response/result/some-id")
			.then().statusCode(200);
	}

	@Test
	@TestSecurity(user = "participant@psyche.io", roles = "psyche-participant")
	void participantCanListActiveAssessments() {
		given().when().get("/assessment/active")
			.then().statusCode(200);
	}

	// ── Multi-role: a user with both roles gets the union ────────────────────
	// Real Keycloak realms often grant multiple roles (a clinician who is
	// also an admin during onboarding, etc). @RolesAllowed must allow access
	// if ANY of the user's roles matches — not require ALL.

	@Test
	@TestSecurity(user = "manager@psyche.io", roles = {"psyche-admin", "psyche-clinician"})
	void multiRoleUserCanReachAdminOnlyRoutes() {
		given().contentType("application/json")
			.body("{\"name\":\"X\",\"type\":\"ADHD\"}")
			.when().post("/assessment")
			.then().statusCode(org.hamcrest.Matchers.not(org.hamcrest.Matchers.is(403)));
		// We don't pin to 200 because validation/persistence may fail in
		// the test profile. The point is: the request must NOT be 403.
	}
}
