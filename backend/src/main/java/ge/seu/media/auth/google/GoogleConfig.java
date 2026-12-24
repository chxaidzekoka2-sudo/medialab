package ge.seu.media.auth.google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;

// OpenID Connect (TD-2.7, TD-4.7). Google-ის პასუხი ბრაუზერის გავლით Next.js-ის /api-ზე მოდის.
@Configuration
@Conditional(GoogleConfigured.class)
class GoogleConfig {

	@Bean
	ClientRegistrationRepository googleRegistrations(@Value("${app.google.client-id}") String clientId,
			@Value("${app.google.client-secret}") String clientSecret, @Value("${app.url}") String appUrl) {
		var google = CommonOAuth2Provider.GOOGLE.getBuilder("google")
				.clientId(clientId)
				.clientSecret(clientSecret)
				.redirectUri(appUrl + "/api/login/oauth2/code/google")
				.scope("openid", "email", "profile")
				.build();
		return new InMemoryClientRegistrationRepository(google);
	}
}
