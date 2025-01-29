
import java.util.*;
import java.util.regex.*;

class InputValidator {
    public static boolean validateUsername(String username) {
        return username != null && username.length() >= 3;
    }

    public static boolean validateEmail(String email) {
        if (email == null) return false;
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
        Pattern pattern = Pattern.compile(emailRegex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    public static boolean validatePassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isNotEmpty(String input) {
        return input != null && !input.trim().isEmpty();
    }
}

class Recipe {
    String dishName;
    String ingredients;
    String recipeDetails;
    boolean isPrivate;
    String createdBy;

    Recipe(String dishName, String ingredients, String recipeDetails, boolean isPrivate, String createdBy) {
        this.dishName = dishName;
        this.ingredients = ingredients;
        this.recipeDetails = recipeDetails;
        this.isPrivate = isPrivate;
        this.createdBy = createdBy;
    }
    
}

class UserManager {
    private static Map<String, String> users = new HashMap<>();
    private static String loggedInUser = null;

    public static boolean register(String username, String password) {
        if (users.containsKey(username)) {
            return false; // Username already exists
        }
        users.put(username, password);
        return true;
    }

    public static boolean login(String username, String password) {
        if (users.containsKey(username) && users.get(username).equals(password)) {
            loggedInUser = username;
            return true;
        }
        return false;
    }

    public static String getLoggedInUser() {
        return loggedInUser;
    }

    public static void logout() {
        loggedInUser = null;
    }
}

class RecipeManager {
    private static List<Recipe> publicRecipes = new ArrayList<>();
    private static Map<String, List<Recipe>> privateRecipes = new HashMap<>();

    public static void createRecipe(String dishName, String ingredients, String recipeDetails, boolean isPrivate, String createdBy) {
        Recipe recipe = new Recipe(dishName, ingredients, recipeDetails, isPrivate, createdBy);
        if (isPrivate) {
            privateRecipes.computeIfAbsent(createdBy, k -> new ArrayList<>()).add(recipe);
        } else {
            publicRecipes.add(recipe);
        }
    }

    public static List<Recipe> getPublicRecipes() {
        return publicRecipes;
    }

    public static List<Recipe> getPrivateRecipes(String username) {
        return privateRecipes.getOrDefault(username, new ArrayList<>());
    }

    public static void moveToPublic(Recipe recipe) {
        recipe.isPrivate = false;
        privateRecipes.get(recipe.createdBy).remove(recipe);
        publicRecipes.add(recipe);
    }

    public static void moveToPrivate(Recipe recipe) {
        recipe.isPrivate = true;
        publicRecipes.remove(recipe);
        privateRecipes.computeIfAbsent(recipe.createdBy, k -> new ArrayList<>()).add(recipe);
    }

    public static void deleteRecipe(Recipe recipe) {
        if (recipe.isPrivate) {
            privateRecipes.get(recipe.createdBy).remove(recipe);
        } else {
            publicRecipes.remove(recipe);
        }
    }
}

public class RecipeApp {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            if (UserManager.getLoggedInUser() == null) {
                showWelcomeMenu();
            } else {
                showDashboard();
            }
        }
    }

    static void showWelcomeMenu() {
        System.out.println("Welcome to Recipe App");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                register();
                break;
            case 2:
                login();
                break;
            default:
                System.out.println("Invalid option. Try again.");
        }
    }

    static void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (!InputValidator.validateUsername(username)) {
            System.out.println("Username must be at least 3 characters long.");
        } else if (!InputValidator.validateEmail(email)) {
            System.out.println("Invalid email format.");
        } else if (!InputValidator.validatePassword(password)) {
            System.out.println("Password must be at least 6 characters long.");
        } else if (!UserManager.register(username, password)) {
            System.out.println("Username already exists. Try another.");
        } else {
            System.out.println("Registration successful. Please login.");
        }
    }

    static void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (UserManager.login(username, password)) {
            System.out.println("Login successful. Welcome " + username + "!");
        } else {
            System.out.println("Invalid username or password. Try again.");
        }
    }

    static void showDashboard() {
        System.out.println("\nDashboard");
        System.out.println("1. Create Recipe");
        System.out.println("2. View Private Recipes");
        System.out.println("3. View Public Recipes");
        System.out.println("4. Edit Recipe");
        System.out.println("5. Delete Recipe");
        System.out.println("6. Logout");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                createRecipe();
                break;
            case 2:
                viewPrivateRecipes();
                break;
            case 3:
                viewPublicRecipes();
                break;
            case 4:
                editRecipe();
                break;
            case 5:
                deleteRecipe();
                break;
            case 6:
                logout();
                break;
            default:
                System.out.println("Invalid option. Try again.");
        }
    }

    static void createRecipe() {
        System.out.print("Enter dish name: ");
        String dishName = scanner.nextLine();
        System.out.print("Enter ingredients: ");
        String ingredients = scanner.nextLine();
        System.out.print("Enter recipe details: ");
        String recipeDetails = scanner.nextLine();
        System.out.print("Do you want to make it private? (yes/no): ");
        boolean isPrivate = scanner.nextLine().equalsIgnoreCase("yes");

        if (!InputValidator.isNotEmpty(dishName) || !InputValidator.isNotEmpty(ingredients) || !InputValidator.isNotEmpty(recipeDetails)) {
            System.out.println("All fields must be filled in.");
            return;
        }

        RecipeManager.createRecipe(dishName, ingredients, recipeDetails, isPrivate, UserManager.getLoggedInUser());
        System.out.println("Recipe created successfully.");
    }

    static void viewPrivateRecipes() {
        List<Recipe> userPrivateRecipes = RecipeManager.getPrivateRecipes(UserManager.getLoggedInUser());

        if (userPrivateRecipes.isEmpty()) {
            System.out.println("No private recipes found.");
            return;
        }

        displayRecipes(userPrivateRecipes);
        System.out.print("Enter recipe number to view details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < userPrivateRecipes.size()) {
            Recipe recipe = userPrivateRecipes.get(index);
            displayRecipeDetails(recipe);

            System.out.print("Do you want to make it public? (yes/no): ");
            if (scanner.nextLine().equalsIgnoreCase("yes")) {
                RecipeManager.moveToPublic(recipe);
                System.out.println("Recipe is now public.");
            }
        } else {
            System.out.println("Invalid recipe number.");
        }
    }

    static void viewPublicRecipes() {
        List<Recipe> recipes = RecipeManager.getPublicRecipes();

        if (recipes.isEmpty()) {
            System.out.println("No public recipes found.");
            return;
        }

        displayRecipes(recipes);
        System.out.print("Enter recipe number to view details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < recipes.size()) {
            Recipe recipe = recipes.get(index);
            displayRecipeDetails(recipe);

            if (recipe.createdBy.equals(UserManager.getLoggedInUser())) {
                System.out.print("Do you want to make it private? (yes/no): ");
                if (scanner.nextLine().equalsIgnoreCase("yes")) {
                    RecipeManager.moveToPrivate(recipe);
                    System.out.println("Recipe is now private.");
                }
            }
        } else {
            System.out.println("Invalid recipe number.");
        }
    }

    static void editRecipe() {
        System.out.println("\nEdit Recipe");
        System.out.println("1. Edit Private Recipes");
        System.out.println("2. Edit Public Recipes");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        List<Recipe> recipesToEdit = choice == 1 ?
            RecipeManager.getPrivateRecipes(UserManager.getLoggedInUser()) : RecipeManager.getPublicRecipes();

        if (recipesToEdit.isEmpty()) {
            System.out.println("No recipes available to edit.");
            return;
        }

        displayRecipes(recipesToEdit);
        System.out.print("Enter recipe number to edit: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < recipesToEdit.size()) {
            Recipe recipe = recipesToEdit.get(index);
            updateRecipe(recipe);
        } else {
            System.out.println("Invalid recipe number.");
        }
    }

    static void updateRecipe(Recipe recipe) {
        System.out.print("Enter new dish name: ");
        String newDishName = scanner.nextLine();
        System.out.print("Enter new ingredients: ");
        String newIngredients = scanner.nextLine();
        System.out.print("Enter new recipe details: ");
        String newRecipeDetails = scanner.nextLine();

        if (!InputValidator.isNotEmpty(newDishName) || !InputValidator.isNotEmpty(newIngredients) || !InputValidator.isNotEmpty(newRecipeDetails)) {
            System.out.println("All fields must be filled in.");
            return;
        }

        recipe.dishName = newDishName;
        recipe.ingredients = newIngredients;
        recipe.recipeDetails = newRecipeDetails;
        System.out.println("Recipe updated successfully.");
    }

    static void deleteRecipe() {
        List<Recipe> userRecipes = new ArrayList<>();
        userRecipes.addAll(RecipeManager.getPrivateRecipes(UserManager.getLoggedInUser()));
        userRecipes.addAll(RecipeManager.getPublicRecipes());

        if (userRecipes.isEmpty()) {
            System.out.println("No recipes available to delete.");
            return;
        }

        displayRecipes(userRecipes);
        System.out.print("Enter recipe number to delete: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < userRecipes.size()) {
            Recipe recipe = userRecipes.get(index);

            if (!recipe.createdBy.equals(UserManager.getLoggedInUser())) {
                System.out.println("You can only delete recipes you created.");
            } else {
                System.out.print("Are you sure you want to delete this recipe? (yes/no): ");
                if (scanner.nextLine().equalsIgnoreCase("yes")) {
                    RecipeManager.deleteRecipe(recipe);
                    System.out.println("Recipe deleted successfully.");
                } else {
                    System.out.println("Recipe deletion canceled.");
                }
            }
        } else {
            System.out.println("Invalid recipe number.");
        }
    }

    static void logout() {
        UserManager.logout();
        System.out.println("Logged out successfully.");
    }

    static void displayRecipes(List<Recipe> recipes) {
        for (int i = 0; i < recipes.size(); i++) {
            System.out.println((i + 1) + ". " + recipes.get(i).dishName);
        }
    }

    static void displayRecipeDetails(Recipe recipe) {
        System.out.println("Dish Name: " + recipe.dishName);
        System.out.println("Ingredients: " + recipe.ingredients);
        System.out.println("Recipe Details: " + recipe.recipeDetails);
        System.out.println("Created By: " + recipe.createdBy);
    }
}



// import java.util.*;

// class Recipe {
//     String dishName;
//     String ingredients;
//     String recipeDetails;
//     boolean isPrivate;
//     String createdBy;

//     Recipe(String dishName, String ingredients, String recipeDetails, boolean isPrivate, String createdBy) {
//         this.dishName = dishName;
//         this.ingredients = ingredients;
//         this.recipeDetails = recipeDetails;
//         this.isPrivate = isPrivate;
//         this.createdBy = createdBy;
//     }
// }
// class UserManager {
//     private static Map<String, String> users = new HashMap<>();
//     private static String loggedInUser = null;

//     public static boolean register(String username, String password) {
//         if (users.containsKey(username)) {
//             return false;  // Username already exists
//         }
//         users.put(username, password);
//         return true;
//     }

//     public static boolean login(String username, String password) {
//         if (users.containsKey(username) && users.get(username).equals(password)) {
//             loggedInUser = username;
//             return true;
//         }
//         return false;
//     }

//     public static String getLoggedInUser() {
//         return loggedInUser;
//     }

//     public static void logout() {
//         loggedInUser = null;
//     }
// }

// class RecipeManager {
//     private static List<Recipe> publicRecipes = new ArrayList<>();
//     private static Map<String, List<Recipe>> privateRecipes = new HashMap<>();

//     public static void createRecipe(String dishName, String ingredients, String recipeDetails, boolean isPrivate, String createdBy) {
//         Recipe recipe = new Recipe(dishName, ingredients, recipeDetails, isPrivate, createdBy);
//         if (isPrivate) {
//             privateRecipes.computeIfAbsent(createdBy, k -> new ArrayList<>()).add(recipe);
//         } else {
//             publicRecipes.add(recipe);
//         }
//     }

//     public static List<Recipe> getPublicRecipes() {
//         return publicRecipes;
//     }

//     public static List<Recipe> getPrivateRecipes(String username) {
//         return privateRecipes.getOrDefault(username, new ArrayList<>());
//     }

//     public static void moveToPublic(Recipe recipe) {
//         recipe.isPrivate = false;
//         privateRecipes.get(recipe.createdBy).remove(recipe);
//         publicRecipes.add(recipe);
//     }

//     public static void moveToPrivate(Recipe recipe) {
//         recipe.isPrivate = true;
//         publicRecipes.remove(recipe);
//         privateRecipes.computeIfAbsent(recipe.createdBy, k -> new ArrayList<>()).add(recipe);
//     }

//     public static void deleteRecipe(Recipe recipe) {
//         if (recipe.isPrivate) {
//             privateRecipes.get(recipe.createdBy).remove(recipe);
//         } else {
//             publicRecipes.remove(recipe);
//         }
//     }
// }

// public class RecipeApp {
//     private static Scanner scanner = new Scanner(System.in);

//     public static void main(String[] args) {
//         while (true) {
//             if (UserManager.getLoggedInUser() == null) {
//                 showWelcomeMenu();
//             } else {
//                 showDashboard();
//             }
//         }
//     }

//     static void showWelcomeMenu() {
//         System.out.println("Welcome to Recipe App");
//         System.out.println("1. Register");
//         System.out.println("2. Login");
//         System.out.print("Choose an option: ");
//         int choice = scanner.nextInt();
//         scanner.nextLine();

//         switch (choice) {
//             case 1:
//                 register();
//                 break;
//             case 2:
//                 login();
//                 break;
//             default:
//                 System.out.println("Invalid option. Try again.");
//         }
//     }

//     static void register() {
//         System.out.print("Enter username: ");
//         String username = scanner.nextLine();
//         System.out.print("Enter password: ");
//         String password = scanner.nextLine();

//         if (!UserManager.register(username, password)) {
//             System.out.println("Username already exists. Try another.");
//         } else {
//             System.out.println("Registration successful. Please login.");
//         }
//     }

//     static void login() {
//         System.out.print("Enter username: ");
//         String username = scanner.nextLine();
//         System.out.print("Enter password: ");
//         String password = scanner.nextLine();

//         if (UserManager.login(username, password)) {
//             System.out.println("Login successful. Welcome " + username + "!");
//         } else {
//             System.out.println("Invalid username or password. Try again.");
//         }
//     }

//     static void showDashboard() {
//         System.out.println("\nDashboard");
//         System.out.println("1. Create Recipe");
//         System.out.println("2. View Private Recipes");
//         System.out.println("3. View Public Recipes");
//         System.out.println("4. Edit Recipe");
//         System.out.println("5. Delete Recipe");
//         System.out.println("6. Logout");
//         System.out.print("Choose an option: ");
//         int choice = scanner.nextInt();
//         scanner.nextLine();

//         switch (choice) {
//             case 1:
//                 createRecipe();
//                 break;
//             case 2:
//                 viewPrivateRecipes();
//                 break;
//             case 3:
//                 viewPublicRecipes();
//                 break;
//             case 4:
//                 editRecipe();
//                 break;
//             case 5:
//                 deleteRecipe();
//                 break;
//             case 6:
//                 logout();
//                 break;
//             default:
//                 System.out.println("Invalid option. Try again.");
//         }
//     }

//     static void createRecipe() {
//         System.out.print("Enter dish name: ");
//         String dishName = scanner.nextLine();
//         System.out.print("Enter ingredients: ");
//         String ingredients = scanner.nextLine();
//         System.out.print("Enter recipe details: ");
//         String recipeDetails = scanner.nextLine();
//         System.out.print("Do you want to make it private? (yes/no): ");
//         boolean isPrivate = scanner.nextLine().equalsIgnoreCase("yes");

//         RecipeManager.createRecipe(dishName, ingredients, recipeDetails, isPrivate, UserManager.getLoggedInUser());
//         System.out.println("Recipe created successfully.");
//     }

//     static void viewPrivateRecipes() {
//         List<Recipe> userPrivateRecipes = RecipeManager.getPrivateRecipes(UserManager.getLoggedInUser());

//         if (userPrivateRecipes.isEmpty()) {
//             System.out.println("No private recipes found.");
//             return;
//         }

//         displayRecipes(userPrivateRecipes);
//         System.out.print("Enter recipe number to view details: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userPrivateRecipes.size()) {
//             Recipe recipe = userPrivateRecipes.get(index);
//             displayRecipeDetails(recipe);

//             System.out.print("Do you want to make it public? (yes/no): ");
//             if (scanner.nextLine().equalsIgnoreCase("yes")) {
//                 RecipeManager.moveToPublic(recipe);
//                 System.out.println("Recipe is now public.");
//             }
//         } else {
//             System.out.println("Invalid recipe number.");
//         }
//     }

//     static void viewPublicRecipes() {
//         List<Recipe> recipes = RecipeManager.getPublicRecipes();

//         if (recipes.isEmpty()) {
//             System.out.println("No public recipes found.");
//             return;
//         }

//         displayRecipes(recipes);
//         System.out.print("Enter recipe number to view details: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < recipes.size()) {
//             Recipe recipe = recipes.get(index);
//             displayRecipeDetails(recipe);

//             if (recipe.createdBy.equals(UserManager.getLoggedInUser())) {
//                 System.out.print("Do you want to make it private? (yes/no): ");
//                 if (scanner.nextLine().equalsIgnoreCase("yes")) {
//                     RecipeManager.moveToPrivate(recipe);
//                     System.out.println("Recipe is now private.");
//                 }
//             }
//         } else {
//             System.out.println("Invalid recipe number.");
//         }
//     }

//     static void editRecipe() {
//         System.out.println("\nEdit Recipe");
//         System.out.println("1. Edit Private Recipes");
//         System.out.println("2. Edit Public Recipes");
//         System.out.print("Choose an option: ");
//         int choice = scanner.nextInt();
//         scanner.nextLine();

//         List<Recipe> recipesToEdit = choice == 1 ?
//             RecipeManager.getPrivateRecipes(UserManager.getLoggedInUser()) : RecipeManager.getPublicRecipes();

//         if (recipesToEdit.isEmpty()) {
//             System.out.println("No recipes available to edit.");
//             return;
//         }

//         displayRecipes(recipesToEdit);
//         System.out.print("Enter recipe number to edit: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < recipesToEdit.size()) {
//             Recipe recipe = recipesToEdit.get(index);
//             updateRecipe(recipe);
//         } else {
//             System.out.println("Invalid recipe number.");
//         }
//     }

//     static void updateRecipe(Recipe recipe) {
//         System.out.print("Enter new dish name: ");
//         recipe.dishName = scanner.nextLine();
//         System.out.print("Enter new ingredients: ");
//         recipe.ingredients = scanner.nextLine();
//         System.out.print("Enter new recipe details: ");
//         recipe.recipeDetails = scanner.nextLine();
//         System.out.println("Recipe updated successfully.");
//     }

//     static void deleteRecipe() {
//         List<Recipe> userRecipes = new ArrayList<>();
//         userRecipes.addAll(RecipeManager.getPrivateRecipes(UserManager.getLoggedInUser()));
//         userRecipes.addAll(RecipeManager.getPublicRecipes());

//         if (userRecipes.isEmpty()) {
//             System.out.println("No recipes available to delete.");
//             return;
//         }

//         displayRecipes(userRecipes);
//         System.out.print("Enter recipe number to delete: ");
//         int index = scanner.nextInt() - 1;
//         scanner.nextLine();

//         if (index >= 0 && index < userRecipes.size()) {
//             Recipe recipe = userRecipes.get(index);

//             if (!recipe.createdBy.equals(UserManager.getLoggedInUser())) {
//                 System.out.println("You can only delete recipes you created.");
//             } else {
//                 System.out.println("Are you sure you want to delete this recipe? (yes/no): ");
//                 if (scanner.nextLine().equalsIgnoreCase("yes")) {
//                     RecipeManager.deleteRecipe(recipe);
//                     System.out.println("Recipe deleted successfully.");
//                 } else {
//                     System.out.println("Recipe deletion canceled.");
//                 }
//             }
//         } else {
//             System.out.println("Invalid recipe number.");
//         }
//     }

//     static void logout() {
//         UserManager.logout();
//         System.out.println("Logged out successfully.");
//     }

//     static void displayRecipes(List<Recipe> recipes) {
//         for (int i = 0; i < recipes.size(); i++) {
//             System.out.println((i + 1) + ". " + recipes.get(i).dishName);
//         }
//     }

//     static void displayRecipeDetails(Recipe recipe) {
//         System.out.println("Dish Name: " + recipe.dishName);
//         System.out.println("Ingredients: " + recipe.ingredients);
//         System.out.println("Recipe Details: " + recipe.recipeDetails);
//         System.out.println("Created By: " + recipe.createdBy);
//     }
// }
