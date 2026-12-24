package ge.seu.media.material;

import ge.seu.media.material.dto.AuthorRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthorService {

	private final AuthorRepository authors;

	public AuthorService(AuthorRepository authors) {
		this.authors = authors;
	}

	// იმავე სახელისა და გვარის ავტორი ხელახლა არ იქმნება.
	@Transactional
	public List<MaterialAuthor> resolve(List<AuthorRequest> requests) {
		return requests.stream().map(request -> {
			var firstName = request.firstName().strip();
			var lastName = request.lastName().strip();
			var author = authors.findFirstByFirstNameAndLastNameOrderById(firstName, lastName)
					.orElseGet(() -> authors.save(new Author(firstName, lastName)));
			return new MaterialAuthor(author, request.role().strip(),
					Boolean.TRUE.equals(request.supervisor()));
		}).toList();
	}
}
