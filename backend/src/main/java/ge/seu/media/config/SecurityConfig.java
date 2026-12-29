package ge.seu.media.config;

import ge.seu.media.auth.CurrentAccountFilter;
import ge.seu.media.user.UserRepository;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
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
			@Value("${app.session-max-age}") Duration sessionMaxAge) throws Exception {
		return http
				.csrf(csrf -> csrf.spa().csrfTokenRepository(csrfTokens))
				.securityContext(context -> context.securityContextRepository(contexts))
				.addFilterAfter(new CurrentAccountFilter(users, sessionMaxAge), SecurityContextHolderFilter.class)
				.logout(logout -> logout.logoutUrl("/auth/logout")
						.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.GET, "/materials", "/materials/*", "/news", "/news/*", "/pages/*", "/files/*",
								"/profiles/*", "/documents", "/sections").permitAll()
						.requestMatchers("/health").permitAll()
						.requestMatchers("/auth/csrf", "/auth/login", "/auth/register", "/auth/confirm", "/auth/forgot",
								"/auth/reset").permitAll()
						.requestMatchers("/admin/**", "/docs", "/swagger-ui/**", "/v3/api-docs/**").hasRole("ADMIN")
						.requestMatchers("/review/**").hasAnyRole("EDITOR", "ADMIN")
						.requestMatchers("/my/**", "/files", "/notifications/**").hasAnyRole("UPLOADER", "EDITOR", "ADMIN")
						.anyRequest().authenticated())
				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.build();
	}
}
