package daos;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import DBConfig.ConnectionManager;
import model.Supply;

public class SupplyDao implements Dao<Supply, String> {

    static {
        try {
            System.out.println("Initializing database...");
            Connection conn = ConnectionManager.getInstance().getConnection();
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS supply (name VARCHAR(255) PRIMARY KEY, unitPrice DOUBLE, quantity INT)");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Supply> findAll() {
        List<Supply> supplies = new ArrayList<>();
        try {
            Connection conn = ConnectionManager.getInstance().getConnection();
            var rs = conn.createStatement().executeQuery("SELECT * FROM supply");
            while (rs.next()) {
                Supply supply = new Supply();
                supply.setName(rs.getString("name"));
                supply.setUnitPrice(rs.getDouble("unitPrice"));
                supply.setQuantity(rs.getInt("quantity"));

                supplies.add(supply);
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return supplies;
    }

    @Override
    public Supply findById(String id) {
        Supply supply = null;
        try {
            Connection conn = ConnectionManager.getInstance().getConnection();
            var ps = conn.prepareStatement("SELECT * FROM supply WHERE name = ?");
            ps.setString(1, id);
            var rs = ps.executeQuery();
            if (rs.next()) {
                supply = new Supply();
                supply.setName(rs.getString("name"));
                supply.setUnitPrice(rs.getDouble("unitPrice"));
                supply.setQuantity(rs.getInt("quantity"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return supply;
    }

    @Override
    public Supply update(Supply newEntity) {
        try {
            Connection conn = ConnectionManager.getInstance().getConnection();
            var ps = conn.prepareStatement("UPDATE supply SET unitPrice = ?, quantity = ? WHERE name = ?");
            ps.setDouble(1, newEntity.getUnitPrice());
            ps.setInt(2, newEntity.getQuantity());
            ps.setString(3, newEntity.getName());
            ps.executeUpdate();
            conn.close();
            return newEntity;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void delete(Supply entity) {
        try {
            Connection conn = ConnectionManager.getInstance().getConnection();
            var ps = conn.prepareStatement("DELETE FROM supply WHERE name = ?");
            ps.setString(1, entity.getName());
            ps.executeUpdate();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void save(Supply entity) {
        try {
            Connection conn = ConnectionManager.getInstance().getConnection();
            var ps = conn.prepareStatement("INSERT INTO supply (name, UnitPrice, quantity) VALUES (?, ?, ?)");
            ps.setString(1, entity.getName());
            ps.setDouble(2, entity.getUnitPrice());
            ps.setInt(3, entity.getQuantity());
            ps.executeUpdate();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
