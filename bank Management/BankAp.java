import java.util.*;

class BankApp {

    static Scanner scanner = new Scanner(System.in);
    static Map<String, User> users = new HashMap<>();
    static Map<String, List<String>> chatHistory = new HashMap<>();
    static String bankUsername = "Bank";
    static String bankPassword = "admin123";

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n----------------------------------------");
            System.out.println(" Welcome to Bank Application ");
            System.out.println("----------------------------------------");
            System.out.println("1. User Login\n2. User Registration\n3. Admin Login\n4. Exit");
            System.out.println("----------------------------------------");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> userLogin();
                case 2 -> userRegistration();
                case 3 -> adminLogin();
                case 4 -> {
                    System.out.println("Exiting... Goodbye!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void userLogin() {
        System.out.print("\nEnter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (users.containsKey(email) && users.get(email).password.equals(password)) {
            System.out.println("Login successful!");
            userDashboard(users.get(email));
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    static void userRegistration() {
        System.out.println("\n--- User Registration ---");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Phone No: ");
        String phone = scanner.nextLine();
        System.out.print("Enter Aadhar No: ");
        String aadhar = scanner.nextLine();
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (users.containsKey(email)) {
            System.out.println("User already exists with this email.");
        } else {
            String accountNumber = generateAccountNumber();
            users.put(email, new User(name, email, phone, aadhar, gender, password, accountNumber));
            chatHistory.put(accountNumber, new ArrayList<>());
            System.out.println("Registration successful! Your account number is: " + accountNumber);
        }
    }

    static void adminLogin() {
        System.out.print("\nEnter Bank Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Bank Password: ");
        String password = scanner.nextLine();

        if (username.equals(bankUsername) && password.equals(bankPassword)) {
            System.out.println("Admin login successful!");
            adminDashboard();
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    static void userDashboard(User user) {
        while (true) {
            System.out.println("\n----------------------------------------");
            System.out.println(" User Dashboard - " + user.name);
            System.out.println("----------------------------------------");
            System.out.println("1. View Profile\n2. Transfer Money\n3. All History\n4. Chat with Bank\n5. Logout");
            System.out.println("----------------------------------------");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> viewProfile(user);
                case 2 -> transferMoney(user);
                case 3 -> viewHistory(user);
                case 4 -> chatWithBank(user);
                case 5 -> {
                    System.out.println("Logged out successfully.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void adminDashboard() {
        while (true) {
            System.out.println("\n----------------------------------------");
            System.out.println(" Admin Dashboard ");
            System.out.println("----------------------------------------");
            System.out.println("1. All Registered Users\n2. Transfer Money\n3. All User History\n4. Chat with User\n5. Logout");
            System.out.println("----------------------------------------");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> viewAllUsers();
                case 2 -> transferMoneyByBank();
                case 3 -> viewAllUserHistory();
                case 4 -> chatWithUser();
                case 5 -> {
                    System.out.println("Logged out successfully.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void viewProfile(User user) {
        System.out.println("\n--- User Profile ---");
        System.out.printf("%-20s: %s\n", "Name", user.name);
        System.out.printf("%-20s: %s\n", "Email", user.email);
        System.out.printf("%-20s: %s\n", "Phone", user.phone);
        System.out.printf("%-20s: %s\n", "Aadhar", user.aadhar);
        System.out.printf("%-20s: %s\n", "Gender", user.gender);
        System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
        System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
        System.out.print("\nDo you want to edit details? (yes/no): ");
        if (scanner.nextLine().equalsIgnoreCase("yes")) {
            System.out.print("Enter new Email: ");
            user.email = scanner.nextLine();
            System.out.print("Enter new Phone No: ");
            user.phone = scanner.nextLine();
            System.out.print("Enter new Password: ");
            user.password = scanner.nextLine();
            System.out.println("Details updated successfully.");
        }
    }

    static void transferMoney(User sender) {
        List<User> userList = new ArrayList<>(users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            if (!userList.get(i).accountNumber.equals(sender.accountNumber)) {
                System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
            }
        }
        System.out.print("Enter the number to view user details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User receiver = userList.get(index);
            if (!receiver.accountNumber.equals(sender.accountNumber)) {
                System.out.println("\n--- Receiver Details ---");
                System.out.printf("%-20s: %s\n", "Name", receiver.name);
                System.out.printf("%-20s: %s\n", "Account Number", receiver.accountNumber);
                System.out.printf("%-20s: %.2f\n", "Balance", receiver.balance);
                System.out.print("\nDo you want to send money to this user? (yes/no): ");
                if (scanner.nextLine().equalsIgnoreCase("yes")) {
                    System.out.print("Enter amount: ");
                    double amount = scanner.nextDouble();
                    scanner.nextLine();
                    if (sender.balance >= amount) {
                        sender.balance -= amount;
                        receiver.balance += amount;
                        sender.history.add("Debited " + amount + " to " + receiver.name);
                        receiver.history.add("Credited " + amount + " by " + sender.name);
                        System.out.println("Money transferred successfully.");
                    } else {
                        System.out.println("Insufficient balance.");
                    }
                }
            } else {
                System.out.println("You cannot transfer money to your own account.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void viewHistory(User user) {
        System.out.println("\n--- Transaction History ---");
        user.history.forEach(System.out::println);
        System.out.printf("%-20s: %.2f\n", "Current Balance", user.balance);
    }

    static void chatWithBank(User user) {
        System.out.println("\n--- Chat with Bank ---");
        while (true) {
            System.out.print("Enter your message (type 'exit' to end chat): ");
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Thank you for contacting us. We will get back to you soon.");
                break;
            }
            chatHistory.get(user.accountNumber).add("User: " + message);
            System.out.println("Message sent to the bank.");
            chatHistory.get(user.accountNumber).forEach(System.out::println);
        }
    }

    static void viewAllUsers() {
        List<User> userList = new ArrayList<>(users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- User Details ---");
            System.out.printf("%-20s: %s\n", "Name", user.name);
            System.out.printf("%-20s: %s\n", "Email", user.email);
            System.out.printf("%-20s: %s\n", "Phone", user.phone);
            System.out.printf("%-20s: %s\n", "Aadhar", user.aadhar);
            System.out.printf("%-20s: %s\n", "Gender", user.gender);
            System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
            System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void transferMoneyByBank() {
        List<User> userList = new ArrayList<>(users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- User Details ---");
            System.out.printf("%-20s: %s\n", "Name", user.name);
            System.out.printf("%-20s: %s\n", "Account Number", user.accountNumber);
            System.out.printf("%-20s: %.2f\n", "Balance", user.balance);
            System.out.print("\nDo you want to send money to this user? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                System.out.print("Enter amount: ");
                double amount = scanner.nextDouble();
                scanner.nextLine();
                user.balance += amount;
                user.history.add("Credited " + amount + " by Bank");
                System.out.println("Money transferred successfully.");
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void viewAllUserHistory() {
        List<User> userList = new ArrayList<>(users.values());
        System.out.println("\n--- Registered Users ---");
        for (int i = 0; i < userList.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
        }
        System.out.print("Enter the number to view user details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < userList.size()) {
            User user = userList.get(index);
            System.out.println("\n--- Transaction History ---");
            user.history.forEach(System.out::println);
            System.out.printf("%-20s: %.2f\n", "Current Balance", user.balance);
        } else {
            System.out.println("Invalid choice.");
        }
    }
        static void chatWithUser() {
            List<User> userList = new ArrayList<>(users.values());
            System.out.println("\n--- Registered Users ---");
            for (int i = 0; i < userList.size(); i++) {
                System.out.printf("%d. %s\n", i + 1, userList.get(i).accountNumber);
            }
            System.out.print("Enter the number to start chat: ");
            int index = scanner.nextInt() - 1;
            scanner.nextLine();
    
            if (index >= 0 && index < userList.size()) {
                User user = userList.get(index);
                System.out.println("\n--- Chat with User: " + user.name + " ---");
                while (true) {
                    System.out.print("Enter your message (type 'exit' to end chat): ");
                    String message = scanner.nextLine();
                    if (message.equalsIgnoreCase("exit")) {
                        System.out.println("Thank you for contacting the user.");
                        break;
                    }
                    chatHistory.get(user.accountNumber).add("Bank: " + message);
                    System.out.println("Message sent to the user.");
                    chatHistory.get(user.accountNumber).forEach(System.out::println);
                }
            } else {
                System.out.println("Invalid choice.");
            }
        }
    
        static String generateAccountNumber() {
            Random random = new Random();
            StringBuilder accountNumber = new StringBuilder();
            for (int i = 0; i < 12; i++) {
                accountNumber.append(random.nextInt(10));
            }
            return accountNumber.toString();
        }
    
        // Define the User class
        static class User {
            String name;
            String email;
            String phone;
            String aadhar;
            String gender;
            String password;
            String accountNumber;
            double balance = 0;
            List<String> history = new ArrayList<>();
    
            User(String name, String email, String phone, String aadhar, String gender, String password, String accountNumber) {
                this.name = name;
                this.email = email;
                this.phone = phone;
                this.aadhar = aadhar;
                this.gender = gender;
                this.password = password;
                this.accountNumber = accountNumber;
            }
        }
    }
    


// import java.util.*;

// class BankApp {

//     static Scanner scanner = new Scanner(System.in);
//     static Map<String, User> users = new HashMap<>();
//     static Map<String, List<String>> chatHistory = new HashMap<>();
//     static String bankUsername = "Bank";
//     static String bankPassword = "admin123";

//     public static void main(String[] args) {
//         while (true) {
//             System.out.println("1. User Login\n2. User Registration\n3. Admin Login\n4. Exit");
//             int choice = scanner.nextInt();
//             scanner.nextLine();
//             switch (choice) {
//                 case 1 -> userLogin();
//                 case 2 -> userRegistration();
//                 case 3 -> adminLogin();
//                 case 4 -> {
//                     System.out.println("Exiting... Goodbye!");
//                     System.exit(0);
//                 }
//                 default -> System.out.println("Invalid choice. Please try again.");
//             }
//         }
//     }

//     static void userLogin() {
//         System.out.print("Enter Email: ");
//         String email = scanner.nextLine();
//         System.out.print("Enter Password: ");
//         String password = scanner.nextLine();

//         if (users.containsKey(email) && users.get(email).password.equals(password)) {
//             System.out.println("Login successful!");
//             userDashboard(users.get(email));
//         } else {
//             System.out.println("Invalid email or password.");
//         }
//     }

//     static void userRegistration() {
//         System.out.print("Enter Name: ");
//         String name = scanner.nextLine();
//         System.out.print("Enter Email: ");
//         String email = scanner.nextLine();
//         System.out.print("Enter Phone No: ");
//         String phone = scanner.nextLine();
//         System.out.print("Enter Aadhar No: ");
//         String aadhar = scanner.nextLine();
//         System.out.print("Enter Gender: ");
//         String gender = scanner.nextLine();
//         System.out.print("Enter Password: ");
//         String password = scanner.nextLine();

//         if (users.containsKey(email)) {
//             System.out.println("User already exists with this email.");
//         } else {
//             String accountNumber = generateAccountNumber();
//             users.put(email, new User(name, email, phone, aadhar, gender, password, accountNumber));
//             chatHistory.put(accountNumber, new ArrayList<>());
//             System.out.println("Registration successful! Your account number is: " + accountNumber);
//         }
//     }

//     static void adminLogin() {
//         System.out.print("Enter Bank Username: ");
//         String username = scanner.nextLine();
//         System.out.print("Enter Bank Password: ");
//         String password = scanner.nextLine();

//         if (username.equals(bankUsername) && password.equals(bankPassword)) {
//             System.out.println("Admin login successful!");
//             adminDashboard();
//         } else {
//             System.out.println("Invalid credentials.");
//         }
//     }

//     static void userDashboard(User user) {
//         while (true) {
//             System.out.println("1. View Profile\n2. Transfer Money\n3. All History\n4. Chat with Bank\n5. Logout");
//             int choice = scanner.nextInt();
//             scanner.nextLine();
//             switch (choice) {
//                 case 1 -> viewProfile(user);
//                 case 2 -> transferMoney(user);
//                 case 3 -> viewHistory(user);
//                 case 4 -> chatWithBank(user);
//                 case 5 -> {
//                     System.out.println("Logged out successfully.");
//                     return;
//                 }
//                 default -> System.out.println("Invalid choice. Please try again.");
//             }
//         }
//     }

//     static void adminDashboard() {
//         while (true) {
//             System.out.println("1. All Registered Users\n2. Transfer Money\n3. All User History\n4. Chat with User\n5. Logout");
//             int choice = scanner.nextInt();
//             scanner.nextLine();
//             switch (choice) {
//                 case 1 -> viewAllUsers();
//                 case 2 -> transferMoneyByBank();
//                 case 3 -> viewAllUserHistory();
//                 case 4 -> chatWithUser();
//                 case 5 -> {
//                     System.out.println("Logged out successfully.");
//                     return;
//                 }
//                 default -> System.out.println("Invalid choice. Please try again.");
//             }
//         }
//     }

//     static void viewProfile(User user) {
//         System.out.println(user);
//         System.out.print("Do you want to edit details? (yes/no): ");
//         if (scanner.nextLine().equalsIgnoreCase("yes")) {
//             System.out.print("Enter new Email: ");
//             user.email = scanner.nextLine();
//             System.out.print("Enter new Phone No: ");
//             user.phone = scanner.nextLine();
//             System.out.print("Enter new Password: ");
//             user.password = scanner.nextLine();
//             System.out.println("Details updated successfully.");
//         }
//     }

//     static void transferMoney(User sender) {
//         List<User> userList = new ArrayList<>(users.values());
//         for (int i = 0; i < userList.size(); i++) {
//             if (!userList.get(i).accountNumber.equals(sender.accountNumber)) {
//                 System.out.println((i + 1) + ". " + userList.get(i).accountNumber);
//             }
//         }
//         System.out.print("Enter the number to view user details: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userList.size()) {
//             User receiver = userList.get(index);
//             if (!receiver.accountNumber.equals(sender.accountNumber)) {
//                 System.out.println(receiver);
//                 System.out.print("Do you want to send money to this user? (yes/no): ");
//                 if (scanner.nextLine().equalsIgnoreCase("yes")) {
//                     System.out.print("Enter amount: ");
//                     double amount = scanner.nextDouble();
//                     scanner.nextLine();
//                     if (sender.balance >= amount) {
//                         sender.balance -= amount;
//                         receiver.balance += amount;
//                         sender.history.add("Debited " + amount + " to " + receiver.name);
//                         receiver.history.add("Credited " + amount + " by " + sender.name);
//                         System.out.println("Money transferred successfully.");
//                     } else {
//                         System.out.println("Insufficient balance.");
//                     }
//                 }
//             } else {
//                 System.out.println("You cannot transfer money to your own account.");
//             }
//         } else {
//             System.out.println("Invalid choice.");
//         }
//     }

//     static void viewHistory(User user) {
//         user.history.forEach(System.out::println);
//         System.out.println("Current Balance: " + user.balance);
//     }

//     static void chatWithBank(User user) {
//         while (true) {
//             System.out.print("Enter your message (type 'exit' to end chat): ");
//             String message = scanner.nextLine();
//             if (message.equalsIgnoreCase("exit")) {
//                 System.out.println("Thank you for contacting us. We will get back to you soon.");
//                 break;
//             }
//             chatHistory.get(user.accountNumber).add("User: " + message);
//             System.out.println("Message sent to the bank.");
//             chatHistory.get(user.accountNumber).forEach(System.out::println);
//         }
//     }

//     static void viewAllUsers() {
//         List<User> userList = new ArrayList<>(users.values());
//         for (int i = 0; i < userList.size(); i++) {
//             System.out.println((i + 1) + ". " + userList.get(i).accountNumber);
//         }
//         System.out.print("Enter the number to view user details: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userList.size()) {
//             User user = userList.get(index);
//             System.out.println(user);
//         } else {
//             System.out.println("Invalid choice.");
//         }
//     }

//     static void transferMoneyByBank() {
//         List<User> userList = new ArrayList<>(users.values());
//         for (int i = 0; i < userList.size(); i++) {
//             System.out.println((i + 1) + ". " + userList.get(i).accountNumber);
//         }
//         System.out.print("Enter the number to view user details: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userList.size()) {
//             User receiver = userList.get(index);
//             System.out.println(receiver);
//             System.out.print("Do you want to send money to this user? (yes/no): ");
//             if (scanner.nextLine().equalsIgnoreCase("yes")) {
//                 System.out.print("Enter amount: ");
//                 double amount = scanner.nextDouble();
//                 scanner.nextLine();
//                 receiver.balance += amount;
//                 receiver.history.add("Credited " + amount + " by Bank");
//                 System.out.println("Money transferred successfully.");
//             }
//         } else {
//             System.out.println("Invalid choice.");
//         }
//     }

//     static void viewAllUserHistory() {
//         List<User> userList = new ArrayList<>(users.values());
//         for (int i = 0; i < userList.size(); i++) {
//             System.out.println((i + 1) + ". " + userList.get(i).accountNumber);
//         }
//         System.out.print("Enter the number to view user history: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userList.size()) {
//             User user = userList.get(index);
//             user.history.forEach(System.out::println);
//             System.out.println("Current Balance: " + user.balance);
//         } else {
//             System.out.println("Invalid choice.");
//         }
//     }

//     static void chatWithUser() {
//         List<User> userList = new ArrayList<>(users.values());
//         for (int i = 0; i < userList.size(); i++) {
//             System.out.println((i + 1) + ". " + userList.get(i).accountNumber + " (" + userList.get(i).name + ")");
//         }
//         System.out.print("Enter the number to start chat: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userList.size()) {
//             User user = userList.get(index);
//             while (true) {
//                 System.out.print("Enter your message to " + user.name + " (type 'exit' to end chat): ");
//                 String message = scanner.nextLine();
//                 if (message.equalsIgnoreCase("exit")) {
//                     System.out.println("Chat ended with " + user.name + ".");
//                     break;
//                 }
//                 chatHistory.get(user.accountNumber).add("Bank: " + message);
//                 System.out.println("Message sent to the user.");
//                 chatHistory.get(user.accountNumber).forEach(System.out::println);
//             }
//         } else {
//             System.out.println("Invalid choice.");
//         }
//     }

//     static String generateAccountNumber() {
//         Random random = new Random();
//         StringBuilder accountNumber = new StringBuilder();
//         for (int i = 0; i < 12; i++) {
//             accountNumber.append(random.nextInt(10));
//         }
//         return accountNumber.toString();
//     }

//     static class User {
//         String name, email, phone, aadhar, gender, password, accountNumber;
//         double balance = 0.0;
//         List<String> history = new ArrayList<>();

//         User(String name, String email, String phone, String aadhar, String gender, String password, String accountNumber) {
//             this.name = name;
//             this.email = email;
//             this.phone = phone;
//             this.aadhar = aadhar;
//             this.gender = gender;
//             this.password = password;
//             this.accountNumber = accountNumber;
//         }

//         @Override
//         public String toString() {
//             return "Name: " + name + "\nEmail: " + email + "\nPhone: " + phone +
//                    "\nAadhar: " + aadhar + "\nGender: " + gender + "\nAccount Number: " + accountNumber +
//                    "\nBalance: " + balance;
//         }
//     }
// }
