package ge.seu.media.auth;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableConfigurationProperties(TestLoginProperties.class)
public class AuthConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// სატესტო მომხმარებელი მხოლოდ მეხსიერებაშია. გამორთულ რეჟიმში ვერავინ შედის.
	@Bean
	UserDetailsService users(TestLoginProperties testLogin, PasswordEncoder encoder) {
		var users = new InMemoryUserDetailsManager();
		if (testLogin.enabled()) {
			if (testLogin.username().isBlank() || testLogin.password().length() < 12) {
				throw new IllegalStateException("TEST_LOGIN=true: ADMIN_USER and ADMIN_PASSWORD (12+ chars) are required");
			}
			users.createUser(User.withUsername(testLogin.username())
					.password(encoder.encode(testLogin.password()))
					.roles("ADMIN")
					.build());
		}
		return users;
	}

	@Bean
	AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
		var provider = new DaoAuthenticationProvider(users);
		provider.setPasswordEncoder(encoder);
		return new ProviderManager(provider);
	}

	@Bean
	SecurityContextRepository securityContextRepository() {
		return new HttpSessionSecurityContextRepository();
	}
}
