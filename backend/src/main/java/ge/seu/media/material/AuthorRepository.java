package ge.seu.media.material;

import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface AuthorRepository extends Repository<Author, Long> {

	Optional<Author> findFirstByFirstNameAndLastNameAndEmailOrderById(String firstName, String lastName, String email);

	Author save(Author author);
}
