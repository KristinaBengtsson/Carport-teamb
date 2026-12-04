package persistence;

import entities.orders.Order;
import enums.OrderStatus;
import exceptions.DatabaseException;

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
}
