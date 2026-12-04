package com.undercontroll.infrastructure.migration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class UserSessionMigrationTest {
    @Test
    void upgradesExistingSessionsAndMarksOnlyCustomersStillUsingTheirPhone() {
        var database = new DriverManagerDataSource("jdbc:h2:mem:user-session-migration;DB_CLOSE_DELAY=-1", "sa", "");
        var sql = new JdbcTemplate(database);
        sql.execute("""
                CREATE TABLE "user" (id INT PRIMARY KEY, phone VARCHAR, password VARCHAR,
                    user_type VARCHAR, in_first_login BOOLEAN)
                """);
        sql.execute("CREATE TABLE refresh_token (id INT PRIMARY KEY)");
        sql.update("INSERT INTO refresh_token VALUES (1)");
        var encoder = new BCryptPasswordEncoder(4);
        String phone = "11987654321";
        String initial = encoder.encode(phone);
        String chosen = encoder.encode("ChosenPassword123");
        String insert = "INSERT INTO \"user\" VALUES (?, ?, ?, ?, ?)";
        sql.update(insert, 1, phone, initial, "CUSTOMER", false);
        sql.update(insert, 2, phone, initial, "CUSTOMER", null);
        sql.update(insert, 3, phone, chosen, "CUSTOMER", false);
        sql.update(insert, 4, phone, initial, "CUSTOMER", true);
        sql.update(insert, 5, phone, chosen, "ADMINISTRATOR", false);
        var flyway = Flyway.configure().dataSource(database).baselineVersion("9").baselineOnMigrate(true)
                .target("11").load();
        assertThat(flyway.migrate().migrationsExecuted).isEqualTo(2);
        assertThat(sql.queryForList("SELECT id FROM \"user\" WHERE in_first_login ORDER BY id", Integer.class))
                .containsExactly(1, 2, 4);
        assertThat(sql.queryForList("SELECT session_version FROM \"user\" ORDER BY id", Long.class))
                .containsExactly(1L, 1L, 0L, 0L, 0L);
        assertThat(sql.queryForObject("SELECT session_version FROM refresh_token", Long.class)).isZero();
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }
}
