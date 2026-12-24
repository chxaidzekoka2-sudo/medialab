package ge.seu.media.file;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// იყენებს თუ არა ფაილს რომელიმე გამოქვეყნებული მასალა ან სიახლე.
@Repository
class PublishedFiles {

	private final JdbcClient jdbc;

	PublishedFiles(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	boolean contains(String url) {
		return jdbc.sql("""
				select exists (select 1 from material where status = 'PUBLISHED' and (cover_url = :url or pdf_url = :url))
				    or exists (select 1 from material_photo p join material m on m.id = p.material_id
				               where m.status = 'PUBLISHED' and p.url = :url)
				    or exists (select 1 from news where status = 'PUBLISHED' and image_url = :url)
				    or exists (select 1 from site_document where file_url = :url)
				    or exists (select 1 from section where logo_url = :url)
				""").param("url", url).query(Boolean.class).single();
	}

	// მომხმარებლის საკუთარი მასალა (ნებისმიერი სტატუსი, შესწორების ჩათვლით) იყენებს ფაილს.
	boolean ownedBy(String url, long userId) {
		return jdbc.sql("""
				select exists (select 1 from material where created_by = :user
				               and (cover_url = :url or pdf_url = :url or strpos(revision, :url) > 0))
				    or exists (select 1 from material_photo p join material m on m.id = p.material_id
				               where m.created_by = :user and p.url = :url)
				""").param("url", url).param("user", userId).query(Boolean.class).single();
	}
}
