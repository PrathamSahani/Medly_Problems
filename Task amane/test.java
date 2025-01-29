import java.util.*;
import java.io.*;

public class test {
  public static void main(String[] args) {
      List<User> users = new ArrayList<>();
        List<Team> teams = new ArrayList<>();
        List<Task> tasks = new ArrayList<>();
        AuthManager authManager = new AuthManager(users, teams, tasks);

        users.add(new User("admin", "password123", "admin"));

        String input = "admin\nadmin\npassword123\n1\nTask1\nDescription1\nyes\n1\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        System.setIn(inputStream);

        try {
            Scanner scanner = new Scanner(System.in);
            authManager.login(scanner);

            assert false : "Task should not have been created without users or teams!";
        } catch (Exception e) {
            assert "No users registered yet.".equals(e.getMessage()) : "Incorrect error message!";
            System.out.println("testAdminAssignTaskWithoutUsersOrTeams passed!");
        }
  }
}


// import java.io.ByteArrayInputStream;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Team> teams = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, teams, tasks);

//         String input = "admin\nAdminUser\nAdminPass123\n";
//         ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
//         System.setIn(in);

//         try {
//             authManager.register(new Scanner(System.in));
//             assert users.size() == 1 : "Admin registration failed!";
//             assert "AdminUser".equals(users.get(0).username) : "Incorrect admin username stored!";
//             assert "AdminPass123".equals(users.get(0).password) : "Incorrect admin password stored!";
//         } catch (Exception e) {
//             assert false : e.getMessage();
//         }
//     }
// }




// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Team> teams = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, teams, tasks);

//         users.add(new User("admin", "password123", "admin"));

//         String input = "admin\nadmin\npassword123\n1\nTask1\nDescription1\nyes\n1\n3\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);

//             assert false : "Task should not have been created without users or teams!";
//         } catch (Exception e) {
//             assert "No users registered yet.".equals(e.getMessage()) : "Incorrect error message!";
//             System.out.println("testAdminAssignTaskWithoutUsersOrTeams passed!");
//         }
//     }
// }



// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<Team> teams = new ArrayList<>();
//         List<String> members = Arrays.asList("user1", "user2");
//         teams.add(new Team("team1", "password123", members));

//         String input = "team\nteam1\npassword123\n3\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         AuthManager authManager = new AuthManager(new ArrayList<>(), teams, new ArrayList<>());

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);
//             System.out.println("testSuccessfulTeamLogin passed!");
//         } catch (Exception e) {
//             assert false : "Team login failed unexpectedly!";
//         }
//     }
// }



// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         users.add(new User("user1", "password123", "user"));

//         String input = "user\nuser1\npassword123\n2\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         AuthManager authManager = new AuthManager(users, new ArrayList<>(), new ArrayList<>());

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);
//             System.out.println("testSuccessfulUserLogin passed!");
//         } catch (Exception e) {
//             assert false : "Login failed unexpectedly!";
//         }
//     }
// }



// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Team> teams = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, teams, tasks);

//         users.add(new User("user1", "password123", "user"));

//         String input = "user\nuser1\npassword123\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.register(scanner);
//             assert false : "Duplicate registration allowed!";
//         } catch (Exception e) {
//             assert "Error: Username already exists.".equals(e.getMessage()) : "Incorrect error message!";
//             System.out.println("testDuplicateUserRegistration passed!");
//         }
//     }
// }



// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, null, tasks);

//         users.add(new User("user1", "password123", "user"));
//         users.add(new User("admin", "password123", "admin"));

//         tasks.add(new Task("Task1", "Description1", "user1"));

//         String input = "user\nuser1\npassword123\n1\n1\n3\nyes\nAdded Comment\n2\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);

//             assert "Completed".equals(tasks.get(0).status) : "Task status not updated correctly!";
//             assert "Added Comment".equals(tasks.get(0).comments) : "Task comment not updated correctly!";
//             System.out.println("testAdminAssignTaskToUserAndUpdateStatus passed!");
//         } catch (AssertionError e) {
//             System.err.println("AssertionError: " + e.getMessage());
//         }
//     }
// }




// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Team> teams = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, teams, tasks);

//         List<String> members = Arrays.asList("user1", "user2");
//         teams.add(new Team("team1", "password123", members));
//         users.add(new User("admin", "password123", "admin"));

//         tasks.add(new Task("Task1", "Description1", "team1"));

//         String input = "team\nteam1\npassword123\n1\n1\n3\nyes\nUpdated Comment\n3\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);

//             assert "Running".equals(tasks.get(0).status) : "Task status not updated correctly!";
//             assert "Updated Comment".equals(tasks.get(0).comments) : "Task comment not updated correctly!";
//             System.out.println("testAdminAssignTaskToTeamAndUpdateStatus passed!");
//         } catch (AssertionError e) {
//             System.err.println("AssertionError: " + e.getMessage());
//         }
//     }
// }


// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Team> teams = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, teams, tasks);

//         List<String> members = Arrays.asList("user1", "user2");
//         teams.add(new Team("team1", "password123", members));
//         users.add(new User("admin", "password123", "admin"));

//         String input = "admin\nadmin\npassword123\n1\nTask1\nDescription1\nyes\n2\nteam1\n3\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);

//             assert tasks.size() == 1 : "Task was not created!";
//             assert "team1".equals(tasks.get(0).assignee) : "Task not assigned to the correct team!";
//             System.out.println("testAdminCreateTaskAssignToTeam passed!");
//         } catch (AssertionError e) {
//             System.err.println("AssertionError: " + e.getMessage());
//         }
//     }
// }



// import java.io.*;
// import java.util.*;

// public class test {
//     public static void main(String[] args) {
//         List<User> users = new ArrayList<>();
//         List<Team> teams = new ArrayList<>();
//         List<Task> tasks = new ArrayList<>();
//         AuthManager authManager = new AuthManager(users, teams, tasks);

//         users.add(new User("user1", "password123", "user"));
//         users.add(new User("admin", "password123", "admin"));

//         String input = "admin\nadmin\npassword123\n1\nTask1\nDescription1\nyes\n1\nuser1\n3\n";
//         ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
//         System.setIn(inputStream);

//         try {
//             Scanner scanner = new Scanner(System.in);
//             authManager.login(scanner);

//             assert tasks.size() == 1 : "Task was not created!";
//             assert "user1".equals(tasks.get(0).assignee) : "Task not assigned to the correct user!";
//             System.out.println("testAdminCreateTaskAssignToUser passed!");
//         } catch (AssertionError e) {
//             System.err.println("AssertionError: " + e.getMessage());
//         }
//     }
// }
