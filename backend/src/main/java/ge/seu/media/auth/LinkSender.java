package ge.seu.media.auth;

import ge.seu.media.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// აგზავნის ბმულს მეილზე; SMTP-ის გარეშე (მხოლოდ დეველოპმენტში) სერვერის ჟურნალში წერს.
@Component
public class LinkSender {

	private static final Logger log = LoggerFactory.getLogger(LinkSender.class);

	private final ObjectProvider<JavaMailSender> mail;
	private final String appUrl;
	private final String from;
	private final boolean logLinks;

	public LinkSender(ObjectProvider<JavaMailSender> mail, @Value("${app.url}") String appUrl,
			@Value("${app.mail.from}") String from, @Value("${app.mail.log-links}") boolean logLinks) {
		this.mail = mail;
		this.appUrl = appUrl;
		this.from = from;
		this.logLinks = logLinks;
	}

	public void sendConfirmation(User user, String token) {
		send(user.getEmail(), "SEU მედიაპლატფორმა: მეილის დადასტურება",
				"რეგისტრაციის დასასრულებლად გახსენით ბმული (მოქმედებს 24 საათი):",
				appUrl + "/ge/confirm?token=" + token);
	}

	public void sendReset(User user, String token) {
		send(user.getEmail(), "SEU მედიაპლატფორმა: პაროლის აღდგენა",
				"ახალი პაროლის დასაყენებლად გახსენით ბმული (მოქმედებს 24 საათი):",
				appUrl + "/ge/reset?token=" + token);
	}

	public void sendInvitation(User user, String token) {
		send(user.getEmail(), "SEU მედიაპლატფორმა: თქვენ დაგამატეს",
				"ადმინისტრატორმა პლატფორმაზე დაგამატათ. პაროლის დასაყენებლად გახსენით ბმული (მოქმედებს 24 საათი):",
				appUrl + "/ge/reset?token=" + token);
	}

	// მოთხოვნისა და გადაწყვეტილების შეტყობინება (BRD 8). ბმული პანელზე მიდის.
	public void sendNotice(User user, String subject, String text) {
		send(user.getEmail(), subject, text, appUrl + "/ge/admin");
	}

	// იგზავნება ბაზაში შენახვის შემდეგ და ცალკე ნაკადში: პასუხის დრო არ ამხელს, არსებობს თუ არა მეილი.
	private void send(String to, String subject, String text, String link) {
		Runnable task = () -> Thread.ofVirtual().start(() -> deliver(to, subject, text + "\n\n" + link, link));
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					task.run();
				}
			});
		} else {
			task.run();
		}
	}

	private void deliver(String to, String subject, String body, String link) {
		var sender = mail.getIfAvailable();
		if (sender == null) {
			if (logLinks) {
				log.info("მეილი არ არის მიერთებული. ბმული {}-სთვის: {}", to, link);
			} else {
				log.warn("მეილი არ არის მიერთებული: წერილი არ გაიგზავნა");
			}
			return;
		}
		var message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(to);
		message.setSubject(subject);
		message.setText(body);
		try {
			sender.send(message);
		} catch (RuntimeException e) {
			log.error("წერილი ვერ გაიგზავნა", e);
		}
	}
}
