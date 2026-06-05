package io.foundry.psyche.pending;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Static parse of psyche-app/src/main/resources/application.yaml — catches
 * config-shape regressions BEFORE Quarkus even tries to boot. We assert on
 * the parsed YAML tree, not a regex over the raw file.
 *
 * What each assertion blocks if it fires:
 *
 *  | Test                                       | Real-world consequence if assertion fires today  |
 *  |--------------------------------------------|-------------------------------------------------|
 *  | oidcIssuerMustBeBound                      | Tokens from any issuer accepted → trivial forge |
 *  | smallryeHealthMustBeUnderQuarkus           | K8s liveness probe 404s permanently             |
 *  | corsMustBeConfigured                       | Browser frontends blocked by CORS               |
 *  | postgresCredsMustComeFromEnv               | Hardcoded admin/admin leaks into prod           |
 *  | denyUnannotatedEndpointsMustBeOn           | New endpoint without @RolesAllowed = public hole|
 *
 * No regexes — every assertion walks the parsed YAML map. If someone quotes
 * a value, comments out a key, or restructures the file, we see the real
 * shape rather than tripping on whitespace.
 */
class PendingConfigTest {

	private static final Path APP_YAML = Path.of("src/main/resources/application.yaml");

	private static Map<String, Object> root;

	@BeforeAll
	static void loadYaml() throws Exception {
		try (InputStream in = Files.newInputStream(APP_YAML)) {
			root = new Yaml().load(in);
		}
		assertNotNull(root, "application.yaml must be parseable as YAML");
	}

	// ── Task #2: OIDC issuer bound to the realm, not 'any' ────────────────────

	@Test
	void oidcIssuerMustBeBound() {
		String issuer = path(root, "quarkus", "oidc", "token", "issuer");
		assertNotNull(issuer,
			"quarkus.oidc.token.issuer must be set — leaving it unset trusts any issuer");
		assertNotEquals("any", issuer,
			"issuer 'any' accepts tokens forged by ANY identity provider. " +
			"Bind it to the Keycloak realm URL (use ${OIDC_ISSUER}).");
	}

	// ── Task #3: smallrye-health lives under quarkus:, not micrometer: ────────

	@Test
	void smallryeHealthMustBeUnderQuarkusNotMicrometer() {
		Object underQuarkus = pathRaw(root, "quarkus", "smallrye-health");
		Object underMicrometer = pathRaw(root, "micrometer", "smallrye-health");

		assertNotNull(underQuarkus,
			"quarkus.smallrye-health block missing → defaults serve at /q/health/*, " +
			"not /health/* — K8s liveness probe fails permanently");
		assertEquals(null, underMicrometer,
			"smallrye-health is misplaced under micrometer: — Quarkus silently " +
			"ignores it. Move the block under quarkus:.");
	}

	// ── Task #6: CORS configured with real values, not a placeholder ──────────

	@Test
	void corsMustBeConfigured() {
		Map<String, Object> cors = pathRaw(root, "quarkus", "http", "cors");
		assertNotNull(cors, "quarkus.http.cors block missing — browser frontends will be blocked");

		Object enabled = cors.get("~"); // Quarkus YAML uses ~ for the root flag
		if (enabled == null) enabled = cors.get("enabled");
		assertEquals(Boolean.TRUE, enabled, "CORS must be enabled");

		Object origins = cors.get("origins");
		assertNotNull(origins, "quarkus.http.cors.origins must be set — empty/missing means CORS won't add headers");
		assertNotEquals("*", origins,
			"CORS origins='*' combined with bearer auth leaks tokens to any site; pin to env-driven list");
	}

	// ── Adjacent invariants worth pinning while we're parsing the file ───────

	@Test
	void postgresCredsMustComeFromEnvWithNoDefaults() {
		String username = path(root, "quarkus", "datasource", "username");
		String password = path(root, "quarkus", "datasource", "password");
		// We want ${POSTGRES_USERNAME} (no default) — never a bare literal.
		assertTrue(username != null && username.startsWith("${") && !username.contains(":"),
			"datasource username must be ${POSTGRES_USERNAME} with no default; got: " + username);
		assertTrue(password != null && password.startsWith("${") && !password.contains(":"),
			"datasource password must be ${POSTGRES_PASSWORD} with no default; got: " + password);
	}

	@Test
	void denyUnannotatedEndpointsMustBeOn() {
		Object value = pathRaw(root, "quarkus", "security", "jaxrs", "deny-unannotated-endpoints");
		assertEquals(Boolean.TRUE, value,
			"deny-unannotated-endpoints: false would mean a newly-added endpoint " +
			"without @RolesAllowed is silently public. Must be true.");
	}

	// ── Helpers ───────────────────────────────────────────────────────────────

	@SuppressWarnings("unchecked")
	private static <T> T pathRaw(Map<String, Object> map, String... keys) {
		Object cur = map;
		for (String k : keys) {
			if (!(cur instanceof Map<?, ?> m)) return null;
			cur = m.get(k);
			if (cur == null) return null;
		}
		return (T) cur;
	}

	@SuppressWarnings("unchecked")
	private static <T> T path(Map<String, Object> map, String... keys) {
		Object v = pathRaw(map, keys);
		return (T) v;
	}
}
