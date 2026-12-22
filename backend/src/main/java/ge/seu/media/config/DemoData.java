package ge.seu.media.config;

import javax.sql.DataSource;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

@Configuration
@ConditionalOnBooleanProperty("app.demo-data")
public class DemoData {

	@Bean
	ApplicationRunner loadDemoData(DataSource dataSource) {
		var populator = new ResourceDatabasePopulator(new ClassPathResource("db/dev/demo-data.sql"));
		populator.setSqlScriptEncoding("UTF-8");
		return args -> populator.execute(dataSource);
	}
}
