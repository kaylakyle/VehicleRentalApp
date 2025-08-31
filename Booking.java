import java.time.*;

class Booking {
    private final String bookingId;
    private final String username;
    private final String vehicleId;
    private final LocalDate startDate;
    private final int days;
    private LocalDate returnDate;
    private final double totalCost;

    public Booking(String bookingId, String username, String vehicleId, LocalDate startDate, int days, double dailyRate){
        this.bookingId=bookingId; this.username=username; this.vehicleId=vehicleId; this.startDate=startDate; this.days=days; this.totalCost=days * dailyRate;
    }
    public String getBookingId(){ return bookingId; }
    public String getVehicleId(){ return vehicleId; }
    public String getUsername(){ return username; }
    public LocalDate getStartDate(){ return startDate; }
    public int getDays(){ return days; }
    public LocalDate getDueDate(){ return startDate.plusDays(days); }
    public LocalDate getReturnDate(){ return returnDate; }
    public void setReturnDate(LocalDate d){ this.returnDate=d; }
    public double getTotalCost(){ return totalCost; }
    public boolean isActive(){ return returnDate==null; }
    public boolean isOverdue(LocalDate today){ return isActive() && getDueDate().isBefore(today); }

    public void display(){
        System.out.printf("%s | User:%s | Veh:%s | %s -> %s | Cost: Ksh %.2f | %s\n",
                bookingId, username, vehicleId, startDate, getDueDate(), totalCost,
                (returnDate==null? ConsoleColors.warn("Active"): ConsoleColors.ok("Returned:"+returnDate)));
    }

    public String toCsv(){
        return String.join(",",
                bookingId, username, vehicleId, startDate.toString(), String.valueOf(days),
                (returnDate==null?"":returnDate.toString()), String.valueOf(totalCost));
    }
    public static Booking fromCsv(String line){
        String[] p=line.split(",");
        Booking b = new Booking(p[0],p[1],p[2], LocalDate.parse(p[3]), Integer.parseInt(p[4]), Double.parseDouble(p[6]) / Integer.parseInt(p[4]));
        if(p[5]!=null && !p[5].isEmpty()) b.setReturnDate(LocalDate.parse(p[5]));
        return b;
    }
}
