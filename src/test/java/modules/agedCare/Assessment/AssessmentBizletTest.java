package modules.agedCare.Assessment;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import org.junit.jupiter.api.Test;
import org.skyve.util.DataBuilder;
import modules.admin.ModulesUtil;
import modules.agedCare.domain.Assessment;
import util.AbstractH2Test;

class AssessmentBizletTest extends AbstractH2Test {
	@Test
	void assessmentsCaptureCreatorAndCreationTime() {
		Assessment bean = new DataBuilder().required(false, false).optional(false, false)
				.build(Assessment.MODULE_NAME, Assessment.DOCUMENT_NAME);
		assertNotNull(bean.getAssessmentCreatedTime());
		assertEquals(ModulesUtil.currentAdminUser().getBizId(), bean.getCreatedBy().getBizId());
		assertNull(bean.getAssessmentReview());
	}
}
