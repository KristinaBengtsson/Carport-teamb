package persistence;

import entities.materials.Material;
import exceptions.DatabaseException;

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
        throw new UnsupportedOperationException("US-5: ikke implementeret endnu");
    }

    //Admin ændrer prisen på ét materiale (US-14). Gamle ordrer ændres ikke, de har deres egen pris
    public void updatePrice(int materialId, double price) throws DatabaseException {
        throw new UnsupportedOperationException("US-14: ikke implementeret endnu");
    }
}