package services;

import entities.orders.Order;
import enums.OrderStatus;
import exceptions.DatabaseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.ConnectionPool;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

// Integrationstest af US-7: getOrderById og takeOrder - adskilt fra OrderServiceTest da det kræver database.
public class OrderServiceIntegrationsTest {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    private static ConnectionPool connectionPool;
    private static OrderService orderService;

    @BeforeAll
    static void setUpClass() {
        connectionPool = ConnectionPool.getInstance(USER, PASSWORD, URL, DB);
        orderService = new OrderService(connectionPool);

        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("CREATE SCHEMA IF NOT EXISTS test");
            stmt.execute("DROP TABLE IF EXISTS test.orders, test.carport, test.users CASCADE");

            //LIKE ... INCLUDING ALL kopierer kolonner, NOT NULL, CHECK og standardværdier (fx status = 'NEW')
            stmt.execute("CREATE TABLE test.users (LIKE public.users INCLUDING ALL)");
            stmt.execute("CREATE TABLE test.carport (LIKE public.carport INCLUDING ALL)");
            stmt.execute("CREATE TABLE test.orders (LIKE public.orders INCLUDING ALL)");

        } catch (SQLException e) {
            fail("Kunne ikke oprette testtabellerne: " + e.getMessage());
        }
    }

    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("DELETE FROM test.orders");
            stmt.execute("DELETE FROM test.carport");
            stmt.execute("DELETE FROM test.users");

            stmt.execute("""
                    INSERT INTO test.users (user_id, name, email, phone_number, address, password, role) VALUES
                    (1, 'Julie Test',  'julie@test.dk',  '12345678', 'Firskovvej 18', 'julietest123', 'customer'),
                    (2, 'Seller A',     'sellera@fog.dk', '11111111', 'Firskovvej 20', 'seller1234',   'seller'),
                    (3, 'Seller B',     'sellerb@fog.dk', '22222222', 'Firskovvej 20', 'seller4321',   'seller')
                    """);

            stmt.execute("""
                    INSERT INTO test.carport (carport_id, length, width, height) VALUES
                    (1, 500, 300, 250),
                    (2, 600, 400, 250)
                    """);

            //Ordre 1: ny og uden sælger. Ordre 2: allerede taget af Sælger A
            stmt.execute("""
                    INSERT INTO test.orders (order_id, customer_id, seller_id, carport_id, status) VALUES
                    (1, 1, NULL, 1, 'NEW'),
                    (2, 1, 2,    2, 'PROCESSING')
                    """);

        } catch (SQLException e) {
            fail("Kunne ikke indsætte testdata: " + e.getMessage());
        }
    }

    // En taget ordre har sælgerens id og navn
    @Test
    void takenOrderReturnsSeller() throws DatabaseException {
        Order order = orderService.getOrderById(2);

        assertNotNull(order.getSeller());
        assertEquals(2, order.getSeller().getUserId());
        assertEquals("Seller A", order.getSeller().getName());
    }


    @Test
    void unknownIdReturnsNull() throws DatabaseException {
        assertNull(orderService.getOrderById(111));
    }


    // Acceptkriterie - Tage ordre: sælgeren tilknyttes, og status bliver PROCESSING
    @Test
    void newOrderAssignsSellerAndChangesStatus() throws DatabaseException {
        boolean result = orderService.takeOrder(1, 2);

        assertTrue(result);
        Order order = orderService.getOrderById(1);
        assertEquals(2, order.getSeller().getUserId());
        assertEquals(OrderStatus.PROCESSING, order.getStatus());
    }

    // Acceptkriterie - Allerede taget: en anden sælger afvises
    @Test
    void alreadyTakenReturnsFalseAndKeepsCurrentSeller() throws DatabaseException {
        boolean result = orderService.takeOrder(2, 3);

        assertFalse(result);
        Order order = orderService.getOrderById(2);
        assertEquals(2, order.getSeller().getUserId());
        assertEquals(OrderStatus.PROCESSING, order.getStatus());
    }


}