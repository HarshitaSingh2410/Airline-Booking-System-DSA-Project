import java.util.*;
class Passenger {
    final String id;
    final String name;
    final String source;
    final String destination;
    final String route;
    final int distance;

    Passenger(String id, String name, String source,
              String destination, String route, int distance) {
        this.id = id;
        this.name = name;
        this.source = source;
        this.destination = destination;
        this.route = route;
        this.distance = distance;
    }

    void display() {
        System.out.println("\n--- Passenger Details ---");
        System.out.println("Passenger ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Source: " + source);
        System.out.println("Destination: " + destination);
        System.out.println("Route: " + route);
        System.out.println("Distance: " + distance + " km");
    }
}

class Node implements Comparable<Node> {
    final int city;
    final int distance;

    Node(int city, int distance) {
        this.city = city;
        this.distance = distance;
    }

    @Override
    public int compareTo(Node other) {
        return Integer.compare(this.distance, other.distance);
    }
}

class RouteResult {
    final String route;
    final int distance;

    RouteResult(String route, int distance) {
        this.route = route;
        this.distance = distance;
    }
}

public class AirlineBookingSystem {

    static final String[] cities = {
    "DEL", "HYD", "BLR", "BOM", "MAA", "CCU",
    "VGA", "HGI", "GAU", "PAT", "RPR", "GOI",
    "AMD", "IXC", "SLV", "IXR", "TRV", "BHO",
    "IMF", "SHL", "AJL", "DMU", "BBI", "JAI",
    "PYG", "IXA", "LKO", "DED"
};

   static final int[][] graph =
        new int[cities.length][cities.length];
    static final HashMap<String, Passenger> bookings =
            new HashMap<>();

    static int passengerCount = 1001;

   // Add flight route between two cities
static void addRoute(String city1, String city2, int distance) {

    int i = getCityIndex(city1);
    int j = getCityIndex(city2);

    if (i != -1 && j != -1) {
        graph[i][j] = distance;
        graph[j][i] = distance;
    }
}

// Initialize all sample flight routes
static void initializeGraph() {

    addRoute("DEL", "HYD", 1250);
    addRoute("HYD", "BLR", 570);
    addRoute("DEL", "BOM", 1150);
    addRoute("BOM", "GOI", 430);
    addRoute("DEL", "AMD", 775);
    addRoute("AMD", "BHO", 450);

    addRoute("DEL", "LKO", 420);
    addRoute("LKO", "PAT", 485);
    addRoute("PAT", "GAU", 450);

    addRoute("GAU", "IXA", 350);
    addRoute("GAU", "IMF", 470);
    addRoute("GAU", "DMU", 260);
    addRoute("GAU", "SHL", 100);

    addRoute("DEL", "IXR", 1000);
    addRoute("IXR", "RPR", 560);
    addRoute("RPR", "BBI", 450);

    addRoute("DEL", "JAI", 280);
    addRoute("JAI", "IXC", 440);
    addRoute("IXC", "DED", 125);

    addRoute("DEL", "SLV", 280);
    addRoute("DEL", "HGI", 1900);
    addRoute("DEL", "PYG", 1500);
    addRoute("DEL", "AJL", 1700);

    addRoute("BLR", "MAA", 350);
    addRoute("MAA", "TRV", 620);
    addRoute("BLR", "VGA", 660);

    addRoute("DEL", "CCU", 1300);
}

    // Find city index
    static int getCityIndex(String city) {

        for (int i = 0; i < cities.length; i++) {
            if (cities[i].equalsIgnoreCase(city)) {
                return i;
            }
        }

        return -1;
    }

    // Dijkstra's Algorithm using Priority Queue
    static RouteResult calculateRoute(String source,
                                       String destination) {

        int start = getCityIndex(source);
        int end = getCityIndex(destination);

        if (start == -1 || end == -1 || start == end) {
            return null;
        }

        int n = cities.length;

        int[] dist = new int[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);

        PriorityQueue<Node> pq = new PriorityQueue<>();

        dist[start] = 0;
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {

            Node current = pq.poll();
            int u = current.city;

            if (visited[u]) {
                continue;
            }

            visited[u] = true;

            for (int v = 0; v < n; v++) {

                if (graph[u][v] > 0 && !visited[v]) {

                    int newDistance = dist[u] + graph[u][v];

                    if (newDistance < dist[v]) {

                        dist[v] = newDistance;
                        parent[v] = u;

                        pq.add(new Node(v, newDistance));
                    }
                }
            }
        }

        if (dist[end] == Integer.MAX_VALUE) {
            return null;
        }

        // Reconstruct shortest route
        ArrayList<String> path = new ArrayList<>();

        int current = end;

        while (current != -1) {
            path.add(cities[current]);
            current = parent[current];
        }

        Collections.reverse(path);

        String route = String.join(" -> ", path);

        return new RouteResult(route, dist[end]);
    }

    // Find shortest flight route
    static void findShortestRoute(Scanner sc) {

        System.out.print("Enter Source City Code: ");
        String source = sc.nextLine().trim().toUpperCase();

        System.out.print("Enter Destination City Code: ");
        String destination = sc.nextLine().trim().toUpperCase();

        System.out.println("\nCalculating optimal route...");

        RouteResult result = calculateRoute(source, destination);

        if (result == null) {
            System.out.println("Invalid city or route unavailable!");
            return;
        }

        System.out.println("Optimal Route: " + result.route);
        System.out.println("Total Distance: " +
                           result.distance + " km");

        System.out.println(
            "Shortest path calculated using Priority Queue!"
        );
    }

    // Book ticket
    static void bookTicket(Scanner sc) {

        System.out.print("Enter Passenger Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Passenger name cannot be empty!");
            return;
        }

        System.out.print("Enter Source City Code: ");
        String source = sc.nextLine().trim().toUpperCase();

        System.out.print("Enter Destination City Code: ");
        String destination = sc.nextLine().trim().toUpperCase();

        RouteResult result = calculateRoute(source, destination);

        if (result == null) {
            System.out.println("Invalid city or route unavailable!");
            return;
        }

        String id = "P" + passengerCount++;

        Passenger passenger = new Passenger(
            id,
            name,
            source,
            destination,
            result.route,
            result.distance
        );

        // Store passenger using HashMap
        bookings.put(id, passenger);

        System.out.println("\n===== BOOKING CONFIRMED =====");
        System.out.println("Passenger ID: " + id);
        System.out.println("Passenger Name: " + name);
        System.out.println("Flight Route: " + result.route);
        System.out.println("Total Distance: " +
                           result.distance + " km");
        System.out.println("Ticket booked successfully!");
    }

    // View passenger details
    static void viewPassenger(Scanner sc) {

        System.out.print("Enter Passenger ID: ");

        String id = sc.nextLine().trim().toUpperCase();

        Passenger passenger = bookings.get(id);

        if (passenger != null) {
            passenger.display();
        } else {
            System.out.println("Passenger booking not found!");
        }
    }

    // Main menu
    public static void main(String[] args) {

        initializeGraph();

        try (Scanner sc = new Scanner(System.in)) {

            while (true) {

                System.out.println("\n===== AIRLINE BOOKING SYSTEM =====");
                System.out.println("1. Find Shortest/Cheapest Flight Route");
                System.out.println("2. Book Ticket");
                System.out.println("3. View Passenger Details");
                System.out.println("4. Exit");

                System.out.print("Enter your choice: ");

                String input = sc.nextLine().trim();

                int choice;

                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number!");
                    continue;
                }

                switch (choice) {

                    case 1:
                        findShortestRoute(sc);
                        break;

                    case 2:
                        bookTicket(sc);
                        break;

                    case 3:
                        viewPassenger(sc);
                        break;

                    case 4:
                        System.out.println(
                            "Thank you for using Airline Booking System!"
                        );
                        return;

                    default:
                        System.out.println("Invalid choice! Try again.");
                }
            }
        }
    }
}
