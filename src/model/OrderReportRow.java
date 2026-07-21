package model;

import java.math.BigDecimal;

/** A relational order row shown in the administrator reports table. */
public class OrderReportRow {
    private final String customerOrTable;
    private final String items;
    private final String time;
    private final BigDecimal total;
    private final String status;

    public OrderReportRow(String customerOrTable, String items, String time, BigDecimal total, String status) {
        this.customerOrTable = customerOrTable;
        this.items = items;
        this.time = time;
        this.total = total;
        this.status = status;
    }

    public String getCustomerOrTable() { return customerOrTable; }
    public String getItems() { return items; }
    public String getTime() { return time; }
    public BigDecimal getTotal() { return total; }
    public String getStatus() { return status; }
}
