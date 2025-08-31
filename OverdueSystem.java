import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class OverdueSystem {
    private final List<Booking> bookings;

    public OverdueSystem(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public List<Booking> checkOverdue(LocalDate today) {
        return bookings.stream().filter(b -> b.isOverdue(today)).collect(Collectors.toList());
    }
}
