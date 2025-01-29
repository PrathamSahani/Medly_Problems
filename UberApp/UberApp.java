import java.util.*;

class Uber {

    static Scanner scanner = new Scanner(System.in);
    static Map<String, User> users = new HashMap<>();
    static Map<String, Driver> drivers = new HashMap<>();
    static List<Ride> rideHistory = new ArrayList<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("Welcome to Uber App!");
            System.out.println("1. Login\n2. Register\n3. Exit");
            System.out.print("Choose an Option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    System.out.println("Thank you for using Uber App. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    public static void login() {
        System.out.println("Are you a 1. User or 2. Driver?");
        int role = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter your Email ID:");
        String email = scanner.nextLine();

        System.out.println("Enter your Password:");
        String password = scanner.nextLine();

        if (role == 1) {
            User user = users.get(email);
            if (user != null && user.password.equals(password)) {
                userDashboard(user);
            } else {
                System.out.println("Invalid credentials.");
            }
        } else if (role == 2) {
            Driver driver = drivers.get(email);
            if (driver != null && driver.password.equals(password)) {
                driverDashboard(driver);
            } else {
                System.out.println("Invalid credentials.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public static void register() {
        System.out.println("Are you a 1. User or 2. Driver?");
        int role = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter your Name:");
        String name = scanner.nextLine();

        System.out.println("Enter your Phone Number:");
        String phone = scanner.nextLine();

        System.out.println("Enter your Email ID:");
        String email = scanner.nextLine();

        System.out.println("Enter your Password:");
        String password = scanner.nextLine();

        if (role == 1) {
            System.out.println("Enter your Current Location:");
            String location = scanner.nextLine();

            User user = new User(name, phone, email, location, password);
            users.put(email, user);
            System.out.println("User registered successfully!");
        } else if (role == 2) {
            System.out.println("Enter Vehicle Type (Bike/Taxi):");
            String vehicleType = scanner.nextLine();

            System.out.println("Enter Vehicle Number:");
            String vehicleNumber = scanner.nextLine();

            System.out.println("Enter License Number:");
            String licenseNumber = scanner.nextLine();

            System.out.println("Enter Location for Service:");
            String serviceLocation = scanner.nextLine();

            System.out.println("Enter Price for Service:");
            double price = scanner.nextDouble();
            scanner.nextLine();

            Driver driver = new Driver(name, phone, email, vehicleType, vehicleNumber, licenseNumber, serviceLocation, price, password);
            drivers.put(email, driver);
            System.out.println("Driver registered successfully!");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public static void userDashboard(User user) {
        while (true) {
            System.out.println("Welcome, " + user.name + "!");
            System.out.println("1. View Profile\n2. Book Riding\n3. All History\n4. Logout");
            System.out.print("Choose an Option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    user.viewProfile();
                    System.out.println("Do you want to edit your profile? (yes/no)");
                    if (scanner.nextLine().equalsIgnoreCase("yes")) {
                        user.editProfile(scanner);
                    }
                    break;
                case 2:
                    bookRide(user);
                    break;
                case 3:
                    viewRideHistory(user);
                    break;
                case 4:
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static void driverDashboard(Driver driver) {
        while (true) {
            System.out.println("Welcome, " + driver.name + "!");
            System.out.println("1. View Profile\n2. User Booking\n3. Logout");
            System.out.print("Choose an Option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    driver.viewProfile();
                    System.out.println("Do you want to edit your profile? (yes/no)");
                    if (scanner.nextLine().equalsIgnoreCase("yes")) {
                        driver.editProfile(scanner);
                    }
                    break;
                case 2:
                    manageBookings(driver);
                    break;
                case 3:
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static void bookRide(User user) {
        System.out.println("Which vehicle do you want to choose? (Bike/Taxi):");
        String vehicleType = scanner.nextLine();

        System.out.println("Enter your destination location:");
        String destination = scanner.nextLine();

        List<Driver> availableDrivers = new ArrayList<>();
        for (Driver driver : drivers.values()) {
            if (driver.vehicleType.equalsIgnoreCase(vehicleType) && driver.serviceLocation.equalsIgnoreCase(destination)) {
                availableDrivers.add(driver);
            }
        }

        if (availableDrivers.isEmpty()) {
            System.out.println("No drivers available for the selected location and vehicle type.");
            return;
        }

        System.out.println("Available Drivers:");
        for (int i = 0; i < availableDrivers.size(); i++) {
            System.out.println((i + 1) + ". " + availableDrivers.get(i).name + " - Price: " + availableDrivers.get(i).price);
        }

        System.out.println("Enter the number of the driver to book:");
        int driverIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (driverIndex >= 0 && driverIndex < availableDrivers.size()) {
            Driver selectedDriver = availableDrivers.get(driverIndex);
            System.out.println("Driver Details:");
            selectedDriver.viewProfile();

            System.out.println("Do you confirm to book this ride? (yes/no)");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                String rideId = UUID.randomUUID().toString().substring(0, 4);
                rideHistory.add(new Ride(rideId, user, selectedDriver, "Pending"));
                System.out.println("Ride booked successfully! Your ride ID is: " + rideId);
            } else {
                System.out.println("Ride booking canceled.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public static void viewRideHistory(User user) {
        System.out.println("Your Ride History:");
        List<Ride> userRides = new ArrayList<>();
    
        for (Ride ride : rideHistory) {
            if (ride.user.equals(user)) {
                userRides.add(ride);
            }
        }
    
        if (userRides.isEmpty()) {
            System.out.println("No rides found.");
            return;
        }
    
        for (int i = 0; i < userRides.size(); i++) {
            Ride ride = userRides.get(i);
            System.out.println((i + 1) + ". Ride ID: " + ride.rideId + " - Status: " + ride.status + 
                               (ride.status.equals("Completed") ? " - Driver Rating: " + ride.driver.rating : ""));
        }
    
        System.out.println("Enter the number of the ride to view details:");
        int rideIndex = scanner.nextInt() - 1;
        scanner.nextLine();
    
        if (rideIndex >= 0 && rideIndex < userRides.size()) {
            Ride selectedRide = userRides.get(rideIndex);
            selectedRide.viewDetails();
    
            if (selectedRide.status.equals("Completed") && !selectedRide.driver.getBookings().containsKey(selectedRide.rideId)) {
                System.out.println("Please rate the driver (1-5):");
                int rating = scanner.nextInt();
                scanner.nextLine();
    
                if (rating >= 1 && rating <= 5) {
                    selectedRide.driver.rating = Math.max(selectedRide.driver.rating, rating);
                    selectedRide.driver.getBookings().put(selectedRide.rideId, String.valueOf(rating));
                    System.out.println("Thank you for rating the driver! Your feedback has been recorded.");
                } else {
                    System.out.println("Invalid rating. Please provide a rating between 1 and 5.");
                }
            } else if (selectedRide.status.equals("Pending") || selectedRide.status.equals("Doing")) {
                System.out.println("Do you want to cancel this ride? (yes/no):");
                if (scanner.nextLine().equalsIgnoreCase("yes")) {
                    selectedRide.status = "Cancelled";
                    System.out.println("Ride cancelled successfully.");
                }
            } else if (selectedRide.status.equals("Cancelled")) {
                System.out.println("This ride is already cancelled and cannot be updated further.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
    
    public static void manageBookings(Driver driver) {
        List<Ride> driverRides = new ArrayList<>();
    
        for (Ride ride : rideHistory) {
            if (ride.driver.equals(driver)) {
                driverRides.add(ride);
            }
        }
    
        if (driverRides.isEmpty()) {
            System.out.println("No bookings to manage.");
            return;
        }
    
        System.out.println("Current bookings:");
        for (int i = 0; i < driverRides.size(); i++) {
            Ride ride = driverRides.get(i);
            System.out.println((i + 1) + ". Ride ID: " + ride.rideId + " - Status: " + ride.status +
                               (ride.driver.getBookings().containsKey(ride.rideId) ? 
                               " - User Rating: " + ride.driver.getBookings().get(ride.rideId) : ""));
        }
    
        System.out.print("Enter the number of the booking you want to manage: ");
        int bookingIndex = scanner.nextInt() - 1;
        scanner.nextLine();
    
        if (bookingIndex >= 0 && bookingIndex < driverRides.size()) {
            Ride selectedRide = driverRides.get(bookingIndex);
            System.out.println("Managing Ride ID: " + selectedRide.rideId);
            System.out.println("User Details: " + selectedRide.user.name + ", Phone: " + selectedRide.user.phone);
    
            if (selectedRide.status.equals("Completed") || selectedRide.status.equals("Cancelled")) {
                System.out.println("This ride is already marked as " + selectedRide.status + " and cannot be updated.");
            } else {
                System.out.print("Update status (doing/completed/cancel): ");
                String status = scanner.nextLine();
                if (status.equalsIgnoreCase("completed")) {
                    selectedRide.status = "Completed";
                    System.out.println("Ride marked as completed.");
                } else if (status.equalsIgnoreCase("doing")) {
                    selectedRide.status = "Doing";
                    System.out.println("Ride status updated to 'Doing'.");
                } else if (status.equalsIgnoreCase("cancel")) {
                    selectedRide.status = "Cancelled";
                    System.out.println("Ride marked as cancelled.");
                } else {
                    System.out.println("Invalid status update.");
                }
            }
        } else {
            System.out.println("Invalid selection.");
        }
    }
    
    

}

class User {
    String name, phone, email, location, password;
    private List<String> driverChats = new ArrayList<>();


    User(String name, String phone, String email, String location, String password) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.location = location;
        this.password = password;
    }
    public List<String> getDriverChats() {
        return driverChats;
    }

    void viewProfile() {
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Location: " + location);
    }

    void editProfile(Scanner scanner) {
        System.out.println("Enter new Name:");
        name = scanner.nextLine();
        System.out.println("Enter new Phone:");
        phone = scanner.nextLine();
        System.out.println("Enter new Location:");
        location = scanner.nextLine();
        System.out.println("Profile updated successfully.");
    }
}

class Driver {
    String name, phone, email, vehicleType, vehicleNumber, licenseNumber, serviceLocation, password;
    double price;
    int rating;
    private Map<String, String> bookings = new HashMap<>();
    private List<String> userChats = new ArrayList<>();

    Driver(String name, String phone, String email, String vehicleType, String vehicleNumber, String licenseNumber, String serviceLocation, double price, String password) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
        this.licenseNumber = licenseNumber;
        this.serviceLocation = serviceLocation;
        this.price = price;
        this.password = password;
        this.rating = 0;
    }
    public Map<String, String> getBookings() {
        return bookings;
    }

    public List<String> getUserChats() {
        return userChats;
    }

    void viewProfile() {
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Vehicle Type: " + vehicleType);
        System.out.println("Vehicle Number: " + vehicleNumber);
        System.out.println("License Number: " + licenseNumber);
        System.out.println("Service Location: " + serviceLocation);
        System.out.println("Price: " + price);
        System.out.println("Highest Rating: " + rating); // Display highest rating    
        }

    void editProfile(Scanner scanner) {
        System.out.println("Enter new Name:");
        name = scanner.nextLine();
        System.out.println("Enter new Phone:");
        phone = scanner.nextLine();
        System.out.println("Enter new Vehicle Type:");
        vehicleType = scanner.nextLine();
        System.out.println("Enter new Vehicle Number:");
        vehicleNumber = scanner.nextLine();
        System.out.println("Enter new License Number:");
        licenseNumber = scanner.nextLine();
        System.out.println("Enter new Service Location:");
        serviceLocation = scanner.nextLine();
        System.out.println("Enter new Price:");
        price = scanner.nextDouble();
        scanner.nextLine();
        System.out.println("Profile updated successfully.");
    }
}

class Ride {
    String rideId;
    User user;
    Driver driver;
    String status;

    Ride(String rideId, User user, Driver driver, String status) {
        this.rideId = rideId;
        this.user = user;
        this.driver = driver;
        this.status = status;
    }

    void viewDetails() {
        System.out.println("Ride ID: " + rideId);
        System.out.println("User: " + user.name);
        System.out.println("Driver: " + driver.name);
        System.out.println("Vehicle Type: " + driver.vehicleType);
        System.out.println("Price: " + driver.price);
        System.out.println("Status: " + status);
    }
}