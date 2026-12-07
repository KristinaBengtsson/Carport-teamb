package persistence;

import entities.orders.Carport;
import entities.orders.Order;
import exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class OrderMapper {
    private ConnectionPool connectionPool;
    private static final Logger logger = LoggerFactory.getLogger(OrderMapper.class);

    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    //Gem carporten
    public Carport createCarport(Carport carport) throws DatabaseException{
        String sql = "INSERT INTO carport (length, width, height) VALUES (?, ?, ?)";
    try (
    Connection connection = connectionPool.getConnection();
    PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        ps.setInt(1, carport.getLength());
        ps.setInt(2, carport.getWidth());
        ps.setInt(3, carport.getHeight());
        ps.executeUpdate();
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                carport.setCarportId(rs.getInt("carport_id"));
            } else {
                throw new DatabaseException("Carporten kunne ikke oprettes");
            }
        }
    } catch (SQLException e) {
        logger.error(e.getMessage());
        throw new DatabaseException("Carporten blev ikke gemt");
    }
        return carport;
    }

    //Gem orderen
    public Order createOrder(Order order) throws DatabaseException{
        String sql = "INSERT INTO orders (customer_id, carport_id) VALUES (?, ?)";
        try (
                Connection connection = connectionPool.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getCustomer().getUserId());
            ps.setInt(2, order.getCarport().getCarportId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    order.setOrderId(rs.getInt("order_id"));
                } else {
                    throw new DatabaseException("Orderen kunne ikke oprettes");
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Orderen blev ikke gemt");
        }
        return order;
    }

}
