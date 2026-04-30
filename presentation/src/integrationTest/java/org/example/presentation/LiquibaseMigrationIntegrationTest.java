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
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
public class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void shouldApplyLiquibaseMigrationsAndCreateRequiredTables() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(tableExists(connection, "brands")).isTrue();
            assertThat(tableExists(connection, "car_models")).isTrue();
            assertThat(tableExists(connection, "cars")).isTrue();
            assertThat(tableExists(connection, "parts")).isTrue();
            assertThat(tableExists(connection, "orders")).isTrue();
            assertThat(tableExists(connection, "stock_orders")).isTrue();
            assertThat(tableExists(connection, "custom_orders")).isTrue();
            assertThat(tableExists(connection, "test_drive_requests")).isTrue();
            assertThat(tableExists(connection, "databasechangelog")).isTrue();
        }
    }

    @Test
    void shouldNotCreateLocalUsersTableAfterMovingUsersToKeycloak() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(tableExists(connection, "users")).isFalse();
        }
    }

    @Test
    void ordersTableShouldUseKeycloakUserIdsInsteadOfLocalUserForeignKeys() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(columnExists(connection, "orders", "owner_id")).isTrue();
            assertThat(columnExists(connection, "orders", "manager_id")).isTrue();
            assertThat(columnExists(connection, "orders", "user_id")).isFalse();

            assertStringColumn(connection, "orders", "owner_id");
            assertStringColumn(connection, "orders", "manager_id");

            assertThat(hasForeignKeyToTable(connection, "orders", "users")).isFalse();
        }
    }

    @Test
    void testDriveRequestsTableShouldUseOwnerIdInsteadOfClientId() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(columnExists(connection, "test_drive_requests", "owner_id")).isTrue();
            assertThat(columnExists(connection, "test_drive_requests", "user_id")).isFalse();

            assertStringColumn(connection, "test_drive_requests", "owner_id");

            assertThat(hasForeignKeyToTable(connection, "test_drive_requests", "users")).isFalse();
        }
    }

    private void assertStringColumn(Connection connection, String tableName, String columnName) throws Exception {
        assertThat(columnType(connection, tableName, columnName).toLowerCase())
                .isIn("varchar", "character varying");
    }

    private boolean tableExists(Connection connection, String tableName) throws Exception {
        try (ResultSet rs = connection.getMetaData().getTables(null, null, tableName, null)) {
            return rs.next();
        }
    }

    private boolean columnExists(Connection connection, String tableName, String columnName) throws Exception {
        try (ResultSet rs = connection.getMetaData().getColumns(null, null, tableName, columnName)) {
            return rs.next();
        }
    }

    private String columnType(Connection connection, String tableName, String columnName) throws Exception {
        try (ResultSet rs = connection.getMetaData().getColumns(null, null, tableName, columnName)) {
            assertThat(rs.next()).isTrue();
            return rs.getString("TYPE_NAME");
        }
    }

    private boolean hasForeignKeyToTable(
            Connection connection,
            String baseTableName,
            String referencedTableName
    ) throws Exception {
        String sql = """
                SELECT 1
                FROM information_schema.table_constraints tc
                JOIN information_schema.constraint_column_usage ccu
                    ON ccu.constraint_name = tc.constraint_name
                WHERE tc.constraint_type = 'FOREIGN KEY'
                  AND tc.table_name = ?
                  AND ccu.table_name = ?
                """;

        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, baseTableName);
            statement.setString(2, referencedTableName);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }
}
