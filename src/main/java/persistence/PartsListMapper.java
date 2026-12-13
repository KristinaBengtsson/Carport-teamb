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

    // Får forbindelsen udefra, fordi linjerne gemmes i SAMME transaktion som carport og ordre.
    // VIGTIGT: luk IKKE connection her. OrderService gør det efter commit/rollback
    public void createPartsListLines(Connection connection, int carportId, PartsList partsList) throws DatabaseException {
        String sql = """
                    INSERT INTO parts_list_line (carport_id, material_id, quantity, unit_price, unit, description)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (PartsListLine line : partsList.getLines()) {
                ps.setInt(1, carportId);
                ps.setInt(2, line.getMaterial().getMaterialId());
                ps.setInt(3, line.getQuantity());
                ps.setDouble(4, line.getMaterial().getPrice()); // fastfryser prisen (US-5 AC-4)
                ps.setString(5, "stk");
                ps.setString(6, line.getDescription());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            logger.error("Kunne ikke gemme styklistelinjer", e);
            throw new DatabaseException("Kunne ikke gemme styklisten", e.getMessage());
        }
    }

    //Styklisten til en carport, med de frosne priser. Bruges af sælger (US-8) og kunden efter betaling (US-13)
    public PartsList getPartsListByCarportId(int carportId) throws DatabaseException {
        throw new UnsupportedOperationException("US-5: ikke implementeret endnu");
    }
}