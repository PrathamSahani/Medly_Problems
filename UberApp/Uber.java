import java.util.*;

class Uber {
    static Scanner scanner = new Scanner(System.in);
    static UserManager userManager = new UserManager();
    static DriverManager driverManager = new DriverManager();
    static RideManager rideManager = new RideManager();

    public static void main(String[] args) {
        while (true) {
            System.out.println("Welcome to Uber App!");
            System.out.println("1. Login\n2. Register\n3. Exit");
            System.out.print("Choose an Option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    userManager.login(scanner);
                    break;
                case 2:
                    userManager.register(scanner);
                    break;
                case 3:
                    System.out.println("Thank you for using Uber App. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}

class InputValidator {
    public static boolean validateEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean validatePhoneNumber(String phone) {
        return phone != null && phone.matches("^\\d{10}$");
    }

    public static boolean validatePassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean validateLocation(String location) {
        return location != null && !location.isBlank();
    }

    public static boolean validateName(String name) {
        return name != null && name.length() >= 2;
    }

    public static boolean validateVehicleDetails(String vehicleType, String vehicleNumber, String licenseNumber) {
        return vehicleType != null && !vehicleType.isBlank() &&
               vehicleNumber != null && !vehicleNumber.isBlank() &&
               licenseNumber != null && !licenseNumber.isBlank();
    }
}


class UserManager {
    public Map<String, User> users = new HashMap<>();
    static Scanner scanner = new Scanner(System.in);
    static DriverManager driverManager = new DriverManager();
    static RideManager rideManager = new RideManager();

    public void login(Scanner scanner) {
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
            Driver driver = DriverManager.getDrivers().get(email);
            if (driver != null && driver.password.equals(password)) {
                driverDashboard(driver);
            } else {
                System.out.println("Invalid credentials.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public void register(Scanner scanner) {
        System.out.println("Are you a 1. User or 2. Driver?");
        int role = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter your Name:");
        String name = scanner.nextLine();
        if (!InputValidator.validateName(name)) {
            System.out.println("Invalid name. Registration failed.");
            return;
        }

        System.out.println("Enter your Phone Number:");
        String phone = scanner.nextLine();
        if (!InputValidator.validatePhoneNumber(phone)) {
            System.out.println("Invalid phone number. Registration failed.");
            return;
        }

        System.out.println("Enter your Email ID:");
        String email = scanner.nextLine();
        if (!InputValidator.validateEmail(email)) {
            System.out.println("Invalid email. Registration failed.");
            return;
        }    

        System.out.println("Enter your Password:");
        String password = scanner.nextLine();
        if (!InputValidator.validatePassword(password)) {
            System.out.println("Password must be at least 6 characters. Registration failed.");
            return;
        }

        if (role == 1) {
            System.out.println("Enter your Current Location:");
            String location = scanner.nextLine();
            if (!InputValidator.validateLocation(location)) {
                System.out.println("Invalid location. Registration failed.");
                return;
            }
            User user = new User(name, phone, email, location, password);
            users.put(email, user);
            System.out.println("User registered successfully!");
        } else if (role == 2) {
            DriverManager.registerDriver(scanner, name, phone, email, password);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    public void userDashboard(User user) {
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
                    rideManager.bookRide(user, scanner);
                    break;
                case 3:
                    rideManager.viewRideHistory(user);
                    break;
                case 4:
              logout();
                return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
    public void logout(){
        System.out.print("logout successfully!");
        return;
    }

    public void driverDashboard(Driver driver) {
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
                    rideManager.manageBookings(driver, scanner);
                    break;
                case 3:
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}

class DriverManager {
    public static Map<String, Driver> drivers = new HashMap<>();
    static Scanner scanner = new Scanner(System.in);
    static UserManager userManager = new UserManager();
    static RideManager rideManager = new RideManager();

    public static Map<String, Driver> getDrivers() {
        return drivers;
    }

    public static void registerDriver(Scanner scanner, String name, String phone, String email, String password) {
        System.out.println("Enter Vehicle Type (Bike/Taxi):");
        String vehicleType = scanner.nextLine();

        System.out.println("Enter Vehicle Number:");
        String vehicleNumber = scanner.nextLine();

        System.out.println("Enter License Number:");
        String licenseNumber = scanner.nextLine();

        System.out.println("Enter Location for Service:");
        String serviceLocation = scanner.nextLine();

        if (!InputValidator.validateVehicleDetails(vehicleType, vehicleNumber, licenseNumber)) {
            System.out.println("Invalid vehicle details. Registration failed.");
            return;
        }

        System.out.println("Enter Price for Service:");
        double price = scanner.nextDouble();
        scanner.nextLine();

        Driver driver = new Driver(name, phone, email, vehicleType, vehicleNumber, licenseNumber, serviceLocation, price, password);
        drivers.put(email, driver);
        System.out.println("Driver registered successfully!");
    }
}

class RideManager {
    public static List<Ride> rideHistory = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);
    static UserManager userManager = new UserManager();
    static DriverManager driverManager = new DriverManager();

    public void bookRide(User user, Scanner scanner) {
        System.out.println("Which vehicle do you want to choose? (Bike/Taxi):");
        String vehicleType = scanner.nextLine();

        System.out.println("Enter your destination location:");
        String destination = scanner.nextLine();

        List<Driver> availableDrivers = new ArrayList<>();
        for (Driver driver : DriverManager.getDrivers().values()) {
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
                Ride ride = new Ride(rideId, user, selectedDriver, "Pending");
                rideHistory.add(ride);
                selectedDriver.getBookings().put(rideId, "Pending");
                System.out.println("Ride booked successfully! Your ride ID is: " + rideId);
            } else {
                System.out.println("Ride booking canceled.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }


    public void viewRideHistory(User user) {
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
                    (ride.status.equals("Completed") ? 
                    (" - Driver Rating: " + (ride.driver.getBookings().containsKey(ride.rideId) 
                    ? ride.driver.getBookings().get(ride.rideId) : "Not Rated")) : ""));
        }
    
        System.out.println("Enter the number of the ride to view details:");
        int rideIndex = scanner.nextInt() - 1;
        scanner.nextLine();
    
        if (rideIndex >= 0 && rideIndex < userRides.size()) {
            Ride selectedRide = userRides.get(rideIndex);
            selectedRide.viewDetails();
            handleRideFeedback(selectedRide, scanner);
        } else {
            System.out.println("Invalid choice.");
        }
    }
    
    public void handleRideFeedback(Ride selectedRide, Scanner scanner) {
        // Check if the ride is completed and has not been rated yet
        if (selectedRide.status.equalsIgnoreCase("Completed") &&
            (!selectedRide.driver.getBookings().containsKey(selectedRide.rideId) || 
            !isNumeric(selectedRide.driver.getBookings().get(selectedRide.rideId)))) {
            
            System.out.println("Please rate the driver (1-5):");
            int rating = scanner.nextInt();
            scanner.nextLine();
    
            if (rating >= 1 && rating <= 5) {
                // Update the driver's average rating
                selectedRide.driver.rating = (selectedRide.driver.rating == 0)
                                             ? rating
                                             : (selectedRide.driver.rating + rating) / 2;
    
                // Mark the ride as rated
                selectedRide.driver.getBookings().put(selectedRide.rideId, String.valueOf(rating));
                System.out.println("Thank you for rating the driver! Your feedback has been recorded.");
            } else {
                System.out.println("Invalid rating. Please provide a rating between 1 and 5.");
            }
        } else if (selectedRide.status.equalsIgnoreCase("Pending") || selectedRide.status.equalsIgnoreCase("Doing")) {
            System.out.println("Do you want to cancel this ride? (yes/no):");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                selectedRide.status = "Cancelled";
                selectedRide.driver.getBookings().put(selectedRide.rideId, "Cancelled");
                System.out.println("Ride cancelled successfully.");
            }
        } else if (selectedRide.status.equalsIgnoreCase("Cancelled")) {
            System.out.println("This ride is already cancelled and cannot be updated further.");
        } else {
            System.out.println("Feedback for this ride has already been provided.");
        }
    }
    public boolean isNumeric(String str) {
        if (str == null) {
            return false;
        }
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    public void manageBookings(Driver driver, Scanner scanner) {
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
                updateRideStatus(selectedRide, status);
            }
        } else {
            System.out.println("Invalid selection.");
        }
    }

    public void updateRideStatus(Ride selectedRide, String status) {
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
}

class User {
    String name, phone, email, location, password;

    User(String name, String phone, String email, String location, String password) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.location = location;
        this.password = password;
    }

    void viewProfile() {
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Location: " + location);
    }

    void editProfile(Scanner scanner) {
        System.out.println("Enter new Name:");
        String newName = scanner.nextLine();
        if (InputValidator.validateName(newName)) {
            name = newName;
        } else {
            System.out.println("Invalid name. Keeping the current name.");
        }
    
        System.out.println("Enter new Phone:");
        String newPhone = scanner.nextLine();
        if (InputValidator.validatePhoneNumber(newPhone)) {
            phone = newPhone;
        } else {
            System.out.println("Invalid phone number. Keeping the current phone.");
        }
    
        System.out.println("Enter new Location:");
        String newLocation = scanner.nextLine();
        if (InputValidator.validateLocation(newLocation)) {
            location = newLocation;
        } else {
            System.out.println("Invalid location. Keeping the current location.");
        }
    
        System.out.println("Profile updated successfully.");
    }
    
}
class Driver {
    String name, phone, email, vehicleType, vehicleNumber, licenseNumber, serviceLocation, password;
    double price;
    int rating;
    public Map<String, String> bookings = new HashMap<>();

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

    void viewProfile() {
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Vehicle Type: " + vehicleType);
        System.out.println("Vehicle Number: " + vehicleNumber);
        System.out.println("License Number: " + licenseNumber);
        System.out.println("Service Location: " + serviceLocation);
        System.out.println("Price: " + price);
        System.out.println("Highest Rating: " + rating);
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
        if (!InputValidator.validateVehicleDetails(vehicleType, vehicleNumber, licenseNumber)) {
            System.out.println("Invalid vehicle details. Registration failed.");
            return;
        }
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
