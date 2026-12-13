package entities.materials;

public class Rafter extends Material {

    public Rafter(int rafterId, String type, double price, int length, int width, int height) {
        super(rafterId, type, price, length, width, height);
    }

    public Rafter(int materialId, String type, String description, double price, int length, int width, int height) {
        super(materialId, type, description, price, length, width, height);
    }
}
