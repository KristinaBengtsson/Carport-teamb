package persistence;

import entities.users.*;
import enums.UserType;
import exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class UserMapper {

    private ConnectionPool connectionPool;
    private static final Logger logger = LoggerFactory.getLogger(UserMapper.class);

    public UserMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }


    public User createUser(User user) throws DatabaseException {
        String sql = "INSERT INTO users (name, email, password, phone_number, address, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getPhoneNumber());
            ps.setString(5, user.getAddress());
            ps.setString(6, user.getUserType().name().toLowerCase());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setUserId(rs.getInt("user_id"));
                } else {
                    throw new DatabaseException("Brugeren kunne ikke oprettes");
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Brugeren blev ikke gemt");
        }
        return user;
    }

    public boolean userExists(String email) throws DatabaseException {

        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // returner true hvis der blev fundet en række dvs. emailen findes
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Kunne ikke tjekke om emailen findes");
        }
    }

    public User getUserByMail(String email) throws DatabaseException {
        String sql = "SELECT user_id, name, email, password, phone_number, address, role " +
                "FROM users WHERE email = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs); // laver rækken om til et User-objekt (Admin, Seller eller Customer) og returnerer det
                }
                return null;
            }
        } catch (SQLException e) {
            logger.error("Fejl ved hentning af bruger", e);
            throw new DatabaseException("Fejl ved hentning af bruger", e.getMessage());
        }
    }

   // tilpasser en række i users database tabellen til den korrekte User subklasse
    private User mapRowToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String phoneNumber = rs.getString("phone_number");
        String address = rs.getString("address");

        return switch (rs.getString("role")) {
            case "admin"  -> new Admin(id, name, email, password, phoneNumber, address);
            case "seller" -> new Seller(id, name, email, password, phoneNumber, address);
            default       -> new Customer(id, name, email, password, phoneNumber, address);
        };
    }


}
