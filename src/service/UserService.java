package service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

import model.User;
import storage.UserStorage;

public class UserService {
    private List<User> users;
    private UserStorage storage;

    public UserService() throws IOException {
        storage = new UserStorage();
        users = storage.loadUsers();
    }

    public boolean register(String username, String password) throws IOException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.length() < 4) {
            return false;
        }
        if (username.contains("|")) {
            return false;
        }

        if (findUser(username) != null) {
            return false;
        }

        User user;
        try {
            user = new User(username, password);
        } catch (GeneralSecurityException exception) {
            throw new IOException("Could not secure the account password.", exception);
        }
        storage.saveUser(user);
        users.add(user);
        return true;
    }

    public boolean login(String username, String password) throws IOException {
        User user = findUser(username);
        if (user == null) {
            return false;
        }
        try {
            return user.hasPassword(password);
        } catch (GeneralSecurityException exception) {
            throw new IOException("Could not verify the account password.", exception);
        }
    }

    private User findUser(String username) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }
}
