import java.util.*;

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

public class RecipeApp {

    static Scanner scanner = new Scanner(System.in);
    static Map<String, String> users = new HashMap<>();
    static List<Recipe> publicRecipes = new ArrayList<>();
    static Map<String, List<Recipe>> privateRecipes = new HashMap<>();
    static String loggedInUser = null;

    public static void main(String[] args) {
        while (true) {
            if (loggedInUser == null) {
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
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.print("Enter email ID: ");
        String email = scanner.nextLine();

        if (users.containsKey(username)) {
            System.out.println("Username already exists. Try another.");
        } else {
            users.put(username, password);
            System.out.println("Registration successful. Please login.");
        }
    }

    static void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (users.containsKey(username) && users.get(username).equals(password)) {
            loggedInUser = username;
            System.out.println("Login successful. Welcome " + loggedInUser + "!");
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

        Recipe recipe = new Recipe(dishName, ingredients, recipeDetails, isPrivate, loggedInUser);
        if (isPrivate) {
            privateRecipes.computeIfAbsent(loggedInUser, k -> new ArrayList<>()).add(recipe);
        } else {
            publicRecipes.add(recipe);
        }

        System.out.println("Recipe created successfully.");
    }

    static void viewPrivateRecipes() {
        List<Recipe> userPrivateRecipes = privateRecipes.getOrDefault(loggedInUser, new ArrayList<>());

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
                recipe.isPrivate = false;
                userPrivateRecipes.remove(recipe);
                publicRecipes.add(recipe);
                System.out.println("Recipe is now public.");
            }
        } else {
            System.out.println("Invalid recipe number.");
        }
    }

    static void viewPublicRecipes() {
        if (publicRecipes.isEmpty()) {
            System.out.println("No public recipes found.");
            return;
        }

        displayRecipes(publicRecipes);
        System.out.print("Enter recipe number to view details: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < publicRecipes.size()) {
            Recipe recipe = publicRecipes.get(index);
            displayRecipeDetails(recipe);

            if (recipe.createdBy.equals(loggedInUser)) {
                System.out.print("Do you want to make it private? (yes/no): ");
                if (scanner.nextLine().equalsIgnoreCase("yes")) {
                    recipe.isPrivate = true;
                    publicRecipes.remove(recipe);
                    privateRecipes.computeIfAbsent(loggedInUser, k -> new ArrayList<>()).add(recipe);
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

        List<Recipe> recipesToEdit;

        if (choice == 1) {
            recipesToEdit = privateRecipes.getOrDefault(loggedInUser, new ArrayList<>());
        } else if (choice == 2) {
            recipesToEdit = publicRecipes;
        } else {
            System.out.println("Invalid option.");
            return;
        }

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

            if (!recipe.createdBy.equals(loggedInUser)) {
                System.out.println("You can only edit the ingredients and description of public recipes created by others.");
                System.out.print("Enter new ingredients: ");
                recipe.ingredients = scanner.nextLine();
                System.out.print("Enter new recipe details: ");
                recipe.recipeDetails = scanner.nextLine();
                System.out.println("Recipe updated successfully.");
            } else {
                System.out.print("Enter new dish name: ");
                recipe.dishName = scanner.nextLine();
                System.out.print("Enter new ingredients: ");
                recipe.ingredients = scanner.nextLine();
                System.out.print("Enter new recipe details: ");
                recipe.recipeDetails = scanner.nextLine();
                System.out.println("Recipe updated successfully.");
            }
        } else {
            System.out.println("Invalid recipe number.");
        }
    }

    static void deleteRecipe() {
        List<Recipe> userRecipes = new ArrayList<>();
        userRecipes.addAll(privateRecipes.getOrDefault(loggedInUser, new ArrayList<>()));
        userRecipes.addAll(publicRecipes);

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

            if (!recipe.createdBy.equals(loggedInUser)) {
                System.out.println("You can only delete recipes you created.");
            } else {
                System.out.println("Are you sure you want to delete this recipe? (yes/no): ");
                if (scanner.nextLine().equalsIgnoreCase("yes")) {
                    if (recipe.isPrivate) {
                        privateRecipes.get(loggedInUser).remove(recipe);
                    } else {
                        publicRecipes.remove(recipe);
                    }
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
        loggedInUser = null;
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
