package ge.seu.media.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import ge.seu.media.audit.AuditRepository;
import ge.seu.media.audit.AuditService;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.transaction.BeforeTransaction;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FirstAdminTests {

	@Autowired
	UserRepository users;

	@Autowired
	ge.seu.media.user.EmailDomain domain;

	@Autowired
	Passwords passwords;

	@Autowired
	TokenService tokens;

	@Autowired
	LinkSender links;

	@Autowired
	AuditService audit;

	@Autowired
	AuditRepository entries;

	@BeforeTransaction
	void emptyUsers() {
		assertEquals(0, users.count());
	}

	@Test
	void createsActiveAdminOnce() {
		var first = new FirstAdmin(users, domain, passwords, tokens, links, audit, "Admin@seu.edu.ge", "first-password");
		first.run(null);
		new FirstAdmin(users, domain, passwords, tokens, links, audit, "other@seu.edu.ge", "first-password").run(null);

		var admin = users.findByEmail("admin@seu.edu.ge").orElseThrow();
		assertEquals(Role.ADMIN, admin.getRole());
		assertEquals(RoleState.ACTIVE, admin.getRoleState());
		assertNotNull(admin.getPasswordHash());
		assertEquals(1, users.count());
		// ისტორიაში სისტემის სახელით იწერება.
		assertNull(entries.findAll().getFirst().getActor());
	}
}
