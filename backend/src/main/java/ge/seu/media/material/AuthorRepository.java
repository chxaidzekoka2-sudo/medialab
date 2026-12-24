package ge.seu.media.material;

import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface AuthorRepository extends Repository<Author, Long> {

	// ავტორი სახელით, გვარით და მეილით ერთვება: სხვა მეილის (ან მეილის გარეშე) სეხნია ცალკე ჩანაწერია.
	Optional<Author> findFirstByFirstNameAndLastNameAndEmailIsNullOrderById(String firstName, String lastName);

	Optional<Author> findFirstByFirstNameAndLastNameAndEmailOrderById(String firstName, String lastName, String email);

	Author save(Author author);
}
