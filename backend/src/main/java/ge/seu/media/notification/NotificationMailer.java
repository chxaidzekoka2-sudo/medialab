package ge.seu.media.notification;

import ge.seu.media.mail.Mailer;
import ge.seu.media.user.RoleState;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

// წერილების რიგი: ფონში მუშაობს, ამიტომ მეილის სერვერის გათიშვა მოქმედებას არ აჩერებს.
@Component
public class NotificationMailer {

	private static final Logger log = LoggerFactory.getLogger(NotificationMailer.class);
	private static final int BATCH = 50;

	private final NotificationRepository notifications;
	private final Mailer mailer;
	private final TransactionTemplate transaction;
	private final String appUrl;

	public NotificationMailer(NotificationRepository notifications, Mailer mailer, TransactionTemplate transaction,
			@Value("${app.url}") String appUrl) {
		this.notifications = notifications;
		this.mailer = mailer;
		this.transaction = transaction;
		this.appUrl = appUrl;
	}

	// თითო წერილი ცალკე ტრანზაქციაა.
	@Scheduled(fixedDelayString = "${app.mail.interval}")
	public void sendDue() {
		for (int i = 0; i < BATCH; i++) {
			if (!Boolean.TRUE.equals(transaction.execute(status -> sendNext(Instant.now())))) {
				return;
			}
		}
	}

	boolean sendNext(Instant now) {
		var next = notifications.findNextEmail(now);
		next.ifPresent(notification -> send(notification, now));
		return next.isPresent();
	}

	private void send(Notification notification, Instant now) {
		var user = notification.getUser();
		// SMTP-ის გარეშე შექმნილი წერილი მოგვიანებით არ გაიგზავნება; როლგაუქმებულს სხვისი მოთხოვნა არ ეგზავნება.
		if (!mailer.isConnected()
				|| notification.getKind().isForDecider() && user.getRoleState() != RoleState.ACTIVE) {
			notification.emailSkipped();
			return;
		}
		var mail = NotificationMail.of(notification);
		try {
			mailer.send(user.getEmail(), "SEU მედიაპლატფორმა: " + mail.subject(),
					mail.text() + "\n\n" + appUrl + "/ge" + mail.path());
			notification.emailSent();
		} catch (MailException e) {
			log.warn("შეტყობინების წერილი ვერ გაიგზავნა: {}", notification.getId(), e);
			notification.emailFailed(now);
		}
	}
}
