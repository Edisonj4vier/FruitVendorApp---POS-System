package service;

import model.DrinkOrder;
import model.FruitFlavor;
import model.Ingredient;
import model.Ingredient.Unit;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class InventoryService {

    // Base recipe constants (per 100ml of final drink)
    static final double BASE_BLENDED_FRUIT_ML = 50.0;
    static final double BASE_ICE_ML = 30.0;
    static final double BASE_CONDENSED_MILK_ML = 20.0;
    static final double BASE_SUGAR_G = 8.0;

    // Low-stock warning: ingredient must cover this many medium drinks
    private static final int WARNING_DRINK_COUNT = 4;
    private static final double WARNING_DRINK_SIZE_ML = 300.0;

    private final Map<String, Ingredient> inventory = new LinkedHashMap<>();

    public InventoryService() {
        loadStringInventory();
    }

    private void loadStringInventory() {
        // Cost per gram or ml in USD - realistic street-vendor values
        addIngredient(new Ingredient("Strawberries",    5000, Unit.GRAMS, 0.003));   // $3.00/kg
        addIngredient(new Ingredient("Bananas",         6000, Unit.GRAMS, 0.0015));  // $1.50/kg
        addIngredient(new Ingredient("Mangoes",         7000, Unit.GRAMS, 0.0025));  // $2.50/kg
        addIngredient(new Ingredient("Ice",             9000, Unit.ML,    0.0002));  // nearly free
        addIngredient(new Ingredient("Condensed Milk",  6000, Unit.ML,    0.005));   // $5.00/L
        addIngredient(new Ingredient("Sugar",           2400, Unit.GRAMS, 0.0008));  // $0.80/kg
    }

    /** Adds an ingredient using its name as the key (lowercase, spaces→underscores). */
    private void addIngredient(Ingredient ingredient) {
        String key = normalizeKey(ingredient.getName());
        inventory.put(key, ingredient);
    }

    /**
     * Returns an unmodifiable view of the full inventory.
     * Callers can read it but cannot modify it directly — all changes go through this service.
     */
    public Map<String, Ingredient> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }
    /**
     * Retrieves a single ingredient by name (case-insensitive, ignores spaces).
     * Example: get ("Condensed Milk") or get("condensed_milk") both work.
     */
    public Ingredient get(String name) {
        String key = normalizeKey(name);
        Ingredient ingredient = inventory.get(key);
        if (ingredient == null) {
            throw new IllegalArgumentException("Unknown ingredient: '" + name + "'");
        }
        return ingredient;
    }

    /**
     * Checks whether there is enough of every ingredient for the given order.
     *
     * @return null if sufficient stock exists, or an error message describing the shortage.
     *
     * NOTE: This method does NOT modify the inventory. It only checks.
     * This allows us to validate before committing to a sale.
     */
    public String checkAvailability(DrinkOrder order) {
        double scale = order.getSize().scaleFactor();

        // --- Check shared ingredients ---
        double iceNeeded  = scale * BASE_ICE_ML;
        double milkNeeded = scale * BASE_CONDENSED_MILK_ML;
        double sugarNeeded = scale * BASE_SUGAR_G;

        if (!get("Ice").hasEnough(iceNeeded)) {
            return buildShortageMessage("Ice", get("Ice").getQuantity(), iceNeeded, "ml");
        }
        if (!get("Condensed Milk").hasEnough(milkNeeded)) {
            return buildShortageMessage("Condensed Milk", get("Condensed Milk").getQuantity(), milkNeeded, "ml");
        }
        if (!get("Sugar").hasEnough(sugarNeeded)) {
            return buildShortageMessage("Sugar", get("Sugar").getQuantity(), sugarNeeded, "g");
        }

        // --- Check fruit ingredients (per flavor) ---
        double totalBlendedFruitMl = scale * BASE_BLENDED_FRUIT_ML;

        for (Map.Entry<FruitFlavor, Double> entry : order.getFlavorProportions().entrySet()) {
            FruitFlavor flavor     = entry.getKey();
            double      proportion = entry.getValue();
            double      blendedMl  = totalBlendedFruitMl * proportion;
            double      gramsNeeded = flavor.gramsNeededFor(blendedMl);

            Ingredient fruitIngredient = get(flavor.getInventoryKey());
            if (!fruitIngredient.hasEnough(gramsNeeded)) {
                return buildShortageMessage(
                        fruitIngredient.getName(),
                        fruitIngredient.getQuantity(),
                        gramsNeeded,
                        "g"
                );
            }
        }
        return null; // null = no shortage = OK to proceed
    }

    /**
     * Deducts all ingredients for the order from inventory.
     * You must call checkAvailability() before calling this.
     */
    public void consumeIngredients(DrinkOrder order){
        double scale = order.getSize().scaleFactor();

        // Deduct shared ingredients
        get("Ice").consume(scale * BASE_ICE_ML);
        get("Condensed Milk").consume(scale * BASE_CONDENSED_MILK_ML);
        get("Sugar").consume(scale * BASE_SUGAR_G);

        // Deduct fruit per flavor
        double totalBlendedFruitMl = scale * BASE_BLENDED_FRUIT_ML;

        for (Map.Entry<FruitFlavor, Double> entry : order.getFlavorProportions().entrySet()) {
            FruitFlavor flavor = entry.getKey();
            double proportion = entry.getValue();
            double blendedMl = totalBlendedFruitMl * proportion;
            double grams = flavor.gramsNeededFor(blendedMl);

            get(flavor.getInventoryKey()).consume(grams);
        }
    }

    /**
     * Deducts all ingredients for the order from inventory.
     * You must call checkAvailability() before calling this.
     */
    public double calculateCost(DrinkOrder order) {
        double scale = order.getSize().scaleFactor();
        double totalCost = 0.0;

        // Cost of shared ingredients
        totalCost += scale * BASE_ICE_ML * get("Ice").getCostPerUnit();
        totalCost += scale * BASE_CONDENSED_MILK_ML * get("Condensed Milk").getCostPerUnit();
        totalCost += scale * BASE_SUGAR_G * get("Sugar").getCostPerUnit();

        // Cost of fruit per flavor
        double totalBlendedFruitMl = scale * BASE_BLENDED_FRUIT_ML;

        for (Map.Entry<FruitFlavor, Double> entry : order.getFlavorProportions().entrySet()) {
            FruitFlavor flavor = entry.getKey();
            double proportion = entry.getValue();
            double blendedMl = totalBlendedFruitMl * proportion;
            double grams = flavor.gramsNeededFor(blendedMl);

            totalCost += grams * get(flavor.getInventoryKey()).getCostPerUnit();
        }
        return totalCost;
    }

    /**
     * Builds warning messages for any ingredient below the low-stock threshold.
     * Threshold = what's needed for WARNING_DRINK_COUNT medium drinks.
     *
     * @return a multi-line warning string, or an empty string if all levels are fine.
     */
    public String buildLowStockWarnings() {

        // Calculate the threshold for each shared ingredient
        double warnScale = (WARNING_DRINK_SIZE_ML / 100.0) * WARNING_DRINK_COUNT;

        StringBuilder warnings = new StringBuilder();

        checkAndWarn(warnings, get("Ice"),warnScale * BASE_ICE_ML,"ml");
        checkAndWarn(warnings, get("Condensed Milk"),warnScale * BASE_CONDENSED_MILK_ML,"ml");
        checkAndWarn(warnings, get("Sugar"),warnScale * BASE_SUGAR_G,"g");

        // Threshold for fruit: 4 medium single-flavor drinks
        double warnBlendedMl = (WARNING_DRINK_SIZE_ML / 100.0) * BASE_BLENDED_FRUIT_ML * WARNING_DRINK_COUNT;
        for (FruitFlavor flavor : FruitFlavor.values()) {
            double warnGrams = flavor.gramsNeededFor(warnBlendedMl);
            checkAndWarn(warnings, get(flavor.getInventoryKey()), warnGrams, "g");
        }
        return warnings.toString();

    }
    // Private helpers
    private void checkAndWarn(StringBuilder sb, Ingredient ingredient, double threshold, String unit) {
        if (ingredient.getQuantity() < threshold) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(String.format(Locale.US,
                    "  [!] LOW STOCK: %s has %.1f%s left (need %.1f%s for %d more medium drinks)",
                    ingredient.getName(),
                    ingredient.getQuantity(), unit,
                    threshold, unit,
                    WARNING_DRINK_COUNT
            ));
        }
    }

    private String buildShortageMessage(String name, double have, double need, String unit) {
        return String.format(Locale.US,
                "Not enough %s: have %.1f%s, need %.1f%s.",
                name, have, unit, need, unit
        );
    }

    /**
     * Converts an ingredient name to a lookup key.
     * "Condensed Milk" → "condensed_milk"
     */
    private String normalizeKey(String name){
        return name.trim().toLowerCase().replace(" ","_");
    }
}
