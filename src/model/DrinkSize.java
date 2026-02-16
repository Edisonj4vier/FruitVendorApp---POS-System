package model;

public enum DrinkSize {

    SMALL("Small", 200),
    MEDIUM("Medium", 300),
    LARGE("Large", 400);

    private final String displayName;
    private final int volumeMl;

    DrinkSize(String displayName, int volumeMl) {
        this.displayName = displayName;
        this.volumeMl    = volumeMl;
    }

    // Getters
    public String getDisplayName() {
        return displayName;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    /**
     * Multiplier relative to the 100ml base recipe
     * this factor multiplies All ingredients amounts in recipes.
     */
    public double scaleFactor() {
        return volumeMl / 100.0;
    }
}
