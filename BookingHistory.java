import java.util.List;
import java.util.stream.Collectors;

public class BookingHistory {
    private final List<Booking> bookings;

    public BookingHistory(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public List<Booking> forUser(String username) {
        return bookings.stream().filter(b -> b.getUsername().equals(username)).collect(Collectors.toList());
    }

    public List<Booking> allBookings() {
        return bookings;
    }
}
