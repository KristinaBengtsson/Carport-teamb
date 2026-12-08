package persistence;

import entities.orders.Carport;
import entities.orders.Order;
import entities.users.Customer;
import entities.users.Seller;
import enums.OrderStatus;
import exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderMapper {

    private static final Logger logger = LoggerFactory.getLogger(OrderMapper.class);

    private final ConnectionPool connectionPool;

    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // ---- US1: gem bestillingen ----

    //Gem carporten
    public Carport createCarport(Carport carport) throws DatabaseException {
        String sql = "INSERT INTO carport (length, width, height) VALUES (?, ?, ?)";
        try (
                Connection connection = connectionPool.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, carport.getLength());
            ps.setInt(2, carport.getWidth());
            ps.setInt(3, carport.getHeight());
            ps.executeUpdate();
            //Henter det id som databasen lige har givet carporten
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
            //Henter det id som databasen lige har givet orderen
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

    // ---- US4: se mine ordrer ----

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
        }catch (SQLException e){
            throw new DatabaseException("Kunne ikke hente ordren", e.getMessage());
        }
        return null;
    }


    //---US7 - Sælger: tage ordre og se kundens info----

    // Henter en bestemt ordre ved dens ordre-id
    public Order getOrderById(int orderId) throws DatabaseException {

        //SQL-forespørgsel:
        String sql = """
           SELECT o.order_id, o.created_at, o.status,
                   c.user_id AS customer_id, c.name AS customer_name, c.email AS customer_email,
                   c.phone_number AS customer_phonenumber, c.address AS customer_address,
                   s.user_id AS seller_id, s.name AS seller_name
           FROM orders o
           JOIN users c      ON o.customer_id = c.user_id
           LEFT JOIN users s ON o.seller_id = s.user_id
           WHERE o.order_id = ?
           """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    // Opretter kunden med kontaktoplysningerne, som sælgeren skal se.
                    // Sætter password til null fordi det ikke skal bruges og aldrig skal ud af databasen
                    Customer customer = new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            rs.getString("customer_email"), null,
                            rs.getString("customer_phonenumber"),
                            rs.getString("customer_address")
                    );

                    // Hvis seller_id er NULL, har ingen sælger taget ordren, og seller forbliver null
                    // getInt giver 0 ved NULL - boolean wasNull() tjekker, om ordren mangler en sælger
                    Seller seller = null;
                    int sellerId = rs.getInt("seller_id");
                    if (!rs.wasNull()) {
                        // Kun id og navn bruges på siden, resten sættes til null
                        seller = new Seller(sellerId, rs.getString("seller_name"), null, null, null, null);
                    }


                    // Samler ordren med kunde og sælger.
                    return new Order(
                            rs.getInt("order_id"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            0,
                            OrderStatus.valueOf(rs.getString("status")),
                            null,
                            seller,
                            customer
                    );
                }
            }
        }catch (SQLException e){
            throw new DatabaseException("Kunne ikke hente ordren", e.getMessage());
        }
        return null;
    }


    // Tilknytter kun en sælger til en ordre hvis ordren er ny og ingen sælger har taget den endnu.
    // boolean: Returnerer true, hvis sælgeren fik ordren, og false, hvis den allerede var taget.
    public boolean assignSeller(int orderId, int sellerId) throws DatabaseException {

        //SQL-forespørgsel:Sæt sælger og status PROCESSING - kun hvis ordren er NEW og uden sælger
        String sql = """
            UPDATE orders
            SET seller_id = ?, status = 'PROCESSING'
            WHERE order_id = ?
            AND seller_id IS NULL
            AND status = 'NEW'
            """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, sellerId);
            ps.setInt(2, orderId);

            // executeUpdate returnerer antallet af ændrede rækker:
            // 1 = sælgeren fik ordren, 0 = ordren var allerede taget (eller ikke NEW)
            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke tilknytte sælgeren til ordren", e.getMessage());
        }
    }







}
