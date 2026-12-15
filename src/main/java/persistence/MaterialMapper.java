package persistence;

import entities.materials.*;
import exceptions.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MaterialMapper {

    private static final Logger logger = LoggerFactory.getLogger(MaterialMapper.class);
    private final ConnectionPool connectionPool;

    public MaterialMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    //Alle materialer sorteret efter type og længde. Bruges af PartsListCalculator (US-5) og admin (US-14)
    public List<Material> getAllMaterials() throws DatabaseException {
        String sql = """
                SELECT material_id, type, description, price, unit, length, width, height
                FROM material
                ORDER BY type, length
                """;

        List<Material> materials = new ArrayList<>();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                materials.add(mapRowToMaterial(rs));
            }

        } catch (SQLException e) {
            logger.error("Kunne ikke hente materialer", e);
            throw new DatabaseException("Kunne ikke hente materialer fra databasen", e.getMessage());
        }

        return materials;
    }

    private Material mapRowToMaterial(ResultSet rs) throws SQLException {
        int id = rs.getInt("material_id");
        String type = rs.getString("type");
        String description = rs.getString("description");
        double price = rs.getDouble("price");
        int length = rs.getInt("length");
        int width = rs.getInt("width");   // NULL i DB (fx tagplader) bliver automatisk til 0
        int height = rs.getInt("height");

        Material material = switch (type) {
            case "post"         -> new Post(id, type, description, price, length, width, height);
            case "beam"         -> new Beam(id, type, description, price, length, width, height);
            case "rafter"       -> new Rafter(id, type, description, price, length, width, height);
            case "fascia_board" -> new FasciaBoard(id, type, description, price, length, width, height);
            case "roof_panel"   -> new RoofPanel(id, type, description, price, length, width, height);
            default -> throw new SQLException("Ukendt materialetype i databasen: " + type);
        };
        material.setUnit(rs.getString("unit"));
        return material;
    }

    // US-14 - Admin ændrer prisen på et materiale. Gamle styklister har deres egen pris (unit_price)
    public void updatePrice(int materialId, double price) throws DatabaseException {
        String sql = "UPDATE material SET price = ? WHERE material_id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDouble(1, price);
            ps.setInt(2, materialId);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) { // intet materiale med det id
                throw new DatabaseException("Materialet findes ikke", "id: " + materialId);
            }

        } catch (SQLException e) {
            logger.error("Kunne ikke opdatere pris", e);
            throw new DatabaseException("Kunne ikke opdatere prisen", e.getMessage());
        }
    }

}