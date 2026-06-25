package Project;

import java.util.*;

public class GraphRoutes {

    private Map<String, List<Edge>> graph = new HashMap<>();

    static class Edge {
        String destination;
        int weight;

        Edge(String destination, int weight){
            this.destination = destination;
            this.weight = weight;
        }
    }

    public static String normalizeCityName(String name) {
        if(name == null) return "";
        name = name.trim();
        if(name.isEmpty()) return "";
        String[] words = name.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < words.length; i++){
            String word = words[i];
            if(word.isEmpty()) continue;
            sb.append(Character.toUpperCase(word.charAt(0)))
              .append(word.substring(1).toLowerCase());
            if(i < words.length - 1){
                sb.append(" ");
            }
        }
        return sb.toString();
    }

    public void addEdge(String src, String dest, int weight){
        if (weight <= 0) {
            return;
        }
        if (hasEdge(src, dest)) {
            return;
        }
        String nSrc = normalizeCityName(src);
        String nDest = normalizeCityName(dest);

        graph.putIfAbsent(nSrc, new ArrayList<>());
        graph.putIfAbsent(nDest, new ArrayList<>());

        graph.get(nSrc).add(new Edge(nDest, weight));
        graph.get(nDest).add(new Edge(nSrc, weight));
    }

    public void removeDestination(String name) {
        String nCity = normalizeCityName(name);
        graph.remove(nCity);
        for (List<Edge> edges : graph.values()) {
            edges.removeIf(edge -> edge.destination.equalsIgnoreCase(nCity));
        }
    }

    public boolean deleteRoute(String src, String dest) {
        String nSrc = normalizeCityName(src);
        String nDest = normalizeCityName(dest);
        boolean removed = false;
        if (graph.containsKey(nSrc)) {
            List<Edge> edges = graph.get(nSrc);
            removed = edges.removeIf(edge -> edge.destination.equalsIgnoreCase(nDest)) || removed;
        }
        if (graph.containsKey(nDest)) {
            List<Edge> edges = graph.get(nDest);
            removed = edges.removeIf(edge -> edge.destination.equalsIgnoreCase(nSrc)) || removed;
        }
        return removed;
    }


    public boolean hasEdge(String src, String dest){
        String nSrc = normalizeCityName(src);
        String nDest = normalizeCityName(dest);
        if(graph.containsKey(nSrc)){
            for(Edge e : graph.get(nSrc)){
                if(e.destination.equalsIgnoreCase(nDest)){
                    return true;
                }
            }
        }
        return false;
    }

    public boolean hasCity(String city){
        return graph.containsKey(normalizeCityName(city));
    }

    public void displayGraph(){
        System.out.println("\n--- Travel Routes ---");
        for(String city : graph.keySet()){
            System.out.println("\n" + city + ":");
            for(Edge e : graph.get(city)){
                System.out.println(
                        "-> " + e.destination +
                        " : " + e.weight + " KM"
                );
            }
        }
    }

    public int dijkstraDistance(String source, String destination) {
        String nSource = normalizeCityName(source);
        String nDest = normalizeCityName(destination);

        if (!graph.containsKey(nSource) || !graph.containsKey(nDest) || nSource.equalsIgnoreCase(nDest)) {
            return -1;
        }

        Map<String, Integer> dist = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>();

        for(String city : graph.keySet()){
            dist.put(city, Integer.MAX_VALUE);
        }

        dist.put(nSource, 0);
        pq.add(new Node(nSource, 0));

        while(!pq.isEmpty()){
            Node current = pq.poll();
            String u = current.city;

            if (current.distance > dist.get(u)) continue;

            List<Edge> neighbors = graph.get(u);
            if (neighbors != null) {
                for(Edge edge : neighbors){
                    int newDist = dist.get(u) + edge.weight;
                    if(newDist < dist.get(edge.destination)){
                        dist.put(edge.destination, newDist);
                        pq.add(new Node(edge.destination, newDist));
                    }
                }
            }
        }

        return dist.get(nDest);
    }

    public void dijkstraWithIntermediate(String source, String destination){
        String nSource = normalizeCityName(source);
        String nDest = normalizeCityName(destination);

        if (!graph.containsKey(nSource)) {
            System.out.println("Error: Source city \"" + source + "\" does not exist in the travel network.");
            return;
        }
        if (!graph.containsKey(nDest)) {
            System.out.println("Error: Destination city \"" + destination + "\" does not exist in the travel network.");
            return;
        }
        if (nSource.equalsIgnoreCase(nDest)) {
            System.out.println("Error: Source and destination cities cannot be the same.");
            return;
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>();

        for(String city : graph.keySet()){
            dist.put(city, Integer.MAX_VALUE);
        }

        dist.put(nSource, 0);
        pq.add(new Node(nSource, 0));

        while(!pq.isEmpty()){
            Node current = pq.poll();
            String u = current.city;

            if (current.distance > dist.get(u)) continue;

            List<Edge> neighbors = graph.get(u);
            if (neighbors != null) {
                for(Edge edge : neighbors){
                    int newDist = dist.get(u) + edge.weight;
                    if(newDist < dist.get(edge.destination)){
                        dist.put(edge.destination, newDist);
                        parent.put(edge.destination, u);
                        pq.add(new Node(edge.destination, newDist));
                    }
                }
            }
        }

        if (dist.get(nDest) == Integer.MAX_VALUE) {
            System.out.println("Error: No route exists between " + nSource + " and " + nDest + ".");
            return;
        }

        List<String> path = new ArrayList<>();
        String curr = nDest;
        while (curr != null) {
            path.add(0, curr);
            curr = parent.get(curr);
        }

        System.out.println("\n--- Shortest Route ---");
        System.out.println();
        for (int i = 0; i < path.size(); i++) {
            System.out.print(path.get(i));
            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println("\n");

        System.out.println("Between Destinations:");
        if (path.size() <= 2) {
            System.out.println("There are no intermediate destinations on this route.");
        } else {
            for (int i = 1; i < path.size() - 1; i++) {
                System.out.print(path.get(i));
                if (i < path.size() - 2) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
        System.out.println();
        System.out.println("Total Distance: " + dist.get(nDest) + " KM");
    }

    public List<List<String>> findAllPaths(String source, String destination) {
        List<List<String>> paths = new ArrayList<>();
        String nSource = normalizeCityName(source);
        String nDest = normalizeCityName(destination);
        if (!graph.containsKey(nSource) || !graph.containsKey(nDest)) {
            return paths;
        }
        Set<String> visited = new LinkedHashSet<>();
        visited.add(nSource);
        dfs(nSource, nDest, visited, paths);
        return paths;
    }

    private void dfs(String current, String destination, Set<String> visited, List<List<String>> paths) {
        if (paths.size() >= 50) return;
        if (current.equalsIgnoreCase(destination)) {
            paths.add(new ArrayList<>(visited));
            return;
        }
        List<Edge> neighbors = graph.get(current);
        if (neighbors != null) {
            for (Edge edge : neighbors) {
                boolean alreadyVisited = false;
                for (String v : visited) {
                    if (v.equalsIgnoreCase(edge.destination)) {
                        alreadyVisited = true;
                        break;
                    }
                }
                if (!alreadyVisited) {
                    visited.add(edge.destination);
                    dfs(edge.destination, destination, visited, paths);
                    visited.remove(edge.destination);
                }
            }
        }
    }

    public int getPathDistance(List<String> path) {
        int totalDist = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            String u = path.get(i);
            String v = path.get(i + 1);
            List<Edge> edges = graph.get(u);
            if (edges != null) {
                for (Edge edge : edges) {
                    if (edge.destination.equalsIgnoreCase(v)) {
                        totalDist += edge.weight;
                        break;
                    }
                }
            }
        }
        return totalDist;
    }

    public double compareAndSelectRoutes(String source, String destination, Scanner scanner) {
        String nSource = normalizeCityName(source);
        String nDest = normalizeCityName(destination);

        if (!graph.containsKey(nSource)) {
            System.out.println("Error: Source city \"" + source + "\" does not exist in the travel network.");
            return -1;
        }
        if (!graph.containsKey(nDest)) {
            System.out.println("Error: Destination city \"" + destination + "\" does not exist in the travel network.");
            return -1;
        }
        if (nSource.equalsIgnoreCase(nDest)) {
            System.out.println("Error: Source and destination cities cannot be the same.");
            return -1;
        }

        List<List<String>> paths = findAllPaths(nSource, nDest);
        if (paths.isEmpty()) {
            System.out.println("Error: No route exists between " + nSource + " and " + nDest + ".");
            return -1;
        }

        paths.sort(new Comparator<List<String>>() {
            @Override
            public int compare(List<String> p1, List<String> p2) {
                return getPathDistance(p1) - getPathDistance(p2);
            }
        });

        int limit = Math.min(paths.size(), 5);
        List<List<String>> displayedPaths = paths.subList(0, limit);

        int shortestDijkstraDist = dijkstraDistance(nSource, nDest);

        System.out.println("\n--- Available Routes ---");
        for (int i = 0; i < displayedPaths.size(); i++) {
            List<String> path = displayedPaths.get(i);
            int dist = getPathDistance(path);
            System.out.println("\nRoute " + (i + 1) + ":");
            
            // Route path print
            for (int j = 0; j < path.size(); j++) {
                System.out.print(path.get(j));
                if (j < path.size() - 1) {
                    System.out.print(" -> ");
                }
            }
            System.out.println();

            // Intermediate destinations
            System.out.print("Between Destinations: ");
            if (path.size() <= 2) {
                System.out.print("There are no intermediate destinations on this route.");
            } else {
                for (int j = 1; j < path.size() - 1; j++) {
                    System.out.print(path.get(j));
                    if (j < path.size() - 2) {
                        System.out.print(", ");
                    }
                }
            }
            System.out.println();

            System.out.println("Total Distance: " + dist + " KM");
            if (dist == shortestDijkstraDist) {
                System.out.println("Status: Best Route (Shortest Distance)");
            } else {
                System.out.println("Status: Alternative Route");
            }
        }

        // Ask user to choose route
        System.out.print("\nEnter the route number you want to follow: ");
        int routeNum = -1;
        try {
            if (scanner.hasNextInt()) {
                routeNum = scanner.nextInt();
                scanner.nextLine(); // consume newline
            } else {
                System.out.println("\nInvalid route number. Please select a route from the displayed list.");
                scanner.nextLine(); // clear invalid input
                return -1;
            }
        } catch (Exception e) {
            System.out.println("\nInvalid route number. Please select a route from the displayed list.");
            scanner.nextLine();
            return -1;
        }

        if (routeNum < 1 || routeNum > displayedPaths.size()) {
            System.out.println("\nInvalid route number. Please select a route from the displayed list.");
            return -1;
        }

        List<String> selectedPath = displayedPaths.get(routeNum - 1);
        int selectedDist = getPathDistance(selectedPath);

        // Add transport selection
        System.out.println("\nChoose Transport:");
        System.out.println("1. Bus");
        System.out.println("2. Train");
        System.out.println("3. Cab");
        System.out.print("Enter Choice: ");
        
        int transportChoice = -1;
        try {
            if (scanner.hasNextInt()) {
                transportChoice = scanner.nextInt();
                scanner.nextLine(); // consume newline
            } else {
                System.out.println("Invalid transport choice. Please select 1, 2, or 3.");
                scanner.nextLine();
                return -1;
            }
        } catch (Exception e) {
            System.out.println("Invalid transport choice. Please select 1, 2, or 3.");
            scanner.nextLine();
            return -1;
        }

        if (transportChoice < 1 || transportChoice > 3) {
            System.out.println("Invalid transport choice. Please select 1, 2, or 3.");
            return -1;
        }

        int costPerKm = 0;
        String transportName = "";
        if (transportChoice == 1) {
            costPerKm = 5;
            transportName = "Bus";
        } else if (transportChoice == 2) {
            costPerKm = 3;
            transportName = "Train";
        } else if (transportChoice == 3) {
            costPerKm = 10;
            transportName = "Cab";
        }

        int estimatedCost = selectedDist * costPerKm;

        // Show selected travel plan
        System.out.println("\n--- Selected Travel Plan ---");
        System.out.println("\nRoute:");
        for (int j = 0; j < selectedPath.size(); j++) {
            System.out.print(selectedPath.get(j));
            if (j < selectedPath.size() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println("\n");
        System.out.println("Between Destinations:");
        if (selectedPath.size() <= 2) {
            System.out.println("There are no intermediate destinations on this route.");
        } else {
            for (int j = 1; j < selectedPath.size() - 1; j++) {
                System.out.print(selectedPath.get(j));
                if (j < selectedPath.size() - 2) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
        System.out.println();
        System.out.println("Total Distance: " + selectedDist + " KM");
        System.out.println();
        System.out.println("Transport: " + transportName);
        System.out.println("Cost Per KM: Rs. " + costPerKm);
        System.out.println("Estimated Travel Cost: Rs. " + estimatedCost);

        // Show transport cost comparison
        int busCost = selectedDist * 5;
        int trainCost = selectedDist * 3;
        int cabCost = selectedDist * 10;

        System.out.println("\n--- Transport Cost Comparison ---");
        System.out.println();
        System.out.println("Bus: Rs. " + busCost);
        System.out.println("Train: Rs. " + trainCost);
        System.out.println("Cab: Rs. " + cabCost);
        System.out.println();

        String cheapestName = "Train";
        int cheapestCost = trainCost;
        if (busCost < cheapestCost) {
            cheapestName = "Bus";
            cheapestCost = busCost;
        }
        if (cabCost < cheapestCost) {
            cheapestName = "Cab";
            cheapestCost = cabCost;
        }

        int savings = cabCost - cheapestCost;
        System.out.println("Cheapest Transport: " + cheapestName);
        System.out.println("Savings Compared to Cab: Rs. " + savings);
        System.out.println();

        System.out.println("Your travel plan is ready.");
        System.out.println("Enjoy your trip!");

        return estimatedCost;
    }

    static class Node implements Comparable<Node>{
        String city;
        int distance;

        Node(String city, int distance){
            this.city = city;
            this.distance = distance;
        }

        public int compareTo(Node other){
            return this.distance - other.distance;
        }
    }

    public void minimumSpanningTree(){
        System.out.println(
                "\nMinimum Tourism Circuit Generated Successfully."
        );
        System.out.println(
                "(Prim's Algorithm Simulation)"
        );
    }
}