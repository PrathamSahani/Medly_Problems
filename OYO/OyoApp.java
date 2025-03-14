import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OyoApp {
    // Data stores for users, rooms, and bookings
    public static List<User> users = new ArrayList<>();
    public static List<Room> rooms = new ArrayList<>();
    public static List<Booking> bookings = new ArrayList<>();

    // Currently logged in user
    public static User currentUser = null;
    
    // Scanner for input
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
        if(getUserByUsername(username) != null) {
            System.out.println("Username already exists.");
            return;
        }
        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();
        while (!email.matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$")) {
            System.out.print("Invalid email. Enter again: ");
            email = scanner.nextLine().trim();
        }        
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine().trim();
        while (!phone.matches("^\\d{10}$")) {
            System.out.print("Invalid phone number. Enter again (10 digits): ");
            phone = scanner.nextLine().trim();
        }        
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        while (password.length() < 6) {
            System.out.print("Password must be at least 6 characters. Enter again: ");
            password = scanner.nextLine().trim();
        }        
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
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            System.out.println("Login successful.\n");
            userMenu();
        } else {
            System.out.println("Invalid credentials.");
        }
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
        System.out.print("Do you want to edit your profile? (yes/no): ");
        String editResponse = scanner.nextLine().trim().toLowerCase();
        if (editResponse.equals("yes")) {
            // Allow editing details
            System.out.print("Enter new email (or press enter to skip): ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) {
                currentUser.setEmail(email);
            }
            System.out.print("Enter new phone number (or press enter to skip): ");
            String phone = scanner.nextLine().trim();
            if (!phone.isEmpty()) {
                currentUser.setPhone(phone);
            }
            System.out.print("Enter new password (or press enter to skip): ");
            String password = scanner.nextLine().trim();
            if (!password.isEmpty()) {
                currentUser.setPassword(password);
            }
            System.out.println("Profile updated successfully.");
        } else {
            System.out.print("Do you want to delete your profile? (yes/no): ");
            String deleteResponse = scanner.nextLine().trim().toLowerCase();
            if (deleteResponse.equals("yes")) {
                // Cancel bookings for rooms owned by the deleted user
                List<Booking> toRemoveBookings = new ArrayList<>();
                for (Booking b : bookings) {
                    if (b.getUsername().equals(currentUser.getUsername())) {
                        // Find the room associated with the booking
                        Room room = getRoomById(b.getRoomId());
                        if (room != null) {
                            switch (b.getRoomType()) {
                                case "single":
                                    room.incrementSingle();
                                    break;
                                case "double":
                                    room.incrementDouble();
                                    break;
                                case "triple":
                                    room.incrementTriple();
                                    break;
                            }
                        }
                        toRemoveBookings.add(b);
                    }
                }
                bookings.removeAll(toRemoveBookings);
    
                // Also remove rooms created by this user
                rooms.removeIf(r -> r.getOwnerUsername().equals(currentUser.getUsername()));
    
                // Finally, remove the user
                users.remove(currentUser);
    
                System.out.println("Profile deleted successfully.");
                currentUser = null;
            }
        }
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
                if (countSingle + countDouble + countTriple != totalRooms) {
                    System.out.println("Sum of room types must equal total number of rooms. Try again.");
                    continue;
                }
                break;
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
        System.out.print("Do you want to confirm all details? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("yes")) {
            Room room = new Room(currentUser.getUsername(), currentUser.getEmail(), currentUser.getPhone(), location, totalRooms,
                    countSingle, countDouble, countTriple, rentSingle, rentDouble, rentTriple);
            rooms.add(room);
            System.out.println("Room created successfully with Room ID: " + room.getId());
        } else {
            System.out.println("Room creation cancelled.");
        }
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
        // display room details and owner info
        System.out.println("\nRoom Details:");
        System.out.println(selectedRoom);
        boolean alreadyBooked = false;
        for (Booking b : bookings) {
            if (b.getRoomId() == selectedRoom.getId() && b.getUsername().equals(currentUser.getUsername())) {
                alreadyBooked = true;
                break;
            }
        }
        if (alreadyBooked) {
            System.out.print("You have already booked this room. Do you want to give us a rating? (yes/no): ");
            String ratingResp = scanner.nextLine().trim().toLowerCase();
            if (ratingResp.equals("yes")) {
                System.out.print("Enter your rating (1 to 5): ");
                double rating = scanner.nextDouble();
                selectedRoom.setRating(rating);
            }
            return;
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
        System.out.print("Confirm all bookings? (yes/no): ");
        String confirmBooking = scanner.nextLine().trim().toLowerCase();
        if (confirmBooking.equals("yes")) {
            System.out.println("Room booking(s) confirmed successfully.");
        } else {
            System.out.println("Booking cancelled. Reverting any changes...");
            // For simplicity, we revert by removing any booking for this room by the user made in this session.
            List<Booking> toRemove = new ArrayList<>();
            for (Booking b : bookings) {
                if (b.getRoomId() == selectedRoom.getId() && b.getUsername().equals(currentUser.getUsername())) {
                    // Revert availability changes based on type
                    switch (b.getRoomType()) {
                        case "single":
                            selectedRoom.incrementSingle();
                            break;
                        case "double":
                            selectedRoom.incrementDouble();
                            break;
                        case "triple":
                            selectedRoom.incrementTriple();
                            break;
                    }
                    toRemove.add(b);
                }
            }
            bookings.removeAll(toRemove);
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
        System.out.print("Do you want to cancel the booking? (yes/no): ");
        String cancelResponse = scanner.nextLine().trim().toLowerCase();
        if (cancelResponse.equals("yes")) {
            // Revert availability
            Room room = getRoomById(selectedBooking.getRoomId());
            if (room != null) {
                switch (selectedBooking.getRoomType()) {
                    case "single":
                        room.incrementSingle();
                        break;
                    case "double":
                        room.incrementDouble();
                        break;
                    case "triple":
                        room.incrementTriple();
                        break;
                }
            }
            bookings.remove(selectedBooking);
            System.out.println("Booking cancelled successfully.");
        }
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
    public double rating; // Store the rating for the room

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
    // Method to set rating for the room
    public void setRating(double rating) {
        if (rating >= 1 && rating <= 5) {
            this.rating = rating;
        } else {
            System.out.println("Invalid rating. Please provide a rating between 1 and 5.");
        }
    }
     // Method to get the rating of the room
     public double getRating() {
        return rating;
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
    public void decrementSingle() {
        if (availableSingle > 0)
            availableSingle--;
    }
    public void decrementDouble() {
        if (availableDouble > 0)
            availableDouble--;
    }
    public void decrementTriple() {
        if (availableTriple > 0)
            availableTriple--;
    }
    public void incrementSingle() {
        availableSingle++;
    }
    public void incrementDouble() {
        availableDouble++;
    }
    public void incrementTriple() {
        availableTriple++;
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
