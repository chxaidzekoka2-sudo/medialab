package ge.seu.media.auth.google;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

// Google ჩართულია მხოლოდ მაშინ, როცა .env-ში ორივე გასაღებია.
class GoogleConfigured implements Condition {

	@Override
	public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
		var env = context.getEnvironment();
		return StringUtils.hasText(env.getProperty("app.google.client-id"))
				&& StringUtils.hasText(env.getProperty("app.google.client-secret"));
	}
}
