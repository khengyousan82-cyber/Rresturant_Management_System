package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Report;

public final class ReportDAO {
    private ReportDAO() { }
    public static Report today() {
        String sql = "SELECT COUNT(*) total_orders, COALESCE(SUM(status IN ('Pending','Kitchen','Ready','Served')),0) active_orders, COALESCE(SUM(CASE WHEN status='Completed' THEN total_amount ELSE 0 END),0) sales_total FROM orders WHERE DATE(ordered_at)=CURDATE()";
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()) { r.next(); return new Report(r.getInt(1),r.getInt(2),r.getBigDecimal(3)); } catch(SQLException e) { throw UserDAO.databaseError(e); }
    }
}
