package services;

import entities.users.User;
import enums.UserType;
import org.junit.jupiter.api.*;
import persistence.ConnectionPool;
import persistence.UserMapper;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;
    private static UserService userService;
    private static UserMapper userMapper;

    // opretter test-schema og en tom users-tabel
    @BeforeAll
    static void setUpClass() throws SQLException {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
        userService = new UserService(connectionPool);
        userMapper = new UserMapper(connectionPool);

        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE SCHEMA IF NOT EXISTS test");
            stmt.execute("DROP TABLE IF EXISTS test.users CASCADE");

            stmt.execute("""
                    CREATE TABLE test.users (
                        user_id      SERIAL PRIMARY KEY,
                        name         VARCHAR(100) NOT NULL,
                        email        VARCHAR(100) NOT NULL UNIQUE,
                        phone_number VARCHAR(20),
                        address      VARCHAR(200),
                        password     VARCHAR(60)  NOT NULL,
                        role         VARCHAR(20)  NOT NULL DEFAULT 'customer'
                            CHECK (role IN ('customer', 'seller', 'admin'))
                    )
                    """);
        }
    }

    // tømmer tabellen og indsætter testdata
    @BeforeEach
    void setUp() throws SQLException {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute("TRUNCATE test.users RESTART IDENTITY CASCADE");
            stmt.execute("""
                    INSERT INTO test.users (name, email, phone_number, address, password, role) VALUES
                    ('julie test', 'julie@test.dk',  '12345678', 'firskovvej 18', 'julietest123', 'customer'),
                    ('Admin Fog',  'admin@fog.dk',   '87654321', 'Firskovvej 20', 'admin1234',    'admin'),
                    ('Sælger Fog', 'saelger@fog.dk', '11223344', 'Firskovvej 20', 'saelger1234',  'seller')
                    """);
        }
    }

    // ---------------------------------------------------------------
    // Login
    // ---------------------------------------------------------------

    @Test
    void loginAsAdminGivesAdminUserType() throws Exception {
        User user = userService.login("admin@fog.dk", "admin1234");

        assertEquals(UserType.ADMIN, user.getUserType());
        assertEquals("Admin Fog", user.getName());
    }

}