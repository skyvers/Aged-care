package modules.agedCare.Assessment;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import org.junit.jupiter.api.Test;
import org.skyve.CORE;
import org.skyve.util.DataBuilder;
import org.skyve.impl.persistence.AbstractPersistence;
import org.skyve.metadata.user.User;
import modules.agedCare.domain.Assessment;
import util.AbstractH2Test;

class AssessmentRoleConditionTest extends AbstractH2Test {
	@Test
	void carerConditionUsesTheActualRoleName() {
		User original = CORE.getUser();
		User carer = roleUser("Carers"), nurse = roleUser("Nurses");
		Assessment bean = new DataBuilder().required(false, false).optional(false, false)
				.build(Assessment.MODULE_NAME, Assessment.DOCUMENT_NAME);
		try {
			AbstractPersistence.get().setUser(carer);
			assertTrue(bean.isRoleCarer());
			AbstractPersistence.get().setUser(nurse);
			assertFalse(bean.isRoleCarer());
		} finally { AbstractPersistence.get().setUser(original); }
	}
}
