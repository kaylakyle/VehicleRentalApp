import java.util.*;
import java.util.stream.Collectors;

public class StatisticsDashboard {
    private final List<Booking> bookings;
    private final List<Vehicle> vehicles;

    public StatisticsDashboard(List<Booking> bookings, List<Vehicle> vehicles) {
        this.bookings = bookings;
        this.vehicles = vehicles;
    }

    public String mostActiveCustomer() {
        Map<String, Long> counts = bookings.stream()
                .collect(Collectors.groupingBy(Booking::getUsername, Collectors.counting()));
        return counts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("N/A");
    }

    public double vehicleUtilization() {
        long rentedCount = bookings.stream().filter(b -> !b.isActive()).count();
        return vehicles.isEmpty() ? 0 : (rentedCount * 100.0 / vehicles.size());
    }

    public double totalRevenue() {
        return bookings.stream().filter(b -> !b.isActive()).mapToDouble(Booking::getTotalCost).sum();
    }
}
