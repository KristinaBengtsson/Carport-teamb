package entities.materials;

public class FasciaBoard extends Material {

    public FasciaBoard(int fasciaId, String type, double price, int length, int width, int height) {
        super(fasciaId, type, price, length, width, height);
    }

    public FasciaBoard(int materialId, String type, String description, double price, int length, int width, int height) {
        super(materialId, type, description, price, length, width, height);
    }
}
