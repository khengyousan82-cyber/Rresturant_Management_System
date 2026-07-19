package model;

import java.math.BigDecimal;

public class Report {
    private final int totalOrders;
    private final int activeOrders;
    private final BigDecimal salesTotal;

    public Report(int totalOrders, int activeOrders, BigDecimal salesTotal) {
        this.totalOrders = totalOrders; this.activeOrders = activeOrders; this.salesTotal = salesTotal;
    }
    public int getTotalOrders() { return totalOrders; }
    public int getActiveOrders() { return activeOrders; }
    public BigDecimal getSalesTotal() { return salesTotal; }
}
