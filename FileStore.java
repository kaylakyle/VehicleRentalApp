import java.io.*;
import java.util.*;

class FileStore {
    private final File vehiclesFile = new File("vehicles.csv");
    private final File usersFile    = new File("users.csv");
    private final File bookingsFile = new File("bookings.csv");

    public void saveVehicles(List<Vehicle> list) {
        try(PrintWriter pw = new PrintWriter(new FileWriter(vehiclesFile))){
            for(Vehicle v: list) pw.println(v.toCsv());
        } catch (IOException e){ System.out.println(ConsoleColors.err("[saveVehicles] "+e.getMessage())); }
    }
    public List<Vehicle> loadVehicles(){
        List<Vehicle> out = new ArrayList<>();
        if(!vehiclesFile.exists()) return out;
        try(BufferedReader br = new BufferedReader(new FileReader(vehiclesFile))){
            String line; while((line=br.readLine())!=null){ Vehicle v=Vehicle.fromCsv(line); if(v!=null) out.add(v); }
        } catch (IOException e){ System.out.println(ConsoleColors.err("[loadVehicles] "+e.getMessage())); }
        return out;
    }

    public void saveUsers(Map<String,User> map){
        try(PrintWriter pw = new PrintWriter(new FileWriter(usersFile))){
            for(User u: map.values()) pw.println(u.toCsv());
        } catch (IOException e){ System.out.println(ConsoleColors.err("[saveUsers] "+e.getMessage())); }
    }
    public Map<String,User> loadUsers(){
        Map<String,User> out = new HashMap<>();
        if(!usersFile.exists()) return out;
        try(BufferedReader br = new BufferedReader(new FileReader(usersFile))){
            String line; while((line=br.readLine())!=null){ User u=User.fromCsv(line); out.put(u.getUsername(), u); }
        } catch (IOException e){ System.out.println(ConsoleColors.err("[loadUsers] "+e.getMessage())); }
        return out;
    }

    public void saveBookings(List<Booking> list){
        try(PrintWriter pw = new PrintWriter(new FileWriter(bookingsFile))){
            for(Booking b: list) pw.println(b.toCsv());
        } catch (IOException e){ System.out.println(ConsoleColors.err("[saveBookings] "+e.getMessage())); }
    }
    public List<Booking> loadBookings(){
        List<Booking> out = new ArrayList<>();
        if(!bookingsFile.exists()) return out;
        try(BufferedReader br = new BufferedReader(new FileReader(bookingsFile))){
            String line; while((line=br.readLine())!=null){ out.add(Booking.fromCsv(line)); }
        } catch (IOException e){ System.out.println(ConsoleColors.err("[loadBookings] "+e.getMessage())); }
        return out;
    }
}
