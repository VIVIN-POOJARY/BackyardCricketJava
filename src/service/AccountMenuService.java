package service;

import java.io.IOException;
import java.util.Scanner;

public class AccountMenuService {
    public void register(Scanner scanner, UserService userService) {
        System.out.print("Enter a username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter a password (at least 4 characters): ");
        String password = scanner.nextLine();

        try {
            if (userService.register(username, password)) {
                System.out.println("Registration successful. You can now log in.");
            } else {
                System.out.println("Registration failed. Check the username and password.");
            }
        } catch (IOException exception) {
            System.out.println("Could not save the account: " + exception.getMessage());
        }
    }

    public String login(Scanner scanner, UserService userService) {
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();

        try {
            if (userService.login(username, password)) {
                System.out.println("Login successful. Welcome, " + username + "!");
                return username;
            }
            System.out.println("Login failed. Please check your details.");
        } catch (IOException exception) {
            System.out.println("Could not verify the account: " + exception.getMessage());
        }
        return null;
    }
}
