package modules.agedCare;

import java.util.UUID;

import org.skyve.CORE;
import org.skyve.EXT;
import org.skyve.metadata.model.document.Document;
import org.skyve.metadata.module.Module;
import org.skyve.metadata.user.User;
import org.skyve.util.DataBuilder;
import org.skyve.util.test.SkyveFixture.FixtureType;

import modules.admin.Group.GroupExtension;
import modules.admin.User.UserExtension;
import modules.admin.domain.Contact;
import modules.admin.domain.Group;
import modules.admin.domain.GroupRole;
import modules.agedCare.domain.Facility;
import modules.agedCare.domain.Resident;

/** Shared fixtures for the aged-care domain and action tests. */
public final class AgedCareTestData {
	private AgedCareTestData() { }

	public static Module module() {
		return CORE.getUser().getCustomer().getModule(Resident.MODULE_NAME);
	}

	public static Document document(String name) {
		return module().getDocument(CORE.getUser().getCustomer(), name);
	}

	public static Resident resident(String name) {
		Resident bean = new DataBuilder().fixture(FixtureType.crud)
				.build(Resident.MODULE_NAME, Resident.DOCUMENT_NAME);
		// Control only the values relevant to these tests; the factory supplies valid metadata fields.
		bean.setResidentName(name);
		bean.setResidentID(null);
		bean.setFacility(null);
		bean.getAssessments().clear();
		return bean;
	}

	public static Facility facility(String name) {
		Facility bean = new DataBuilder().required(true, false).optional(false, false)
				.build(Facility.MODULE_NAME, Facility.DOCUMENT_NAME);
		bean.setFacilityName(name);
		return CORE.getPersistence().save(bean);
	}

	public static User roleUser(String role) {
		GroupExtension group = new DataBuilder().required(true, false).optional(false, false)
				.build(Group.MODULE_NAME, Group.DOCUMENT_NAME);
		group.setName("Tutorial " + role);
		addRole(group, "agedCare." + role);
		addRole(group, "admin.BasicUser");
		if ("Manager".equals(role)) addRole(group, "admin.SecurityAdministrator");
		group = CORE.getPersistence().save(group);
		Contact contact = new DataBuilder().required(true, false).optional(false, false)
				.build(Contact.MODULE_NAME, Contact.DOCUMENT_NAME);
		contact.setName("Tutorial " + role);
		contact.setEmail1("tutorial-" + role.toLowerCase() + "@example.invalid");
		UserExtension account = new DataBuilder().required(true, false).optional(false, false)
				.build(modules.admin.domain.User.MODULE_NAME, modules.admin.domain.User.DOCUMENT_NAME);
		account.setUserName("tutorial-" + role.toLowerCase());
		account.setContact(contact);
		account.setPassword(EXT.hashPassword(UUID.randomUUID().toString()));
		account.setActivated(Boolean.TRUE);
		account.setHomeModule(Resident.MODULE_NAME);
		account.getGroups().clear();
		account.getRoles().clear();
		account.getGroups().add(group);
		account = CORE.getPersistence().save(account);
		return account.toMetaDataUser();
	}

	private static void addRole(Group group, String name) {
		GroupRole role = new DataBuilder().required(true, false).optional(false, false)
				.build(GroupRole.MODULE_NAME, GroupRole.DOCUMENT_NAME);
		role.setRoleName(name);
		group.addRolesElement(role);
	}
}
