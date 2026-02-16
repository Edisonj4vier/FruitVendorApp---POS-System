package model;

import java.util.Locale;

public class Ingredient {
    public enum Unit {
        ML("ml"),
        GRAMS("g");

        private final String label;

        Unit(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String name;
    private final Unit   unit;
    private final double costPerUnit; // cost in USD per ml or per gram

    // quantity IS mutable — it changes as drinks are sold
    private double quantity;


    public Ingredient(String name, double quantity, Unit unit, double costPerUnit) {
        this.name        = name;
        this.quantity    = quantity;
        this.unit        = unit;
        this.costPerUnit = costPerUnit;
    }

    // Getter

    public double getCostPerUnit() {
        return costPerUnit;
    }

    public Unit getUnit() {
        return unit;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getName() {
        return name;
    }

    // Business methods

    /** Returns true if the ingredient has at least 'required' units available. */
    public boolean hasEnough(double required) {
        return this.quantity >= required;
    }

    /** Deducts 'amount' from stock. Throws if not enough. */
    public void consume(double amount) {
        if (amount > this.quantity) {
            throw new IllegalStateException(
                    "Not enough " + name + ". Has: " + quantity + unit.getLabel()
                            + ", needs: " + amount + unit.getLabel()
            );
        }
        this.quantity -= amount;
    }

    // String.format with %-20s means: left-align text in a 20-character column
    @Override
    public String toString() {
        return String.format(Locale.US, "%-20s %8.1f %-4s  (cost: $%.4f / %s)",
                name,
                quantity,
                unit.getLabel(),
                costPerUnit,
                unit.getLabel()
        );
    }
}
