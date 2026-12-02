package modules.agedCare;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.skyve.CORE;
import org.skyve.EXT;
import org.skyve.domain.types.DateOnly;
import org.skyve.impl.persistence.AbstractPersistence;
import org.skyve.metadata.model.document.Document;
import org.skyve.metadata.module.Module;
import org.skyve.metadata.user.User;
import modules.admin.ModulesUtil;
import modules.admin.Group.GroupExtension;
import modules.admin.User.UserExtension;
import modules.admin.domain.Contact;
import modules.admin.domain.Group;
import modules.admin.domain.GroupRole;
import modules.agedCare.Assessment.actions.Reviewed;
import modules.agedCare.domain.Assessment;
import modules.agedCare.domain.Facility;
import modules.agedCare.domain.Resident;
import util.AbstractH2Test;

/** Added 2 December 2026 to verify the tutorial workflow against real metadata and isolated H2 data. */
class TutorialWorkflowTest extends AbstractH2Test {
    private Module module() { return CORE.getUser().getCustomer().getModule(Resident.MODULE_NAME); }
    private Document document(String name) { return module().getDocument(CORE.getUser().getCustomer(), name); }

    private Resident resident(String name) {
        Resident bean = Resident.newInstance();
        bean.setResidentName(name);
        bean.setDOB(new DateOnly(java.time.LocalDate.of(1950, 1, 1)));
        bean.setAdmissionDate(new DateOnly());
        bean.setPhoto("tutorial-photo");
        return bean;
    }

    private Facility facility(String name) {
        Facility bean = Facility.newInstance();
        bean.setFacilityName(name);
        bean.setBuildingNumber(1);
        bean.setStreetName("Tutorial Street");
        bean.setSuburb("Fictional Suburb");
        return CORE.getPersistence().save(bean);
    }

    private User roleUser(String role) {
        GroupExtension group = Group.newInstance();
        group.setName("Tutorial " + role);
        addRole(group, "agedCare." + role);
        addRole(group, "admin.BasicUser");
        if ("Manager".equals(role)) addRole(group, "admin.SecurityAdministrator");
        group = CORE.getPersistence().save(group);
        Contact contact = Contact.newInstance();
        contact.setName("Tutorial " + role);
        contact.setEmail1("tutorial-" + role.toLowerCase() + "@example.invalid");
        UserExtension account = modules.admin.domain.User.newInstance();
        account.setUserName("tutorial-" + role.toLowerCase());
        account.setContact(contact);
        account.setPassword(EXT.hashPassword(UUID.randomUUID().toString()));
        account.setActivated(Boolean.TRUE);
        account.setHomeModule(Resident.MODULE_NAME);
        account.getGroups().add(group);
        account = CORE.getPersistence().save(account);
        return account.toMetaDataUser();
    }

    private void addRole(Group group, String name) {
        GroupRole role = GroupRole.newInstance();
        role.setRoleName(name);
        group.addRolesElement(role);
    }

    @Test
    void idsAreAssignedOnFirstSaveAndRemainStable() {
        Resident first = resident("Tutorial Resident One");
        assertNull(first.getResidentID());
        assertFalse(first.isHasID());
        assertEquals(Resident.ResidentStatus.current, first.getResidentStatus());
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
    void assessmentsCaptureCreatorAndCreationTime() {
        Assessment bean = Assessment.newInstance();
        assertNotNull(bean.getAssessmentCreatedTime());
        assertEquals(ModulesUtil.currentAdminUser().getBizId(), bean.getCreatedBy().getBizId());
        assertNull(bean.getAssessmentReview());
    }

    @Test
    void assessmentsPersistWithTheirResidentAndResolveInTheListQuery() {
        Resident owner = resident("Tutorial Parent");
        Assessment child = Assessment.newInstance();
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

    @Test
    void facilityResidentListFiltersOutOtherFacilities() throws Exception {
        Facility first = facility("Tutorial Facility A");
        Facility other = facility("Tutorial Facility B");
        Resident a = resident("Tutorial A"); a.setFacilityName(first); CORE.getPersistence().save(a);
        Resident b = resident("Tutorial B"); b.setFacilityName(other); CORE.getPersistence().save(b);
        var model = EXT.newListModel(module().getMetaDataQuery("qResident"));
        model.setBean(first);
        model.setStartRow(0);
        model.setEndRow(10);
        var parameter = new org.skyve.impl.metadata.view.widget.FilterParameterImpl();
        parameter.setFilterBinding("facilityName");
        parameter.setOperator(org.skyve.metadata.FilterOperator.equal);
        parameter.setValueBinding("bizId");
        model.addParameters(model.getDrivingDocument(), List.of(parameter), List.of());
        List<org.skyve.domain.Bean> rows = model.fetch().getRows();
        assertEquals(1, rows.size());
        assertEquals("Tutorial A", org.skyve.util.Binder.get(rows.get(0), "residentName"));
    }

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

    @Test
    void carerConditionUsesTheActualRoleName() {
        User original = CORE.getUser();
        User carer = roleUser("Carers"), nurse = roleUser("Nurses");
        Assessment bean = Assessment.newInstance();
        try {
            AbstractPersistence.get().setUser(carer);
            assertTrue(bean.isRoleCarer());
            AbstractPersistence.get().setUser(nurse);
            assertFalse(bean.isRoleCarer());
        } finally { AbstractPersistence.get().setUser(original); }
    }

    @Test
    void nurseReviewPersistsWithoutChangingOriginalAuthorship() throws Exception {
        User original = CORE.getUser();
        User nurse = roleUser("Nurses");
        Resident owner = resident("Tutorial Reviewed Resident");
        Assessment assessment = Assessment.newInstance();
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
