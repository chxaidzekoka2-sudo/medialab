package ge.seu.media.auth;

import ge.seu.media.user.User;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmailTokenRepository extends JpaRepository<EmailToken, Long> {

	// ჩაკეტვა: ერთი ნიშანი ორჯერ ერთდროულად არ გამოიყენება.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<EmailToken> findByTokenHash(String tokenHash);

	// ახალი ბმულის გაცემისას ძველები უქმდება.
	@Modifying
	@Query("delete from EmailToken t where t.user = :user and t.kind = :kind")
	void deleteFor(@Param("user") User user, @Param("kind") TokenKind kind);
}
