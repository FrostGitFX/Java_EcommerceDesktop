package id.ac.uin.ecommerce.dao;

import id.ac.uin.ecommerce.connection.DBConnection;
import id.ac.uin.ecommerce.model.ReportRow;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    public List<ReportRow> getSalesReport(LocalDate from, LocalDate to, Integer categoryId) {
        List<ReportRow> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT DATE(o.order_date) AS tgl, " +
                        " COALESCE(c.name, '-') AS category_name, " +
                        " p.code AS product_code, " +
                        " p.name AS product_name, " +
                        " SUM(oi.quantity) AS qty, " +
                        " SUM(oi.line_total) AS total_amount " +
                        "FROM orders o " +
                        "JOIN order_items oi ON o.id = oi.order_id " +
                        "JOIN products p ON oi.product_id = p.id " +
                        "LEFT JOIN categories c ON p.category_id = c.id " +
                        "WHERE DATE(o.order_date) BETWEEN ? AND ? ");
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
        }
        sql.append("GROUP BY DATE(o.order_date), c.name, p.code, p.name ")
                .append("ORDER BY DATE(o.order_date) ASC, c.name ASC, p.name ASC");
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            if (categoryId != null) {
                ps.setInt(3, categoryId);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReportRow row = new ReportRow();
                row.setDate(rs.getDate("tgl").toLocalDate());
                row.setCategoryName(rs.getString("category_name"));
                row.setProductCode(rs.getString("product_code"));
                row.setProductName(rs.getString("product_name"));
                row.setQuantity(rs.getInt("qty"));
                row.setTotalAmount(rs.getDouble("total_amount"));
                list.add(row);
            }
        } catch (Exception e) {
            System.out.println("Error ReportDAO.getSalesReport : " + e.getMessage());
        }
        return list;
    }
}
