package model;

import java.math.BigDecimal;

public class OrderDetail {
    private final long id;
    private final long menuItemId;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final String notes;

    public OrderDetail(long id, long menuItemId, int quantity, BigDecimal unitPrice, String notes) {
        this.id = id; this.menuItemId = menuItemId; this.quantity = quantity; this.unitPrice = unitPrice; this.notes = notes;
    }
    public long getId() { return id; }
    public long getMenuItemId() { return menuItemId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getNotes() { return notes; }
}
