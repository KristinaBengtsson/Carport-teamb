package persistence;

import entities.orders.Order;
import enums.OrderStatus;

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

    public List<Order> getOrdersByCustomerId(int customerId) {

        List<Order> orders = new ArrayList<>();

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
            throw new RuntimeException("Kunne ikke hente kundens ordrer", e);
        }

        return orders;
    }

    public Order getOrderByIdAndCustomerId(int orderId, int customerId) {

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
            throw new RuntimeException("Kunne ikke hente ordren", e);
        }

        return null;
    }
}
