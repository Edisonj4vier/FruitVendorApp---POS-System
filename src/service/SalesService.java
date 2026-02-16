package service;

import model.DrinkOrder;
import model.DrinkSize;
import model.FruitFlavor;
import model.SaleRecord;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class SalesService {
    private final InventoryService inventoryService;
    private final List<SaleRecord> salesLog = new ArrayList<>();

    public SalesService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Pricing

    /**
     * Calculates the sale price for an order.
     * Algorithm:
     *   1. For each flavor, get its base price per 100ml
     *   2. Weight it by the flavor's proportion
     *   3. Multiply by the size's scale factor
     *   4. Round up to the nearest $0.05
     *
     * @param size              the drink size
     * @param flavorProportions map of flavor → proportion (must sum to 1.0)
     * @return                  the calculated sale price
     */
    public double calculatePrice(DrinkSize size, Map<FruitFlavor, Double> flavorProportions) {
        double weightedPricePer100mml = 0.0;
        for (Map.Entry<FruitFlavor, Double> entry : flavorProportions.entrySet()) {
            FruitFlavor flavor = entry.getKey();
            double proportion = entry.getValue();
            weightedPricePer100mml += getPricePerHundredMl(flavor) * proportion;
        }
        double rawPrice = weightedPricePer100mml * size.scaleFactor();

        // Round up to the nearest $ 0.05 — gives a clean price like $1.05, $1.50, $2.20
        return  Math.ceil(rawPrice / 0.05) * 0.05;
    }

    // Base price per 100ml for each flavor.
    private double getPricePerHundredMl(FruitFlavor flavor) {
        return switch (flavor) {
            case STRAWBERRY -> 0.35;  // $0.35 per 100ml → $1.05 for a medium
            case BANANA     -> 0.30;  // $0.30 per 100ml → $0.90 for a medium
            case MANGO      -> 0.40;  // $0.40 per 100ml → $1.20 for a medium
        };
    }

    /**
     * Builds a fully priced DrinkOrder from a Builder.
     * The price is calculated automatically — the caller doesn't set it.
     */
    public DrinkOrder buildPriceOrder(DrinkOrder.Builder builder) {
        DrinkOrder temp = builder.price(0).build();
        double price = calculatePrice(temp.getSize(), temp.getFlavorProportions());
        return builder.price(price).build();
    }

    // Sale processing

    public SaleResult sell(DrinkOrder order) {
        // Step 1: Check availability
        String shortage = inventoryService.checkAvailability(order);
        if (shortage != null){
            return SaleResult.denied("SALE DENIED - " + shortage);
        }

        // Step 2: Deduct from inventory
        inventoryService.consumeIngredients(order);

        // Step 3: Record the sale
        SaleRecord record = new SaleRecord(order);
        salesLog.add(record);

        // Step 4: Build a result message with profit info
        double cost = inventoryService.calculateCost(order);
        double revenue = order.getSalePrice();
        double profit = revenue - cost;

        String message = String.format(Locale.US,
                "SOLD: %s  |  Revenue: $%.2f  |  Cost: $%.2f  |  Profit: $%.2f",
                order, revenue, cost, profit
        );

        // Step 5: Check for low-stock warnings to show the vendor
        String warnings = inventoryService.buildLowStockWarnings();
        return SaleResult.approved(message, warnings);
    }

    // Reporting

    public List<SaleRecord> getSalesLog() {
        return Collections.unmodifiableList(salesLog);
    }

    public String generateDailyReport() {
        if (salesLog.isEmpty()){
            return " No sales recorded yet.";
        }

        Map<LocalDate, List<SaleRecord>> byDay = salesLog.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getDate,
                        TreeMap::new,
                        Collectors.toList()
                ));

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
        StringBuilder report = new StringBuilder();

        double grandRevenue = 0.0;
        int grandCount = 0;

        for (Map.Entry<LocalDate, List<SaleRecord>> dayEntry : byDay.entrySet()) {
            LocalDate date = dayEntry.getKey();
            List<SaleRecord> records = dayEntry.getValue();

            // Calculate day totals using streams
            double dayRevenue = records.stream()
                    .mapToDouble(SaleRecord::getRevenue)
                    .sum();

            double dayCost = records.stream()
                    .mapToDouble(r -> inventoryService.calculateCost(r.getOrder()))
                    .sum();

            double dayProfit = dayRevenue - dayCost;

            // Header for this day
            report.append(String.format(" %s%n", date.format(dateFmt)));
            report.append(" ").append("-".repeat(55)).append("\n");

            //Count drinks by type using groupingBy + counting
            Map<String, Long> breakdown = records.stream()
                    .collect(Collectors.groupingBy(
                            r -> r.getOrder().getSize().getDisplayName() + " " + r.getOrder().flavorLabel(),
                            LinkedHashMap::new,
                            Collectors.counting()
                    ));

            breakdown.forEach((drinkLabel, count) ->
                    report.append(String.format(" %dx %s%n", count, drinkLabel))
            );

            report.append(" ").append("-".repeat(55)).append("\n");
            report.append(String.format(Locale.US,
                    "  Drinks: %d  |  Revenue: $%.2f  |  Cost: $%.2f  |  Profit: $%.2f%n%n",
                    records.size(), dayRevenue, dayCost, dayProfit
            ));

            grandRevenue += dayRevenue;
            grandCount += records.size();
        }
            // Grand totals footer
            report.append(" ").append("=".repeat(55)).append("\n");
        report.append(String.format(Locale.US,
                "  TOTAL: %d drinks sold  |  Total Revenue: $%.2f%n",
                grandCount, grandRevenue
        ));
            return report.toString();
        }

        public static class SaleResult {
            private final boolean success;
            private final String message;
            private final String warnings;

            private SaleResult(boolean success, String message, String warnings) {
                this.success = success;
                this.message = message;
                this.warnings = (warnings != null) ? warnings : "";
            }

            public static SaleResult approved(String message, String warnings) {
                return new SaleResult(true, message, warnings);
            }

            public static SaleResult denied(String message) {
                return new SaleResult(false, message, null);
            }

            public boolean isSuccess() {
                return success;
            }
            public String getMessage() {
                return message;
            }
            public String getWarnings() {
                return warnings;
            }
        }
}
