public class MiniTestSuite {
    public static void main(String[] args) {
        FileStore store = new FileStore();
        RentalService svc = new RentalService(store);

        // Register temporary user
        String u = "tester" + System.currentTimeMillis();
        svc.register(u, "pass", Role.CUSTOMER);

        // Book first available vehicle
        Vehicle any = svc.listAvailable("").stream().findFirst().orElseThrow();
        Booking b = svc.book(u, any.getId(), 2);
        assert !any.isAvailable() : "Vehicle should not be available after booking";

        // Return the vehicle
        svc.returnVehicle(b.getBookingId());
        assert svc.totalRevenue() >= b.getTotalCost() : "Revenue should include returned booking";

        System.out.println(ConsoleColors.ok("Mini tests passed."));
    }
}
