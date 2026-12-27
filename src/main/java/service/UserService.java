package service;

import model.User;
import model.UserDao;

import java.sql.SQLException;

public class UserService {
    private final UserDao users = new UserDao();

    public User authenticate(String username, String password) throws SQLException {
        User user = users.selectByName(username.trim());
        if (user == null || !user.getPassword().equals(password)) {
            return null;
        }
        user.setPassword("");
        return user;
    }
}
