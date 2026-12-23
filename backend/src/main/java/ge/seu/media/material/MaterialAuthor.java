package ge.seu.media.material;

import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Embeddable
public class MaterialAuthor {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id")
	private Author author;

	private String role;

	protected MaterialAuthor() {
	}

	public MaterialAuthor(Author author, String role) {
		this.author = author;
		this.role = role;
	}

	public Author getAuthor() {
		return author;
	}

	public String getRole() {
		return role;
	}
}
