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

	private boolean supervisor;

	protected MaterialAuthor() {
	}

	public MaterialAuthor(Author author, String role, boolean supervisor) {
		this.author = author;
		this.role = role;
		this.supervisor = supervisor;
	}

	public Author getAuthor() {
		return author;
	}

	public String getRole() {
		return role;
	}

	public boolean isSupervisor() {
		return supervisor;
	}
}
