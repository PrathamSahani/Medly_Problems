import java.util.*;

class User {
    String fullName;
    String phone;
    String email;
    String gender;
    String aadhaar;
    int age;
    String password;

    User(String fullName, String phone, String email, String gender, String aadhaar, int age, String password) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        this.aadhaar = aadhaar;
        this.age = age;
        this.password = password;
    }
}

class FIR {
    String firId;
    String type;
    String description;
    String dateTime;
    String location;
    String status;
    User user;

    FIR(String firId, String type, String description, String dateTime, String location, User user) {
        this.firId = firId;
        this.type = type;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.status = "Pending";
        this.user = user;
    }
}

class Chat {
    String firId;
    List<String> userMessages;
    List<String> policeMessages;

    Chat(String firId) {
        this.firId = firId;
        this.userMessages = new ArrayList<>();
        this.policeMessages = new ArrayList<>();
    }

    void addUserMessage(String message) {
        userMessages.add(message);
    }

    void addPoliceMessage(String message) {
        policeMessages.add(message);
    }

    void displayChat() {
        System.out.println("\nChat History:");
        for (int i = 0; i < Math.max(userMessages.size(), policeMessages.size()); i++) {
            if (i < userMessages.size()) {
                System.out.println("User: " + userMessages.get(i));
            }
            if (i < policeMessages.size()) {
                System.out.println("Police: " + policeMessages.get(i));
            }
        }
    }
}

public class PoliceFIRApp {
    static Map<String, User> users = new HashMap<>();
    static Map<String, FIR> firs = new HashMap<>();
    static Map<String, Chat> chats = new HashMap<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nWelcome to Police FIR System");
            System.out.println("1. User Registration");
            System.out.println("2. User Login");
            System.out.println("3. Police Login");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
    
            int choice = Integer.parseInt(scanner.nextLine());
    
            switch (choice) {
                case 1:
                    userRegistration();
                    break;
                case 2:
                    userLogin();
                    break;
                case 3:
                    policeLogin();
                    break;
                case 4:
                    System.out.println("Exiting... Thank you!");
                    System.exit(0);
                default:
                    System.out.println("Invalid Option! Please try again.");
            }
        }
    }

    static String generateFIRId() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder firId = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            firId.append(characters.charAt(random.nextInt(characters.length())));
        }
        return firId.toString();
    }

    static void userRegistration() {
        System.out.print("Enter Full Name: ");
        String fullName = scanner.nextLine();

        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();

        System.out.print("Enter Aadhaar: ");
        String aadhaar = scanner.nextLine();

        System.out.print("Enter Age: ");
        int age = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (users.containsKey(email)) {
            System.out.println("User already exists!");
        } else {
            users.put(email, new User(fullName, phone, email, gender, aadhaar, age, password));
            System.out.println("Registration Successful!");
        }
    }

    static void userLogin() {
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (users.containsKey(email) && users.get(email).password.equals(password)) {
            System.out.println("Login Successful!");
            userDashboard(users.get(email));
        } else {
            System.out.println("Invalid Email or Password!");
        }
    }

    static void userDashboard(User user) {
        while (true) {
            System.out.println("\nUser Dashboard:");
            System.out.println("1. File FIR");
            System.out.println("2. View All FIRs");
            System.out.println("3. Chat with Police");
            System.out.println("4. Logout");
            System.out.print("Choose an option: ");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    fileFIR(user);
                    break;
                case 2:
                    viewFIRs(user);
                    break;
                case 3:
                    chatWithPolice(user);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid Option!");
            }
        }
    }

    static void fileFIR(User user) {
        System.out.print("Enter Type (e.g., Theft, Assault, Missing Person, Other): ");
        String type = scanner.nextLine();

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter Date and Time (e.g., 2025-01-12 14:30): ");
        String dateTime = scanner.nextLine();

        System.out.print("Enter Location: ");
        String location = scanner.nextLine();

        String firId = generateFIRId();
        FIR fir = new FIR(firId, type, description, dateTime, location, user);
        firs.put(firId, fir);
        chats.put(firId, new Chat(firId));
        System.out.println("FIR Filed Successfully! Your FIR ID: " + firId);
    }

    static void viewFIRs(User user) {
        List<FIR> userFirs = new ArrayList<>();
        List<FIR> allFirs = new ArrayList<>(firs.values());
        firs.values().stream().filter(fir -> fir.user.equals(user)).forEach(fir -> userFirs.add(fir));
    
        System.out.println("\nYour FIRs:");
        for (int i = 0; i < allFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + allFirs.get(i).firId);
        }
    
        System.out.print("Enter FIR number to view details: ");
        int firNumber = Integer.parseInt(scanner.nextLine());
    
        if (firNumber >= 1 && firNumber <= userFirs.size()) {
            FIR fir = userFirs.get(firNumber - 1);
            System.out.println("\nFIR Details:");
            System.out.println("Type: " + fir.type);
            System.out.println("Description: " + fir.description);
            System.out.println("Date and Time: " + fir.dateTime);
            System.out.println("Location: " + fir.location);
            System.out.println("Status: " + fir.status);
        } else {
            System.out.println("Invalid FIR number!");
        }
    }
    

    static void chatWithPolice(User user) {
        System.out.println("\nYour FIRs:");
        List<FIR> userFirs = new ArrayList<>();
        List<FIR> allFirs = new ArrayList<>(firs.values());

        firs.values().stream().filter(fir -> fir.user.equals(user)).forEach(userFirs::add);

        for (int i = 0; i < allFirs.size(); i++) {
            System.out.println((i + 1) +  ". FIR ID: " + allFirs.get(i).firId);
        }

        System.out.print("Enter FIR number to chat: ");
        int firNumber = Integer.parseInt(scanner.nextLine());

        if (firNumber >= 1 && firNumber <= userFirs.size()) {
            FIR fir = userFirs.get(firNumber - 1);
            Chat chat = chats.get(fir.firId);
            chat.displayChat();

            while (true) {
                System.out.print(user.fullName + ": ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) break;
                chat.addUserMessage(message);
                // System.out.println("Police: We will get back to you.");
            }
        } else {
            System.out.println("Invalid FIR number!");
        }
    }

    static void policeLogin() {
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (username.equals("Police") && password.equals("Police")) {
            System.out.println("Police Login Successful!");
            policeDashboard();
        } else {
            System.out.println("Invalid Username or Password!");
        }
    }

    static void policeDashboard() {
        while (true) {
            System.out.println("\nPolice Dashboard:");
            System.out.println("1. View All FIRs");
            System.out.println("2. Chat with User");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    viewAllFIRs();
                    break;
                case 2:
                    chatWithUser();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid Option!");
            }
        }
    }

    static void viewAllFIRs() {
        List<FIR> allFirs = new ArrayList<>(firs.values());

        System.out.println("\nAll FIRs:");
        for (int i = 0; i < allFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + allFirs.get(i).firId);
        }

        System.out.print("Enter FIR number to view details: ");
        int firNumber = Integer.parseInt(scanner.nextLine());

        if (firNumber >= 1 && firNumber <= allFirs.size()) {
            FIR fir = allFirs.get(firNumber - 1);
            System.out.println("\nFIR Details:");
            System.out.println("Type: " + fir.type);
            System.out.println("Description: " + fir.description);
            System.out.println("Date and Time: " + fir.dateTime);
            System.out.println("Location: " + fir.location);
            System.out.println("Status: " + fir.status);
            System.out.println("User Details:");
            System.out.println("Name: " + fir.user.fullName);
            System.out.println("Phone: " + fir.user.phone);
            System.out.println("Email: " + fir.user.email);
            System.out.println("Gender: " + fir.user.gender);
            System.out.println("Aadhaar: " + fir.user.aadhaar);
            System.out.println("Age: " + fir.user.age);

            System.out.print("\nEnter new status (Pending, Under Investigation, Resolved): ");
            String newStatus = scanner.nextLine();

            fir.status = newStatus;
            System.out.println("FIR status updated successfully!");
        } else {
            System.out.println("Invalid FIR number!");
        }
    }

    static void chatWithUser() {
        System.out.println("\nUsers with Filed FIRs:");
        Map<Integer, User> userMap = new HashMap<>();
        int index = 1;
        for (FIR fir : firs.values()) {
            if (!userMap.containsValue(fir.user)) {
                userMap.put(index, fir.user);
                System.out.println(index + ". " + fir.user.fullName + " (" + fir.user.email + ")");
                index++;
            }
        }
    
        System.out.print("Enter user number to start chat: ");
        int userNumber = Integer.parseInt(scanner.nextLine());
    
        if (userMap.containsKey(userNumber)) {
            User user = userMap.get(userNumber);
            System.out.println("Chatting with " + user.fullName + " (" + user.email + "). Type 'exit' to end the chat.");
            String firId = getFirIdForUser(user);
            Chat chat = chats.get(firId);  // Corrected line
            chat.displayChat();  // Assuming the chat object has a method to display the chat
            while (true) {
                System.out.print("Police: ");
                String policeMessage = scanner.nextLine();
                if (policeMessage.equalsIgnoreCase("exit")) break;
    
                chat.addPoliceMessage(policeMessage);  // Assuming the chat object has a method to add police messages
                // System.out.println(user.fullName + ": Thank you for your message. I'll get back to you.");
            }
        } else {
            System.out.println("Invalid user number!");
        }
    }


    static String getFirIdForUser(User user) {
        for (FIR fir : firs.values()) {
            if (fir.user.equals(user)) {
                return fir.firId;
            }
        }
        return null;
    }
}
