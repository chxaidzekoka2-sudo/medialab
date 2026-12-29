package ge.seu.media.profile;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.SignedIn;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class ProfileTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	private User nino;
	private User gio;
	private User boss;

	@BeforeEach
	void saveUsers() {
		nino = save("nino@seu.edu.ge", "ნინო", Role.UPLOADER, RoleState.ACTIVE);
		gio = save("gio@seu.edu.ge", "გიო", Role.UPLOADER, RoleState.ACTIVE);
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

	private static String body(String section, String authorEmail) {
		return """
				{"section":"%s","title":"სათაური","description":"აღწერა","academicYear":2026,"semester":"FALL","coverUrl":"/c.jpg",
				"authors":[{"firstName":"გიო","lastName":"ბერიძე","role":"ოპერატორი","email":"%s"}],"pdfUrl":"","audioUrl":"",
				"transcript":"","body":"ტექსტი","videoUrl":"https://youtu.be/abcdefghijk","durationSeconds":null,"photos":[]}
				""".formatted(section, authorEmail);
	}

	private String submitted(User as, String section, String authorEmail) throws Exception {
		var json = send(as, post("/my/materials").content(body(section, authorEmail))).andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		String id = JsonPath.read(json, "$.publicId");
		send(as, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		return id;
	}

	private String published(User as, String section, String authorEmail) throws Exception {
		var id = submitted(as, section, authorEmail);
		send(boss, post("/review/materials/" + id + "/approve")).andExpect(status().isNoContent());
		return id;
	}

	private ResultActions works(User of) throws Exception {
		return mvc.perform(get("/materials").param("profile", of.getProfileCode())).andExpect(status().isOk());
	}

	@Test
	void showsPublishedUploadedAndAuthoredWorksWithoutEmail() throws Exception {
		var own = published(nino, "STORIES", "");
		var authored = published(gio, "TV", " NINO@seu.edu.ge ");
		published(gio, "TV", "");
		submitted(nino, "TV", "nino@seu.edu.ge");

		mvc.perform(get("/profiles/" + nino.getProfileCode())).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$.firstName").value("ნინო"));
		works(nino).andExpect(jsonPath("$.items[*].publicId", containsInAnyOrder(own, authored)))
				.andExpect(content().string(not(containsString("@"))));
		mvc.perform(get("/materials/" + authored)).andExpect(content().string(not(containsString("@"))));
	}

	@Test
	void namesakeWithoutEmailIsNotLinked() throws Exception {
		published(nino, "TV", "gio@seu.edu.ge");
		// იგივე სახელი და გვარი, ოღონდ მეილის გარეშე.
		var other = published(nino, "TV", "");

		works(gio).andExpect(jsonPath("$.totalItems").value(1))
				.andExpect(jsonPath("$.items[*].publicId", not(contains(other))));
	}

	@Test
	void reviewerSeesLinkedEmailAndForeignDomainIsRejected() throws Exception {
		var id = submitted(nino, "TV", "gio@seu.edu.ge");
		send(boss, get("/review/materials/" + id)).andExpect(jsonPath("$.linkedAuthors[*].email", contains("gio@seu.edu.ge")));
		send(nino, get("/my/materials/" + id)).andExpect(jsonPath("$.authors[0].email").value("gio@seu.edu.ge"));

		send(nino, post("/my/materials").content(body("TV", "gio@seu.edu.ge.example.com")))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("EMAIL_DOMAIN"));
	}

	@Test
	void linkSurvivesRevocationButUnconfirmedHasNoProfile() throws Exception {
		published(nino, "TV", "");
		nino.changeState(RoleState.REVOKED);
		mvc.perform(get("/profiles/" + nino.getProfileCode())).andExpect(status().isOk());
		works(nino).andExpect(jsonPath("$.totalItems").value(1));

		gio.changeState(RoleState.REVOKED);
		mvc.perform(get("/profiles/" + gio.getProfileCode())).andExpect(status().isNotFound());

		var unconfirmed = save("new@seu.edu.ge", "ლუკა", Role.UPLOADER, RoleState.UNCONFIRMED);
		published(boss, "TV", "new@seu.edu.ge");
		mvc.perform(get("/profiles/" + unconfirmed.getProfileCode())).andExpect(status().isNotFound());
		works(unconfirmed).andExpect(jsonPath("$.items", empty()));
		mvc.perform(get("/profiles/unknown")).andExpect(status().isNotFound());
	}

	@Test
	void ownCodeIsReturnedOnlyToOwner() throws Exception {
		send(nino, get("/auth/me")).andExpect(jsonPath("$.profileCode").value(nino.getProfileCode()));
		mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
	}
}
