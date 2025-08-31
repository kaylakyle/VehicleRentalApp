abstract class Vehicle {
    private String id;
    private String brand;
    private String model;
    private int capacity;
    private double dailyRate;
    private boolean available = true;

    public Vehicle(String id, String brand, String model, int capacity, double dailyRate) {
        this.id = id; this.brand = brand; this.model = model; this.capacity = capacity; this.dailyRate = dailyRate;
    }

    public String getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getCapacity() { return capacity; }
    public double getDailyRate() { return dailyRate; }
    public boolean isAvailable() { return available; }

    public void setBrand(String brand) { this.brand = brand; }
    public void setModel(String model) { this.model = model; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public void setAvailable(boolean available) { this.available = available; }

    public String type(){ return getClass().getSimpleName(); }

    public void display() {
        System.out.printf("%s | %s %s | Cap:%d | Rate:Ksh %.2f | %s\n",
                id, brand, model, capacity, dailyRate, available? ConsoleColors.ok("Available"): ConsoleColors.warn("Rented"));
    }

    public String toCsv(){
        return String.join(",",
                type(), id, brand, model, String.valueOf(capacity), String.valueOf(dailyRate), String.valueOf(available));
    }

    public static Vehicle fromCsv(String line){
        String[] p = line.split(",");
        if(p.length < 7) return null;
        String t=p[0]; String id=p[1]; String brand=p[2]; String model=p[3];
        int cap=Integer.parseInt(p[4]); double rate=Double.parseDouble(p[5]); boolean avail=Boolean.parseBoolean(p[6]);
        Vehicle v;
        switch (t){
            case "Car" -> v = new Car(id,brand,model,cap,rate);
            case "Bike" -> v = new Bike(id,brand,model,cap,rate);
            case "Van" -> v = new Van(id,brand,model,cap,rate);
            default -> v = null;
        }
        if(v!=null) v.setAvailable(avail);
        return v;
    }
}
