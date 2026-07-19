package dao;

import config.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Menu;

public final class MenuDAO {
    private MenuDAO() { }
    public static List<Menu> findAll(boolean availableOnly) { String sql="SELECT menu_item_id,category_id,name,description,price,image_path,is_available FROM menu_items"+(availableOnly?" WHERE is_available=TRUE":"")+" ORDER BY name"; List<Menu> result=new ArrayList<>(); try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){while(r.next())result.add(read(r));return result;}catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static long create(Menu m) { try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("INSERT INTO menu_items(category_id,name,description,price,image_path,is_available) VALUES(?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){write(s,m);s.executeUpdate();try(ResultSet k=s.getGeneratedKeys()){return k.next()?k.getLong(1):0;}}catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static boolean update(Menu m) { try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("UPDATE menu_items SET category_id=?,name=?,description=?,price=?,image_path=?,is_available=? WHERE menu_item_id=?")){write(s,m);s.setLong(7,m.getId());return s.executeUpdate()==1;}catch(SQLException e){throw UserDAO.databaseError(e);} }
    public static boolean delete(long id) { try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM menu_items WHERE menu_item_id=?")){s.setLong(1,id);return s.executeUpdate()==1;}catch(SQLException e){throw UserDAO.databaseError(e);} }
    private static Menu read(ResultSet r)throws SQLException{return new Menu(r.getLong(1),r.getLong(2),r.getString(3),r.getString(4),r.getBigDecimal(5),r.getString(6),r.getBoolean(7));}
    private static void write(PreparedStatement s,Menu m)throws SQLException{s.setLong(1,m.getCategoryId());s.setString(2,m.getName());s.setString(3,m.getDescription());s.setBigDecimal(4,m.getPrice());s.setString(5,m.getImagePath());s.setBoolean(6,m.isAvailable());}
}
