package model;

import java.math.BigDecimal;

/** Lightweight data used by the seller's order list. */
public class OrderSummary {
    private final long orderId;
    private final String tableNumber;
    private final BigDecimal totalAmount;
    private final String status;

    public OrderSummary(long orderId, String tableNumber, BigDecimal totalAmount, String status) {
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public long getOrderId() { return orderId; }
    public String getTableNumber() { return tableNumber; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
}
