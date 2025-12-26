package id.ac.uin.ecommerce.dao;

import id.ac.uin.ecommerce.connection.DBConnection;
import id.ac.uin.ecommerce.model.Discount;
import id.ac.uin.ecommerce.model.Discount.DiscountType;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DiscountDAO {
    private Discount map(ResultSet rs) throws Exception {
        Discount d = new Discount();
        d.setId(rs.getInt("id"));
        d.setName(rs.getString("name"));
        d.setType(DiscountType.valueOf(rs.getString("type")));
        d.setProductId((Integer) rs.getObject("product_id"));
        d.setCategoryId((Integer) rs.getObject("category_id"));
        d.setMinOrderTotal((Double) rs.getObject("min_order_total"));
        d.setPercentage(rs.getDouble("percentage"));
        Date sd = rs.getDate("start_date");
        Date ed = rs.getDate("end_date");
        d.setStartDate(sd != null ? sd.toLocalDate() : null);
        d.setEndDate(ed != null ? ed.toLocalDate() : null);
        d.setActive(rs.getInt("is_active") == 1);
        return d;
    }

    public List<Discount> findAllActive() {
        List<Discount> list = new ArrayList<>();
        String sql = "SELECT * FROM discounts WHERE is_active = 1";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            System.out.println("Error DiscountDAO.findAllActive : " + e.getMessage());
        }
        return list;
    }

    public List<Discount> findByProduct(int productId, LocalDate today) {
        List<Discount> list = new ArrayList<>();
        String sql = "SELECT * FROM discounts WHERE type='PRODUCT' AND product_id=? AND is_active=1";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Discount d = map(rs);
                if (d.isCurrentlyActive(today))
                    list.add(d);
            }
        } catch (Exception e) {
            System.out.println("Error DiscountDAO.findByProduct : " + e.getMessage());
        }
        return list;
    }

    public List<Discount> findByCategory(int categoryId, LocalDate today) {
        List<Discount> list = new ArrayList<>();
        String sql = "SELECT * FROM discounts WHERE type='CATEGORY' AND category_id=? AND is_active=1";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Discount d = map(rs);
                if (d.isCurrentlyActive(today))
                    list.add(d);
            }
        } catch (Exception e) {
            System.out.println("Error DiscountDAO.findByCategory : " + e.getMessage());
        }
        return list;
    }

    public List<Discount> findOrderDiscounts(LocalDate today) {
        List<Discount> list = new ArrayList<>();
        String sql = "SELECT * FROM discounts WHERE type='ORDER' AND is_active=1";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Discount d = map(rs);
                if (d.isCurrentlyActive(today))
                    list.add(d);
            }
        } catch (Exception e) {
            System.out.println("Error DiscountDAO.findOrderDiscounts : " + e.getMessage());
        }
        return list;
    }
}
