package persistence;

import entities.orders.PartsList;
import exceptions.DatabaseException;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PartsListMapper {

    private static final Logger logger = LoggerFactory.getLogger(PartsListMapper.class);
    private final ConnectionPool connectionPool;

    public PartsListMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    //Får forbindelsen udefra, fordi linjerne gemmes i SAMME transaktion som carport og ordre
    public void createPartsListLines(Connection connection, int carportId, PartsList partsList) throws DatabaseException {
        throw new UnsupportedOperationException("US-5: ikke implementeret endnu");
    }

    //Styklisten til en carport, med de frosne priser. Bruges af sælger (US-8) og kunden efter betaling (US-13)
    public PartsList getPartsListByCarportId(int carportId) throws DatabaseException {
        throw new UnsupportedOperationException("US-5: ikke implementeret endnu");
    }
}