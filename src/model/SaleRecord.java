package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SaleRecord {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DrinkOrder order;
    private final LocalDateTime completedAt;

    public SaleRecord(DrinkOrder order) {
        this.order = order;
        this.completedAt = LocalDateTime.now();
    }

    // Getters
    public DrinkOrder getOrder() {
        return order;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    /**
     * Return just the date portion
     */
    public LocalDate getDate() {
        return completedAt.toLocalDate();
    }

    /**
     * Return the revenue for this sale. Convenience method for reporting.
     */
    public double getRevenue() {
        return order.getSalePrice();
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "[%s] %s",
                completedAt.format(FORMATTER),
                order.toString()
        );
    }
}
