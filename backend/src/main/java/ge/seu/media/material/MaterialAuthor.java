package ge.seu.media.material;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

	// ქვემოთ სამივე არასავალდებულოა და მხოლოდ პანელში ჩანს.
	@Enumerated(EnumType.STRING)
	private AuthorKind kind;

	private String program;

	private Integer course;

	protected MaterialAuthor() {
	}

	public MaterialAuthor(Author author, String role, boolean supervisor, AuthorKind kind, String program, Integer course) {
		this.author = author;
		this.role = role;
		this.supervisor = supervisor;
		this.kind = kind;
		// პროგრამა და კურსი მხოლოდ სტუდენტს აქვს.
		this.program = kind == AuthorKind.STUDENT ? program : null;
		this.course = kind == AuthorKind.STUDENT ? course : null;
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

	public AuthorKind getKind() {
		return kind;
	}

	public String getProgram() {
		return program;
	}

	public Integer getCourse() {
		return course;
	}
}
