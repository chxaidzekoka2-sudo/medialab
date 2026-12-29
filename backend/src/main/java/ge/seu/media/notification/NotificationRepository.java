package ge.seu.media.notification;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

	Page<Notification> findByUserId(Long userId, Pageable pageable);

	long countByUserIdAndReadAtIsNull(Long userId);

	long countByEmailStatusAndCreatedAtAfter(EmailStatus status, Instant since);

	// მხოლოდ საკუთარი შეტყობინება.
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update Notification n set n.readAt = :now where n.id = :id and n.user.id = :userId and n.readAt is null")
	void markRead(long id, long userId, Instant now);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update Notification n set n.readAt = :now where n.user.id = :userId and n.readAt is null")
	void markAllRead(long userId, Instant now);

	// ჩაკეტვით: ერთი წერილი ორჯერ არ გაიგზავნოს.
	@Query(nativeQuery = true, value = """
			select * from notification
			where email_status = 'PENDING' and email_next_at <= :now
			order by email_next_at, id limit 1 for update skip locked
			""")
	Optional<Notification> findNextEmail(Instant now);
}
