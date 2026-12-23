package ge.seu.media.news;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class NewsTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcClient jdbc;

	@BeforeEach
	void data() {
		insert("oldnews001", 2025, "PUBLISHED", "2026-05-01T10:00:00Z");
		insert("newnews001", 2026, "PUBLISHED", "2026-11-01T10:00:00Z");
		insert("draftnews1", 2026, "DRAFT", "2026-12-01T10:00:00Z");
		insert("offnews001", 2026, "DEACTIVATED", "2026-12-02T10:00:00Z");
	}

	private void insert(String publicId, int year, String status, String publishedAt) {
		jdbc.sql("""
				insert into news (public_id, title, body, academic_year, semester, status, published_at)
				values (?, 'სათაური', 'ტექსტი', ?, 'FALL', ?, ?::timestamptz)
				""").params(publicId, year, status, publishedAt).update();
	}

	@Test
	void showsOnlyPublishedNewestFirstWithFilters() throws Exception {
		mvc.perform(get("/news"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[*].publicId").value(contains("newnews001", "oldnews001")));
		mvc.perform(get("/news?year=2025&semester=FALL"))
				.andExpect(jsonPath("$.items[*].publicId").value(contains("oldnews001")));
		mvc.perform(get("/news/years")).andExpect(jsonPath("$").value(contains(2026, 2025)));
	}

	@Test
	void hiddenNewsIsNotFound() throws Exception {
		mvc.perform(get("/news/newnews001")).andExpect(jsonPath("$.body").value("ტექსტი"));
		mvc.perform(get("/news/draftnews1")).andExpect(status().isNotFound());
		mvc.perform(get("/news/offnews001")).andExpect(status().isNotFound());
	}

	@Test
	void returnsInfoPageInRequestedLanguage() throws Exception {
		jdbc.sql("insert into info_page values ('about', 'ge', 'შესახებ', 'ტ'), ('about', 'en', 'About', 't')").update();

		mvc.perform(get("/pages/about")).andExpect(jsonPath("$.title").value("შესახებ"));
		mvc.perform(get("/pages/about?locale=en")).andExpect(jsonPath("$.title").value("About"));
		mvc.perform(get("/pages/contact")).andExpect(status().isNotFound());
	}
}
