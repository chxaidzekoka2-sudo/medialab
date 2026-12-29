package ge.seu.media.notification;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.SignedIn;
import ge.seu.media.mail.Mailer;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class NotificationTests {

	private static final String BODY = """
			{"section":"TV","title":"სიუჟეტი","description":"აღწერა","academicYear":2026,"semester":"FALL","coverUrl":"/c.jpg",
			"authors":[{"firstName":"ნინო","lastName":"ბერიძე","role":"ოპერატორი"}],"pdfUrl":"","audioUrl":"",
			"transcript":"","body":"","videoUrl":"https://youtu.be/abcdefghijk","durationSeconds":null,"photos":[]}
			""";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	@Autowired
	NotificationRepository notifications;

	@Autowired
	NotificationMailer queue;

	@MockitoBean
	Mailer mailer;

	private User uploader;
	private User editor;
	private User boss;

	@BeforeEach
	void saveUsers() {
		uploader = save("uploader@seu.edu.ge", "ნინო", Role.UPLOADER, RoleState.ACTIVE);
		editor = save("editor@seu.edu.ge", "გიო", Role.EDITOR, RoleState.ACTIVE);
		boss = save("boss@seu.edu.ge", "ანა", Role.ADMIN, RoleState.ACTIVE);
	}

	private User save(String email, String firstName, Role role, RoleState state) {
		var created = new User(email, state);
		created.describe(firstName, "ბერიძე", role);
		return users.save(created);
	}

	private ResultActions send(User as, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.with(SignedIn.as(as)).with(csrf()).contentType(MediaType.APPLICATION_JSON));
	}

	private String submitted(User as) throws Exception {
		var json = send(as, post("/my/materials").content(BODY)).andReturn().getResponse().getContentAsString();
		String id = JsonPath.read(json, "$.publicId");
		send(as, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		return id;
	}

	private ResultActions kinds(User of) throws Exception {
		return send(of, get("/notifications")).andExpect(status().isOk());
	}

	@Test
	void reviewersLearnAboutSubmissionAndCreatorAboutDecision() throws Exception {
		var id = submitted(uploader);
		for (var reviewer : new User[] { editor, boss }) {
			kinds(reviewer).andExpect(jsonPath("$.items[*].kind", contains("MATERIAL_SUBMITTED")))
					.andExpect(jsonPath("$.items[0].personName").value("ნინო ბერიძე"))
					.andExpect(jsonPath("$.items[0].materialPublicId").value(id));
		}
		kinds(uploader).andExpect(jsonPath("$.items", empty()));

		send(editor, post("/review/materials/" + id + "/return").content("{\"comment\":\"ა\"}"));
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		send(boss, post("/admin/materials/" + id + "/publish")).andExpect(status().isNoContent());

		kinds(uploader).andExpect(jsonPath("$.items[*].kind", contains("MATERIAL_APPROVED", "MATERIAL_RETURNED")));
	}

	@Test
	void nobodyIsNotifiedAboutOwnAction() throws Exception {
		submitted(editor);
		var own = submitted(boss);
		send(boss, post("/review/materials/" + own + "/approve")).andExpect(status().isNoContent());

		kinds(editor).andExpect(jsonPath("$.items[*].personName", contains("ანა ბერიძე")));
		kinds(boss).andExpect(jsonPath("$.items[*].personName", contains("გიო ბერიძე")));
	}

	@Test
	void adminLearnsAboutRoleRequestAndPersonAboutDecision() throws Exception {
		var person = save("person@seu.edu.ge", "ლუკა", Role.UPLOADER, RoleState.REVOKED);
		send(person, post("/role-requests").content("{\"role\":\"UPLOADER\"}")).andExpect(status().isNoContent());

		kinds(boss).andExpect(jsonPath("$.items[*].kind", contains("ROLE_REQUESTED")));
		kinds(editor).andExpect(jsonPath("$.items", empty()));
		send(person, get("/notifications")).andExpect(status().isForbidden());
		send(boss, post("/admin/role-requests/" + person.getId() + "/approve")).andExpect(status().isNoContent());
		kinds(person).andExpect(jsonPath("$.items[*].kind", contains("ROLE_APPROVED")));
	}

	@Test
	void summaryCountsOnlyWhatTheRoleMaySee() throws Exception {
		submitted(uploader);
		submitted(editor);
		save("person@seu.edu.ge", "ლუკა", Role.UPLOADER, RoleState.REQUESTED);

		send(boss, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(2))
				.andExpect(jsonPath("$.reviews").value(2)).andExpect(jsonPath("$.roleRequests").value(1));
		send(editor, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(1))
				.andExpect(jsonPath("$.reviews").value(1)).andExpect(jsonPath("$.roleRequests").value(0));
		send(uploader, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(0))
				.andExpect(jsonPath("$.reviews").value(0)).andExpect(jsonPath("$.roleRequests").value(0));
		mvc.perform(get("/notifications/summary")).andExpect(status().isUnauthorized());
	}

	@Test
	void othersNotificationCannotBeMarkedRead() throws Exception {
		submitted(uploader);
		submitted(uploader);
		var id = notifications.findAll().stream().filter(n -> n.getUser().getId().equals(boss.getId())).findFirst()
				.orElseThrow().getId();

		send(editor, post("/notifications/" + id + "/read")).andExpect(status().isNoContent());
		send(boss, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(2));
		send(boss, post("/notifications/" + id + "/read")).andExpect(status().isNoContent());
		send(boss, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(1));
		send(boss, post("/notifications/read-all")).andExpect(status().isNoContent());
		send(boss, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(0));
		send(editor, get("/notifications/summary")).andExpect(jsonPath("$.unread").value(2));
	}

	@Test
	void letterIsSentOnceAndSkippedWithoutMailServerOrRole() throws Exception {
		when(mailer.isConnected()).thenReturn(true);
		var id = submitted(uploader);
		editor.changeState(RoleState.REVOKED);
		var now = Instant.now();

		assertTrue(queue.sendNext(now));
		assertTrue(queue.sendNext(now));
		assertFalse(queue.sendNext(now));

		verify(mailer).send(eq("boss@seu.edu.ge"), any(), ArgumentMatchers.contains("/ge/panel/review/" + id));
		verify(mailer, never()).send(eq("editor@seu.edu.ge"), any(), any());

		when(mailer.isConnected()).thenReturn(false);
		submitted(uploader);
		assertTrue(queue.sendNext(Instant.now()));
		assertEquals(0, notifications.countByEmailStatusAndCreatedAtAfter(EmailStatus.FAILED, now.minusSeconds(60)));
	}

	@Test
	void failedLetterIsRetriedFiveTimesAndThenAdminSeesIt() throws Exception {
		when(mailer.isConnected()).thenReturn(true);
		doThrow(new MailSendException("down")).when(mailer).send(any(), any(), any());
		users.delete(editor);
		submitted(uploader);
		var letter = notifications.findAll().getFirst();
		var now = Instant.now();

		for (int minutes : new int[] { 1, 5, 15, 60, 240 }) {
			assertTrue(queue.sendNext(now));
			assertEquals(now.plus(Duration.ofMinutes(minutes)), letter.getEmailNextAt());
			assertFalse(queue.sendNext(now));
			now = letter.getEmailNextAt().plusSeconds(1);
		}
		send(boss, get("/notifications/summary")).andExpect(jsonPath("$.failedEmails").value(0));
		assertTrue(queue.sendNext(now));
		assertEquals(EmailStatus.FAILED, letter.getEmailStatus());
		send(boss, get("/notifications/summary")).andExpect(jsonPath("$.failedEmails").value(1));
		send(uploader, get("/notifications/summary")).andExpect(jsonPath("$.failedEmails").value(0));
	}
}
