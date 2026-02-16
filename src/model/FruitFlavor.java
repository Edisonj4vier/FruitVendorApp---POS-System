package model;

public enum FruitFlavor {
    STRAWBERRY("Strawberry", "Strawberries", 100.0),
    BANANA("Banana", "Bananas", 120.0),
    MANGO("Mango", "Mangoes", 140.0);

    private final String displayName;
    private final String inventoryKey;   // must match the key used in InventoryService
    private final double gramsPerHundredMl;

    FruitFlavor(String displayName, String inventoryKey, double gramsPerHundredMl) {
        this.displayName       = displayName;
        this.inventoryKey      = inventoryKey;
        this.gramsPerHundredMl = gramsPerHundredMl;
    }

    // Getters
    public String getDisplayName() {
        return displayName;
    }

    public String getInventoryKey() {
        return inventoryKey;
    }

    public double getGramsPerHundredMl() {
        return gramsPerHundredMl;
    }

    /**
     * Calculate grams of raw fruit needed to produce a given volumen of blended fruit.
     *
     * Example: BANANA.gramsNeededFor(150.0)
     *  = (120 / 100) * 150 = 180 grams of banana
     *
     *  @param blendedMl milliliters of blended fruit needed
     *  @return          grams of raw fruit to consume from inventory
     *  */
    public double gramsNeededFor(double blendedMl) {
        return (gramsPerHundredMl / 100.0) * blendedMl;
    }
}
