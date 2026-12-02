package entities.orders;

import entities.materials.Material;

public class PartsListLine {

    private int partsListLineId;
    private Material material;
    private int quantity;
    private String description;


    public PartsListLine(Material material, int quantity, String description){
        this(0, material, quantity, description);
    }
    public PartsListLine(int partsListLineId, Material material, int quantity, String description){
        this.partsListLineId = partsListLineId;
        this.material = material;
        this.quantity = quantity;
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

    public double calculateLinePrice(){
        double linePrice = 0;
        linePrice = material.getPrice() * quantity;
        return linePrice;
    }
}
