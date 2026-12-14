package services;

import entities.materials.Material;
import entities.materials.Post;
import exceptions.DatabaseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.ConnectionPool;
import services.MaterialService;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Integrationstest af US-14: admin ser alle materialer
public class MaterialServiceIntegrationTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;
    private static MaterialService materialService;

    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
        materialService = new MaterialService(connectionPool);

        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("CREATE SCHEMA IF NOT EXISTS test");
            stmt.execute("DROP TABLE IF EXISTS test.parts_list_line, test.material CASCADE");
            stmt.execute("CREATE TABLE test.material (LIKE public.material INCLUDING ALL)");
            stmt.execute("CREATE TABLE test.parts_list_line (LIKE public.parts_list_line INCLUDING ALL)");

        } catch (SQLException e) {
            fail("Kunne ikke oprette testtabellerne: " + e.getMessage());
        }
    }

    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("DELETE FROM test.parts_list_line");
            stmt.execute("DELETE FROM test.material");

            stmt.execute("""
                    INSERT INTO test.material (material_id, type, description, price, length) VALUES
                    (1, 'post', 'Stolpe 97x97', 100.00, 300),
                    (2, 'beam', 'Rem 45x195',   200.00, 600)
                    """);

            // En eksisterende stykliste-linje der har gemt den gamle pris (100.00)
            stmt.execute("""
                    INSERT INTO test.parts_list_line (carport_id, material_id, quantity, unit_price, unit)
                    VALUES (1, 1, 4, 100.00, 'stk')
                    """);

        } catch (SQLException e) {
            fail("Kunne ikke indsætte testdata: " + e.getMessage());
        }
    }


    // Tester at admin kan se alle materialer i databasen
    @Test
    void adminSeesAllMaterials() throws DatabaseException  {
       List<Material> materials = materialService.getAllMaterials();
       assertEquals(2, materials.size());
    }

    //  Et materiale-id der ikke findes skal kaster databaseexception fejl
    @Test
    void unknownMaterialIsRejected() {
        assertThrows(DatabaseException.class, () -> materialService.updatePrice("111", "200"));
    }

    // Ved gem står den nye pris i databasen
    @Test
    void adminCanUpdatePrice() throws Exception {
        materialService.updatePrice("1", "150.0");

        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT price FROM test.material WHERE material_id = 1")) {
            rs.next();
            assertEquals(150.0, rs.getDouble("price"));
        }
    }


    // AC-4: kostpris og styklister beholder den gamle pris (unit price)
    @Test
    void oldPartsListKeepsOldPrice() throws Exception {
        materialService.updatePrice("1", "150.0");

        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT unit_price FROM test.parts_list_line WHERE material_id = 1")) {
            rs.next();
            assertEquals(100.0, rs.getDouble("unit_price"));
        }
    }


    // US-14: nye pris gemmes under price på material
    @Test
    void newPriceIsSaved() throws Exception {
        materialService.updatePrice("1", "150");

        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT price FROM test.material WHERE material_id = 1")) {
            rs.next();
            assertEquals(150.0, rs.getDouble("price"));
        }
    }


}