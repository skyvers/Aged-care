package modules.agedCare.Resident;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import org.junit.jupiter.api.Test;
import org.skyve.CORE;
import org.skyve.util.DataBuilder;
import modules.agedCare.domain.Assessment;
import modules.agedCare.domain.Resident;
import util.AbstractH2Test;

class ResidentAssessmentTest extends AbstractH2Test {
	@Test
	void assessmentsPersistWithTheirResidentAndResolveInTheListQuery() {
		Resident owner = resident("Tutorial Parent");
		Assessment child = new DataBuilder().required(false, false).optional(false, false)
				.build(Assessment.MODULE_NAME, Assessment.DOCUMENT_NAME);
		child.setHygieneAssessment("Fictional hygiene assessment");
		owner.addAssessmentsElement(child);
		owner = CORE.getPersistence().save(owner);
		String ownerId = owner.getBizId();
		String childId = owner.getAssessments().get(0).getBizId();
		CORE.getPersistence().evictAllCached();
		Resident restored = CORE.getPersistence().retrieve(Resident.MODULE_NAME, Resident.DOCUMENT_NAME, ownerId);
		assertEquals(1, restored.getAssessments().size());
		assertEquals(ownerId, restored.getAssessments().get(0).getParent().getBizId());
		var query = module().getMetaDataQuery("qAssessment").constructDocumentQuery(null, null);
		query.getFilter().addEquals("bizId", childId);
		assertEquals(1, query.projectedResults().size());
	}
}
