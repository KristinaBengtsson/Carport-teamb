package entities.materials;

public class RoofPanel extends Material {

    public RoofPanel(int roofPanellId, String type, double price, int length, int width, int height) {
        super(roofPanellId, type, price, length, width, height);
    }

    public RoofPanel(int materialId, String type, String description, double price, int length, int width, int height) {
        super(materialId, type, description, price, length, width, height);
    }
}
