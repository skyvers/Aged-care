package modules.agedCare.Assessment.actions;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import org.junit.jupiter.api.Test;
import org.skyve.CORE;
import org.skyve.util.DataBuilder;
import org.skyve.impl.persistence.AbstractPersistence;
import org.skyve.metadata.user.User;
import modules.agedCare.domain.Assessment;
import modules.agedCare.domain.Resident;
import util.AbstractH2Test;

class ReviewedActionTest extends AbstractH2Test {
	@Test
	void nurseReviewPersistsWithoutChangingOriginalAuthorship() throws Exception {
		User original = CORE.getUser();
		User nurse = roleUser("Nurses");
		Resident owner = resident("Tutorial Reviewed Resident");
		Assessment assessment = new DataBuilder().required(false, false).optional(false, false)
				.build(Assessment.MODULE_NAME, Assessment.DOCUMENT_NAME);
		owner.addAssessmentsElement(assessment);
		owner = CORE.getPersistence().save(owner);
		assessment = owner.getAssessments().get(0);
		String creator = assessment.getCreatedBy().getBizId();
		var createdTime = assessment.getAssessmentCreatedTime();
		try {
			AbstractPersistence.get().setUser(nurse);
			new Reviewed().execute(assessment, mockWebContext());
			assessment = CORE.getPersistence().save(assessment);
			String assessmentId = assessment.getBizId();
			CORE.getPersistence().evictAllCached();
			assessment = CORE.getPersistence().retrieve(Assessment.MODULE_NAME, Assessment.DOCUMENT_NAME, assessmentId);
			assertNotNull(assessment.getAssessmentReview());
			assertEquals(nurse.getId(), assessment.getNurse().getBizId());
			assertEquals(creator, assessment.getCreatedBy().getBizId());
			assertEquals(createdTime, assessment.getAssessmentCreatedTime());
		} finally { AbstractPersistence.get().setUser(original); }
	}
}
