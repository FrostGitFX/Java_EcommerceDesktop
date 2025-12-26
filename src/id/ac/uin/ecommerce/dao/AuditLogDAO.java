package id.ac.uin.ecommerce.dao;

import id.ac.uin.ecommerce.connection.DBConnection;
import id.ac.uin.ecommerce.model.AuditLog;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {
    
    public boolean insert(AuditLog log) {
        String sql = "INSERT INTO audit_logs(user_id, username, action, table_name, " +
                    "record_id, old_values, new_values, description, ip_address) " +
                    "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, log.getUserId());
            ps.setString(2, log.getUsername());
            ps.setString(3, log.getAction());
            ps.setString(4, log.getTableName());
            ps.setObject(5, log.getRecordId());
            ps.setString(6, log.getOldValues());
            ps.setString(7, log.getNewValues());
            ps.setString(8, log.getDescription());
            ps.setString(9, log.getIpAddress());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error AuditLogDAO.insert : " + e.getMessage());
        }
        return false;
    }
    
    public List<AuditLog> findAll(LocalDate from, LocalDate to, String action, String tableName) {
        List<AuditLog> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT * FROM audit_logs WHERE 1=1 ");
        
        if (from != null && to != null) {
            sql.append("AND DATE(created_at) BETWEEN ? AND ? ");
        }
        if (action != null && !action.isEmpty()) {
            sql.append("AND action = ? ");
        }
        if (tableName != null && !tableName.isEmpty()) {
            sql.append("AND table_name = ? ");
        }
        sql.append("ORDER BY created_at DESC LIMIT 1000");
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            if (from != null && to != null) {
                ps.setDate(paramIndex++, Date.valueOf(from));
                ps.setDate(paramIndex++, Date.valueOf(to));
            }
            if (action != null && !action.isEmpty()) {
                ps.setString(paramIndex++, action);
            }
            if (tableName != null && !tableName.isEmpty()) {
                ps.setString(paramIndex++, tableName);
            }
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                log.setUserId(rs.getInt("user_id"));
                log.setUsername(rs.getString("username"));
                log.setAction(rs.getString("action"));
                log.setTableName(rs.getString("table_name"));
                log.setRecordId((Integer) rs.getObject("record_id"));
                log.setOldValues(rs.getString("old_values"));
                log.setNewValues(rs.getString("new_values"));
                log.setDescription(rs.getString("description"));
                log.setIpAddress(rs.getString("ip_address"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    log.setCreatedAt(ts.toLocalDateTime());
                }
                list.add(log);
            }
        } catch (Exception e) {
            System.out.println("Error AuditLogDAO.findAll : " + e.getMessage());
        }
        return list;
    }
    
    public List<AuditLog> findByUser(int userId, int limit) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs WHERE user_id = ? " +
                    "ORDER BY created_at DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                log.setUserId(rs.getInt("user_id"));
                log.setUsername(rs.getString("username"));
                log.setAction(rs.getString("action"));
                log.setTableName(rs.getString("table_name"));
                log.setRecordId((Integer) rs.getObject("record_id"));
                log.setDescription(rs.getString("description"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    log.setCreatedAt(ts.toLocalDateTime());
                }
                list.add(log);
            }
        } catch (Exception e) {
            System.out.println("Error AuditLogDAO.findByUser : " + e.getMessage());
        }
        return list;
    }
}