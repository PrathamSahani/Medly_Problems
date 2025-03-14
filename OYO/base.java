import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OyoApp {
    // Data stores for users, rooms, and bookings
    public static List<User> users = new ArrayList<>();
    public static List<Room> rooms = new ArrayList<>();
    public static List<Booking> bookings = new ArrayList<>();
    public static User currentUser = null;
    public static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        while (true) {
            // Main menu for Login, Registration, Exit
            System.out.println("Welcome to OYO App");
            System.out.println("1. Login");
            System.out.println("2. Registration");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleRegistration();
                    break;
                case "3":
                    System.out.println("Exiting application. Goodbye!");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please select again.");
            }
        }
    }
    
    // Handle user registration
    public static void handleRegistration() {
        System.out.println("\n-- Registration --");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
       
        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();
      
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine().trim();
        
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
            
        User newUser = new User(username, email, phone, password);
        users.add(newUser);
        System.out.println("Registration successful.");
    }
    
    // Handle user login
    public static void handleLogin() {
        System.out.println("\n-- Login --");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        
        User user = getUserByUsername(username);
            System.out.println("Login successful.\n");
            userMenu();
            }
    
    // User menu after login
    public static void userMenu() {
        while (currentUser != null) {
            System.out.println("\n-- User Menu --");
            System.out.println("1. View Profile");
            System.out.println("2. Create Room");
            System.out.println("3. Available Room");
            System.out.println("4. Your Book Room");
            System.out.println("5. Logout");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleViewProfile();
                    break;
                case "2":
                    handleCreateRoom();
                    break;
                case "3":
                    handleAvailableRoom();
                    break;
                case "4":
                    handleYourBookedRooms();
                    break;
                case "5":
                    System.out.println("Logging out...");
                    currentUser = null;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }
    // View Profile functionality
    public static void handleViewProfile() {
        System.out.println("\n-- View Profile --");
        System.out.println(currentUser);
      }
    // Create Room functionality
    public static void handleCreateRoom() {
        System.out.println("\n-- Create Room --");
        System.out.print("Do you have a room that you want to give in rent? (yes/no): ");
        String hasRoom = scanner.nextLine().trim().toLowerCase();
        if (!hasRoom.equals("yes")) {
            return;
        }
        System.out.print("Enter room location: ");
        String location = scanner.nextLine().trim();
        int totalRooms = 0;
        while (true) {
            try {
                System.out.print("How many rooms do you have? ");
                totalRooms = Integer.parseInt(scanner.nextLine().trim());
                if (totalRooms <= 0) {
                    System.out.println("Number must be positive.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
        int countSingle = 0, countDouble = 0, countTriple = 0;
        while (true) {
            try {
                System.out.print("How many single bed rooms? ");
                countSingle = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("How many double bed rooms? ");
                countDouble = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("How many triple bed rooms? ");
                countTriple = Integer.parseInt(scanner.nextLine().trim());
               
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter valid integers.");
            }
        }
        double rentSingle = 0, rentDouble = 0, rentTriple = 0;
        while (true) {
            try {
                System.out.print("Enter rent for single bed room: ");
                rentSingle = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Enter rent for double bed room: ");
                rentDouble = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Enter rent for triple bed room: ");
                rentTriple = Double.parseDouble(scanner.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter valid rent amounts.");
            }
        }
    
            Room room = new Room(currentUser.getUsername(), currentUser.getEmail(), currentUser.getPhone(), location, totalRooms,
                    countSingle, countDouble, countTriple, rentSingle, rentDouble, rentTriple);
            rooms.add(room);
            System.out.println("Room created successfully with Room ID: " + room.getId()); 
    }
    public static void handleAvailableRoom() {
        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }
        System.out.println("\n-- Available Rooms --");
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            System.out.println((i+1) + ". Room ID: " + room.getId() + " | Location: " + room.getLocation() +
                    " | Owner: " + room.getOwnerUsername());
        }
        int selectedIndex = -1;
        while (true) {
            try {
                System.out.print("Enter room number to view details: ");
                selectedIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (selectedIndex < 0 || selectedIndex >= rooms.size()) {
                    System.out.println("Invalid room number. Try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
        Room selectedRoom = rooms.get(selectedIndex);
        System.out.println("\nRoom Details:");
        System.out.println(selectedRoom);
        boolean alreadyBooked = false;
        for (Booking b : bookings) {
            if (b.getRoomId() == selectedRoom.getId() && b.getUsername().equals(currentUser.getUsername())) {
                alreadyBooked = true;
                break;
            }
        }
        System.out.print("Do you want to book a room? (yes/no): ");
        String bookResponse = scanner.nextLine().trim().toLowerCase();
        if (!bookResponse.equals("yes")) {
            return;
        }
        boolean bookingProcess = true;
        while (bookingProcess) {
            System.out.print("Which room type do you want to book? (single/double/triple): ");
            String roomType = scanner.nextLine().trim().toLowerCase();
            boolean validType = false;
            if (roomType.equals("single") && selectedRoom.getAvailableSingle() > 0) {
                validType = true;
                selectedRoom.decrementSingle();
                bookings.add(new Booking(currentUser.getUsername(), selectedRoom.getId(), "single"));
                System.out.println("Single bed room booked successfully.");
            } else if (roomType.equals("double") && selectedRoom.getAvailableDouble() > 0) {
                validType = true;
                selectedRoom.decrementDouble();
                bookings.add(new Booking(currentUser.getUsername(), selectedRoom.getId(), "double"));
                System.out.println("Double bed room booked successfully.");
            } else if (roomType.equals("triple") && selectedRoom.getAvailableTriple() > 0) {
                validType = true;
                selectedRoom.decrementTriple();
                bookings.add(new Booking(currentUser.getUsername(), selectedRoom.getId(), "triple"));
                System.out.println("Triple bed room booked successfully.");
            } else {
                System.out.println("The requested room type is not available, please choose a valid room type.");
            }
            System.out.print("Do you want to book more room? (yes/no): ");
            String more = scanner.nextLine().trim().toLowerCase();
            if (!more.equals("yes")) {
                bookingProcess = false;
            }
        }
    
            System.out.println("Room booking(s) confirmed successfully.");
        }
    }
    public static void handleYourBookedRooms() {
        System.out.println("\n-- Your Booked Rooms --");
        List<Booking> userBookings = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUsername().equals(currentUser.getUsername())) {
                userBookings.add(b);
            }
        }
        if (userBookings.isEmpty()) {
            System.out.println("You have no bookings.");
            return;
        }
        for (int i = 0; i < userBookings.size(); i++) {
            Booking b = userBookings.get(i);
            System.out.println((i+1) + ". Booking ID: " + b.getBookingId() + " | Room ID: " + b.getRoomId() + " | Type: " + b.getRoomType());
        }
        int selectedIndex = -1;
        while (true) {
            try {
                System.out.print("Enter booking number to view details: ");
                selectedIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (selectedIndex < 0 || selectedIndex >= userBookings.size()) {
                    System.out.println("Invalid booking number. Try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
        Booking selectedBooking = userBookings.get(selectedIndex);
        System.out.println("Booking Details:");
        System.out.println(selectedBooking);
       
            Room room = getRoomById(selectedBooking.getRoomId());
           
          
        }
    public static User getUserByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username))
                return u;
        }
        return null;
    }
    public static Room getRoomById(int id) {
        for (Room r : rooms) {
            if (r.getId() == id)
                return r;
        }
        return null;
    }
class User {
    public String username;
    public String email;
    public String phone;
    public String password;
    
    public User(String username, String email, String phone, String password) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }
    public String getPassword() {
        return password;
    }
    public void setEmail(String email) {
        if (!email.isEmpty())
            this.email = email;
    }
    public void setPhone(String phone) {
        if (!phone.isEmpty())
            this.phone = phone;
    }
    public void setPassword(String password) {
        if (!password.isEmpty())
            this.password = password;
    }
    @Override
    public String toString() {
        return "Username: " + username + "\nEmail: " + email + "\nPhone: " + phone;
    }
}
class Room {
    public static int idCounter = 1;
    public int id;
    public String ownerUsername;
    public String ownerEmail;
    public String ownerPhone;
    public String location;
    public int totalRooms;
    public int availableSingle;
    public int availableDouble;
    public int availableTriple;
    public double rentSingle;
    public double rentDouble;
    public double rentTriple;

    public Room(String ownerUsername, String ownerEmail, String ownerPhone, String location, int totalRooms,
                int countSingle, int countDouble, int countTriple, double rentSingle, double rentDouble, double rentTriple) {
        this.id = idCounter++;
        this.ownerUsername = ownerUsername;
        this.ownerEmail = ownerEmail;
        this.ownerPhone = ownerPhone;
        this.location = location;
        this.totalRooms = totalRooms;
        this.availableSingle = countSingle;
        this.availableDouble = countDouble;
        this.availableTriple = countTriple;
        this.rentSingle = rentSingle;
        this.rentDouble = rentDouble;
        this.rentTriple = rentTriple;
        this.rating =0;
    }
    public int getId() {
        return id;
    }
    public String getOwnerUsername() {
        return ownerUsername;
    }
    public String getOwnerEmail() {
        return ownerEmail;
    }
    public String getOwnerPhone() {
        return ownerPhone;
    }
    public String getLocation() {
        return location;
    }
    public int getTotalRooms() {
        return totalRooms;
    }
    public int getAvailableSingle() {
        return availableSingle;
    }
    public int getAvailableDouble() {
        return availableDouble;
    }
    public int getAvailableTriple() {
        return availableTriple;
    }
    public double getRentSingle() {
        return rentSingle;
    }
    public double getRentDouble() {
        return rentDouble;
    }
    public double getRentTriple() {
        return rentTriple;
    }
    
    @Override
    public String toString() {
        String info = "Room ID: " + id + "\nLocation: " + location + "\nTotal Rooms: " + totalRooms + "\nRating: " + rating +
                "\nOwner: " + ownerUsername + " | Email: " + ownerEmail + " | Phone: " + ownerPhone + "\n";
        info += "Available Rooms by Type:\nSingle: " + availableSingle + " (Rent: " + rentSingle + ")\n" +
                "Double: " + availableDouble + " (Rent: " + rentDouble + ")\n" +
                "Triple: " + availableTriple + " (Rent: " + rentTriple + ")";
        return info;
    }
}
class Booking {
    public static int bookingCounter = 1;
    public int bookingId;
    public String username;
    public int roomId;
    public String roomType; // single, double, triple
    
    public Booking(String username, int roomId, String roomType) {
        this.bookingId = bookingCounter++;
        this.username = username;
        this.roomId = roomId;
        this.roomType = roomType;
    }
   
    public int getBookingId() {
        return bookingId;
    }    
    public String getUsername() {
        return username;
    }
    public int getRoomId() {
        return roomId;
    }
    public String getRoomType() {
        return roomType;
    }
    @Override
    public String toString() {
        return "Booking ID: " + bookingId + "\nUsername: " + username + "\nRoom ID: " + roomId +
                "\nRoom Type: " + roomType;
    }
}
