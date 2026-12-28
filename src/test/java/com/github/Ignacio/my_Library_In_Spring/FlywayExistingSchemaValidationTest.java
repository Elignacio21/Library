package com.github.Ignacio.my_Library_In_Spring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.sql.DriverManager;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:library_existing;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
@ContextConfiguration(initializers = FlywayExistingSchemaValidationTest.ExistingSchemaInitializer.class)
@ActiveProfiles("test")
class FlywayExistingSchemaValidationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void existingSchemaIsBaselinedAndValidated() {
        Integer baselineEntries = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"flyway_schema_history\" WHERE \"type\" = 'BASELINE'",
                Integer.class
        );

        assertEquals(1, baselineEntries);
    }

    @Test
    void migrationRebuildsDueDateFromLoanDateForExistingLoans() {
        LocalDateTime dueDate = jdbcTemplate.queryForObject(
                "SELECT due_date FROM loan",
                (resultSet, rowNumber) -> resultSet.getTimestamp("due_date").toLocalDateTime()
        );

        assertEquals(LocalDateTime.of(2026, 12, 11, 10, 0), dueDate);
    }

    public static class ExistingSchemaInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            try (var connection = DriverManager.getConnection(
                    "jdbc:h2:mem:library_existing;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1", "sa", "")) {
                ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/migration/V1__init.sql"));
                try (var statement = connection.createStatement()) {
                    statement.executeUpdate("""
                            INSERT INTO loan (loan_date, return_date, returned, stock)
                            VALUES ('2026-12-01 10:00:00', '2027-01-30 10:00:00', FALSE, 1)
                            """);
                }
            } catch (Exception exception) {
                throw new IllegalStateException("Failed to prepare the existing schema for Flyway", exception);
            }
        }
    }
}