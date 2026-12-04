package modules.agedCare;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import org.junit.jupiter.api.Test;
import org.skyve.metadata.model.document.Document;
import org.skyve.metadata.user.User;
import modules.agedCare.domain.Assessment;
import modules.agedCare.domain.Facility;
import modules.agedCare.domain.Resident;
import util.AbstractH2Test;

class AgedCarePermissionsTest extends AbstractH2Test {
	@Test
	void realGroupAssignmentsEnforceTheRolePermissionMatrix() {
		Document residents = document("Resident"), assessments = document("Assessment"), facilities = document("Facility");
		User carer = roleUser("Carers"), nurse = roleUser("Nurses"), manager = roleUser("Manager");
		assertFalse(carer.canCreateDocument(residents));
		assertTrue(carer.canReadDocument(residents));
		assertTrue(carer.canUpdateDocument(residents));
		assertTrue(carer.canCreateDocument(assessments));
		assertFalse(carer.canDeleteDocument(assessments));
		assertTrue(carer.canReadDocument(facilities));
		assertFalse(carer.canUpdateDocument(facilities));
		assertFalse(carer.canExecuteAction(assessments, "Reviewed"));
		assertTrue(nurse.canDeleteDocument(assessments));
		assertTrue(nurse.canExecuteAction(assessments, "Reviewed"));
		assertFalse(nurse.canUpdateDocument(facilities));
		assertTrue(manager.canDeleteDocument(facilities));
		assertFalse(manager.canExecuteAction(assessments, "Reviewed"));
		assertTrue(manager.isInRole("admin", "SecurityAdministrator"));
	}
}
