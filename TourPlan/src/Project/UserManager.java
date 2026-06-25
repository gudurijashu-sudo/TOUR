package Project;

import java.io.*;
import java.util.ArrayList;

public class UserManager {
    private ArrayList<User> users = new ArrayList<>();
    private String fileName = "users.txt";

    // Note: Passwords are stored as plain text only for academic project demonstration.
    // Real applications should use password hashing.

    public UserManager() {
        loadUsers();
    }

    public void loadUsers() {
        users.clear();
        File file = new File(fileName);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Error creating users database file: " + e.getMessage());
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                User user = User.fromFileString(line);
                if (user != null) {
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading users from file: " + e.getMessage());
        }
    }

    public void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (User user : users) {
                writer.write(user.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users to file: " + e.getMessage());
        }
    }

    public void registerUser(User user) {
        users.add(user);
        saveUsers();
    }

    public User loginUser(String username, String password) {
        // Fixed admin check (case sensitive check for password, username check)
        if (username.equals("admin") && password.equals("admin123")) {
            return new User("System Administrator", "admin", "admin123", "", "", "ADMIN");
        }
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public boolean usernameExists(String username) {
        if (username.equalsIgnoreCase("admin")) {
            return true;
        }
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<User> getAllUsers() {
        return users;
    }

    public User searchUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    public boolean deleteUser(String username) {
        User userToDelete = null;
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                userToDelete = user;
                break;
            }
        }
        if (userToDelete != null) {
            users.remove(userToDelete);
            saveUsers();
            return true;
        }
        return false;
    }
}
