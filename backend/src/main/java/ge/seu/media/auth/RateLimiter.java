package ge.seu.media.auth;

import ge.seu.media.error.TooManyRequestsException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

// ცდების ზღვარი 15 წუთში. მეხსიერებაშია: ერთი სერვერისთვის საკმარისია.
@Component
public class RateLimiter {

	private static final Duration WINDOW = Duration.ofMinutes(15);
	private static final int PER_EMAIL = 10;
	private static final int PER_ADDRESS = 100;
	// სამი სრული ფოტორეპორტაჟი (60 ფოტო და ყდა) ეტევა.
	private static final int UPLOADS_PER_USER = 200;

	private record Attempts(Instant since, int count) {
	}

	private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

	public void check(String action, String email, String address) {
		if (count(action + ":email:" + email) > PER_EMAIL || count(action + ":address:" + address) > PER_ADDRESS) {
			throw new TooManyRequestsException();
		}
	}

	public void checkUpload(long userId) {
		if (count("upload:user:" + userId) > UPLOADS_PER_USER) {
			throw new TooManyRequestsException();
		}
	}

	// წარმატებული შესვლის შემდეგ მეილის მრიცხველი ნულდება.
	public void forget(String action, String email) {
		attempts.remove(action + ":email:" + email);
	}

	private int count(String key) {
		var expired = Instant.now().minus(WINDOW);
		attempts.values().removeIf(entry -> entry.since().isBefore(expired));
		return attempts.merge(key, new Attempts(Instant.now(), 1),
				(old, one) -> new Attempts(old.since(), old.count() + 1)).count();
	}
}
