package entities;

import jakarta.servlet.http.Part;

import java.util.List;

public class PartsList {
    private int partsListId;
    private List<PartsListLine> lines;
    private double totalPrice;

    public PartsList(){
    }

    public PartsList(List<PartsListLine> lines){
        this(0, lines);
    }
    public PartsList(int partsListId, List<PartsListLine> lines){
        this.partsListId = partsListId;
        this.lines = lines;
    }
    public PartsList(int partsListId, List<PartsListLine> lines, double totalPrice){
        this.partsListId = partsListId;
        this.lines = lines;
        this.totalPrice = totalPrice;
    }

    public int getPartsListId() {
        return partsListId;
    }

    public List<PartsListLine> getLines() {
        return lines;
    }

    public double getTotalPrice(){
        return totalPrice;
    }

    public void setPartsListId(int id){
        this.partsListId = id;
    }

    public void setTotalPrice(double price){
        this.totalPrice = price;
    }

    public void addLine(PartsListLine line){
        lines.add(line);
    }

    public void calculateTotalPrice(){
        double price = 0;
        for (PartsListLine line : lines) {
            price += line.calculateLinePrice();
        }
        setTotalPrice(price);
    }


}
