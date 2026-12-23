package ge.seu.media.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.test-login")
public record TestLoginProperties(boolean enabled, String username, String password) {
}
