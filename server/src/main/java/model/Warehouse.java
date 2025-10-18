package model;

import java.util.List;

public class Warehouse {

    private double totalValue;          
    private List<Supply> supplies;

    public List<Supply> getSupplies() {
        if (supplies == null) {
            return List.of();
        }
        return supplies;
    }

    public void setSupplies(List<Supply> supplies) {
        this.supplies = supplies;
    }
    public double getTotalValue() {
        return totalValue;
    }
    public void setTotalValue(Warehouse warehouse, double totalValue) {
        this.totalValue = totalValue;
    }
}
