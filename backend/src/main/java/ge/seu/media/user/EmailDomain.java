package ge.seu.media.user;

import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// დასაშვებია მხოლოდ ზუსტად SEU-ს დომენი (seu.edu.ge.example.com ან sub.seu.edu.ge — არა).
@Component
public class EmailDomain {

	private static final Pattern LOCAL_PART = Pattern.compile("[a-z0-9._%+-]{1,64}");

	private final String domain;

	public EmailDomain(@Value("${app.allowed-email-domain}") String domain) {
		this.domain = domain.toLowerCase(Locale.ROOT);
	}

	public static String normalize(String email) {
		return email.strip().toLowerCase(Locale.ROOT);
	}

	public boolean allows(String normalizedEmail) {
		int at = normalizedEmail.indexOf('@');
		return at > 0 && normalizedEmail.substring(at + 1).equals(domain)
				&& LOCAL_PART.matcher(normalizedEmail.substring(0, at)).matches();
	}
}
