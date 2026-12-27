package com.quickdrop.quickdrop.support;

import java.sql.Connection;
import java.sql.SQLException;

import org.flywaydb.core.Flyway;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** Wipes the test database and runs every migration again when the tests start. */
@TestConfiguration
public class CleanDatabaseConfig {

	@Bean
	FlywayMigrationStrategy cleanThenMigrate() {
		return flyway -> {
			requireTestDatabase(flyway);
			flyway.clean();
			flyway.migrate();
		};
	}

	// Safety net: never wipe anything except quickdrop_test, even if the config is wrong.
	private void requireTestDatabase(Flyway flyway) {
		try (Connection connection = flyway.getConfiguration().getDataSource().getConnection()) {
			String database = connection.getCatalog();
			if (!"quickdrop_test".equals(database)) {
				throw new IllegalStateException("Refusing to wipe database: " + database);
			}
		} catch (SQLException e) {
			throw new IllegalStateException(e);
		}
	}
}
