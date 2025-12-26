package id.ac.uin.ecommerce.dao;

import id.ac.uin.ecommerce.connection.DBConnection;
import id.ac.uin.ecommerce.model.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    /**
     * Login user dan update last login
     */
    public User findByUsernameAndPassword(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND is_active = 1";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = mapToUser(rs);
                // Update last login
                updateLastLogin(u.getId());
                u.setLastLogin(LocalDateTime.now());
                return u;
            }
        } catch (Exception e) {
            System.out.println("Error UserDAO.findByUsernameAndPassword : " + e.getMessage());
        }
        return null;
    }

    /**
     * Get all users (untuk admin)
     */
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapToUser(rs));
            }
        } catch (Exception e) {
            System.out.println("Error UserDAO.findAll : " + e.getMessage());
        }
        return list;
    }

    /**
     * Get user by ID
     */
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToUser(rs);
            }
        } catch (Exception e) {
            System.out.println("Error UserDAO.findById : " + e.getMessage());
        }
        return null;
    }

    /**
     * Get user by username (untuk cek duplicate)
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapToUser(rs);
            }
        } catch (Exception e) {
            System.out.println("Error UserDAO.findByUsername : " + e.getMessage());
        }
        return null;
    }

    /**
     * Insert new user
     */
    public boolean insert(User user) throws Exception {
        // Validasi
        user.validate();
        
        // Cek username duplicate
        if (findByUsername(user.getUsername()) != null) {
            throw new Exception("Username sudah digunakan");
        }

        String sql = "INSERT INTO users(username, password, full_name, role, is_active, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().toUpperCase());
            ps.setInt(5, user.isActive() ? 1 : 0);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UserDAO.insert : " + e.getMessage());
            throw new Exception("Gagal menambahkan user: " + e.getMessage());
        }
    }

    /**
     * Update user data (kecuali password)
     */
    public boolean update(User user) throws Exception {
        // Validasi
        user.validateUsername();
        user.validateFullName();
        user.validateRole();

        // Cek username duplicate (kecuali username sendiri)
        User existing = findByUsername(user.getUsername());
        if (existing != null && existing.getId() != user.getId()) {
            throw new Exception("Username sudah digunakan oleh user lain");
        }

        String sql = "UPDATE users SET username=?, full_name=?, role=?, is_active=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getRole().toUpperCase());
            ps.setInt(4, user.isActive() ? 1 : 0);
            ps.setInt(5, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UserDAO.update : " + e.getMessage());
            throw new Exception("Gagal mengupdate user: " + e.getMessage());
        }
    }

    /**
     * Reset password user
     */
    public boolean resetPassword(int userId, String newPassword) throws Exception {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new Exception("Password tidak boleh kosong");
        }
        if (newPassword.length() < 6) {
            throw new Exception("Password minimal 6 karakter");
        }

        String sql = "UPDATE users SET password=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UserDAO.resetPassword : " + e.getMessage());
            throw new Exception("Gagal reset password: " + e.getMessage());
        }
    }

    /**
     * Toggle user active status
     */
    public boolean toggleActive(int userId) throws Exception {
        User user = findById(userId);
        if (user == null) {
            throw new Exception("User tidak ditemukan");
        }

        String sql = "UPDATE users SET is_active=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, user.isActive() ? 0 : 1);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UserDAO.toggleActive : " + e.getMessage());
            throw new Exception("Gagal mengubah status user: " + e.getMessage());
        }
    }

    /**
     * Delete user (soft delete via inactive)
     */
    public boolean delete(int userId) throws Exception {
        // Cek apakah user terakhir admin
        if (isLastAdmin(userId)) {
            throw new Exception("Tidak dapat menghapus admin terakhir");
        }

        String sql = "UPDATE users SET is_active=0 WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UserDAO.delete : " + e.getMessage());
            throw new Exception("Gagal menghapus user: " + e.getMessage());
        }
    }

    /**
     * Hard delete user (jika benar-benar ingin hapus dari database)
     */
    public boolean hardDelete(int userId) throws Exception {
        // Cek apakah user terakhir admin
        if (isLastAdmin(userId)) {
            throw new Exception("Tidak dapat menghapus admin terakhir");
        }

        String sql = "DELETE FROM users WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error UserDAO.hardDelete : " + e.getMessage());
            throw new Exception("Gagal menghapus user: " + e.getMessage());
        }
    }

    /**
     * Update last login timestamp
     */
    private void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error UserDAO.updateLastLogin : " + e.getMessage());
        }
    }

    /**
     * Check if user is the last admin
     */
    private boolean isLastAdmin(int userId) {
        User user = findById(userId);
        if (user == null || !user.isAdmin()) {
            return false;
        }

        String sql = "SELECT COUNT(*) as count FROM users WHERE role='ADMIN' AND is_active=1";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int count = rs.getInt("count");
                return count <= 1;
            }
        } catch (Exception e) {
            System.out.println("Error UserDAO.isLastAdmin : " + e.getMessage());
        }
        return false;
    }

    /**
     * Map ResultSet to User object
     */
    private User mapToUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getInt("is_active") == 1);
        
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            u.setLastLogin(lastLogin.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            u.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return u;
    }
}