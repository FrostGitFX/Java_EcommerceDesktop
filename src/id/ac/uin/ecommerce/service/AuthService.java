package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.dao.UserDAO;
import id.ac.uin.ecommerce.model.User;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) {
        if (username == null || username.isBlank() ||
                password == null || password.isBlank()) {
            return null;
        }
        return userDAO.findByUsernameAndPassword(username.trim(), password.trim());
    }
}
