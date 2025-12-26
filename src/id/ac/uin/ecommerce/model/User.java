package id.ac.uin.ecommerce.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role;
    private boolean active;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int id, String username, String password, String fullName, String role, boolean active) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
    }

    public User(int id, String username, String password, String fullName, String role, boolean active, 
                LocalDateTime lastLogin, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.lastLogin = lastLogin;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Business Methods
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public boolean isCashier() {
        return "CASHIER".equalsIgnoreCase(role);
    }

    public boolean isStaff() {
        return "STAFF".equalsIgnoreCase(role);
    }

    // Validation Methods
    public void validateUsername() throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Username tidak boleh kosong");
        }
        if (username.length() < 3) {
            throw new Exception("Username minimal 3 karakter");
        }
        if (username.length() > 50) {
            throw new Exception("Username maksimal 50 karakter");
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            throw new Exception("Username hanya boleh berisi huruf, angka, dan underscore");
        }
    }

    public void validatePassword() throws Exception {
        if (password == null || password.trim().isEmpty()) {
            throw new Exception("Password tidak boleh kosong");
        }
        if (password.length() < 6) {
            throw new Exception("Password minimal 6 karakter");
        }
        if (password.length() > 100) {
            throw new Exception("Password maksimal 100 karakter");
        }
    }

    public void validateFullName() throws Exception {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new Exception("Nama lengkap tidak boleh kosong");
        }
        if (fullName.length() < 3) {
            throw new Exception("Nama lengkap minimal 3 karakter");
        }
        if (fullName.length() > 100) {
            throw new Exception("Nama lengkap maksimal 100 karakter");
        }
    }

    public void validateRole() throws Exception {
        if (role == null || role.trim().isEmpty()) {
            throw new Exception("Role tidak boleh kosong");
        }
        if (!role.equalsIgnoreCase("ADMIN") && 
            !role.equalsIgnoreCase("CASHIER") && 
            !role.equalsIgnoreCase("STAFF")) {
            throw new Exception("Role harus ADMIN, CASHIER, atau STAFF");
        }
    }

    public void validate() throws Exception {
        validateUsername();
        validatePassword();
        validateFullName();
        validateRole();
    }

    @Override
    public String toString() {
        return fullName != null && !fullName.isEmpty()
                ? fullName + " (" + username + ")"
                : username;
    }
}