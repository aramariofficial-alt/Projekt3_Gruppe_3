package dk.kea.projekt3_gruppe_3.Model;

public class Damage {
    private int damageId;
    private String description;
    private double price;

    // Ansvarlig Nico
    public Damage(int damageId, String description, double price) {
        this.damageId = damageId;
        this.description = description;
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }
}
