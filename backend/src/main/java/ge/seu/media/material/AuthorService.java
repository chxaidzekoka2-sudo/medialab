package ge.seu.media.material;

import ge.seu.media.error.EmailDomainException;
import ge.seu.media.material.dto.AuthorRequest;
import ge.seu.media.user.EmailDomain;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthorService {

	private final AuthorRepository authors;
	private final EmailDomain domain;

	public AuthorService(AuthorRepository authors, EmailDomain domain) {
		this.authors = authors;
		this.domain = domain;
	}

	// იგივე ავტორი ხელახლა არ იქმნება. მეილიც ემთხვევა: თანამოსახელეები ერთმანეთში არ ირევა.
	@Transactional
	public List<MaterialAuthor> resolve(List<AuthorRequest> requests) {
		return requests.stream().map(request -> {
			var firstName = request.firstName().strip();
			var lastName = request.lastName().strip();
			var email = email(request.email());
			var author = authors.findFirstByFirstNameAndLastNameAndEmailOrderById(firstName, lastName, email)
					.orElseGet(() -> authors.save(new Author(firstName, lastName, email)));
			var program = request.program() == null || request.program().isBlank() ? null : request.program().strip();
			return new MaterialAuthor(author, request.role().strip(), Boolean.TRUE.equals(request.supervisor()),
					request.kind(), program, request.course());
		}).toList();
	}

	private String email(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		var email = EmailDomain.normalize(value);
		if (!domain.allows(email)) {
			throw new EmailDomainException();
		}
		return email;
	}
}
