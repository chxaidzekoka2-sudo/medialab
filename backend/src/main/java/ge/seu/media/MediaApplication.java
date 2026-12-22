package ge.seu.media;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// პაროლით შესვლა არ გვაქვს, ამიტომ Spring-ის ავტომატური მომხმარებელი გამორთულია.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MediaApplication {

	public static void main(String[] args) {
		SpringApplication.run(MediaApplication.class, args);
	}
}
