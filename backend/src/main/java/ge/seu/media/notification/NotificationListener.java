package ge.seu.media.notification;

import ge.seu.media.auth.LinkSender;
import ge.seu.media.history.HistoryRecorded;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// შეტყობინება იმავე ტრანზაქციაში ინახება; წერილი მხოლოდ წარმატებით შენახვის შემდეგ მიდის (LinkSender).
@Component
class NotificationListener {

	private final Recipients recipients;
	private final NotificationRepository notifications;
	private final LinkSender mail;

	NotificationListener(Recipients recipients, NotificationRepository notifications, LinkSender mail) {
		this.recipients = recipients;
		this.notifications = notifications;
		this.mail = mail;
	}

	@EventListener
	void on(HistoryRecorded event) {
		var entry = event.entry();
		for (var user : recipients.of(event)) {
			notifications.save(new Notification(user, entry.getAction(), entry.getMaterialPublicId(),
					entry.getMaterialTitle(), entry.getComment()));
			mail.sendNotice(user, NoticeText.subject(entry.getAction()),
					NoticeText.body(entry.getAction(), entry.getMaterialTitle(), entry.getTargetName(), entry.getComment()));
		}
	}
}
