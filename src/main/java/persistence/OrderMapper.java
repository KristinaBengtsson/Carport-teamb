package persistence;

import entities.orders.Carport;
import entities.orders.Order;
import entities.users.Customer;
import entities.users.Seller;
import enums.OrderStatus;
import exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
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
    //Gem ordren i databasen
    public Order createOrder(Order order) throws DatabaseException {
        String sql = "INSERT INTO orders (customer_id, carport_id, cost_price, sales_price) VALUES (?, ?, ?, ?)";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getCustomer().getUserId());
            ps.setInt(2, order.getCarport().getCarportId());
            ps.setDouble(3, order.getCostPrice());
            ps.setDouble(4, order.getTotalPrice());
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
            throw new DatabaseException("Ordren blev ikke gemt", e.getMessage());
        }
        return order;
    }

    // ---- US4: se mine ordrer ----

    //Henter alle ordrer for en bestemt kunde
    public List<Order> getOrdersByCustomerId(int customerId) throws DatabaseException {
        List<Order> orders = new ArrayList<>();

        //SQL-forespørgsel: Find kundens ordrer og vis de nyeste først
        String sql = """
                SELECT order_id, created_at, status, is_paid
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
                    order.setIsPaid(rs.getBoolean("is_paid"));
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

        //SQL-forespørgsel: Henter både ordreoplysninger og carportens mål
        String sql = """
                SELECT o.order_id, o.created_at, o.status, o.is_paid, o.sales_price, o.seller_note,
                c.carport_id, c.length, c.width, c.height
                FROM orders o
                JOIN carport c ON o.carport_id = c.carport_id
                WHERE o.order_id = ?
                AND o.customer_id = ?
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    // Opretter carporten med målene fra databasen
                    Carport carport = new Carport(
                            rs.getInt("carport_id"),
                            rs.getInt("length"),
                            rs.getInt("width"),
                            rs.getInt("height")
                    );

                    // Opretter ordren med dens oplysninger og carport
                    Order order = new Order(
                            rs.getInt("order_id"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            null,
                            OrderStatus.valueOf(rs.getString("status")),
                            carport,
                            null,
                            null
                    );

                    // Henter betalingsstatus fra databasen
                    order.setIsPaid(rs.getBoolean("is_paid"));
                    order.setSellerNote(rs.getString("seller_note"));
                    double price = rs.getDouble("sales_price");
                    if (!rs.wasNull()) {
                        order.setTotalPrice(price);
                    }
                    return order;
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
                       o.cost_price, o.sales_price, o.is_paid, o.seller_note,
                       cp.carport_id, cp.length, cp.width, cp.height,
                       c.user_id AS customer_id, c.name AS customer_name, c.email AS customer_email,
                       c.phone_number AS customer_phonenumber, c.address AS customer_address,
                       s.user_id AS seller_id, s.name AS seller_name
                FROM orders o
                JOIN carport cp   ON o.carport_id = cp.carport_id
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

                    Carport carport = new Carport(
                            rs.getInt("carport_id"),
                            rs.getInt("length"),
                            rs.getInt("width"),
                            rs.getInt("height")
                    );

                    Double salesPrice = null;
                    double rawSalesPrice = rs.getDouble("sales_price");
                    if (!rs.wasNull()){
                        salesPrice = rawSalesPrice;
                    }
                    // Samler ordren med kunde og sælger.
                    Order order = new Order(
                            rs.getInt("order_id"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            salesPrice,
                            OrderStatus.valueOf(rs.getString("status")),
                            carport,
                            seller,
                            customer
                    );
                    order.setCostPrice(rs.getDouble("cost_price"));
                    order.setIsPaid(rs.getBoolean("is_paid"));
                    order.setSellerNote(rs.getString("seller_note"));
                    return order;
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

    // ---- US6: Sælgerens ordreoversigt ----

    // Henter sælgerens egne ordrer (ikke annullerede)
    public List<Order> getOrdersBySellerId(int sellerId) throws DatabaseException {
        return getOrders("o.seller_id = ?", sellerId);
    }

    // Henter ordrer, som endnu ikke har en sælger (ikke annulerede)
    public List<Order> getUnassignedOrders() throws DatabaseException {
        return getOrders("o.seller_id IS NULL", null);
    }

    // Henter alle ordrer
    public List<Order> getAllOrders() throws DatabaseException {
        return getOrders("TRUE", null);
    }

    // Fælles metode, der henter ordrerne med kunde-, sælger- og carportoplysninger
    private List<Order> getOrders(String filter, Integer sellerId) throws DatabaseException {

        List<Order> orders = new ArrayList<>();

        String sql = """
                SELECT
                    o.order_id,
                    o.created_at,
                    o.status,
                    o.is_paid,
                    o.sales_price AS total_price,
                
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
                
                WHERE %s
                ORDER BY o.created_at DESC
                """.formatted(filter);

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            // Sætter sælgerens ID, hvis forespørgslen har brug for det
            if (sellerId != null) {
                ps.setInt(1, sellerId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    // Henter kundens oplysninger
                    Customer customer = new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            rs.getString("customer_email"),
                            null,
                            rs.getString("customer_phone"),
                            rs.getString("customer_address")
                    );

                    Integer assignedSellerId = rs.getObject("seller_id", Integer.class);

                    Seller seller = null;

                    // Opretter kun et Seller-objekt, hvis ordren har en sælger
                    if (assignedSellerId != null) {
                        seller = new Seller(
                                assignedSellerId,
                                rs.getString("seller_name"),
                                rs.getString("seller_email"),
                                null,
                                rs.getString("seller_phone"),
                                rs.getString("seller_address")
                        );
                    }

                    // Henter carportens oplysninger
                    Carport carport = new Carport(
                            rs.getInt("carport_id"),
                            rs.getInt("length"),
                            rs.getInt("width"),
                            rs.getInt("height")
                    );

                    // Henter salgsprisen. Den kan være NULL.
                    BigDecimal price = rs.getBigDecimal("total_price");
                    Double totalPrice = price == null ? null : price.doubleValue();

                    Order order = new Order(
                            rs.getInt("order_id"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            totalPrice,
                            OrderStatus.valueOf(rs.getString("status")),
                            carport,
                            seller,
                            customer
                    );
                    order.setIsPaid(rs.getBoolean("is_paid"));
                    orders.add(order);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Kunne ikke hente ordrerne",
                    e.getMessage()
            );
        }

        return orders;
    }

    // ---- US11: Annullerer en ordre i databasen ----
    public boolean cancelOrder(int orderId, int customerId) throws DatabaseException {

        String sql = """
                UPDATE orders
                SET status = 'CANCELLED'
                WHERE order_id = ?
                AND customer_id = ?
                AND is_paid = FALSE
                AND status IN ('NEW', 'PROCESSING', 'PENDING', 'ACCEPTED')
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, customerId);

            // 1 betyder, at ordren blev annulleret
            // 0 betyder, at ordren ikke kunne annulleres
            int rowsAffected = ps.executeUpdate();

            return rowsAffected == 1;

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke annullere ordren", e.getMessage());
        }
    }

    // --- US 9 : Send Tilbud ---
    public boolean sendOffer(double salesPrice, String sellerNote, int orderId, int sellerId) throws DatabaseException {
        //Sender tilbuddet: gemmer salgpris og note samt sætter status til PENDING. Men kun hvis orderen er PROCESSING og tilhører sælgeren.
        String sql = """
                UPDATE orders
                SET status = 'PENDING', sales_price = ?, seller_note = ?
                WHERE order_id = ?
                AND seller_id = ?
                AND status = 'PROCESSING'
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, salesPrice);
            ps.setString(2, sellerNote);
            ps.setInt(3, orderId);
            ps.setInt(4, sellerId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;
        }catch (SQLException e){
            throw new DatabaseException("Kunne ikke sende et tilbud", e.getMessage());
        }

    }

    // *** US8: Opdater/Juster salgspris
    public boolean updateSalesPrice(int orderId, double salesPrice) throws DatabaseException {
        String sql = """
                UPDATE orders
                SET sales_price = ?
                WHERE order_id = ?
                AND status = 'PROCESSING'
                """;
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)){

            ps.setDouble(1, salesPrice);
            ps.setInt(2, orderId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke opdatere salgsprisen", e.getMessage());
        }
    }
    // --- US 10 : Accepter tilbud ---
    public boolean acceptOffer(int orderId, int customerId) throws DatabaseException {
        String sql = """
                UPDATE orders
                SET status = 'ACCEPTED'
                WHERE order_id = ?
                AND customer_id = ?
                AND status = 'PENDING'""";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, customerId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke acceptere tilbuddet", e.getMessage());
        }
    }

    // --- US 10 : Afvis tilbud ---
    public boolean rejectOffer(int orderId, int customerId) throws DatabaseException {
        String sql = """
                UPDATE orders
                SET status = 'CANCELLED'
                WHERE order_id = ?
                AND customer_id = ?
                AND status = 'PENDING'""";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, customerId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;
        }catch (SQLException e){
            throw new DatabaseException("Kunne ikke afvise tilbuddet", e.getMessage());
        }
    }

    // --- US 10 : Betal ---
    //Sætter status til COMPLETE (og is_paid = true)
    public boolean payOrder(int orderId, int customerId) throws DatabaseException{
        String sql= """
                UPDATE orders
                SET status = 'COMPLETED', is_paid = true
                WHERE order_id = ?
                AND customer_id = ?
                AND status = 'ACCEPTED'""";
        try(Connection connection = connectionPool.getConnection();
        PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1, orderId);
            ps.setInt(2, customerId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;
        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke gennemføre betalingen", e.getMessage());
        }
    }
}
