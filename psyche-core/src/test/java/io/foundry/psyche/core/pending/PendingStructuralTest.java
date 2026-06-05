package io.foundry.psyche.core.pending;

import io.foundry.psyche.core.infra.models.BaseModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Reflection/classpath probes for cleanups that have no behavioral surface.
 *
 *  | Task | Test                                | What breaks in prod if it fires today                 |
 *  |------|-------------------------------------|-------------------------------------------------------|
 *  | #7   | baseModelMustNotHaveDeletedField     | `deleted` column ships unused — confusing dead schema |
 *  | #14  | fastjsonMustNotBeOnClasspath        | FastJSON2 (weaker CVE history) loaded alongside Jackson|
 */
class PendingStructuralTest {

	@Test
	void baseModelMustNotHaveDeletedField() {
		// `deleted` was supposed to drive soft-delete but every Panache
		// service calls hard-delete and no query filters on it. Leaving
		// the field in BaseModel ships dead schema and misleads readers.
		// (We assert the FIELD here; the public DELETED constant is
		// only meaningful if entity column mappings still reference it,
		// which would fail to compile after the cleanup anyway.)
		assertThrows(NoSuchFieldException.class,
			() -> BaseModel.class.getDeclaredField("deleted"),
			"BaseModel.deleted must be removed — soft delete was never wired up");
	}

	@Test
	void fastjsonMustNotBeOnClasspath() {
		// FastJSON2 (Alibaba) was used only inside JsonUtils. After the
		// migration to Jackson (task #14), the dep should be removed.
		// Having two JSON libraries in the same JVM expands attack
		// surface — FastJSON has had multiple deserialization CVEs.
		boolean present;
		try {
			Class.forName("com.alibaba.fastjson2.JSON");
			present = true;
		} catch (ClassNotFoundException e) {
			present = false;
		}
		assertFalse(present,
			"com.alibaba.fastjson2 must be removed from psyche-core deps; " +
			"standardize on Jackson");
	}
}
