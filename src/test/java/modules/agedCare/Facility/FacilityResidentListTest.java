package modules.agedCare.Facility;

import static org.junit.jupiter.api.Assertions.*;
import static modules.agedCare.AgedCareTestData.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.skyve.CORE;
import org.skyve.EXT;
import modules.agedCare.domain.Facility;
import modules.agedCare.domain.Resident;
import util.AbstractH2Test;

class FacilityResidentListTest extends AbstractH2Test {
	@Test
	void facilityResidentListFiltersOutOtherFacilities() throws Exception {
		Facility first = facility("Tutorial Facility A");
		Facility other = facility("Tutorial Facility B");
		Resident a = resident("Tutorial A"); a.setFacility(first); CORE.getPersistence().save(a);
		Resident b = resident("Tutorial B"); b.setFacility(other); CORE.getPersistence().save(b);
		var model = EXT.newListModel(module().getMetaDataQuery("qResident"));
		model.setBean(first);
		model.setStartRow(0);
		model.setEndRow(10);
		var parameter = new org.skyve.impl.metadata.view.widget.FilterParameterImpl();
		parameter.setFilterBinding("facility");
		parameter.setOperator(org.skyve.metadata.FilterOperator.equal);
		parameter.setValueBinding("bizId");
		model.addParameters(model.getDrivingDocument(), List.of(parameter), List.of());
		List<org.skyve.domain.Bean> rows = model.fetch().getRows();
		assertEquals(1, rows.size());
		assertEquals("Tutorial A", org.skyve.util.Binder.get(rows.get(0), "residentName"));
	}
}
