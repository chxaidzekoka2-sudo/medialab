package ge.seu.media.material;

import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface AuthorRepository extends Repository<Author, Long> {

	Optional<Author> findFirstByFirstNameAndLastNameOrderById(String firstName, String lastName);

	Author save(Author author);
}
