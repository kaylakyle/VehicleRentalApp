#  VehicleRentalApp  

> A **Java console-based Vehicle Rental Management System** with Admin & Customer roles, full booking workflow, and persistent data storage.  
Runs directly in your terminal — **no external dependencies required**.  

---

##  Features  

###  User Management  
- Register as **Admin** or **Customer**  
- Secure Login / Logout with username & password  
- Account lock after 3 failed attempts (Admin can reset)  
- **Admins**: manage vehicles, generate reports, view all bookings  
- **Customers**: browse, book, and manage their rentals  

---

###  Vehicle Management (Admin)  
- Add new vehicles (Car / Bike / Van)  
- **Update details**: brand, model, daily rate, capacity, availability  
- Delete vehicles (prevents deletion if currently rented)  
- Auto-sync availability with bookings  

 -Each Vehicle includes:  
`ID, Brand, Model, Capacity, Daily Rate, Availability`  

---

###  Booking System  
- Browse **available vehicles by type**  
- Book vehicles for a chosen number of days  
- **Automatic cost calculation** (days × rate)  
- Return vehicles → instantly updates availability  
- Track **overdue rentals**  
- Record **payments** with bookings  

---

###  Reports & Dashboards (Admin)  
- **Revenue Report** → total revenue from completed bookings  
- **Most Rented Vehicle** tracker  
- **Overdue List** → active late rentals with penalties  
- **Statistics Dashboard** → overall bookings, revenue trends, and utilization rates  

---

###  Advanced Search  
- Search vehicles by:  
  - Brand / Model  
  - Price range  
  - Type (Car / Bike / Van)  
  - Availability  

---

###  Extra Modules  
- **Profile Management** → view and update user account details  
- **Booking History** → customers can view all their past and active bookings  
- **Overdue System** → auto-checks late returns and applies fines  
- **Data Persistence** → everything saved into CSV files for durability  

 Files used:  
- `vehicles.csv`  
- `users.csv`  
- `bookings.csv`  

-(Default admin account + sample vehicles auto-created if missing)  

---

##  Project Structure  

```bash
VehicleRentalApp/
├── VehicleRentalApp.java   # Main CLI interface
├── RentalService.java      # Core business logic
├── Vehicle.java            # Abstract base class
├── Car.java / Bike.java / Van.java
├── User.java
├── Booking.java
├── FileStore.java          # CSV persistence layer
├── InputHelper.java        # Safe console input
├── ConsoleColors.java      # Terminal color formatting
├── Role.java               # Enum: ADMIN, CUSTOMER
├── ProfileManager.java     # Manage user profile info
├── BookingHistory.java     # Track past bookings
├── StatisticsDashboard.java# Reports & stats
├── OverdueSystem.java      # Overdue tracking & fines
├── MiniTestSuite.java      # Lightweight test utilities

## Core Classes
# Vehicle
Abstract base class (Car, Bike, Van)

Fields: id, brand, model, capacity, dailyRate, availability

Methods: display(), toCsv(), fromCsv()

## User

Fields: username, password, role, failedAttempts, locked

Methods: check(), lockAccount(), toCsv()

## Booking

Fields: bookingId, username, vehicleId, startDate, days, returnDate, totalCost, amountPaid

Methods: isActive(), isOverdue(), getBalance(), toCsv()

## RentalService

Orchestrates users, vehicles, and bookings

CRUD for vehicles

Handles booking, returns, revenue, overdue tracking, and search

## FileStore

Reads & writes data into CSV files (vehicles.csv, users.csv, bookings.csv)

### CLI Flow
Main Menu

- Register
- Login
- Exit

##Dashboard (Customer)
 Browse Vehicles
 Search Vehicles
 Book Vehicle
 Return Vehicle
 View My Bookings
 Profile Management

##Dashboard (Admin)
 Vehicle Management (Add / Update / Delete)
 View All Bookings
 View Currently Rented Vehicles
 Reports & Statistics Dashboard
 Overdue Rentals

###  How to Run

Ensure Java 17+ is installed.

Clone the repository:
git clone https://github.com/kaylakyle/VehicleRentalApp.git
cd VehicleRentalApp


cd VehicleRentalApp

## Compile all .java files:
javac *.java
## Run the application:
java VehicleRentalApp

## Future Roadmap
 GUI with JavaFX / Swing
 Payment & balance tracking (partial payments, invoices)
 Smarter search & filtering (multi-field)
 Analytics dashboard (graphs, charts)
 Late return fine calculator with configurable rates
 Export booking history & revenue reports (CSV / PDF)
 Unit testing with JUnit

 ## Notes
 CLI-only (no frameworks required)
 Data is stored locally in CSV files

### Default Admin Account:
username: admin
password: admin123

Minimal setup → just compile and run!
