package id.ac.uin.ecommerce.dao;

import id.ac.uin.ecommerce.connection.DBConnection;
import id.ac.uin.ecommerce.model.Order;
import id.ac.uin.ecommerce.model.OrderItem;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDAO {
    public int insertOrder(Order o) {
        String sqlOrder = "INSERT INTO orders(user_id, order_date, total_before_discount, total_discount,  total_after_discount, payment_method, note) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getUser().getId());
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setDouble(3, o.getTotalBeforeDiscount());
            ps.setDouble(4, o.getTotalDiscount());
            ps.setDouble(5, o.getTotalAfterDiscount());
            ps.setString(6, o.getPaymentMethod());
            ps.setString(7, o.getNote());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // order_ID
            }
        } catch (Exception e) {
            System.out.println("Error OrderDAO.insertOrder : " + e.getMessage());
        }
        return -1;
    }

    public boolean insertOrderItems(int orderId, List<OrderItem> items) {
        String sql = "INSERT INTO order_items(order_id, product_id, quantity, unit_price, discount_percentage,  line_total) "
                + "VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setInt(1, orderId);
                ps.setInt(2, item.getProduct().getId());
                ps.setInt(3, item.getQuantity());
                ps.setDouble(4, item.getUnitPrice());
                ps.setDouble(5, item.getDiscountPercentage());
                ps.setDouble(6, item.getLineTotal());
                ps.addBatch();
            }
            ps.executeBatch();
            return true;
        } catch (Exception e) {
            System.out.println("Error OrderDAO.insertOrderItems : " + e.getMessage());
        }
        return false;
    }
}
