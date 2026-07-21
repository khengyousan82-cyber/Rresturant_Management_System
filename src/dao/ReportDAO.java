package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.OrderReportRow;
import model.Report;

public final class ReportDAO {
    private ReportDAO() { }
    public static Report today() {
        String sql = "SELECT COUNT(*) total_orders, COALESCE(SUM(status='Pending'),0) active_orders, COALESCE(SUM(CASE WHEN status='Completed' THEN total_amount ELSE 0 END),0) sales_total FROM orders WHERE DATE(ordered_at)=CURDATE()";
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()) { r.next(); return new Report(r.getInt(1),r.getInt(2),r.getBigDecimal(3)); } catch(SQLException e) { throw UserDAO.databaseError(e); }
    }
    /** Returns recent orders with their related table, customer, and menu-item data. */
    public static List<OrderReportRow> recentOrders() {
        String sql = "SELECT COALESCE(NULLIF(CONCAT_WS(' • ', CONCAT('Table ', t.table_number), u.full_name), ''), 'Takeaway'), "
                + "COALESCE(GROUP_CONCAT(CONCAT(m.name, ' (x', oi.quantity, ')') ORDER BY oi.order_item_id SEPARATOR ', '), 'No items'), "
                + "DATE_FORMAT(o.ordered_at, '%H:%i:%s'), o.total_amount, o.status "
                + "FROM orders o "
                + "LEFT JOIN restaurant_tables t ON t.table_id=o.table_id "
                + "LEFT JOIN customers c ON c.customer_id=o.customer_id "
                + "LEFT JOIN users u ON u.user_id=c.user_id "
                + "LEFT JOIN order_items oi ON oi.order_id=o.order_id "
                + "LEFT JOIN menu_items m ON m.menu_item_id=oi.menu_item_id "
                + "GROUP BY o.order_id, t.table_number, u.full_name, o.ordered_at, o.total_amount, o.status "
                + "ORDER BY o.ordered_at DESC LIMIT 50";
        List<OrderReportRow> rows = new ArrayList<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement s=c.prepareStatement(sql); ResultSet r=s.executeQuery()) {
            while (r.next()) rows.add(new OrderReportRow(r.getString(1), r.getString(2), r.getString(3), r.getBigDecimal(4), r.getString(5)));
            return rows;
        } catch (SQLException e) { throw UserDAO.databaseError(e); }
    }
}
