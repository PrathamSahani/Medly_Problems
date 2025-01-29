import java.util.*;

class User {
    public String fullName;
    public String phone;
    public String email;
    public String gender;
    public String aadhaar;
    public int age;
    public String password;

    public User(String fullName, String phone, String email, String gender, String aadhaar, int age, String password) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        this.aadhaar = aadhaar;
        this.age = age;
        this.password = password;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }
    public String getAadhaar(){
        return aadhaar;
    }
    public String getPhone(){
        return phone;
    }
    public String getGender(){
        return gender;
    }
    public int getAge(){
        return age;
    }
}

class FIR {
    public String firId;
    public String type;
    public String description;
    public String dateTime;
    public String location;
    public String status;
    public User user;

    public FIR(String firId, String type, String description, String dateTime, String location, User user) {
        this.firId = firId;
        this.type = type;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.status = "Pending";
        this.user = user;
    }

    // Getters
    public String getLocation(){
        return location;
    }

    public String getType(){
        return type;
    }
    public String getDescription(){
        return description;
    }
    public String getDateTime(){
        return dateTime;
    }
    public String getFirId() {
        return firId;
    }

    public User getUser() {
        return user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

class Chat {
    public String firId;
    public List<String> userMessages;
    public List<String> policeMessages;

    public Chat(String firId) {
        this.firId = firId;
        this.userMessages = new ArrayList<>();
        this.policeMessages = new ArrayList<>();
    }

    public void addUserMessage(String message) {
        userMessages.add(message);
    }

    public void addPoliceMessage(String message) {
        policeMessages.add(message);
    }

    public void displayChat() {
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

class FIRManager {
    public Map<String, FIR> firs = new HashMap<>();
    public Map<String, Chat> chats = new HashMap<>();

    public String generateFIRId() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder firId = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            firId.append(characters.charAt(random.nextInt(characters.length())));
        }
        return firId.toString();
    }

    public void fileFIR(User user, String type, String description, String dateTime, String location) {
        String firId = generateFIRId();
        FIR fir = new FIR(firId, type, description, dateTime, location, user);
        firs.put(firId, fir);
        chats.put(firId, new Chat(firId));
        System.out.println("FIR Filed Successfully! Your FIR ID: " + firId);
    }

    public List<FIR> getUserFIRs(User user) {
        List<FIR> userFirs = new ArrayList<>();
        for (FIR fir : firs.values()) {
            if (fir.getUser().equals(user)) {
                userFirs.add(fir);
            }
        }
        return userFirs;
    }

    public FIR getFIRById(String firId) {
        return firs.get(firId);
    }

    public Map<String, FIR> getAllFIRs() {
        return firs;
    }
    public Chat getChatByFIRId(String firId){
        return chats.get(firId);
    }
    
}

class UserManager {
    public Map<String, User> users = new HashMap<>();

    public void registerUser(String fullName, String phone, String email, String gender, String aadhaar, int age, String password) {
        if (users.containsKey(email)) {
            System.out.println("User already exists!");
        } else {
            users.put(email, new User(fullName, phone, email, gender, aadhaar, age, password));
            System.out.println("Registration Successful!");
        }
    }

    public User loginUser(String email, String password) {
        User user = users.get(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public Map<String, User> getAllUsers() {
        return users;
    }
}

class PoliceManager {
    public boolean validatePoliceLogin(String username, String password) {
        return "Police".equals(username) && "Police".equals(password);
    }
}

public class App {
    public static UserManager userManager = new UserManager();
    public static FIRManager firManager = new FIRManager();
    public static PoliceManager policeManager = new PoliceManager();
    public static Scanner scanner = new Scanner(System.in);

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

    public static void userRegistration() {
        System.out.print("Enter Full Name: ");
        String fullName = scanner.nextLine();
        if (fullName.trim().isEmpty()) {
            System.out.println("Full Name cannot be empty!");
            return;
        }
    
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();
        if (!phone.matches("\\d{10}")) {
            System.out.println("Phone number must be 10 digits long!");
            return;
        }
    
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            System.out.println("Invalid email format!");
            return;
        }
    
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        if (gender.trim().isEmpty()) {
            System.out.println("Gender cannot be empty!");
            return;
        }
    
        System.out.print("Enter Aadhaar: ");
        String aadhaar = scanner.nextLine();
        if (!aadhaar.matches("\\d{12}")) {
            System.out.println("Aadhaar number must be exactly 12 digits long!");
            return;
        }
    
        System.out.print("Enter Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        if (age <= 0) {
            System.out.println("Age must be a positive number!");
            return;
        }
    
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        if (password.length() < 8) {
            System.out.println("Password must be at least 8 characters long!");
            return;
        }
    
        userManager.registerUser(fullName, phone, email, gender, aadhaar, age, password);
    }
    

    public static void userLogin() {
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User user = userManager.loginUser(email, password);
        if (user != null) {
            System.out.println("Login Successful!");
            userDashboard(user);
        } else {
            System.out.println("Invalid Email or Password!");
        }
    }

    public static void userDashboard(User user) {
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

    public static void fileFIR(User user) {
        System.out.print("Enter Type (e.g., Theft, Assault, Missing Person, Other): ");
        String type = scanner.nextLine();

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter Date and Time (e.g., 2025-01-12 14:30): ");
        String dateTime = scanner.nextLine();

        System.out.print("Enter Location: ");
        String location = scanner.nextLine();

        firManager.fileFIR(user, type, description, dateTime, location);
    }

    public static void viewFIRs(User user) {
        List<FIR> userFirs = firManager.getUserFIRs(user);
        System.out.println("\nYour FIRs:");
        for (int i = 0; i < userFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + userFirs.get(i).getFirId());
        }

        System.out.print("Enter FIR number to view details: ");
        int firNumber = Integer.parseInt(scanner.nextLine());

        if (firNumber >= 1 && firNumber <= userFirs.size()) {
            FIR fir = userFirs.get(firNumber - 1);
            System.out.println("\nFIR Details:");
            System.out.println("Type: " + fir.getType());
            System.out.println("Description: " + fir.getDescription());
            System.out.println("Date and Time: " + fir.getDateTime());
            System.out.println("Location: " + fir.getLocation());
            System.out.println("Status: " + fir.getStatus());
        } else {
            System.out.println("Invalid FIR number!");
        }
    }

    public static void chatWithPolice(User user) {
        List<FIR> userFirs = firManager.getUserFIRs(user);
        System.out.println("\nYour FIRs:");
        for (int i = 0; i < userFirs.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + userFirs.get(i).getFirId());
        }

        System.out.print("Enter FIR number to chat: ");
        int firNumber = Integer.parseInt(scanner.nextLine());

        if (firNumber >= 1 && firNumber <= userFirs.size()) {
            FIR fir = userFirs.get(firNumber - 1);
            Chat chat = firManager.getChatByFIRId(fir.getFirId());
            chat.displayChat();

            while (true) {
                System.out.print(user.getFullName() + ": ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) break;
                chat.addUserMessage(message);
            }
        } else {
            System.out.println("Invalid FIR number!");
        }
    }

    public static void policeLogin() {
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (policeManager.validatePoliceLogin(username, password)) {
            System.out.println("Police Login Successful!");
            policeDashboard();
        } else {
            System.out.println("Invalid Username or Password!");
        }
    }

    public static void policeDashboard() {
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
    public static void viewAllFIRs() {
        Map<String, FIR> allFirs = firManager.getAllFIRs();
        List<FIR> firList = new ArrayList<>(allFirs.values()); // Convert map values to a list
        System.out.println("\nAll FIRs:");
        
        for (int i = 0; i < firList.size(); i++) {
            System.out.println((i + 1) + ". FIR ID: " + firList.get(i).getFirId());
        }
    
        System.out.print("Enter FIR number to view details: ");
        int firNumber = Integer.parseInt(scanner.nextLine());
    
        if (firNumber >= 1 && firNumber <= firList.size()) {
            FIR fir = firList.get(firNumber - 1);
            System.out.println("\nFIR Details:");
            System.out.println("Type: " + fir.getType());
            System.out.println("Description: " + fir.getDescription());
            System.out.println("Date and Time: " + fir.getDateTime());
            System.out.println("Location: " + fir.getLocation());
            System.out.println("Status: " + fir.getStatus());
            System.out.println("User Details:");
            System.out.println("Name: " + fir.getUser().getFullName());
            System.out.println("Phone: " + fir.getUser().getPhone());
            System.out.println("Email: " + fir.getUser().getEmail());
            System.out.println("Gender: " + fir.getUser().getGender());
            System.out.println("Aadhaar: " + fir.getUser().getAadhaar());
            System.out.println("Age: " + fir.getUser().getAge());
    
            System.out.print("\nEnter new status (Pending, Under Investigation, Resolved): ");
            String newStatus = scanner.nextLine();
            fir.setStatus(newStatus);
            System.out.println("FIR status updated successfully!");
        } else {
            System.out.println("Invalid FIR number!");
        }
    }
    
    public static void chatWithUser() {
        System.out.println("\nUsers with Filed FIRs:");
        Map<Integer, User> userMap = new HashMap<>();
        int index = 1;
        for (FIR fir : firManager.getAllFIRs().values()) {
            if (!userMap.containsValue(fir.getUser())) {
                userMap.put(index, fir.getUser());
                System.out.println(index + ". " + fir.getUser().getFullName() + " (" + fir.getUser().getEmail() + ")");
                index++;
            }
        }

        System.out.print("Enter user number to start chat: ");
        int userNumber = Integer.parseInt(scanner.nextLine());

        if (userMap.containsKey(userNumber)) {
            User user = userMap.get(userNumber);
            System.out.println("Chatting with " + user.getFullName() + " (" + user.getEmail() + "). Type 'exit' to end the chat.");
            String firId = getFirIdForUser(user);
            Chat chat = firManager.getChatByFIRId(firId);
            chat.displayChat();
            while (true) {
                System.out.print("Police: ");
                String policeMessage = scanner.nextLine();
                if (policeMessage.equalsIgnoreCase("exit")) break;

                chat.addPoliceMessage(policeMessage);
            }
        } else {
            System.out.println("Invalid user number!");
        }
    }

    public static String getFirIdForUser(User user) {
        for (FIR fir : firManager.getAllFIRs().values()) {
            if (fir.getUser().equals(user)) {
                return fir.getFirId();
            }
        }
        return null;
    }
}
