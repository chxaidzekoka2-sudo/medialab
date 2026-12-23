package ge.seu.media.page;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "info_page")
@IdClass(InfoPageId.class)
public class InfoPage {

	@Id
	private String code;

	@Id
	private String locale;

	private String title;

	private String body;

	public String getTitle() {
		return title;
	}

	public String getBody() {
		return body;
	}
}
