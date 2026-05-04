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
            assertThat(tableExists(connection, "component_options")).isTrue();
            assertThat(tableExists(connection, "car_configuration_models")).isTrue();
            assertThat(tableExists(connection, "car_configuration_model_required_types")).isTrue();
            assertThat(tableExists(connection, "car_configuration_model_options")).isTrue();
            assertThat(tableExists(connection, "assembly_orders")).isTrue();
            assertThat(tableExists(connection, "assembly_order_required_components")).isTrue();
            assertThat(tableExists(connection, "databasechangelog")).isTrue();
        }
    }

    @Test
    void shouldNotCreateOrderTablesInStorageServiceDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(tableExists(connection, "orders")).isFalse();
            assertThat(tableExists(connection, "stock_orders")).isFalse();
            assertThat(tableExists(connection, "custom_orders")).isFalse();
            assertThat(tableExists(connection, "custom_order_selected_options")).isFalse();
            assertThat(tableExists(connection, "test_drive_requests")).isFalse();
            assertThat(tableExists(connection, "outbox_events")).isFalse();
        }
    }

    @Test
    void shouldCreateStorageForeignKeysInsideStorageDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(hasForeignKeyToTable(connection, "car_models", "brands")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "cars", "car_models")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "part_compatible_models", "parts")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "part_compatible_models", "car_models")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "component_option_compatible_models", "component_options")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "component_option_compatible_models", "car_models")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "car_configuration_models", "car_models")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "car_configuration_model_required_types", "car_configuration_models")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "car_configuration_model_options", "car_configuration_models")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "car_configuration_model_options", "component_options")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "assembly_orders", "cars")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "assembly_orders", "car_models")).isTrue();

            assertThat(hasForeignKeyToTable(connection, "assembly_order_required_components", "assembly_orders")).isTrue();
            assertThat(hasForeignKeyToTable(connection, "assembly_order_required_components", "component_options")).isTrue();
        }
    }

    private boolean tableExists(Connection connection, String tableName) throws Exception {
        try (ResultSet rs = connection.getMetaData().getTables(null, null, tableName, null)) {
            return rs.next();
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
