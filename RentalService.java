
import java.time.*;
import java.util.*;

class RentalService {
    private final List<Vehicle> vehicles;
    private final List<Booking> bookings;
    private final Map<String,User> users;
    private final FileStore store;

    public RentalService(FileStore store){
        this.store = store;
        this.vehicles = new ArrayList<>(store.loadVehicles());
        this.bookings = new ArrayList<>(store.loadBookings());
        this.users = new HashMap<>(store.loadUsers());

        if(users.isEmpty()) { 
            users.put("admin", new User("admin","admin123", Role.ADMIN)); 
            store.saveUsers(users); 
        }
        if(vehicles.isEmpty()) { 
            vehicles.add(new Car("C001","Toyota","Noah",7,3500));
            vehicles.add(new Bike("B001","Honda","CBR",2,1000));
            vehicles.add(new Van("V001","Suzuki","Every",8,4000));
            store.saveVehicles(vehicles);
        }
        syncAvailability();
    }

    private void syncAvailability(){
        Set<String> rentedIds = new HashSet<>();
        for(Booking b: bookings){ 
            if(b.isActive()) rentedIds.add(b.getVehicleId()); 
        }
        for(Vehicle v: vehicles){ 
            v.setAvailable(!rentedIds.contains(v.getId())); 
        }
        store.saveVehicles(vehicles);
    }

    // User Management 
    public User register(String username, String password, Role role) {
        if(username == null || username.isBlank() || password == null || password.isBlank())
            throw new IllegalArgumentException("Username/password cannot be empty");
        if(users.containsKey(username)) throw new IllegalStateException("Username already exists");
        User u = new User(username,password,role);
        users.put(username,u); 
        store.saveUsers(users);
        return u;
    }

    public User login(String username, String password){
        User u = users.get(username);
        if(u == null) return null;

        if(u.isLocked()){
            System.out.println(" Account is locked. Contact admin to reset.");
            return null;
        }

        if(u.check(username,password)){
            u.resetFailedAttempts(); // successful login → reset counter
            store.saveUsers(users);
            return u;
        } else {
            u.incrementFailedAttempts();
            if(u.isLocked()){
                System.out.println(" Account locked after 3 failed attempts.");
            }
            store.saveUsers(users); // persist lock state
            return null;
        }
    }

    public Map<String, User> getUsers() {
        return users;
    }

    // Vehicle Management 
    public List<Vehicle> listAvailable(String typeFilter){
        List<Vehicle> out = new ArrayList<>();
        for(Vehicle v: vehicles){
            boolean typeOk = (typeFilter==null || typeFilter.isBlank()) || v.type().equalsIgnoreCase(typeFilter);
            if(typeOk && v.isAvailable()) out.add(v);
        }
        return out;
    }

    public List<Vehicle> listRented(){
        List<Vehicle> out = new ArrayList<>();
        Set<String> rented = new HashSet<>();
        for(Booking b: bookings){ if(b.isActive()) rented.add(b.getVehicleId()); }
        for(Vehicle v: vehicles){ if(rented.contains(v.getId())) out.add(v); }
        return out;
    }

    public Vehicle findVehicle(String id){ 
        for(Vehicle v: vehicles){ 
            if(v.getId().equalsIgnoreCase(id)) return v; 
        } 
        return null; 
    }

    public Vehicle addVehicle(String type, String id, String brand, String model, int cap, double rate){
        if(findVehicle(id) != null) throw new IllegalStateException("Vehicle ID already exists");
        Vehicle v = switch (type.toLowerCase()){
            case "car" -> new Car(id,brand,model,cap,rate);
            case "bike" -> new Bike(id,brand,model,cap,rate);
            case "van" -> new Van(id,brand,model,cap,rate);
            default -> throw new IllegalArgumentException("Unknown type: "+type);
        };
        vehicles.add(v); 
        store.saveVehicles(vehicles); 
        return v;
    }

    public void updateVehicle(String id, String brand, String model, int cap, double rate){
        Vehicle v = findVehicle(id); 
        if(v == null) throw new NoSuchElementException("Vehicle not found");
        v.setBrand(brand); v.setModel(model); v.setCapacity(cap); v.setDailyRate(rate); 
        store.saveVehicles(vehicles);
    }

    public void deleteVehicle(String id){
        Vehicle v = findVehicle(id); 
        if(v == null) throw new NoSuchElementException("Vehicle not found");
        if(!v.isAvailable()) throw new IllegalStateException("Cannot delete a rented vehicle");
        vehicles.remove(v); 
        store.saveVehicles(vehicles);
    }

    // Booking Management 
    public Booking book(String username, String vehicleId, int days){
        if(days <= 0) throw new IllegalArgumentException("Duration must be positive");
        Vehicle v = findVehicle(vehicleId); 
        if(v == null) throw new NoSuchElementException("Vehicle not found");
        if(!v.isAvailable()) throw new IllegalStateException("Vehicle is not available");

        String id = "B" + (bookings.size()+1);
        Booking b = new Booking(id, username, vehicleId, LocalDate.now(), days, v.getDailyRate());
        bookings.add(b); 
        v.setAvailable(false);
        store.saveBookings(bookings); 
        store.saveVehicles(vehicles);
        return b;
    }

    public Booking returnVehicle(String bookingId){
        for(Booking b: bookings){
            if(b.getBookingId().equalsIgnoreCase(bookingId) && b.isActive()){
                b.setReturnDate(LocalDate.now());
                Vehicle v = findVehicle(b.getVehicleId()); 
                if(v != null) v.setAvailable(true);
                store.saveBookings(bookings); 
                store.saveVehicles(vehicles);
                return b;
            }
        }
        throw new NoSuchElementException("Active booking not found");
    }

    public List<Booking> listBookings(){ return new ArrayList<>(bookings); }

    public double totalRevenue(){ 
        double sum = 0; 
        for(Booking b: bookings){ 
            if(!b.isActive()) sum += b.getTotalCost(); 
        } 
        return sum; 
    }

    public Map<String,Long> rentalCounts(){
        Map<String,Long> map = new HashMap<>();
        for(Booking b: bookings){ 
            map.put(b.getVehicleId(), map.getOrDefault(b.getVehicleId(),0L)+1); 
        }
        return map;
    }

    public List<Booking> overdueList(){ 
        List<Booking> out = new ArrayList<>(); 
        LocalDate today = LocalDate.now(); 
        for(Booking b: bookings){ 
            if(b.isOverdue(today)) out.add(b);
        } 
        return out; 
    }

    // Vehicle Search 
    public List<Vehicle> searchVehicles(String keyword, boolean onlyAvailable) {
        List<Vehicle> results = new ArrayList<>();
        for (Vehicle v : vehicles) {
            boolean matches = v.getId().toLowerCase().contains(keyword.toLowerCase()) ||
                              v.getBrand().toLowerCase().contains(keyword.toLowerCase()) ||
                              v.getModel().toLowerCase().contains(keyword.toLowerCase());
            boolean availableOk = !onlyAvailable || v.isAvailable();
            if (matches && availableOk) {
                results.add(v);
            }
        }
        return new ArrayList<>(results);
    }

    // New Module Links 
    public ProfileManager getProfileManager() {
        return new ProfileManager(this);
    }

    public BookingHistory getBookingHistory() {
        return new BookingHistory(bookings);
    }

    public VehicleSearch getVehicleSearch() {
        return new VehicleSearch(vehicles);
    }

    public StatisticsDashboard getStatisticsDashboard() {
        return new StatisticsDashboard(bookings, vehicles);
    }

    public OverdueSystem getOverdueSystem() {
        return new OverdueSystem(bookings);
    }
}
