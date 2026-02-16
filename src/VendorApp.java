import model.DrinkOrder;
import model.DrinkSize;
import model.FruitFlavor;
import model.Ingredient;
import service.InventoryService;
import service.SalesService;
import service.SalesService.SaleResult;
import util.ConsoleUtils;

import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

public class VendorApp {

    private final InventoryService inventoryService;
    private final SalesService salesService;
    private final Scanner scanner;

    public VendorApp() {
        this.inventoryService = new InventoryService();
        this.salesService = new SalesService(inventoryService);
        this.scanner = new Scanner(System.in).useLocale(Locale.US);
    }

    public static void main(String[] args) {
        String banner = """
                ╔══════════════════════════════════════════════════════════╗
                ║               FRUIT DRINK VENDOR - POS SYSTEM            ║
                ║                  Java 17 Skills Test                     ║
                ╚══════════════════════════════════════════════════════════╝
                """;
        System.out.println(banner);

        new VendorApp().run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMainMenu();

            int choice = readInt( " Select option (1-5): ",1, 5);

            running = switch (choice) {
                case 1 -> { showInventory();      yield true; }
                case 2 -> { sellSingleFlavor();   yield true; }
                case 3 -> { sellMixedFlavor();    yield true; }
                case 4 -> { showDailyReport();    yield true; }
                case 5 -> { confirmExit();        yield false; }
                default -> true; // unreachable due to readInt validation, but required by compiler
            };
        }
    }

    // Menu
    private void printMainMenu() {
        ConsoleUtils.printSection("Main Menu");
        System.out.println("  1. View current inventory");
        System.out.println("  2. Sell a single-flavor drink");
        System.out.println("  3. Sell a mixed-flavor drink");
        System.out.println("  4. View daily sales report");
        System.out.println("  5. Exit");
        ConsoleUtils.printDivider();
    }

    // Option 1: Show inventory

    private void showInventory() {
        ConsoleUtils.printSection("Current Inventory");
        System.out.printf(Locale.US, "  %-20s %8s %-5s  %s%n", "Ingredient", "Qty", "Unit", "Cost/unit");
        ConsoleUtils.printDivider();

        for (Ingredient ing : inventoryService.getInventory().values()) {
            System.out.println(" " + ing);
        }

        // Show warnings if any ingredient is running low
        String warnings = inventoryService.buildLowStockWarnings();
        if (!warnings.isBlank()){
            ConsoleUtils.blank();
            System.out.println(warnings);
        }
    }

    // Option 2: Sell a single-flavor drink
    private void sellSingleFlavor() {
        ConsoleUtils.printSection("Sell a Single-Flavor Drink");

        FruitFlavor flavor = chooseFlavor();
        DrinkSize size = chooseSize();

        DrinkOrder.Builder builder = new DrinkOrder.Builder()
                .size(size)
                .flavor(flavor);

        DrinkOrder order = salesService.buildPriceOrder(builder);
        processSale(order);
    }

    // Option 3: Sell a mixed-flavor drink
    private void sellMixedFlavor() {
        ConsoleUtils.printSection("Sell a Mixed-Flavor Drink");

        System.out.println(" Enter the percentage for each flavor (must total 100%): ");
        System.out.println(" Enter 0 to skip a flavor. \n");

        FruitFlavor[] flavors = FruitFlavor.values();
        double[] percentages = new double[flavors.length];
        double totalSoFar = 0.0;

        for (int i = 0; i < flavors.length; i++){
            double remaining = 100.0 - totalSoFar;
            if (remaining <= 0) break;

            double pct = readDouble(
                    String.format(Locale.US, "  %s percentage (0 - %.0f%%): ", flavors[i].getDisplayName(), remaining),
                    0.0,
                    remaining
            );
            percentages[i] = pct;
            totalSoFar += pct;
        }

        if (totalSoFar == 0) {

            System.out.println("\n No flavors entered. Returning to main menu.");
            return;
        }

        DrinkSize size = chooseSize();
        DrinkOrder.Builder builder = new DrinkOrder.Builder().size(size);

        for (int i = 0; i<flavors.length; i++) {
            if (percentages[i] > 0) {
                builder.flavor(flavors[i], percentages[i] / totalSoFar);
            }
        }

        DrinkOrder order = salesService.buildPriceOrder(builder);
        processSale(order);
    }

    // Option 4: Daily report

    private void showDailyReport() {
        ConsoleUtils.printSection("Daily Sales Report");
        System.out.println(salesService.generateDailyReport());
    }

    // Option 5: Exit

    private void confirmExit() {
        ConsoleUtils.blank();
        ConsoleUtils.printHeader("Thank you! Goodbye.");
        ConsoleUtils.blank();
    }

    // Shared: process and confirm a sale

    private void processSale(DrinkOrder order) {
        ConsoleUtils.blank();
        System.out.println("  Order summary:");
        System.out.printf(Locale.US, "    Flavor: %s%n",  order.flavorLabel());
        System.out.printf(Locale.US, "    Size:   %s (%dml)%n", order.getSize().getDisplayName(), order.getSize().getVolumeMl());
        System.out.printf(Locale.US, "    Price:  $%.2f%n", order.getSalePrice());
        ConsoleUtils.blank();

        String confirm = readLine("  Confirm sale? (y/n): ");

        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("\n  Sale cancelled. Returning to menu.");
            return;
        }

        SaleResult result = salesService.sell(order);
        ConsoleUtils.blank();

        if (result.isSuccess()) {
            System.out.println("  ✓ " + result.getMessage());
        } else {
            System.out.println("  ✗ " + result.getMessage());
        }

        // Show low-stock warnings if any
        if (!result.getWarnings().isBlank()) {
            ConsoleUtils.blank();
            System.out.println("  INVENTORY WARNINGS:");
            System.out.println(result.getWarnings());
        }
    }

    // Shared: choose a single flavor

    private FruitFlavor chooseFlavor() {
        FruitFlavor[] flavors = FruitFlavor.values();
        System.out.println("\n  Available flavors:");
        for (int i = 0; i < flavors.length; i++) {
            System.out.printf(Locale.US, "    %d. %s%n", i + 1, flavors[i].getDisplayName());
        }
        int index = readInt("  Select flavor: ", 1, flavors.length);
        return flavors[index - 1];
    }

    // Shared: choose a size

    private DrinkSize chooseSize() {
        DrinkSize[] sizes = DrinkSize.values();
        System.out.println("\n  Available sizes:");
        for (int i = 0; i < sizes.length; i++) {
            System.out.printf(Locale.US, "    %d. %s (%d ml)%n", i + 1, sizes[i].getDisplayName(), sizes[i].getVolumeMl());
        }
        int index = readInt("  Select size: ", 1, sizes.length);
        return sizes[index - 1];
    }

    // Input utilities with validation

    /**
     * Reads an integer from the console within [min, max].
     * Keeps asking until valid input is received.
     */
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // consume leftover newline
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf(Locale.US, "  Please enter a number between %d and %d.%n", min, max);
            } catch (InputMismatchException e) {
                scanner.nextLine(); // clear bad input
                System.out.println("  Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Reads a double from the console within [min, max].
     */
    private double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf(Locale.US, "  Please enter a value between %.1f and %.1f.%n", min, max);
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("  Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Reads a line of text from the console.
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}