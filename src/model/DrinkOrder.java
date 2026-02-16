package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class DrinkOrder {
    private final DrinkSize size;
    private final Map<FruitFlavor, Double> flavorProportions;
    private final double salePrice;

    private DrinkOrder(Builder builder) {
        this.size = builder.size;
        this.flavorProportions = Collections.unmodifiableMap(builder.flavorProportions);
        this.salePrice = builder.salePrice;
    }

    // Getters

    public DrinkSize getSize() {
        return size;
    }

    public Map<FruitFlavor, Double> getFlavorProportions() {
        return flavorProportions;
    }

    public double getSalePrice() {
        return salePrice;
    }

    /**
     * Milliliters of blended fruit needed for this order.
     * Base recipe: 50ml per 100ml drink.
     */
    public double blendedFruitMl() {
        return size.scaleFactor() * 50.0;
    }

    /**
     * Milliliters of blended fruit for a specific flavor (based on its proportion).
     */
    public double blendedFruitMlFor(FruitFlavor flavor) {
        double proportion = flavorProportions.getOrDefault(flavor, 0.0);
        return blendedFruitMl() * proportion;
    }

    /**
     * Milliliters of ice needed.
     * Base recipe: 30ml per 100ml drink.
     */
    public double iceMl() {
        return size.scaleFactor() * 30.0;
    }

    /**
     * Milliliters of condensed milk needed.
     * Base recipe: 20ml per 100ml drink.
     */
    public double condensedMilkMl() {
        return size.scaleFactor() * 20.0;
    }

    /**
     * Grams of sugar needed.
     * Base recipe: 8g per 100ml drink.
     */
    public double sugarGrams(){
        return size.scaleFactor() * 8.0;
    }

    /**
     * Human-readable label for the flavor combination.
     * Single flavor: "Mango"
     * Mixed: "Mixed (Mango 50%, Pineapple 50%)"
     */
    public String flavorLabel() {
        if (flavorProportions.size() == 1) {
            return flavorProportions.keySet().iterator().next().getDisplayName();
        }
        // Build a mixed description
        StringBuilder sb = new StringBuilder("Mixed (");
        flavorProportions.forEach((flavor, proportion) -> {
            int pct = (int) Math.round(proportion * 100);
            sb.append(flavor.getDisplayName()).append(" ").append(pct).append("% ");
        });
        return sb.toString().trim() + ")";
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s %s [%dml]  $%.2f",
                size.getDisplayName(),
                flavorLabel(),
                size.getVolumeMl(),
                salePrice
        );
    }

    /**
     * Builder for DrinkOrder.
     * Usage:
     *  DrinkOrder order = new DrinkOrder.Builder()
     *      .size(DrinkSize.LARGE)
     *      .flavor(FruitFlavor.MANGO)
     *      .price(2.20)
     *      .build();
     */
    public static class Builder {
        private DrinkSize size = DrinkSize.MEDIUM; // default size
        private final Map<FruitFlavor, Double> flavorProportions = new LinkedHashMap<>();
        private double salePrice = 0.0;

        public Builder size(DrinkSize size) {
            this.size = size;
            return this; // returning 'this' enables method chaining: .size(...).flavor(...)
        }

        /** Set a single flavor with a 100% proportion. */
        public Builder flavor(FruitFlavor flavor) {
            flavorProportions.clear(); // only one flavor
            flavorProportions.put(flavor, 1.0);
            return this;
        }

        /** Adds a flavor with a specific proportion. */
        public Builder flavor(FruitFlavor flavor, double proportion) {
            flavorProportions.put(flavor, proportion);
            return this;
        }

        // Sets the sale price
        public Builder price(double price) {
            this.salePrice = price;
            return this;
        }

        /**
         * Validates and builds the DrinkOrder.
         * @throws IllegalStateException if no flavors or proportions sum to 1.0
         */
        public DrinkOrder build() {
            if (flavorProportions.isEmpty()) {
                throw new IllegalStateException("At least one flavor must be selected.");
            }

            // Validate proportions sum to ~1.0
            double total = flavorProportions.values()
                    .stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();

            if (Math.abs(total - 1.0) > 0.001) {
                throw new IllegalStateException(
                        "Flavor proportions must sum to 1.0 but got: " + total
                );
            }
            return new DrinkOrder(this);
        }
    }
}


