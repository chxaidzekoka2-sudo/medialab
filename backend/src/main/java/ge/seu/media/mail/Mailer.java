package ge.seu.media.mail;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

// ერთადერთი ადგილი, საიდანაც წერილი იგზავნება.
@Component
public class Mailer {

	private final ObjectProvider<JavaMailSender> mail;
	private final String from;

	public Mailer(ObjectProvider<JavaMailSender> mail, @Value("${app.mail.from}") String from) {
		this.mail = mail;
		this.from = from;
	}

	// false: SMTP .env-ში ჯერ არ წერია.
	public boolean isConnected() {
		return mail.getIfAvailable() != null;
	}

	public void send(String to, String subject, String text) {
		var message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(to);
		message.setSubject(subject);
		message.setText(text);
		mail.getObject().send(message);
	}
}
