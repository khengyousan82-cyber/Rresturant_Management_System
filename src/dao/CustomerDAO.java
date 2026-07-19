package dao;

import config.DBConnection;
import java.sql.*;
import model.Customer;

public final class CustomerDAO {
    private CustomerDAO() { }
    static void createForUser(Connection connection, long userId) throws SQLException { try (PreparedStatement s=connection.prepareStatement("INSERT INTO customers (user_id) VALUES (?)")) { s.setLong(1,userId); s.executeUpdate(); } }
    public static Customer findByUserId(long userId) { return find("SELECT customer_id,user_id,phone,address,reward_points FROM customers WHERE user_id=?", userId); }
    public static boolean update(Customer c) { try (Connection db=DBConnection.getConnection(); PreparedStatement s=db.prepareStatement("UPDATE customers SET phone=?,address=?,reward_points=? WHERE customer_id=?")) { s.setString(1,c.getPhone());s.setString(2,c.getAddress());s.setInt(3,c.getRewardPoints());s.setLong(4,c.getId());return s.executeUpdate()==1; } catch(SQLException e){throw UserDAO.databaseError(e);} }
    private static Customer find(String sql,long id) { try(Connection db=DBConnection.getConnection();PreparedStatement s=db.prepareStatement(sql)){s.setLong(1,id);try(ResultSet r=s.executeQuery()){return r.next()?new Customer(r.getLong(1),r.getLong(2),r.getString(3),r.getString(4),r.getInt(5)):null;}}catch(SQLException e){throw UserDAO.databaseError(e);} }
}
