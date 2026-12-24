package ge.seu.media.config;

import ge.seu.media.auth.CurrentAccountFilter;
import ge.seu.media.auth.google.GoogleLoginHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import ge.seu.media.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;

@Configuration
public class SecurityConfig {

	// ყველაფერი დახურულია, ჩამოთვლილი საჯარო მისამართების გარდა. CSRF ჩართულია.
	@Bean
	CsrfTokenRepository csrfTokenRepository() {
		var repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
		repository.setCookiePath("/");
		return repository;
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http, CsrfTokenRepository csrfTokens,
			SecurityContextRepository contexts, UserRepository users,
			ObjectProvider<ClientRegistrationRepository> google, GoogleLoginHandler googleLogin) throws Exception {
		// Google მხოლოდ გასაღების არსებობისას ირთვება (TD-2.7).
		var registrations = google.getIfAvailable();
		if (registrations != null) {
			http.oauth2Login(oauth -> oauth.clientRegistrationRepository(registrations)
					.successHandler(googleLogin::onSuccess)
					.failureHandler(googleLogin::onFailure));
		}
		return http
				.csrf(csrf -> csrf.spa().csrfTokenRepository(csrfTokens))
				.securityContext(context -> context.securityContextRepository(contexts))
				.addFilterAfter(new CurrentAccountFilter(users), SecurityContextHolderFilter.class)
				.logout(logout -> logout.logoutUrl("/auth/logout")
						.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.GET, "/materials", "/materials/*", "/news", "/news/*", "/pages/*", "/files/*", "/profiles/*", "/documents", "/sections").permitAll()
						.requestMatchers("/health", "/docs", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
						.requestMatchers("/auth/csrf", "/auth/login", "/auth/register", "/auth/confirm", "/auth/forgot",
								"/auth/reset", "/auth/options", "/auth/google/pending", "/auth/google/complete").permitAll()
						.requestMatchers("/oauth2/authorization/google", "/login/oauth2/code/google").permitAll()
						.requestMatchers("/admin/**").hasRole("ADMIN")
						// პანელი: მხოლოდ დადასტურებული როლით (BRD 7). ჩანაწერზე წვდომას service ამოწმებს.
						.requestMatchers("/panel/**").hasAnyRole("ADMIN", "EDITOR", "UPLOADER")
						.anyRequest().authenticated())
				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.build();
	}
}
