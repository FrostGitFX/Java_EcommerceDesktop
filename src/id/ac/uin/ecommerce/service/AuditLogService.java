package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.dao.AuditLogDAO;
import id.ac.uin.ecommerce.model.AuditLog;
import id.ac.uin.ecommerce.model.User;
import com.google.gson.Gson;
import java.time.LocalDate;
import java.util.List;

public class AuditLogService {
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();
    private final Gson gson = new Gson();
    
    public void log(User user, String action, String tableName, Integer recordId, 
                    Object oldValue, Object newValue, String description) {
        if (user == null) return;
        
        AuditLog log = new AuditLog();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        log.setAction(action);
        log.setTableName(tableName);
        log.setRecordId(recordId);
        log.setDescription(description);
        
        if (oldValue != null) {
            log.setOldValues(gson.toJson(oldValue));
        }
        if (newValue != null) {
            log.setNewValues(gson.toJson(newValue));
        }
        
        auditLogDAO.insert(log);
    }
    
    public void logInsert(User user, String tableName, Integer recordId, 
                         Object newValue, String description) {
        log(user, "INSERT", tableName, recordId, null, newValue, description);
    }
    
    public void logUpdate(User user, String tableName, Integer recordId, 
                         Object oldValue, Object newValue, String description) {
        log(user, "UPDATE", tableName, recordId, oldValue, newValue, description);
    }
    
    public void logDelete(User user, String tableName, Integer recordId, 
                         Object oldValue, String description) {
        log(user, "DELETE", tableName, recordId, oldValue, null, description);
    }
    
    public void logLogin(User user, String description) {
        log(user, "LOGIN", "users", user.getId(), null, null, description);
    }
    
    public void logLogout(User user, String description) {
        log(user, "LOGOUT", "users", user.getId(), null, null, description);
    }
    
    public List<AuditLog> getAuditLogs(LocalDate from, LocalDate to, 
                                       String action, String tableName) {
        return auditLogDAO.findAll(from, to, action, tableName);
    }
    
    public List<AuditLog> getUserActivity(int userId, int limit) {
        return auditLogDAO.findByUser(userId, limit);
    }
}