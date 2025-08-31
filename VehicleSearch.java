import java.util.List;
import java.util.stream.Collectors;

public class VehicleSearch {
    private final List<Vehicle> vehicles;

    public VehicleSearch(List<Vehicle> vehicles){
        this.vehicles = vehicles;
    }

    public List<Vehicle> searchByBrand(String brand){
        return vehicles.stream()
                .filter(v -> v.getBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    public List<Vehicle> searchByModel(String model){
        return vehicles.stream()
                .filter(v -> v.getModel().equalsIgnoreCase(model))
                .collect(Collectors.toList());
    }

    public List<Vehicle> searchAvailable(){
        return vehicles.stream()
                .filter(Vehicle::isAvailable)
                .collect(Collectors.toList());
    }
}
