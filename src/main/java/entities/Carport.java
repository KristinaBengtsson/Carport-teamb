package entities;

public class Carport {
    private int carportId;
    private int length;
    private int width;
    private int height;
    private PartsList partsList;
    public Carport(){

    }

    public int getCarportId() {
        return carportId;
    }

    public int getLength() {
        return length;
    }

    public int getWidth(){
        return width;
    }

    public int getHeight() {
        return height;
    }

    public PartsList getPartsList() {
        return partsList;
    }

    public void setCarportId(int carportId) {
        this.carportId = carportId;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setPartsList(PartsList partsList) {
        this.partsList = partsList;
    }
}
