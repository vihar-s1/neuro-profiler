package io.foundry.psyche.pending;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RED scaffold for config-level assertions that don't need Quarkus to boot.
 * These read the main application.yaml directly so they reflect what the app
 * ACTUALLY runs with in prod, not what the test profile overrides.
 *
 *  Task # | Test                                            | What goes green
 *  -------|-------------------------------------------------|---------------------------------------
 *   #2    | mainApplicationShouldNotAcceptAnyIssuer         | quarkus.oidc.token.issuer bound to realm
 *   #3    | smallryeHealthMustBeUnderQuarkusBlock           | smallrye-health: moved under quarkus:
 *   #6    | mainApplicationShouldDeclareCorsConfig          | quarkus.http.cors block exists
 */
class PendingConfigTest {

	private static final Path APP_YAML = Path.of("src/main/resources/application.yaml");

	@Test
	void mainApplicationShouldNotAcceptAnyIssuer() throws Exception {
		String yaml = Files.readString(APP_YAML);
		assertFalse(
			yaml.matches("(?s).*token:\\s*\\n\\s*issuer:\\s*any.*"),
			"quarkus.oidc.token.issuer must be bound to the Keycloak realm URL, " +
			"not 'any' — token forgery from any issuer is otherwise accepted"
		);
	}

	@Test
	void smallryeHealthMustBeUnderQuarkusBlock() throws Exception {
		String yaml = Files.readString(APP_YAML);
		// The `smallrye-health:` key currently sits under `micrometer:` —
		// a typo at audit time that silently broke the K8s liveness probe.
		// Detection: look for a quarkus.smallrye-health subtree.
		assertTrue(
			yaml.matches("(?s).*quarkus:.*smallrye-health:.*"),
			"smallrye-health: block must live under quarkus:, not micrometer: — " +
			"otherwise /api/health/* paths don't resolve"
		);
	}

	@Test
	void mainApplicationShouldDeclareCorsConfig() throws Exception {
		String yaml = Files.readString(APP_YAML);
		assertTrue(
			yaml.contains("cors:"),
			"application.yaml must declare a quarkus.http.cors block — " +
			"without it, browser frontends can't call the API"
		);
	}
}
