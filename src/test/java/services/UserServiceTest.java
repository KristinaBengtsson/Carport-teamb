package services;

import entities.users.User;
import enums.UserType;
import exceptions.*;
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
                    ('julie test', 'julie@test.dk',  '12345678', 'Firskovvej 18','$2a$10$xQxmwUgEWoaU7LK6T5imSe7YHkOQZcp2MWEpODi5aQVi3sfZcsMd.' , 'customer'),  
                    ('admin fog',  'admin@fog.dk',   '87654321', 'Firskovvej 20', '$2a$10$N5zzoSYrbbp4SU5eGQ6ejeS7LU43RP47r5DVbymXWBYAqUcpqbVf6',    'admin'),
                    ('seller fog', 'seller@fog.dk',  '11223344', 'Firskovvej 20', '$2a$10$SggiOKOHxo0tg.gyRtnJpOBAT69aMttLAhiS/y2tc2PulPclsLwn6',   'seller'),
                    ('sellerB fog', 'sellerb@fog.dk', '55667788', 'Firskovvej 20', '$2a$10$vCOom31LnOLSjvAZBCd5vOTdeY6UiEkKcU3P1q.Y4j59GcJht7EYC', 'seller');
                    
                    """);
        }
    }


    @Test
    void loginAsCustomerGivesCustomerUserType() throws Exception {
        User user = userService.login("julie@test.dk", "julietest123");

        assertEquals(UserType.CUSTOMER, user.getUserType());
        assertEquals("julie test", user.getName());
    }

    @Test
    void loginAsAdminGivesAdminUserType() throws Exception {
        User user = userService.login("admin@fog.dk", "admin1234");

        assertEquals(UserType.ADMIN, user.getUserType());
        assertEquals("admin fog", user.getName());
    }

    @Test
    void loginAsSellerGivesSellerUserType() throws Exception {
        User user = userService.login("seller@fog.dk", "seller1234");

        assertEquals(UserType.SELLER, user.getUserType());
        assertEquals("seller fog", user.getName());
    }


    @Test
    void createUserWithAdminEmailThrowsException() {
        IllegalUserDataException e = assertThrows(IllegalUserDataException.class,
                () -> userService.createUser("julie test", "admin@fog.dk", "kode12345", "87654321", "firskovvej 20"));

        assertEquals("Bruger med denne email findes allerede.", e.getMessage());
    }



    @Test
    void passwordHasToHaveBothOneDigitAndOneLetter(){

        IllegalUserDataException e = assertThrows(IllegalUserDataException.class,
                () -> userService.validatePassword("kodekode"));
        assertEquals("Adgangskoden skal indeholde mindst ét bogstav og mindst et tal.", e.getMessage());
    }

    @Test
    void userTypesWrongEmailOrPassword(){
        IllegalUserDataException wrongEmail = assertThrows(IllegalUserDataException.class,
                () -> userService.login("ukendt@test.dk", "julietest123"));

        IllegalUserDataException wrongPassword = assertThrows(IllegalUserDataException.class,
                () -> userService.login("julie@test.dk", "forkertkode123"));

        String errorMessage = "Forkert e-mail eller adgangskode.";
        assertEquals(errorMessage, wrongEmail.getMessage());
        assertEquals(errorMessage, wrongPassword.getMessage());
    }

    @Test
    void passwordHasToHashInDatabase() throws DatabaseException {
        userService.createUser("hash bruger", "hash@test.dk", "hash12345", "12345678", "Firskovvej 18");

        User user = userMapper.getUserByMail("hash@test.dk");
        // Tjekker at password faktisk bliver hashet
        assertNotEquals("hash12345", user.getPassword());
        // Tjekker at passwordet er et match hvis vi tager højde for hashing
        assertTrue(PasswordUtil.checkPassword("hash12345", user.getPassword()));
    }

    @Test
    void existingUserPasswordHashes() throws DatabaseException {
        User user = userService.login("julie@test.dk", "julietest123");

        //Tjekker at det rigtige password giver en fejl hvis man henter det direkte, fordi at det er hashet
        assertNotEquals("julietest123", user.getPassword());
        //Tjekker at det rigtige password evaluares til true hvis vi bruger PasswordUtil til at tjekke det hashede password
        assertTrue(PasswordUtil.checkPassword("julietest123", user.getPassword()));
    }





}