package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private final long id;
    private final String number;
    private final Long customerId;
    private final Long tableId;
    private final Long sellerId;
    private final String status;
    private final BigDecimal taxAmount;
    private final String notes;
    private final List<OrderDetail> items;

    public Order(long id, String number, Long customerId, Long tableId, Long sellerId, String status, BigDecimal taxAmount, String notes, List<OrderDetail> items) {
        this.id = id; this.number = number; this.customerId = customerId; this.tableId = tableId; this.sellerId = sellerId; this.status = status; this.taxAmount = taxAmount; this.notes = notes;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }
    public long getId() { return id; }
    public String getNumber() { return number; }
    public Long getCustomerId() { return customerId; }
    public Long getTableId() { return tableId; }
    public Long getSellerId() { return sellerId; }
    public String getStatus() { return status; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public String getNotes() { return notes; }
    public List<OrderDetail> getItems() { return new ArrayList<>(items); }
}
