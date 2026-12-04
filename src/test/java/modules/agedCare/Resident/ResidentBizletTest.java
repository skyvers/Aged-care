package modules.agedCare.Resident;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import org.junit.jupiter.api.Test;
import org.skyve.CORE;
import modules.agedCare.domain.Resident;
import util.AbstractH2Test;

class ResidentBizletTest extends AbstractH2Test {
	@Test
	void idsAreAssignedOnFirstSaveAndRemainStable() {
		Resident first = resident("Tutorial Resident One");
		assertNull(first.getResidentID());
		assertFalse(first.isHasID());
		first = CORE.getPersistence().save(first);
		String id = first.getResidentID();
		assertTrue(id.matches("R[0-9]+"), id);
		assertTrue(first.isHasID());
		first.setRoomNo(12);
		first = CORE.getPersistence().save(first);
		assertEquals(id, first.getResidentID());
		Resident second = CORE.getPersistence().save(resident("Tutorial Resident Two"));
		assertNotEquals(id, second.getResidentID());
	}
	@Test
	void blankIdsAreAssignedWhenSavedDirectly() {
		for (String blank : new String[] { "", "   " }) {
			Resident bean = resident("Tutorial Empty ID");
			bean.setResidentID(blank);
			bean = CORE.getPersistence().save(bean);
			assertNotNull(bean.getResidentID());
			assertTrue(bean.getResidentID().matches("R[0-9]+"));
		}
	}
}
