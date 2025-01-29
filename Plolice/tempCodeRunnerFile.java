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
import java.util.*;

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
import java.util.*;

class FIRService {
    static Map<String, FIR> firs = new HashMap<>();
    static Map<String, Chat> chats = new HashMap<>();

    static String generateFIRId() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder firId = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            firId.append(characters.charAt(random.nextInt(characters.length())));
        }
        return firId.toString();
    }

    static void fileFIR(User user, String type, String description, String dateTime, String location) {
        String firId = generateFIRId();
        FIR fir = new FIR(firId, type, description, dateTime, location, user);
        firs.put(firId, fir);
        chats.put(firId, new Chat(firId));
        System.out.println("FIR Filed Successfully! Your FIR ID: " + firId);
    }

    static List<FIR> getUserFIRs(User user) {
        List<FIR> userFirs = new ArrayList<>();
        firs.values().forEach(fir -> {
            if (fir.user.equals(user)) {
                userFirs.add(fir);
            }
        });
        return userFirs;
    }

    static FIR getFIRById(String firId) {
        return firs.get(firId);
    }
}
import java.util.*;

class UserService {
    static Map<String, User> users = new HashMap<>();

    static boolean isUserExists(String email) {
        return users.containsKey(email);
    }

    static void registerUser(String fullName, String phone, String email, String gender, String aadhaar, int age, String password) {
        if (!isUserExists(email)) {
            users.put(email, new User(fullName, phone, email, gender, aadhaar, age, password));
            System.out.println("Registration Successful!");
        } else {
            System.out.println("User already exists!");
        }
    }

    static User loginUser(String email, String password) {
        User user = users.get(email);
        if (user != null && user.password.equals(password)) {
            return user;
        }
        return null;
    }
}
class PoliceService {
    static boolean authenticatePolice(String username, String password) {
        return "Police".equals(username) && "Police".equals(password);
    }
}
import java.util.*;

class DashboardService {
    static void showUserDashboard(User user) {
        while (true) {
            System.out.println("\nUser Dashboard:");
            System.out.println("1. File FIR");
            System.out.println("2. View All FIRs");
            System.out.println("3. Chat with Police");
            System.out.println("4. Logout");
            System.out.print("Choose an option: ");

            int choice = Integer.parseInt(new Scanner(System.in).nextLine());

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
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter Type (e.g., Theft, Assault, Missing Person, Other): ");
        String type = scanner.nextLine();

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter Date and Time (e.g., 2025-01-12 14:30): ");
        String dateTime = scanner.nextLine();

        System.out.print("Enter Location: ");
        String location = scanner.nextLine();

        FIRService.fileFIR(user, type, description, dateTime, location);
    }

    static void viewFIRs(User user) {
        List<FIR> userFirs = FIRService.getUserFIRs(user);

        System.out.println("\nYour FIRs:");
        for (int i = 0; i < userFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + userFirs.get(i).firId);
        }
    }

    static void chatWithPolice(User user) {
        List<FIR> userFirs = FIRService.getUserFIRs(user);
        Scanner scanner = new Scanner(System.in);

        System.out.println("\nYour FIRs:");
        for (int i = 0; i < userFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + userFirs.get(i).firId);
        }

        System.out.print("Enter FIR number to chat: ");
        int firNumber = Integer.parseInt(scanner.nextLine());

        if (firNumber >= 1 && firNumber <= userFirs.size()) {
            FIR fir = userFirs.get(firNumber - 1);
            Chat chat = FIRService.chats.get(fir.firId());
            chat.displayChat();
        } else {
            System.out.println("Invalid FIR number!");
        }
    }
}
import java.util.*;

class ChatService {
    static void chatWithUser(User user) {
        List<FIR> userFirs = FIRService.getUserFIRs(user);
        Scanner scanner = new Scanner(System.in);

        System.out.println("\nYour FIRs:");
        for (int i = 0; i < userFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + userFirs.get(i).firId);
        }

        System.out.print("Enter FIR number to start chat: ");
        int firNumber = Integer.parseInt(scanner.nextLine());

        if (firNumber >= 1 && firNumber <= userFirs.size()) {
            FIR fir = userFirs.get(firNumber - 1);
            Chat chat = FIRService.chats.get(fir.firId());

            boolean exitChat = false;
            while (!exitChat) {
                System.out.println("\n1. Send Message to Police");
                System.out.println("2. Exit Chat");
                System.out.print("Choose an option: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        System.out.print("Enter your message: ");
                        String message = scanner.nextLine();
                        chat.addUserMessage(message);
                        break;
                    case 2:
                        exitChat = true;
                        break;
                    default:
                        System.out.println("Invalid Option!");
                }
            }
        } else {
            System.out.println("Invalid FIR number!");
        }
    }
}
import java.util.*;

class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nWelcome to the Police FIR Management System");
            System.out.println("1. Register");
            System.out.println("2. Login as User");
            System.out.println("3. Login as Police");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int option = Integer.parseInt(scanner.nextLine());

            switch (option) {
                case 1:
                    System.out.print("Enter full name: ");
                    String fullName = scanner.nextLine();
                    System.out.print("Enter phone: ");
                    String phone = scanner.nextLine();
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter gender: ");
                    String gender = scanner.nextLine();
                    System.out.print("Enter Aadhaar number: ");
                    String aadhaar = scanner.nextLine();
                    System.out.print("Enter age: ");
                    int age = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();
                    UserService.registerUser(fullName, phone, email, gender, aadhaar, age, password);
                    break;
                case 2:
                    System.out.print("Enter email: ");
                    email = scanner.nextLine();
                    System.out.print("Enter password: ");
                    password = scanner.nextLine();
                    User user = UserService.loginUser(email, password);
                    if (user != null) {
                        DashboardService.showUserDashboard(user);
                    } else {
                        System.out.println("Invalid credentials!");
                    }
                    break;
                case 3:
                    System.out.print("Enter username: ");
                    String username = scanner.nextLine();
                    System.out.print("Enter password: ");
                    password = scanner.nextLine();
                    if (PoliceService.authenticatePolice(username, password)) {
                        System.out.println("Police logged in successfully!");
                    } else {
                        System.out.println("Invalid credentials!");
                    }
                    break;
                case 4:
                    System.out.println("Exiting the application!");
                    return;
                default:
                    System.out.println("Invalid Option!");
            }
        }
    }
}
