package id.ac.uin.ecommerce.dao;

import id.ac.uin.ecommerce.connection.DBConnection;
import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private CategoryDAO categoryDAO = new CategoryDAO();

    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapToProduct(rs));
            }
        } catch (Exception e) {
            System.out.println("Error ProductDAO.findAll : " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> findByCategory(int categoryId) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE category_id=? ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToProduct(rs));
            }
        } catch (Exception e) {
            System.out.println("Error ProductDAO.findByCategory : " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> search(String keyword, Integer categoryId) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM products WHERE (name LIKE ? OR code LIKE ?)");
        if (categoryId != null) {
            sql.append(" AND category_id=?");
        }
        sql.append(" ORDER BY name ASC");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            if (categoryId != null) {
                ps.setInt(3, categoryId);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapToProduct(rs));
            }
        } catch (Exception e) {
            System.out.println("Error ProductDAO.search : " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Product findById(int id) {
        String sql = "SELECT * FROM products WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToProduct(rs);
            }
        } catch (Exception e) {
            System.out.println("Error ProductDAO.findById : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Product p) {
        String sql = "INSERT INTO products(category_id, code, name, price, stock, status) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getCategory().getId());
            ps.setString(2, p.getCode());
            ps.setString(3, p.getName());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getStatus());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (Exception e) {
            System.out.println("Error ProductDAO.insert : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Product p) {
        String sql = "UPDATE products SET category_id=?, code=?, name=?, price=?, stock=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getCategory().getId());
            ps.setString(2, p.getCode());
            ps.setString(3, p.getName());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getStatus());
            ps.setInt(7, p.getId());
            
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (Exception e) {
            System.out.println("Error ProductDAO.update : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStock(int productId, int newStock) {
        String sql = "UPDATE products SET stock=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (Exception e) {
            System.out.println("Error ProductDAO.updateStock : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (Exception e) {
            System.out.println("Error ProductDAO.delete : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    private Product mapToProduct(ResultSet rs) throws Exception {
        Category c = categoryDAO.findById(rs.getInt("category_id"));
        return new Product(
            rs.getInt("id"),
            c,
            rs.getString("code"),
            rs.getString("name"),
            rs.getDouble("price"),
            rs.getInt("stock"),
            rs.getString("status")
        );
    }
}