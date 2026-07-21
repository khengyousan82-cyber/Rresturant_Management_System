package dao;

import config.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderDetail;
import model.OrderSummary;

/** Transactional order CRUD. Item rows and the final total are saved together. */
public final class OrderDAO {
    private OrderDAO() { }
    public static long create(Order order) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                long id;
                BigDecimal total = total(order.getItems());
                try (PreparedStatement s = c.prepareStatement("INSERT INTO orders(order_number,customer_id,table_id,seller_id,status,total_amount,notes) VALUES(?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    s.setString(1,order.getNumber()); nullableLong(s,2,order.getCustomerId()); nullableLong(s,3,order.getTableId()); nullableLong(s,4,order.getSellerId()); s.setString(5,order.getStatus()); s.setBigDecimal(6,total); s.setString(7,order.getNotes()); s.executeUpdate();
                    try(ResultSet keys=s.getGeneratedKeys()){if(!keys.next())throw new SQLException("Order ID was not generated.");id=keys.getLong(1);}
                }
                saveItems(c,id,order.getItems()); c.commit(); return id;
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch(SQLException e) { throw UserDAO.databaseError(e); }
    }
    public static List<Order> findByCustomer(long customerId) { return find("SELECT order_id,order_number,customer_id,table_id,seller_id,status,notes FROM orders WHERE customer_id=? ORDER BY ordered_at DESC",customerId); }
    public static List<Order> findAll() { return find("SELECT order_id,order_number,customer_id,table_id,seller_id,status,notes FROM orders ORDER BY ordered_at DESC",null); }
    public static List<OrderSummary> findSellerOrderSummaries(Long sellerId) {
        String sql = "SELECT o.order_id, COALESCE(t.table_number, 'Takeaway'), o.total_amount, o.status "
                + "FROM orders o LEFT JOIN restaurant_tables t ON t.table_id=o.table_id "
                + (sellerId == null ? "" : "WHERE o.seller_id=? ") + "ORDER BY o.ordered_at DESC";
        List<OrderSummary> result = new ArrayList<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement s=c.prepareStatement(sql)) {
            if (sellerId != null) s.setLong(1, sellerId);
            try (ResultSet r=s.executeQuery()) { while (r.next()) result.add(new OrderSummary(r.getLong(1), r.getString(2), r.getBigDecimal(3), r.getString(4))); }
            return result;
        } catch (SQLException e) { throw UserDAO.databaseError(e); }
    }
    /** Finds the table entered by the seller, creating it if this is a new table number. */
    public static long findOrCreateTableId(String tableNumber) {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement insert = c.prepareStatement("INSERT IGNORE INTO restaurant_tables(table_number, capacity) VALUES(?, 2)")) { insert.setString(1, tableNumber); insert.executeUpdate(); }
            try (PreparedStatement select = c.prepareStatement("SELECT table_id FROM restaurant_tables WHERE table_number=?")) { select.setString(1, tableNumber); try (ResultSet r = select.executeQuery()) { if (r.next()) return r.getLong(1); } }
            throw new SQLException("Could not save the table number.");
        } catch (SQLException e) { throw UserDAO.databaseError(e); }
    }
    public static boolean updateStatus(long orderId,String status) { try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("UPDATE orders SET status=?,completed_at=CASE WHEN ?='Completed' THEN CURRENT_TIMESTAMP ELSE NULL END WHERE order_id=?")){s.setString(1,status);s.setString(2,status);s.setLong(3,orderId);return s.executeUpdate()==1;}catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static boolean completeOrder(long orderId) { return updateStatus(orderId, "Completed"); }
    public static boolean delete(long orderId) { try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM orders WHERE order_id=?")){s.setLong(1,orderId);return s.executeUpdate()==1;}catch(SQLException e){throw UserDAO.databaseError(e);} }
    private static List<Order> find(String sql,Long id) { List<Order> all=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(sql)){if(id!=null)s.setLong(1,id);try(ResultSet r=s.executeQuery()){while(r.next())all.add(new Order(r.getLong(1),r.getString(2),nullable(r,3),nullable(r,4),nullable(r,5),r.getString(6),r.getString(7),items(c,r.getLong(1))));}return all;}catch(SQLException e){throw UserDAO.databaseError(e);} }
    private static List<OrderDetail> items(Connection c,long orderId)throws SQLException { List<OrderDetail> result=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT order_item_id,menu_item_id,quantity,unit_price,notes FROM order_items WHERE order_id=?")){s.setLong(1,orderId);try(ResultSet r=s.executeQuery()){while(r.next())result.add(new OrderDetail(r.getLong(1),r.getLong(2),r.getInt(3),r.getBigDecimal(4),r.getString(5)));}}return result; }
    private static void saveItems(Connection c,long orderId,List<OrderDetail> items)throws SQLException {try(PreparedStatement s=c.prepareStatement("INSERT INTO order_items(order_id,menu_item_id,quantity,unit_price,line_total,notes) VALUES(?,?,?,?,?,?)")){for(OrderDetail i:items){s.setLong(1,orderId);s.setLong(2,i.getMenuItemId());s.setInt(3,i.getQuantity());s.setBigDecimal(4,i.getUnitPrice());s.setBigDecimal(5,i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));s.setString(6,i.getNotes());s.addBatch();}s.executeBatch();}}
    private static BigDecimal total(List<OrderDetail> items){BigDecimal total=BigDecimal.ZERO;for(OrderDetail i:items)total=total.add(i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));return total;}
    private static Long nullable(ResultSet r,int column)throws SQLException{long v=r.getLong(column);return r.wasNull()?null:v;}
    private static void nullableLong(PreparedStatement s,int index,Long value)throws SQLException{if(value==null)s.setNull(index,Types.BIGINT);else s.setLong(index,value);}
}
