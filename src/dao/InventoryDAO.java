package dao;

import config.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD for restaurant inventory. */
public final class InventoryDAO {
    private InventoryDAO() { }
    private static final String TABLE = "CREATE TABLE IF NOT EXISTS inventory_items (inventory_item_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, item_name VARCHAR(150) NOT NULL, category VARCHAR(100) NOT NULL, quantity DECIMAL(10,2) NOT NULL DEFAULT 0, unit VARCHAR(30) NOT NULL, unit_cost DECIMAL(10,2) NOT NULL DEFAULT 0, status ENUM('IN STOCK','LOW STOCK','OUT OF STOCK') NOT NULL DEFAULT 'IN STOCK', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, PRIMARY KEY (inventory_item_id)) ENGINE=InnoDB";
    public static List<Item> findAll() { try (Connection c=DBConnection.getConnection()) { ensure(c); List<Item> result=new ArrayList<>(); try (PreparedStatement s=c.prepareStatement("SELECT inventory_item_id,item_name,category,quantity,unit,unit_cost,status FROM inventory_items ORDER BY item_name"); ResultSet r=s.executeQuery()) { while(r.next()) result.add(new Item(r.getLong(1),r.getString(2),r.getString(3),r.getBigDecimal(4),r.getString(5),r.getBigDecimal(6),r.getString(7))); } return result; } catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static long create(Item item) { try(Connection c=DBConnection.getConnection()){ensure(c);try(PreparedStatement s=c.prepareStatement("INSERT INTO inventory_items(item_name,category,quantity,unit,unit_cost,status) VALUES(?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){write(s,item);s.executeUpdate();try(ResultSet k=s.getGeneratedKeys()){return k.next()?k.getLong(1):0;}}}catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static boolean update(Item item) { try(Connection c=DBConnection.getConnection()){ensure(c);try(PreparedStatement s=c.prepareStatement("UPDATE inventory_items SET item_name=?,category=?,quantity=?,unit=?,unit_cost=?,status=? WHERE inventory_item_id=?")){write(s,item);s.setLong(7,item.id);return s.executeUpdate()==1;}}catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static boolean delete(long id) { try(Connection c=DBConnection.getConnection()){ensure(c);try(PreparedStatement s=c.prepareStatement("DELETE FROM inventory_items WHERE inventory_item_id=?")){s.setLong(1,id);return s.executeUpdate()==1;}}catch(SQLException e){throw UserDAO.databaseError(e);} }
    private static void ensure(Connection c)throws SQLException { try(Statement s=c.createStatement()){s.execute(TABLE);} }
    private static void write(PreparedStatement s,Item i)throws SQLException{s.setString(1,i.name);s.setString(2,i.category);s.setBigDecimal(3,i.quantity);s.setString(4,i.unit);s.setBigDecimal(5,i.unitCost);s.setString(6,i.status);}
    public static final class Item { public final long id; public final String name,category,unit,status; public final BigDecimal quantity,unitCost; public Item(long id,String name,String category,BigDecimal quantity,String unit,BigDecimal unitCost,String status){this.id=id;this.name=name;this.category=category;this.quantity=quantity;this.unit=unit;this.unitCost=unitCost;this.status=status;} }
}
