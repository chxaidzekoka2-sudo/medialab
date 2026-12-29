package ge.seu.media.material;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.SignedIn;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class SectionTests {

	private static final String SVG = "<svg xmlns=\"http://www.w3.org/2000/svg\" onload=\"alert(1)\"><path d=\"M0 0\"/></svg>";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	@Autowired
	EntityManager entities;

	private static String body(String brand, String logo, String... codes) {
		return Arrays.stream(codes)
				.map(code -> "{\"code\":\"%s\",\"brand\":\"%s\",\"nameGe\":\" სახელი \",\"logoUrl\":\"%s\"}".formatted(code, brand, logo))
				.collect(Collectors.joining(",", "{\"sections\":[", "]}"));
	}

	private ResultActions save(String body) throws Exception {
		return mvc.perform(put("/admin/sections").with(user("boss").roles("ADMIN")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private String upload(User as, byte[] bytes) throws Exception {
		var json = mvc.perform(multipart("/files").file(new MockMultipartFile("file", "x", "image/svg+xml", bytes))
				.param("kind", "LOGO").with(SignedIn.as(as)).with(csrf())).andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.url");
	}

	@Test
	void adminRenamesReordersAndSetsLogo() throws Exception {
		var boss = new User("boss@seu.edu.ge", RoleState.ACTIVE);
		boss.describe("მთავარი", "ადმინი", Role.ADMIN);
		users.save(boss);
		var logo = upload(boss, SVG.getBytes());
		var path = logo.substring("/api".length());
		mvc.perform(get(path)).andExpect(status().isNotFound());

		save(body("SEU New", logo, "FRAME", "TV", "ON_AIR", "PRINT_MEDIA", "STORIES")).andExpect(status().isNoContent());
		entities.flush();
		entities.clear();
		mvc.perform(get("/sections")).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].code").value(contains("FRAME", "TV", "ON_AIR", "PRINT_MEDIA", "STORIES")))
				.andExpect(jsonPath("$[0].brand").value("SEU New")).andExpect(jsonPath("$[0].nameGe").value("სახელი"))
				.andExpect(jsonPath("$[0].logoUrl").value(logo));
		mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().contentType("image/svg+xml"))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("alert"))));

		save(body("SEU New", "", "FRAME", "TV", "ON_AIR", "PRINT_MEDIA", "STORIES")).andExpect(status().isNoContent());
		mvc.perform(get("/sections")).andExpect(jsonPath("$[0].logoUrl").value(nullValue()));
	}

	@Test
	void rejectsIncompleteListBadLogoAndOtherRoles() throws Exception {
		var all = new String[] { "PRINT_MEDIA", "ON_AIR", "TV", "FRAME", "STORIES" };
		for (var bad : new String[] { body("ა", "", "TV", "STORIES"), body("ა", "", "TV", "TV", "ON_AIR", "FRAME", "STORIES"),
				body("ა", "", "STORIES", "PRINT_MEDIA", "ON_AIR", "TV", "FRAME"), body(" ", "", all), body("ა".repeat(31), "", all),
				body("ა", "https://example.com/x.svg", all), "{}" }) {
			save(bad).andExpect(status().isBadRequest());
		}
		for (var role : new String[] { "UPLOADER", "EDITOR" }) {
			mvc.perform(put("/admin/sections").with(user("u").roles(role)).with(csrf())
					.contentType(MediaType.APPLICATION_JSON).content(body("ა", "", all))).andExpect(status().isForbidden());
		}
	}
}
