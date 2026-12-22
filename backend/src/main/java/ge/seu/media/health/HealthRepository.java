package ge.seu.media.health;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class HealthRepository {

	private final JdbcClient jdbc;

	public HealthRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public void ping() {
		jdbc.sql("select 1").query(Integer.class).single();
	}
}
