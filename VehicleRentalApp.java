import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;

public class VehicleRentalApp {
    private final RentalService service;
    private final Scanner sc = new Scanner(System.in);
    private final InputHelper ih = new InputHelper(sc);
    private User currentUser;

    public VehicleRentalApp() {
        this.service = new RentalService(new FileStore());
    }

    public static void main(String[] args) {
        new VehicleRentalApp().run();
    }

    private void run() {
        while (true) {
            System.out.println("\n" + ConsoleColors.CYAN + " AUTO TRACK VEHICLE RENTAL " + ConsoleColors.RESET);
            System.out.println("1) Register\n2) Login\n3) Exit");
            int choice = ih.readInt("Choose: ");
            switch (choice) {
                case 1 -> handleRegister();
                case 2 -> { if (handleLogin()) dashboard(); }
                case 3 -> { System.out.println("Bye!"); return; }
                default -> System.out.println(ConsoleColors.warn("Invalid option"));
            }
        }
    }

    private void handleRegister() {
        try {
            String u = ih.readNonEmpty("Username: ");
            String p = ih.readNonEmpty("Password: ");
            String role = ih.readNonEmpty("Role (admin/customer): ");
            Role r = role.equalsIgnoreCase("admin") ? Role.ADMIN : Role.CUSTOMER;
            service.register(u, p, r);
            System.out.println(ConsoleColors.ok("Registered successfully."));
        } catch (Exception e) {
            System.out.println(ConsoleColors.err(e.getMessage()));
        }
    }

    private boolean handleLogin() {
        String u = ih.readNonEmpty("Username: ");
        String p = ih.readNonEmpty("Password: ");
        User user = service.login(u, p);
        if (user == null) {
            System.out.println(ConsoleColors.err("Invalid credentials or account locked."));
            return false;
        }
        this.currentUser = user;
        System.out.println(ConsoleColors.ok("Welcome, " + user.getUsername() + " (" + user.getRole() + ")"));

        // Check for overdue rentals
        List<Booking> overdue = service.getOverdueSystem().checkOverdue(LocalDate.now());
        for (Booking b : overdue) {
            if (b.getUsername().equals(currentUser.getUsername())) {
                System.out.println(ConsoleColors.warn("⚠ You have an overdue vehicle: " + b.getVehicleId()));
            }
        }
        return true;
    }

    private void dashboard() {
        boolean loop = true;
        while (loop) {
            System.out.println("\n--- Dashboard (" + currentUser.getRole() + ") ---");
            System.out.println("\n1) Browse Vehicles  \n 2) Book  \n 3) Return  \n 4) My/All Bookings  \n 5) Rented Now  \n 6) Profile Management");
            System.out.println("7) Search Vehicles (by ID, Brand, or Model)");
            if (isAdmin()) {
                System.out.println("\n8) Add Vehicle  \n 9) Update Vehicle  \n 10) Delete Vehicle  \n 11) Reports  \n 12) Statistics Dashboard");
            }
            System.out.println("0) Logout");

            int choice = ih.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> browse();
                    case 2 -> book();
                    case 3 -> doReturn();
                    case 4 -> showBookings();
                    case 5 -> showRented();
                    case 6 -> manageProfile();
                    case 7 -> searchVehicles();
                    case 8 -> { if (isAdmin()) addVehicle(); }
                    case 9 -> { if (isAdmin()) updateVehicle(); }
                    case 10 -> { if (isAdmin()) deleteVehicle(); }
                    case 11 -> { if (isAdmin()) reports(); }
                    case 12 -> { if (isAdmin()) statsDashboard(); }
                    case 0 -> { loop = false; currentUser = null; }
                    default -> System.out.println(ConsoleColors.warn("Invalid option"));
                }
            } catch (Exception e) {
                System.out.println(ConsoleColors.err(e.getMessage()));
            }
        }
    }

    private void searchVehicles() {
        String keyword = ih.readNonEmpty("Enter keyword (ID, Brand, or Model): ");
        String filter = ih.readNonEmpty("Only show available? (yes/no): ");
        boolean onlyAvailable = filter.equalsIgnoreCase("yes");

        List<Vehicle> results = service.searchVehicles(keyword, onlyAvailable);
        if (results.isEmpty()) {
            System.out.println(ConsoleColors.warn("No matching vehicles found."));
        } else {
            System.out.println("\n--- Search Results ---");
            results.forEach(Vehicle::display);
        }
    }

    private boolean isAdmin() {
        return currentUser.getRole() == Role.ADMIN;
    }

    private void browse() {
        String type = ih.readNonEmpty("Filter by type (Car/Bike/Van or blank for all): ");
        if (type.equalsIgnoreCase("all")) type = "";
        List<Vehicle> list = service.listAvailable(type);
        if (list.isEmpty()) System.out.println(ConsoleColors.warn("No vehicles available."));
        else list.forEach(Vehicle::display);
    }

    private void book() {
        String type = ih.readNonEmpty("Type to book (Car/Bike/Van): ");
        List<Vehicle> list = service.listAvailable(type);
        if (list.isEmpty()) {
            System.out.println(ConsoleColors.warn("No " + type + " available."));
            return;
        }
        list.forEach(Vehicle::display);
        String id = ih.readNonEmpty("Enter Vehicle ID: ");
        int days = ih.readInt("Days to rent: ");
        Booking b = service.book(currentUser.getUsername(), id, days);
        System.out.println(ConsoleColors.ok("Booked successfully."));
        b.display();
    }

    private void doReturn() {
        String id = ih.readNonEmpty("Booking ID to return: ");
        Booking b = service.returnVehicle(id);
        System.out.println(ConsoleColors.ok("Returned successfully."));
        b.display();
    }

    private void showBookings() {
        BookingHistory history = service.getBookingHistory();
        List<Booking> bookings = isAdmin() ? history.allBookings() : history.forUser(currentUser.getUsername());
        if (bookings.isEmpty()) System.out.println(ConsoleColors.warn("No bookings found."));
        else bookings.forEach(Booking::display);
    }

    private void showRented() {
        List<Vehicle> rented = service.listRented();
        if (rented.isEmpty()) System.out.println(ConsoleColors.warn("No vehicles are currently rented."));
        else rented.forEach(Vehicle::display);
    }

    private void manageProfile() {
        ProfileManager pm = service.getProfileManager();
        System.out.println("\n--- Profile Management ---");
        System.out.println("1) Change Password");
        if (isAdmin()) System.out.println("2) Reset User Password");

        int choice = ih.readInt("Choose: ");
        switch (choice) {
            case 1 -> {
                String newPass = ih.readNonEmpty("Enter new password: ");
                pm.updatePassword(currentUser.getUsername(), newPass);
                System.out.println(ConsoleColors.ok("Password updated."));
            }
            case 2 -> {
                if (!isAdmin()) break;
                String user = ih.readNonEmpty("Enter username to reset: ");
                String newPass = ih.readNonEmpty("Enter new password: ");
                pm.resetPassword(user, newPass);
                System.out.println(ConsoleColors.ok("Password reset for " + user));
            }
        }
    }

    private void addVehicle() {
        String type = ih.readNonEmpty("Type (Car/Bike/Van): ");
        String id = ih.readNonEmpty("ID: ");
        String brand = ih.readNonEmpty("Brand: ");
        String model = ih.readNonEmpty("Model: ");
        int cap = ih.readInt("Capacity: ");
        double rate = ih.readDouble("Daily Rate: ");
        Vehicle v = service.addVehicle(type, id, brand, model, cap, rate);
        System.out.println(ConsoleColors.ok("Added " + v.type() + " " + v.getId()));
    }

    private void updateVehicle() {
        String id = ih.readNonEmpty("Vehicle ID to update: ");
        String brand = ih.readNonEmpty("New Brand: ");
        String model = ih.readNonEmpty("New Model: ");
        int cap = ih.readInt("New Capacity: ");
        double rate = ih.readDouble("New Daily Rate: ");
        service.updateVehicle(id, brand, model, cap, rate);
        System.out.println(ConsoleColors.ok("Updated successfully."));
    }

    private void deleteVehicle() {
        String id = ih.readNonEmpty("Vehicle ID to delete: ");
        service.deleteVehicle(id);
        System.out.println(ConsoleColors.ok("Deleted successfully."));
    }

    private void reports() {
        System.out.println("\n--- Reports ---");
        System.out.printf("Total Revenue (returned bookings): Ksh %.2f\n", service.totalRevenue());

        var counts = service.rentalCounts();
        if (counts.isEmpty()) System.out.println("No bookings yet.");
        else {
            String topId = null; long top = 0;
            for (var e : counts.entrySet()) {
                if (e.getValue() > top) { top = e.getValue(); topId = e.getKey(); }
            }
            System.out.println("Most Rented Vehicle ID: " + topId + " with " + top + " bookings");
        }

        var overdue = service.overdueList();
        if (overdue.isEmpty()) System.out.println("No overdue bookings.");
        else {
            System.out.println("Overdue Bookings:");
            overdue.forEach(Booking::display);
        }
    }

    private void statsDashboard() {
        StatisticsDashboard stats = service.getStatisticsDashboard();
        System.out.println("\n--- Statistics Dashboard ---");
        System.out.println("Most Active Customer: " + stats.mostActiveCustomer());
        System.out.println("Vehicle Utilization Rate: " + stats.vehicleUtilization() + "%");
        System.out.printf("Total Revenue: Ksh %.2f\n", stats.totalRevenue());
    }
}
