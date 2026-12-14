package entities.orders;

import entities.materials.Material;

public class PartsListLine {

    private int partsListLineId;
    private Material material;
    private int quantity;
    private String description;
    private String unit;


    public PartsListLine(Material material, int quantity, String description) {
        this(0, material, quantity, "stk", description);
    }

    public PartsListLine(int partsListLineId, Material material, int quantity, String description) {
        this(partsListLineId, material, quantity, "stk", description);
    }

    public PartsListLine(int partsListLineId, Material material, int quantity, String unit, String description) {
        this.partsListLineId = partsListLineId;
        this.material = material;
        this.quantity = quantity;
        this.unit = unit;
        this.description = description;
    }

    public int getPartsListLineId() {
        return partsListLineId;
    }

    public Material getMaterial(){
        return material;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getDescription() {
        return description;
    }

    public String getUnit() {
        return unit;
    }

    public void setPartsListLineId(int id){
        this.partsListLineId = id;
    }

    public void setMaterial(Material material){
        this.material = material;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double calculateLinePrice(){
        double linePrice = 0;
        linePrice = material.getPrice() * quantity;
        return linePrice;
    }
}
