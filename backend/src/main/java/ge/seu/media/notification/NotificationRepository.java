package ge.seu.media.notification;

import ge.seu.media.user.User;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

public interface NotificationRepository extends Repository<Notification, Long> {

	Notification save(Notification notification);

	Page<Notification> findByUser(User user, Pageable pageable);

	List<Notification> findByUserAndReadAtIsNull(User user);

	long countByUserAndReadAtIsNull(User user);
}
