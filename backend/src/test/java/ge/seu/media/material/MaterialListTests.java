package ge.seu.media.material;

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
@Transactional // ყოველი ტესტის მონაცემი ბოლოს უქმდება
class MaterialListTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcClient jdbc;

	@BeforeEach
	void data() {
		insert("older00001", "TV", 2025, "PUBLISHED", "2026-05-01T10:00:00Z");
		insert("newer00001", "ON_AIR", 2026, "PUBLISHED", "2026-11-01T10:00:00Z");
		for (String status : new String[] { "DRAFT", "PENDING", "RETURNED", "REJECTED", "DEACTIVATED" }) {
			insert(status.substring(0, 5) + "00001", "ON_AIR", 2026, status, "2026-12-01T10:00:00Z");
		}
		jdbc.sql("insert into author (first_name, last_name) values ('ნინო', 'ბერიძე'), ('ლუკა', 'მამალაძე')").update();
		jdbc.sql("""
				insert into material_author (material_id, author_id, role, position)
				select m.id, a.id, 'ჟურნალისტი', case a.first_name when 'ნინო' then 1 else 2 end
				from material m, author a where m.public_id = 'newer00001'
				""").update();
	}

	private void insert(String publicId, String section, int year, String status, String publishedAt) {
		jdbc.sql("""
				insert into material (public_id, section_code, title, description, academic_year, semester, status, published_at, decision_comment)
				values (?, ?, 'სათაური', 'აღწერა', ?, 'FALL', ?, ?::timestamptz, 'შენიშვნა')
				""").params(publicId, section, year, status, publishedAt).update();
	}

	@Test
	void showsOnlyPublishedNewestFirst() throws Exception {
		mvc.perform(get("/materials"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItems").value(2))
				.andExpect(jsonPath("$.items[*].publicId").value(contains("newer00001", "older00001")))
				.andExpect(jsonPath("$.items[0].authors[*].firstName").value(contains("ნინო", "ლუკა")))
				.andExpect(jsonPath("$.items[0].section.nameGe").value("მოუსმინე"));
	}

	@Test
	void filtersBySectionYearAndSemester() throws Exception {
		mvc.perform(get("/materials?section=TV&year=2025&semester=FALL"))
				.andExpect(jsonPath("$.items[*].publicId").value(contains("older00001")));
		mvc.perform(get("/materials?semester=SPRING"))
				.andExpect(jsonPath("$.totalItems").value(0));
	}

	@Test
	void pagesAreLimitedAndSortCannotBeChanged() throws Exception {
		mvc.perform(get("/materials?size=1&page=1&sort=title"))
				.andExpect(jsonPath("$.items[*].publicId").value(contains("older00001")))
				.andExpect(jsonPath("$.totalPages").value(2));
		mvc.perform(get("/materials?size=1000"))
				.andExpect(jsonPath("$.size").value(50));
	}

	@Test
	void listsYearsOfPublishedMaterialsOnly() throws Exception {
		mvc.perform(get("/materials/years"))
				.andExpect(jsonPath("$").value(contains(2026, 2025)));
		mvc.perform(get("/materials/years?section=TV"))
				.andExpect(jsonPath("$").value(contains(2025)));
	}

	@Test
	void searchesPublishedMaterialsByAuthorName() throws Exception {
		for (String query : new String[] { "ნინო ბერიძე", "ბერიძე ნინო", "  ნინო   ბერიძე ", "ბერიძ" }) {
			mvc.perform(get("/materials").param("author", query))
					.andExpect(jsonPath("$.items[*].publicId").value(contains("newer00001")));
		}
		// ერთი ავტორის სახელი და მეორის გვარი არ ემთხვევა.
		mvc.perform(get("/materials").param("author", "ნინო მამალაძე"))
				.andExpect(jsonPath("$.totalItems").value(0));
		mvc.perform(get("/materials").param("author", "%"))
				.andExpect(jsonPath("$.totalItems").value(0));
	}

	@Test
	void opensOnlyPublishedMaterial() throws Exception {
		mvc.perform(get("/materials/newer00001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.material.authors[*].lastName").value(contains("ბერიძე", "მამალაძე")));
		for (String hidden : new String[] { "DRAFT00001", "PENDI00001", "RETUR00001", "DEACT00001", "missing001" }) {
			mvc.perform(get("/materials/" + hidden))
					.andExpect(status().isNotFound())
					.andExpect(jsonPath("$.code").value("NOT_FOUND"));
		}
	}

	@Test
	void returnsVideoLinkAndPhotosInUploadOrder() throws Exception {
		jdbc.sql("update material set video_url = 'https://youtu.be/abcdefghijk' where public_id = 'older00001'").update();
		jdbc.sql("""
				insert into material_photo (material_id, position, url)
				select id, p.position, p.url from material,
				(values (2, '/b.jpg'), (1, '/a.jpg')) as p (position, url) where public_id = 'older00001'
				""").update();

		mvc.perform(get("/materials/older00001"))
				.andExpect(jsonPath("$.videoUrl").value("https://youtu.be/abcdefghijk"))
				.andExpect(jsonPath("$.photos").value(contains("/a.jpg", "/b.jpg")));
	}

	@Test
	void returnsMagazinePdfLink() throws Exception {
		jdbc.sql("update material set pdf_url = '/files/issue.pdf' where public_id = 'older00001'").update();

		mvc.perform(get("/materials/older00001"))
				.andExpect(jsonPath("$.pdfUrl").value("/files/issue.pdf"));
	}

	@Test
	void rejectsUnknownSection() throws Exception {
		mvc.perform(get("/materials?section=NOPE"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
	}

	@Test
	void storiesStayOutOfCommonFeedButAreFoundBySectionAndAuthor() throws Exception {
		insert("story00001", "STORIES", 2024, "PUBLISHED", "2026-12-01T10:00:00Z");
		jdbc.sql("""
				insert into material_author (material_id, author_id, role, position)
				select m.id, a.id, 'ჟურნალისტი', 1 from material m, author a
				where m.public_id = 'story00001' and a.first_name = 'ნინო'
				""").update();

		mvc.perform(get("/materials")).andExpect(jsonPath("$.items[*].publicId").value(contains("newer00001", "older00001")));
		mvc.perform(get("/materials?section=STORIES")).andExpect(jsonPath("$.items[*].publicId").value(contains("story00001")));
		mvc.perform(get("/materials").param("author", "ნინო"))
				.andExpect(jsonPath("$.items[*].publicId").value(contains("story00001", "newer00001")));
		mvc.perform(get("/materials/years?section=STORIES")).andExpect(jsonPath("$").value(contains(2024)));
	}
}
