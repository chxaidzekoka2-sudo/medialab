package ge.seu.media.material;

import java.security.SecureRandom;

// მუდმივი ბმულის კოდი: 10 შემთხვევითი სიმბოლო.
public final class PublicIds {

	private static final String CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";
	private static final SecureRandom RANDOM = new SecureRandom();

	private PublicIds() {
	}

	public static String next() {
		var id = new StringBuilder();
		for (int i = 0; i < 10; i++) {
			id.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
		}
		return id.toString();
	}
}
