package Project;

import java.util.*;

public class SortingManager {

    private TravelPackage[] packages = {
        new TravelPackage("Mysore Cultural Tour", "Mysore", 2, 6000.0, "Cultural", "Hotel, Palace Visit, Local Transport"),
        new TravelPackage("Goa Budget Trip", "Goa", 3, 7000.0, "Budget", "Hotel, Local Sightseeing, Breakfast"),
        new TravelPackage("Ooty Holiday", "Ooty", 3, 9000.0, "Family", "Hotel, Sightseeing, Breakfast, Transport"),
        new TravelPackage("Kerala Tour", "Kerala", 5, 12000.0, "Nature", "Hotel, Houseboat Visit, Sightseeing, Breakfast"),
        new TravelPackage("Jaipur Heritage Tour", "Jaipur", 4, 14000.0, "Heritage", "Hotel, Fort Visit, Local Guide, Breakfast"),
        new TravelPackage("Kashmir Tour", "Kashmir", 6, 18000.0, "Premium", "Hotel, Sightseeing, Transport, Breakfast, Guide")
    };

    public void sortPackages(){
        mergeSort(packages, 0, packages.length - 1);
        System.out.println("\n--- Travel Packages Sorted By Price ---");
        for (int i = 0; i < packages.length; i++) {
            TravelPackage pkg = packages[i];
            System.out.println("\n" + (i + 1) + ". " + pkg.getPackageName());
            System.out.println("   Destination: " + pkg.getDestination());
            System.out.println("   Duration: " + pkg.getDays() + " Days");
            System.out.println("   Price: Rs. " + (int)pkg.getPrice());
            System.out.println("   Type: " + pkg.getPackageType());
        }
    }

    private void mergeSort(TravelPackage[] arr, int l, int r){
        if (l < r) {
            int m = (l + r) / 2;
            mergeSort(arr, l, m);
            mergeSort(arr, m + 1, r);
            merge(arr, l, m, r);
        }
    }

    private void merge(TravelPackage[] arr, int l, int m, int r){
        int n1 = m - l + 1;
        int n2 = r - m;

        TravelPackage[] L = new TravelPackage[n1];
        TravelPackage[] R = new TravelPackage[n2];

        for (int i = 0; i < n1; i++) {
            L[i] = arr[l + i];
        }
        for (int j = 0; j < n2; j++) {
            R[j] = arr[m + 1 + j];
        }

        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            if (L[i].getPrice() <= R[j].getPrice()) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) {
            arr[k] = L[i];
            i++;
            k++;
        }

        while (j < n2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }

    public void viewAndRecommendPackages(Scanner sc, double selectedRouteCost) {
        // 1. Sort packages using Merge Sort
        mergeSort(packages, 0, packages.length - 1);

        // 2. Display all sorted packages
        System.out.println("\n--- Travel Packages Sorted By Price ---");
        for (int i = 0; i < packages.length; i++) {
            TravelPackage pkg = packages[i];
            System.out.println("\n" + (i + 1) + ". " + pkg.getPackageName());
            System.out.println("   Destination: " + pkg.getDestination());
            System.out.println("   Duration: " + pkg.getDays() + " Days");
            System.out.println("   Price: Rs. " + (int)pkg.getPrice());
            System.out.println("   Type: " + pkg.getPackageType());
        }

        // 3. Recommend packages by budget
        System.out.print("\nEnter your budget: ");
        double budget = -1;
        try {
            if (sc.hasNextDouble()) {
                budget = sc.nextDouble();
                sc.nextLine(); // consume newline
            } else {
                System.out.println("Error: Invalid budget format. Must be a number.");
                sc.nextLine(); // clear invalid input
                return;
            }
        } catch (Exception e) {
            System.out.println("Error: Invalid budget format. Must be a number.");
            sc.nextLine();
            return;
        }

        if (budget < 0) {
            System.out.println("Error: Budget cannot be negative.");
            return;
        }

        // Recommended packages within budget
        List<TravelPackage> underBudget = new ArrayList<>();
        for (TravelPackage pkg : packages) {
            if (pkg.getPrice() <= budget) {
                underBudget.add(pkg);
            }
        }

        System.out.println("\n--- Recommended Packages Within Your Budget ---");
        if (underBudget.isEmpty()) {
            System.out.println("No packages available within your budget.");
        } else {
            int count = 1;
            for (TravelPackage pkg : underBudget) {
                System.out.println(count + ". " + pkg.getPackageName() + " - Rs. " + (int)pkg.getPrice());
                count++;
            }

            // Best Value Recommendation
            TravelPackage bestValue = null;
            for (TravelPackage pkg : underBudget) {
                if (bestValue == null || pkg.getDays() >= bestValue.getDays()) {
                    bestValue = pkg;
                }
            }
            if (bestValue != null) {
                System.out.println("\nBest Value Recommendation:");
                System.out.println(bestValue.getPackageName());
                System.out.println("Reason: It provides " + bestValue.getDays() + " days of travel within your budget.");
            }
        }

        // 4. Recommend by destination
        System.out.print("\nEnter preferred destination (or press Enter to skip): ");
        String preferredDest = sc.nextLine().trim();
        if (!preferredDest.isEmpty()) {
            String normalizedDest = GraphRoutes.normalizeCityName(preferredDest);
            System.out.println("\n--- Packages for " + normalizedDest + " ---");
            List<TravelPackage> matchingPackages = new ArrayList<>();
            for (TravelPackage pkg : packages) {
                if (pkg.getDestination().equalsIgnoreCase(normalizedDest)) {
                    matchingPackages.add(pkg);
                }
            }
            if (matchingPackages.isEmpty()) {
                System.out.println("No package is available for this destination right now.");
            } else {
                for (TravelPackage pkg : matchingPackages) {
                    System.out.println("\n" + pkg.getPackageName());
                    System.out.println("Duration: " + pkg.getDays() + " Days");
                    System.out.println("Price: Rs. " + (int)pkg.getPrice());
                    System.out.println("Includes: " + pkg.getIncludes());
                }
            }
        }

        // 5. Package selection
        System.out.print("\nEnter package number to select, or enter 0 to go back: ");
        int packageNum = -1;
        try {
            if (sc.hasNextInt()) {
                packageNum = sc.nextInt();
                sc.nextLine(); // consume newline
            } else {
                System.out.println("Error: Invalid package selection. Please select a number from the displayed list.");
                sc.nextLine(); // clear invalid input
                return;
            }
        } catch (Exception e) {
            System.out.println("Error: Invalid package selection. Please select a number from the displayed list.");
            sc.nextLine();
            return;
        }

        if (packageNum == 0) {
            return;
        }

        if (packageNum < 1 || packageNum > packages.length) {
            System.out.println("Error: Invalid package selection. Please select a number from the displayed list.");
            return;
        }

        TravelPackage selectedPkg = packages[packageNum - 1];
        System.out.println("\n--- Package Selected Successfully ---");
        System.out.println("\nPackage: " + selectedPkg.getPackageName());
        System.out.println("Destination: " + selectedPkg.getDestination());
        System.out.println("Duration: " + selectedPkg.getDays() + " Days");
        System.out.println("Package Price: Rs. " + (int)selectedPkg.getPrice());
        System.out.println("Includes: " + selectedPkg.getIncludes());

        // Famous places
        System.out.println("\nFamous Places You Can Visit:");
        Main.printFamousPlacesForPackage(selectedPkg.getDestination());

        // Combined cost
        if (selectedRouteCost > 0) {
            System.out.println("\nTravel Package Cost: Rs. " + (int)selectedPkg.getPrice());
            System.out.println("Selected Route Travel Cost: Rs. " + (int)selectedRouteCost);
            System.out.println("Estimated Total Trip Cost: Rs. " + (int)(selectedPkg.getPrice() + selectedRouteCost));
        } else {
            System.out.println("\nTravel Package Cost: Rs. " + (int)selectedPkg.getPrice());
        }
    }
}
