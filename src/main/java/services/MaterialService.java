package services;

import entities.materials.Material;
import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import persistence.ConnectionPool;
import persistence.MaterialMapper;

import java.util.Comparator;
import java.util.List;

public class MaterialService {

    private final ConnectionPool connectionPool;
    private final MaterialMapper materialMapper;

    public MaterialService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.materialMapper = new MaterialMapper(connectionPool);
    }

    // Henter alle materialer fra MaterialMapper klassen
    public List<Material> getAllMaterials() throws DatabaseException {
        return materialMapper.getAllMaterials();
    }

    // Validerer input fra formen og gemmer prisen
    public void updatePrice(String materialIdInput, String priceInput) throws DatabaseException {
        int materialId = parseMaterialId(materialIdInput);
        double price = parsePrice(priceInput);
        materialMapper.updatePrice(materialId, price); // kun hvis valideringen gik igennem
    }

    // Validerer og parser prisen (static = kan testes uden DB)
    public static double parsePrice(String priceInput) {
        if (priceInput == null || priceInput.isBlank()) {   // tomt felt
            throw new IllegalUserDataException("Prisen må ikke være tom");
        }

        double price;
        try {
            price =  Double.parseDouble(priceInput.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalUserDataException("Prisen skal være et tal");
        }

        if (price <= 0) {
            throw new IllegalUserDataException("Prisen skal være større end 0");
        }
        return price;
    }

    // Parser skjult id (kan være ændret af klienten)
    private static int parseMaterialId(String materialIdInput) {
        try {
            return Integer.parseInt(materialIdInput);
        } catch (NumberFormatException e) {
            throw new IllegalUserDataException("Ugyldigt materiale");
        }
    }

}