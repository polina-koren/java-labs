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
    void shouldApplyOrderServiceLiquibaseMigrationsAndCreateRequiredTables() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(tableExists(connection, "orders")).isTrue();
            assertThat(tableExists(connection, "stock_orders")).isTrue();
            assertThat(tableExists(connection, "custom_orders")).isTrue();
            assertThat(tableExists(connection, "custom_order_selected_options")).isTrue();
            assertThat(tableExists(connection, "test_drive_requests")).isTrue();
            assertThat(tableExists(connection, "outbox_events")).isTrue();
            assertThat(tableExists(connection, "databasechangelog")).isTrue();
        }
    }

    @Test
    void shouldNotCreateStorageTablesInOrderServiceDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(tableExists(connection, "brands")).isFalse();
            assertThat(tableExists(connection, "car_models")).isFalse();
            assertThat(tableExists(connection, "cars")).isFalse();
            assertThat(tableExists(connection, "parts")).isFalse();
            assertThat(tableExists(connection, "component_options")).isFalse();
            assertThat(tableExists(connection, "car_configuration_models")).isFalse();
            assertThat(tableExists(connection, "car_configuration_model_required_types")).isFalse();
            assertThat(tableExists(connection, "car_configuration_model_options")).isFalse();
            assertThat(tableExists(connection, "assembly_orders")).isFalse();
            assertThat(tableExists(connection, "assembly_order_required_components")).isFalse();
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
    void stockOrdersTableShouldStoreExternalCarIdWithoutStorageForeignKey() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(columnExists(connection, "stock_orders", "car_id")).isTrue();
            assertUuidColumn(connection, "stock_orders", "car_id");

            assertThat(hasForeignKeyToTable(connection, "stock_orders", "cars")).isFalse();
        }
    }

    @Test
    void customOrdersTableShouldStoreExternalConfigurationModelIdWithoutStorageForeignKey() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(columnExists(connection, "custom_orders", "configuration_model_id")).isTrue();
            assertUuidColumn(connection, "custom_orders", "configuration_model_id");

            assertThat(hasForeignKeyToTable(connection, "custom_orders", "car_configuration_models")).isFalse();
        }
    }

    @Test
    void customOrderSelectedOptionsShouldStoreExternalOptionIdsWithoutStorageForeignKey() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(columnExists(connection, "custom_order_selected_options", "custom_order_id")).isTrue();
            assertThat(columnExists(connection, "custom_order_selected_options", "component_option_id")).isTrue();

            assertUuidColumn(connection, "custom_order_selected_options", "custom_order_id");
            assertUuidColumn(connection, "custom_order_selected_options", "component_option_id");

            assertThat(hasForeignKeyToTable(connection, "custom_order_selected_options", "custom_orders")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "custom_order_selected_options", "component_options")).isFalse();
        }
    }

    @Test
    void testDriveRequestsTableShouldUseOwnerIdAndExternalCarId() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(columnExists(connection, "test_drive_requests", "owner_id")).isTrue();
            assertThat(columnExists(connection, "test_drive_requests", "car_id")).isTrue();
            assertThat(columnExists(connection, "test_drive_requests", "user_id")).isFalse();

            assertStringColumn(connection, "test_drive_requests", "owner_id");
            assertUuidColumn(connection, "test_drive_requests", "car_id");

            assertThat(hasForeignKeyToTable(connection, "test_drive_requests", "users")).isFalse();
            assertThat(hasForeignKeyToTable(connection, "test_drive_requests", "cars")).isFalse();
        }
    }

    @Test
    void outboxEventsTableShouldExistForReliableEventPublishing() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(tableExists(connection, "outbox_events")).isTrue();

            assertThat(columnExists(connection, "outbox_events", "id")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "aggregate_id")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "event_type")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "payload")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "trace_id")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "status")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "created_at")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "published_at")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "retry_count")).isTrue();
            assertThat(columnExists(connection, "outbox_events", "error_message")).isTrue();
        }
    }

    private void assertStringColumn(Connection connection, String tableName, String columnName) throws Exception {
        assertThat(columnType(connection, tableName, columnName).toLowerCase())
                .isIn("varchar", "character varying");
    }

    private void assertUuidColumn(Connection connection, String tableName, String columnName) throws Exception {
        assertThat(columnType(connection, tableName, columnName).toLowerCase())
                .isEqualTo("uuid");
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
