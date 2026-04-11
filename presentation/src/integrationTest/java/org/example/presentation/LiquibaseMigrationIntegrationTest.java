package org.example.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = PresentationApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
public class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void shouldApplyLiquibaseMigrationsAndCreateTables() throws Exception {
        try (Connection connection = dataSource.getConnection()) {

            assertThat(tableExists(connection, "brands")).isTrue();
            assertThat(tableExists(connection, "car_models")).isTrue();
            assertThat(tableExists(connection, "cars")).isTrue();
            assertThat(tableExists(connection, "users")).isTrue();
            assertThat(tableExists(connection, "parts")).isTrue();
            assertThat(tableExists(connection, "orders")).isTrue();
            assertThat(tableExists(connection, "databasechangelog")).isTrue();
        }
    }

    private boolean tableExists(Connection connection, String tableName) throws Exception {
        try (ResultSet rs = connection.getMetaData().getTables(null, null, tableName, null)) {
            return rs.next();
        }
    }
}
