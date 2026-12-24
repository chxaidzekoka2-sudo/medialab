package ge.seu.media.material;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// SEU Stories (BRD 6, 7, 15; TD-18.4): სტატიას ტექსტი სჭირდება, მთავარ ნაკადში არ ჩანს, ძებნაში ჩანს.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class StoriesTests {

	@Autowired
	MockMvc mvc;

	private String story(String body) throws Exception {
		var json = """
				{"section":"STORIES","title":"ინტერვიუ","description":"მოკლე აღწერა","academicYear":2026,"semester":"FALL",
				"coverUrl":"/c.jpg","authors":[{"firstName":"თამარ","lastName":"ქავთარაძე","role":"ჟურნალისტი"}],
				"pdfUrl":"/x.pdf","audioUrl":"","transcript":"","videoUrl":"","durationSeconds":null,"photos":[],"body":%s}
				""".formatted(body);
		var response = mvc.perform(post("/admin/materials").with(user("boss").roles("ADMIN")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.pdfUrl").doesNotExist())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(response, "$.publicId");
	}

	private void publish(String id, int expected) throws Exception {
		mvc.perform(post("/admin/materials/" + id + "/publish").with(user("boss").roles("ADMIN")).with(csrf()))
				.andExpect(status().is(expected));
	}

	@Test
	void storyNeedsTextAndStaysOutOfHomeFeed() throws Exception {
		publish(story("null"), 422);

		var id = story("\"პირველი აბზაცი.\\n\\nმეორე აბზაცი.\"");
		publish(id, 204);

		mvc.perform(get("/materials/" + id)).andExpect(jsonPath("$.body").value("პირველი აბზაცი.\n\nმეორე აბზაცი."));
		mvc.perform(get("/materials").param("section", "STORIES")).andExpect(jsonPath("$.items[*].publicId", hasItem(id)));
		mvc.perform(get("/materials").param("home", "true")).andExpect(jsonPath("$.items[*].publicId", not(hasItem(id))));
		mvc.perform(get("/materials").param("author", "ქავთარაძე")).andExpect(jsonPath("$.items[*].publicId", hasItem(id)));
	}
}
