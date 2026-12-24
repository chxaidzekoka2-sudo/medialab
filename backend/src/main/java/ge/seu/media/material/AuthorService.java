package ge.seu.media.material;

import ge.seu.media.material.dto.AuthorRequest;
import ge.seu.media.error.InvalidInputException;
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

	// ცარიელი მეილი ნიშნავს „მეილის გარეშე“. სხვა დომენის მეილი შეცდომაა.
	public String email(AuthorRequest request) {
		if (request.email() == null || request.email().isBlank()) {
			return null;
		}
		var email = EmailDomain.normalize(request.email());
		if (!domain.allows(email)) {
			throw new InvalidInputException();
		}
		return email;
	}

	// იმავე სახელის, გვარისა და მეილის ავტორი ხელახლა არ იქმნება.
	@Transactional
	public List<MaterialAuthor> resolve(List<AuthorRequest> requests) {
		return requests.stream().map(request -> {
			var firstName = request.firstName().strip();
			var lastName = request.lastName().strip();
			var email = email(request);
			var found = email == null ? authors.findFirstByFirstNameAndLastNameAndEmailIsNullOrderById(firstName, lastName)
					: authors.findFirstByFirstNameAndLastNameAndEmailOrderById(firstName, lastName, email);
			var author = found.orElseGet(() -> authors.save(new Author(firstName, lastName, email)));
			return new MaterialAuthor(author, request.role().strip(),
					Boolean.TRUE.equals(request.supervisor()));
		}).toList();
	}
}
