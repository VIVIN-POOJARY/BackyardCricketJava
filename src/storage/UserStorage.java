package storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import model.User;

public class UserStorage {
    private static final String FILE_NAME = "users.txt";

    public List<User> loadUsers() throws IOException {
        List<User> users = new ArrayList<User>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String record;
            int lineNumber = 0;
            while ((record = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = record.split("\\|", -1);
                if (fields.length != 3 || fields[0].isEmpty()) {
                    throw new IOException("Invalid user record on line " + lineNumber + ".");
                }
                try {
                    byte[] salt = Base64.getDecoder().decode(fields[1]);
                    byte[] passwordHash = Base64.getDecoder().decode(fields[2]);
                    if (salt.length != 16 || passwordHash.length != 32) {
                        throw new IOException("Invalid password data on line " + lineNumber + ".");
                    }
                    users.add(new User(fields[0], salt, passwordHash));
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Invalid user record on line " + lineNumber + ".", exception);
                }
            }
        }
        return users;
    }

    public void saveUser(User user) throws IOException {
        String record = user.getUsername() + "|"
                + Base64.getEncoder().encodeToString(user.getSalt()) + "|"
                + Base64.getEncoder().encodeToString(user.getPasswordHash());
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(record);
            writer.newLine();
        }
    }
}
