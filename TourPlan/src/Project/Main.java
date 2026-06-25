package Project;

import java.util.*;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static BSTDestination bst = new BSTDestination();
    static GraphRoutes graph = new GraphRoutes();
    static SortingManager sorting = new SortingManager();
    static UserManager userManager = new UserManager();
    static User currentUser = null;
    static double selectedRouteCost = -1.0;

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("TOURPLAN SYSTEM");
        System.out.println("Smart Tourism & Travel Itinerary Planner");
        System.out.println("========================================");
        System.out.println();

        // Automatically add sample destinations
        bst.insert(101, "Goa", 4.5);
        bst.insert(102, "Ooty", 4.6);
        bst.insert(103, "Mysore", 4.7);
        bst.insert(104, "Jaipur", 4.8);
        bst.insert(105, "Kerala", 4.9);

        // Automatically add sample routes
        graph.addEdge("Goa", "Ooty", 450);
        graph.addEdge("Goa", "Mysore", 520);
        graph.addEdge("Ooty", "Mysore", 180);
        graph.addEdge("Ooty", "Kerala", 220);
        graph.addEdge("Mysore", "Jaipur", 900);
        graph.addEdge("Kerala", "Jaipur", 950);

        System.out.println("Sample destinations and routes loaded.");

        showStartMenu();
    }

    public static void showStartMenu() {
        while (true) {
            System.out.println("\n========== TOURPLAN SYSTEM ==========");
            System.out.println("1. Login");
            System.out.println("2. Create User Account");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");

            String choiceStr = sc.nextLine().trim();
            if (choiceStr.isEmpty()) {
                continue;
            }
            int choice = -1;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter 1, 2, or 3.");
                continue;
            }

            if (choice == 1) {
                login();
            } else if (choice == 2) {
                createUserAccount();
            } else if (choice == 3) {
                System.out.println("Thank You!");
                System.exit(0);
            } else {
                System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }

    public static void createUserAccount() {
        System.out.print("Enter Full Name: ");
        String fullName = sc.nextLine().trim();
        if (fullName.isEmpty()) {
            System.out.println("Error: Full name cannot be empty.");
            return;
        }

        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();
        if (username.isEmpty()) {
            System.out.println("Error: Username cannot be empty.");
            return;
        }
        if (username.equalsIgnoreCase("admin")) {
            System.out.println("Error: Username \"admin\" cannot be used.");
            return;
        }
        if (userManager.usernameExists(username)) {
            System.out.println("Error: Username already exists.");
            return;
        }

        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();
        if (password.isEmpty()) {
            System.out.println("Error: Password cannot be empty.");
            return;
        }

        System.out.print("Enter Phone Number: ");
        String phoneNumber = sc.nextLine().trim();
        if (phoneNumber.isEmpty()) {
            System.out.println("Error: Phone number cannot be empty.");
            return;
        }
        if (phoneNumber.length() < 10 || phoneNumber.length() > 15) {
            System.out.println("Error: Phone number length must be between 10 and 15 digits.");
            return;
        }
        for (int i = 0; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i))) {
                System.out.println("Error: Phone number must contain digits only.");
                return;
            }
        }

        System.out.print("Enter Email Address: ");
        String email = sc.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("Error: Email address cannot be empty.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("Error: Invalid email format. Must contain '@' and '.'.");
            return;
        }

        User newUser = new User(fullName, username, password, phoneNumber, email, "USER");
        userManager.registerUser(newUser);
        System.out.println("\nUser account created successfully.");
        System.out.println("Please login to continue.");
    }

    public static void login() {
        System.out.print("Enter Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();

        User user = userManager.loginUser(username, password);
        if (user != null) {
            currentUser = user;
            selectedRouteCost = -1.0; // Reset route cost comparison session
            System.out.println("\nLogin successful.");
            System.out.println("Welcome, " + (user.getRole().equals("ADMIN") ? "admin" : user.getFullName()) + "!");

            if (user.getRole().equals("ADMIN")) {
                showAdminMenu();
            } else {
                showUserMenu();
            }
        } else {
            System.out.println("\nInvalid username or password.");
        }
    }

    public static void showAdminMenu() {
        while (currentUser != null && currentUser.getRole().equals("ADMIN")) {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add Destination");
            System.out.println("2. Display Destinations");
            System.out.println("3. Search Destination by ID");
            System.out.println("4. Add Travel Route");
            System.out.println("5. Display Routes");
            System.out.println("6. Delete Destination");
            System.out.println("7. Delete Travel Route");
            System.out.println("8. Update Destination Rating");
            System.out.println("9. View All User Accounts");
            System.out.println("10. Search User by Username");
            System.out.println("11. Delete User Account");
            System.out.println("12. View Famous Places");
            System.out.println("13. Compare Routes, Cost and Select Route");
            System.out.println("14. Shortest Path with Between Destinations");
            System.out.println("15. View and Recommend Travel Packages");
            System.out.println("16. Logout");
            System.out.print("Enter Choice: ");

            String choiceStr = sc.nextLine().trim();
            if (choiceStr.isEmpty()) continue;
            int choice = -1;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number between 1 and 16.");
                continue;
            }

            if (choice < 1 || choice > 16) {
                System.out.println("Invalid choice. Please enter a number between 1 and 16.");
                continue;
            }

            handleAdminChoice(choice);
        }
    }

    public static void showUserMenu() {
        while (currentUser != null && currentUser.getRole().equals("USER")) {
            System.out.println("\n========== USER MENU ==========");
            System.out.println("1. Display Destinations");
            System.out.println("2. Search Destination by ID");
            System.out.println("3. Famous Places to Visit");
            System.out.println("4. Display Routes");
            System.out.println("5. Compare Routes, Cost and Select Route");
            System.out.println("6. Shortest Path with Between Destinations");
            System.out.println("7. View and Recommend Travel Packages");
            System.out.println("8. View My Profile");
            System.out.println("9. Logout");
            System.out.print("Enter Choice: ");

            String choiceStr = sc.nextLine().trim();
            if (choiceStr.isEmpty()) continue;
            int choice = -1;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number between 1 and 9.");
                continue;
            }

            if (choice < 1 || choice > 9) {
                System.out.println("Invalid choice. Please enter a number between 1 and 9.");
                continue;
            }

            handleUserChoice(choice);
        }
    }

    public static void handleAdminChoice(int choice) {
        switch (choice) {
            case 1:
                System.out.print("Enter ID: ");
                String idStr = sc.nextLine().trim();
                int id = -1;
                try {
                    id = Integer.parseInt(idStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid ID. Please enter an integer.");
                    break;
                }

                if (bst.search(id) != null) {
                    System.out.println("Destination ID already exists.");
                    break;
                }

                System.out.print("Enter Destination Name: ");
                String name = sc.nextLine().trim();
                if (name.isEmpty()) {
                    System.out.println("Error: Destination name cannot be empty.");
                    break;
                }

                System.out.print("Enter Rating: ");
                String ratingStr = sc.nextLine().trim();
                double rating = -1;
                try {
                    rating = Double.parseDouble(ratingStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid rating format. Must be a decimal number.");
                    break;
                }
                if (rating < 0.0 || rating > 5.0) {
                    System.out.println("Error: Rating must be between 0 and 5.");
                    break;
                }

                bst.insert(id, name, rating);
                System.out.println("Destination Added Successfully.");
                break;

            case 2:
                System.out.println("\n--- Destinations ---");
                bst.inorder();
                break;

            case 3:
                System.out.print("Enter Destination ID: ");
                String searchIdStr = sc.nextLine().trim();
                int searchId = -1;
                try {
                    searchId = Integer.parseInt(searchIdStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: ID must be an integer.");
                    break;
                }

                Destination found = bst.search(searchId);
                if (found != null) {
                    System.out.println("\nDestination Found:");
                    System.out.println("ID: " + found.id + " | Name: " + found.name + " | Rating: " + found.rating);
                } else {
                    System.out.println("Destination not found.");
                }
                break;

            case 4:
                System.out.print("Enter Source City: ");
                String src = sc.nextLine().trim();
                if (src.isEmpty()) {
                    System.out.println("Error: Source city name cannot be empty.");
                    break;
                }

                System.out.print("Enter Destination City: ");
                String dest = sc.nextLine().trim();
                if (dest.isEmpty()) {
                    System.out.println("Error: Destination city name cannot be empty.");
                    break;
                }

                if (src.equalsIgnoreCase(dest)) {
                    System.out.println("Error: Source and destination cities cannot be the same.");
                    break;
                }

                if (graph.hasEdge(src, dest)) {
                    System.out.println("Error: Route already exists between these cities.");
                    break;
                }

                System.out.print("Enter Distance: ");
                String distStr = sc.nextLine().trim();
                int dist = -1;
                try {
                    dist = Integer.parseInt(distStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Distance must be an integer.");
                    break;
                }

                if (dist <= 0) {
                    System.out.println("Error: Route distance must be greater than zero.");
                    break;
                }

                graph.addEdge(src, dest, dist);
                System.out.println("Route Added Successfully.");
                break;

            case 5:
                graph.displayGraph();
                break;

            case 6:
                System.out.print("Enter Destination ID to delete: ");
                String deleteIdStr = sc.nextLine().trim();
                int deleteId = -1;
                try {
                    deleteId = Integer.parseInt(deleteIdStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: ID must be an integer.");
                    break;
                }

                Destination toDelete = bst.search(deleteId);
                if (toDelete != null) {
                    String dName = toDelete.name;
                    bst.delete(deleteId);
                    graph.removeDestination(dName);
                    System.out.println("Destination deleted successfully.");
                } else {
                    System.out.println("Destination not found.");
                }
                break;

            case 7:
                System.out.print("Enter Source City: ");
                String rSrc = sc.nextLine().trim();
                System.out.print("Enter Destination City: ");
                String rDest = sc.nextLine().trim();

                if (rSrc.isEmpty() || rDest.isEmpty()) {
                    System.out.println("Error: Source and destination cities cannot be empty.");
                    break;
                }

                if (graph.deleteRoute(rSrc, rDest)) {
                    System.out.println("Route deleted successfully.");
                } else {
                    System.out.println("Route not found.");
                }
                break;

            case 8:
                System.out.print("Enter Destination ID to update rating: ");
                String updateIdStr = sc.nextLine().trim();
                int updateId = -1;
                try {
                    updateId = Integer.parseInt(updateIdStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: ID must be an integer.");
                    break;
                }

                Destination toUpdate = bst.search(updateId);
                if (toUpdate == null) {
                    System.out.println("Destination not found.");
                    break;
                }

                System.out.print("Enter New Rating (0 to 5): ");
                String newRatingStr = sc.nextLine().trim();
                double newRating = -1;
                try {
                    newRating = Double.parseDouble(newRatingStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid rating format. Must be a decimal number.");
                    break;
                }

                if (newRating < 0.0 || newRating > 5.0) {
                    System.out.println("Error: Rating must be between 0 and 5.");
                    break;
                }

                bst.updateRating(updateId, newRating);
                System.out.println("Destination rating updated successfully.");
                break;

            case 9:
                System.out.println("\n--- Registered Users ---");
                ArrayList<User> allUsers = userManager.getAllUsers();
                if (allUsers.isEmpty()) {
                    System.out.println("No registered users.");
                } else {
                    for (User u : allUsers) {
                        System.out.println("\nName: " + u.getFullName());
                        System.out.println("Username: " + u.getUsername());
                        System.out.println("Password: " + u.getPassword());
                        System.out.println("Phone: " + u.getPhoneNumber());
                        System.out.println("Email: " + u.getEmail());
                        System.out.println("Role: " + u.getRole());
                    }
                }
                break;

            case 10:
                System.out.print("Enter Username to search: ");
                String searchUsername = sc.nextLine().trim();
                User foundUser = userManager.searchUserByUsername(searchUsername);
                if (foundUser != null) {
                    System.out.println("\nUser Found:");
                    System.out.println("Name: " + foundUser.getFullName());
                    System.out.println("Username: " + foundUser.getUsername());
                    System.out.println("Password: " + foundUser.getPassword());
                    System.out.println("Phone: " + foundUser.getPhoneNumber());
                    System.out.println("Email: " + foundUser.getEmail());
                    System.out.println("Role: " + foundUser.getRole());
                } else {
                    System.out.println("User not found.");
                }
                break;

            case 11:
                System.out.print("Enter Username to delete: ");
                String deleteUsername = sc.nextLine().trim();
                if (deleteUsername.equalsIgnoreCase("admin")) {
                    System.out.println("Error: Admin account cannot be deleted.");
                    break;
                }
                if (userManager.deleteUser(deleteUsername)) {
                    System.out.println("User account deleted successfully.");
                } else {
                    System.out.println("User not found.");
                }
                break;

            case 12:
                viewFamousPlacesAdmin();
                break;

            case 13:
                compareRoutesAdmin();
                break;

            case 14:
                shortestPathAdmin();
                break;

            case 15:
                sorting.viewAndRecommendPackages(sc, selectedRouteCost);
                break;

            case 16:
                currentUser = null;
                selectedRouteCost = -1.0;
                System.out.println("Logged out successfully.");
                break;
        }
    }

    public static void handleUserChoice(int choice) {
        switch (choice) {
            case 1:
                System.out.println("\n--- Destinations ---");
                bst.inorder();
                break;

            case 2:
                System.out.print("Enter Destination ID: ");
                String searchIdStr = sc.nextLine().trim();
                int searchId = -1;
                try {
                    searchId = Integer.parseInt(searchIdStr);
                } catch (NumberFormatException e) {
                    System.out.println("Error: ID must be an integer.");
                    break;
                }

                Destination found = bst.search(searchId);
                if (found != null) {
                    System.out.println("\nDestination Found:");
                    System.out.println("ID: " + found.id + " | Name: " + found.name + " | Rating: " + found.rating);
                } else {
                    System.out.println("Destination not found.");
                }
                break;

            case 3:
                viewFamousPlacesAdmin();
                break;

            case 4:
                graph.displayGraph();
                break;

            case 5:
                compareRoutesAdmin();
                break;

            case 6:
                shortestPathAdmin();
                break;

            case 7:
                sorting.viewAndRecommendPackages(sc, selectedRouteCost);
                break;

            case 8:
                System.out.println("\n--- My Profile ---");
                System.out.println("Name: " + currentUser.getFullName());
                System.out.println("Username: " + currentUser.getUsername());
                System.out.println("Password: " + currentUser.getPassword());
                System.out.println("Phone: " + currentUser.getPhoneNumber());
                System.out.println("Email: " + currentUser.getEmail());
                System.out.println("Role: " + currentUser.getRole());
                break;

            case 9:
                currentUser = null;
                selectedRouteCost = -1.0;
                System.out.println("Logged out successfully.");
                break;
        }
    }

    private static void viewFamousPlacesAdmin() {
        System.out.print("Enter Destination Name: ");
        String destName = sc.nextLine().trim();
        if (destName.isEmpty()) {
            System.out.println("Error: Destination name cannot be empty.");
            return;
        }

        String normalizedName = GraphRoutes.normalizeCityName(destName);
        Destination destObj = bst.searchByName(normalizedName);
        if (destObj == null) {
            System.out.println("Destination not found. Please enter a valid destination name.");
            return;
        }

        System.out.println("\n--- Famous Places in " + normalizedName + " ---");
        switch (normalizedName) {
            case "Goa":
                System.out.println("\n1. Baga Beach");
                System.out.println("2. Calangute Beach");
                System.out.println("3. Fort Aguada");
                System.out.println("4. Dudhsagar Falls");
                System.out.println("5. Basilica of Bom Jesus");
                break;
            case "Ooty":
                System.out.println("\n1. Ooty Lake");
                System.out.println("2. Botanical Garden");
                System.out.println("3. Doddabetta Peak");
                System.out.println("4. Rose Garden");
                System.out.println("5. Tea Museum");
                break;
            case "Mysore":
                System.out.println("\n1. Mysore Palace");
                System.out.println("2. Chamundi Hills");
                System.out.println("3. Brindavan Gardens");
                System.out.println("4. Mysore Zoo");
                System.out.println("5. St. Philomena Church");
                break;
            case "Jaipur":
                System.out.println("\n1. Hawa Mahal");
                System.out.println("2. Amber Fort");
                System.out.println("3. City Palace");
                System.out.println("4. Jantar Mantar");
                System.out.println("5. Jal Mahal");
                break;
            case "Kerala":
                System.out.println("\n1. Munnar");
                System.out.println("2. Alleppey Backwaters");
                System.out.println("3. Kochi Fort");
                System.out.println("4. Wayanad");
                System.out.println("5. Thekkady");
                break;
            default:
                System.out.println("\nNo famous places recommendations available for this destination yet.");
                break;
        }
    }

    private static void compareRoutesAdmin() {
        System.out.print("Enter Source City: ");
        String srcComp = sc.nextLine().trim();
        if (srcComp.isEmpty()) {
            System.out.println("Error: Source city name cannot be empty.");
            return;
        }

        System.out.print("Enter Destination City: ");
        String destComp = sc.nextLine().trim();
        if (destComp.isEmpty()) {
            System.out.println("Error: Destination city name cannot be empty.");
            return;
        }

        if (srcComp.equalsIgnoreCase(destComp)) {
            System.out.println("Error: Source and destination cities cannot be the same.");
            return;
        }

        String nSrc = GraphRoutes.normalizeCityName(srcComp);
        String nDest = GraphRoutes.normalizeCityName(destComp);

        if (!graph.hasCity(nSrc)) {
            System.out.println("Error: Source city \"" + srcComp + "\" does not exist in the travel network.");
            return;
        }
        if (!graph.hasCity(nDest)) {
            System.out.println("Error: Destination city \"" + destComp + "\" does not exist in the travel network.");
            return;
        }

        double cost = graph.compareAndSelectRoutes(srcComp, destComp, sc);
        if (cost >= 0) {
            selectedRouteCost = cost;
        }
    }

    private static void shortestPathAdmin() {
        System.out.print("Enter Source City: ");
        String s = sc.nextLine().trim();
        if (s.isEmpty()) {
            System.out.println("Error: Source city name cannot be empty.");
            return;
        }

        System.out.print("Enter Destination City: ");
        String d = sc.nextLine().trim();
        if (d.isEmpty()) {
            System.out.println("Error: Destination city name cannot be empty.");
            return;
        }

        if (s.equalsIgnoreCase(d)) {
            System.out.println("Error: Source and destination cities cannot be the same.");
            return;
        }

        String ns = GraphRoutes.normalizeCityName(s);
        String nd = GraphRoutes.normalizeCityName(d);

        if (!graph.hasCity(ns)) {
            System.out.println("Error: Source city \"" + s + "\" does not exist in the travel network.");
            return;
        }
        if (!graph.hasCity(nd)) {
            System.out.println("Error: Destination city \"" + d + "\" does not exist in the travel network.");
            return;
        }

        graph.dijkstraWithIntermediate(s, d);
    }

    public static void printFamousPlacesForPackage(String destination) {
        String normalized = GraphRoutes.normalizeCityName(destination);
        switch (normalized) {
            case "Goa":
                System.out.println("Baga Beach, Fort Aguada, Calangute Beach");
                break;
            case "Ooty":
                System.out.println("Ooty Lake, Botanical Garden, Doddabetta Peak");
                break;
            case "Mysore":
                System.out.println("Mysore Palace, Chamundi Hills, Brindavan Gardens");
                break;
            case "Jaipur":
                System.out.println("Hawa Mahal, Amber Fort, City Palace");
                break;
            case "Kerala":
                System.out.println("Munnar, Alleppey Backwaters, Kochi Fort");
                break;
            default:
                System.out.println("No famous places recommendations available for this destination yet.");
                break;
        }
    }
}