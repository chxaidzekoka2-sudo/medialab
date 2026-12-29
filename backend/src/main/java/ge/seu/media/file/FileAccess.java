package ge.seu.media.file;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// ვის შეუძლია ფაილის ნახვა: გამოქვეყნებულის ყველას, განსახილველის რედაქტორსაც, დანარჩენის მხოლოდ დამმატებელს.
// დოკუმენტის (წესები, პოლიტიკა) საჯარო მხოლოდ ბოლო ვერსიაა.
@Repository
class FileAccess {

	private final JdbcClient jdbc;

	FileAccess(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	// userId null-ია, როცა მნახველი შესული არ არის.
	boolean allows(String url, Long userId, boolean editor) {
		return jdbc.sql("""
				select exists (select 1 from material m
				               where (m.status = 'PUBLISHED' or m.created_by = cast(:user as bigint)
				                 or (m.status = 'PENDING' and :editor))
				                 and (m.cover_url = :url or m.pdf_url = :url
				                   or exists (select 1 from material_photo p where p.material_id = m.id and p.url = :url)))
				    or exists (select 1 from material_edit e join material m on m.id = e.material_id
				               where (m.created_by = cast(:user as bigint) or (e.status = 'PENDING' and :editor))
				                 and (e.cover_url = :url or e.pdf_url = :url
				                   or exists (select 1 from material_edit_photo p where p.edit_id = e.id and p.url = :url)))
				    or exists (select 1 from news where status = 'PUBLISHED' and image_url = :url)
				    or exists (select 1 from section where logo_url = :url)
				    or exists (select 1 from document d where d.url = :url
				                 and d.id = (select max(x.id) from document x where x.kind = d.kind))
				""").param("url", url).param("user", userId).param("editor", editor).query(Boolean.class).single();
	}
}
