package io.foundry.psyche.core.pending;

import io.foundry.psyche.core.infra.models.BaseModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * RED scaffold for structural cleanups that don't fit a behavior test.
 * Reflection / classpath probes — cheap to run, clear when they flip green.
 *
 *  Task # | Test                                  | What goes green
 *  -------|---------------------------------------|--------------------------------------------------
 *   #7    | baseModelShouldNotHaveDeletedField     | `deleted` removed from BaseModel + V4 migration
 *   #7    | baseModelShouldNotHaveDeletedConstant  | `DELETED` constant removed too
 *   #14   | fastjsonShouldNotBeOnClasspath         | com.alibaba.fastjson2 dropped from psyche-core deps
 */
class PendingStructuralTest {

	// ── Task #7: soft-delete column is dead infra; remove it ──────────────────

	@Test
	void baseModelShouldNotHaveDeletedField() {
		// Today: BaseModel has `private boolean deleted` and a `d` column.
		// No service queries filter on it, no DELETE softens to UPDATE.
		// Dead code that misleads anyone trying to understand the model.
		assertThrows(NoSuchFieldException.class,
			() -> BaseModel.class.getDeclaredField("deleted"),
			"BaseModel.deleted should be removed — soft delete was never wired up");
	}

	@Test
	void baseModelShouldNotHaveDeletedConstant() throws Exception {
		// The DELETED = "d" public constant is referenced by entity classes
		// for column-name strings. After the cleanup, those references and
		// this constant should both be gone.
		assertThrows(NoSuchFieldException.class,
			() -> BaseModel.class.getDeclaredField("DELETED"),
			"BaseModel.DELETED constant should be removed");
	}

	// ── Task #14: drop FastJSON2 ──────────────────────────────────────────────

	@Test
	void fastjsonShouldNotBeOnClasspath() {
		// Today: com.alibaba.fastjson2:fastjson2 is a runtime dep of
		// psyche-core. After the migration to Jackson in JsonUtils, the
		// dep should be removed from psyche-core/build.gradle entirely.
		boolean fastjsonPresent;
		try {
			Class.forName("com.alibaba.fastjson2.JSON");
			fastjsonPresent = true;
		} catch (ClassNotFoundException e) {
			fastjsonPresent = false;
		}
		assertFalse(fastjsonPresent,
			"FastJSON2 must be removed from psyche-core dependencies — " +
			"standardize on Jackson (weaker security track record, less audited)");
	}
}
