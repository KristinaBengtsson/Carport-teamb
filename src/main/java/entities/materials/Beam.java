package entities.materials;

public class Beam extends Material {

    public Beam(int beamId, String type, double price, int length, int width, int height) {
        super(beamId, type, price, length, width, height);
    }

    public Beam(int materialId, String type, String description, double price, int length, int width, int height) {
        super(materialId, type, description, price, length, width, height);
    }
}
