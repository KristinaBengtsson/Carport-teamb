package persistence;

import entities.materials.*;
import entities.orders.PartsList;
import entities.orders.PartsListLine;
import exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PartsListMapper {

    private static final Logger logger = LoggerFactory.getLogger(PartsListMapper.class);
    private final ConnectionPool connectionPool;

    public PartsListMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void createPartsListLines(int carportId, PartsList partsList) throws DatabaseException {
        String sql = """
                INSERT INTO parts_list_line (carport_id, material_id, quantity, unit_price, unit, description)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            for (PartsListLine line : partsList.getLines()) {
                ps.setInt(1, carportId);
                ps.setInt(2, line.getMaterial().getMaterialId());
                ps.setInt(3, line.getQuantity());
                ps.setDouble(4, line.getMaterial().getPrice()); // fastfryser prisen (US-5 AC-4)
                ps.setString(5, line.getUnit());
                ps.setString(6, line.getDescription());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            logger.error("Kunne ikke gemme styklistelinjer", e);
            throw new DatabaseException("Kunne ikke gemme styklisten", e.getMessage());
        }
    }

    // Styklisten til en carport, med de frosne priser. Bruges af sælger (US-8) og kunden efter betaling (US-13)
    public PartsList getPartsListByCarportId(int carportId) throws DatabaseException {
        String sql = """
                    SELECT pl.parts_list_line_id, pl.quantity, pl.unit_price, pl.unit, pl.description,
                           m.material_id, m.type, m.description AS material_description, m.length, m.width, m.height
                    FROM parts_list_line pl
                    JOIN material m ON pl.material_id = m.material_id
                    WHERE pl.carport_id = ?
                    ORDER BY pl.parts_list_line_id
                    """;

        PartsList partsList = new PartsList();

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, carportId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Material material = mapRowToMaterial(rs);
                    PartsListLine line = new PartsListLine(
                            rs.getInt("parts_list_line_id"),
                            material,
                            rs.getInt("quantity"),
                            rs.getString("unit"),
                            rs.getString("description")
                    );
                    partsList.addLine(line);
                }
            }
        } catch (SQLException e) {
            logger.error("Kunne ikke hente stykliste for carport " + carportId, e);
            throw new DatabaseException("Kunne ikke hente styklisten", e.getMessage());
        }

        partsList.calculateTotalPrice();
        return partsList;
    }

    private Material mapRowToMaterial(ResultSet rs) throws SQLException {
        int id = rs.getInt("material_id");
        String type = rs.getString("type");
        double frozenPrice = rs.getDouble("unit_price"); // bruger den FROSNE pris, ikke material.price!
        int length = rs.getInt("length");
        int width = rs.getInt("width");
        int height = rs.getInt("height");

        Material material = switch (type) {
            case "post"         -> new Post(id, type, frozenPrice, length, width, height);
            case "beam"         -> new Beam(id, type, frozenPrice, length, width, height);
            case "rafter"       -> new Rafter(id, type, frozenPrice, length, width, height);
            case "fascia_board" -> new FasciaBoard(id, type, frozenPrice, length, width, height);
            case "roof_panel"   -> new RoofPanel(id, type, frozenPrice, length, width, height);
            default -> throw new SQLException("Ukendt materialetype i databasen: " + type);
        };

        material.setDescription(rs.getString("material_description"));
        material.setUnit(rs.getString(("unit")));
        return material;
    }
}