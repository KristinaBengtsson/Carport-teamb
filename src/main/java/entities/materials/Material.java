package entities.materials;

public abstract class Material {
    private int materialId;
    private String type;
    private double price;
    private int length;
    private int width;
    private int height;
    private String description;
    private String unit = "stk";

    public Material(int materialId, String type, double price, int length, int width, int height) {
        this.materialId = materialId;
        this.type = type;
        this.price = price;
        this.length = length;
        this.width = width;
        this.height = height;
    }

    public Material(int materialId, String type, String description, double price, int length, int width, int height) {
        this.materialId = materialId;
        this.type = type;
        this.description = description;
        this.price = price;
        this.length = length;
        this.width = width;
        this.height = height;
    }

    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit){
        this.unit = unit;
    }
}
