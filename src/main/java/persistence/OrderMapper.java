package persistence;

import entities.orders.Carport;
import entities.orders.Order;
import entities.users.Customer;
import entities.users.Seller;
import enums.OrderStatus;
import exceptions.DatabaseException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderMapper {

    private final ConnectionPool connectionPool;

    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    //Henter alle ordrer for en bestemt kunde
    public List<Order> getOrdersByCustomerId(int customerId) throws DatabaseException {
        List<Order> orders = new ArrayList<>();

        //SQL-forespørgsel: Find kundens ordrer og vis de nyeste først
        String sql = """
                SELECT order_id, created_at, status
                FROM orders
                WHERE customer_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Order order = new Order(
                            rs.getInt("order_id"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            OrderStatus.valueOf(rs.getString("status"))
                    );

                    orders.add(order);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke hente kundens ordrer", e.getMessage());
        }

        return orders;
    }

    //Henter én bestemt ordre, som skal tilhøre den angivne kunde
    public Order getOrderByIdAndCustomerId(int orderId, int customerId) throws DatabaseException {

        //SQL-forespørgsel: Find ordren ud fra både ordre-ID og kunde-ID
        String sql = """
            SELECT order_id, created_at, status
            FROM orders
            WHERE order_id = ?
            AND customer_id = ?
            """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Order(
                            rs.getInt("order_id"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            OrderStatus.valueOf(rs.getString("status"))
                    );
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke hente ordren", e.getMessage());
        }

        return null;
    }


    //Henter alle ordrer med oplysninger om kunde, sælger og carport
    public List<Order> getAllOrders() throws DatabaseException {

        List<Order> orders = new ArrayList<>();

        // SQL-forespørgsel: Henter ordrer og tilhørende oplysninger
        String sql = """
            SELECT
                o.order_id,
                o.created_at,
                o.status,
                o.total_price,

                customer.user_id AS customer_id,
                customer.name AS customer_name,
                customer.email AS customer_email,
                customer.phone_number AS customer_phone,
                customer.address AS customer_address,

                seller.user_id AS seller_id,
                seller.name AS seller_name,
                seller.email AS seller_email,
                seller.phone_number AS seller_phone,
                seller.address AS seller_address,

                c.carport_id,
                c.length,
                c.width,
                c.height

            FROM orders o

            JOIN users customer
                ON o.customer_id = customer.user_id

            LEFT JOIN users seller
                ON o.seller_id = seller.user_id

            JOIN carport c
                ON o.carport_id = c.carport_id

            ORDER BY o.created_at DESC
            """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                // Henter kundens oplysninger og opretter et Customer-objekt
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("customer_email"),
                        null,
                        rs.getString("customer_phone"),
                        rs.getString("customer_address")
                );

                // Henter sælgerens ID
                Integer sellerId = (Integer) rs.getObject("seller_id");

                Seller seller = null;

                // Hvis ordren har en tilknyttet sælger, opretter vi et Seller-objekt
                if (sellerId != null) {
                    seller = new Seller(
                            sellerId,
                            rs.getString("seller_name"),
                            rs.getString("seller_email"),
                            null,
                            rs.getString("seller_phone"),
                            rs.getString("seller_address")
                    );
                }

                // Opretter et Carport-objekt med carportens mål
                Carport carport = new Carport(
                        rs.getInt("carport_id"),
                        rs.getInt("length"),
                        rs.getInt("width"),
                        rs.getInt("height")
                );

                // Henter ordreprisen
                BigDecimal price = rs.getBigDecimal("total_price");
                Double totalPrice = price == null ? null : price.doubleValue();

                // Opretter et Order-objekt med alle oplysningerne
                Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        totalPrice,
                        OrderStatus.valueOf(rs.getString("status")),
                        carport,
                        seller,
                        customer
                );

                // Tilføjer ordren til listen
                orders.add(order);
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Kunne ikke hente alle ordrer",
                    e.getMessage()
            );
        }

        return orders;
    }

}
