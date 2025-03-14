const prompt = require("prompt-sync")();

class Validation {
    static validateUsername(username) {
        if (!username || username.trim().length < 3) {
            throw new Error("Username must be at least 3 characters long.");
        }
    }

    static validateEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!email || !emailRegex.test(email)) {
            throw new Error("Invalid email format.");
        }
    }

    static validatePassword(password) {
        if (!password || password.length < 6) {
            throw new Error("Password must be at least 6 characters long.");
        }
    }

    static validateDishType(type) {
        const validTypes = ["veg", "non-veg", "chinese"];
        if (!validTypes.includes(type.toLowerCase())) {
            throw new Error(`Dish type must be one of the following: ${validTypes.join(", ")}`);
        }
    }

    static validateDishName(name) {
        if (!name || name.trim().length === 0) {
            throw new Error("Dish name cannot be empty.");
        }
    }

    static validateDishPrice(price) {
        if (isNaN(price) || price <= 0) {
            throw new Error("Dish price must be a positive number.");
        }
    }

    static validateOrderQuantity(quantity) {
        if (isNaN(quantity) || quantity <= 0) {
            throw new Error("Order quantity must be a positive integer.");
        }
    }
}


class User {
    constructor(username, email, password) {
        Validation.validateUsername(username);
        Validation.validateEmail(email);
        Validation.validatePassword(password);
        this.username = username;
        this.email = email;
        this.password = password;
        this.orders = [];
        this.chatHistory = [];
    }
}

class Admin {
    constructor(username, password) {
        Validation.validateUsername(username);
        Validation.validatePassword(password);
        this.username = username;
        this.password = password;
    }
}

class Dish {
    constructor(type, name, price) {
        Validation.validateDishType(type);
        Validation.validateDishName(name);
        Validation.validateDishPrice(price);
        this.type = type;
        this.name = name;
        this.price = price;
    }
}

class Order {
    constructor(dish, price, time) {
        this.dish = dish;
        this.price = price;
        this.time = time;
        this.status = "pending";
        this.info = "";
        this.feedback = null;
    }
}

class ZomotaoApp {
    constructor() {
        this.chatHistory = [];
        this.users = [];
        this.admin = new Admin("admin", "admin123");
        this.dishes = [];
    }

    mainMenu() {
        while (true) {
            console.log("\n--- Zomotao App ---");
            console.log("1. Admin Login");
            console.log("2. Login");
            console.log("3. Register");
            console.log("4. Exit");

            let choice = prompt("Choose an option: ");
            switch (choice) {
                case "1":
                    this.adminLogin();
                    break;
                case "2":
                    this.userLogin(prompt);
                    break;
                case "3":
                    this.registerUser();
                    break;
                case "4":
                    console.log("Exiting the app. Goodbye!");
                    return;
                default:
                    console.log("Invalid option. Try again.");
            }
        }
    }

    registerUser(prompt) {
        console.log("\n--- Register ---");
        try {
            let username = prompt("Enter your username: ");
            let email = prompt("Enter your email: ");
            let password = prompt("Enter your password: ");

            Validation.validateUsername(username);
            Validation.validateEmail(email);
            Validation.validatePassword(password);

            if (this.users.some(user => user.email === email)) {
                console.log("Email already registered. Please log in.");
                return;
            }

            this.users.push(new User(username, email, password));
            console.log("Registration successful. Please log in.");
        } catch (error) {
            console.log(`Error: ${error.message}`);
        }
    }

    userLogin(prompt) {
        console.log("\n--- User Login ---");
        let email = prompt("Enter your email: ");
        let password = prompt("Enter your password: ");

        let user = this.users.find(user => user.email === email && user.password === password);
        if (user) {
            this.userDashboard(user);
        } else {
            console.log("Invalid email or password. Try again.");
        }
    }

    adminLogin(prompt) {
        console.log("\n--- Admin Login ---");
        let username = prompt("Enter admin username: ");
        let password = prompt("Enter admin password: ");

        if (username === this.admin.username && password === this.admin.password) {
            this.adminDashboard();
        } else {
            console.log("Invalid admin credentials. Try again.");
        }
    }

    userDashboard(user) {
        while (true) {
            console.log(`\n--- Welcome, ${user.username} ---`);
            console.log("1. View Profile");
            console.log("2. All Dishes");
            console.log("3. Your History");
            console.log("4. Chat with Admin");
            console.log("5. Logout");

            let choice = prompt("Choose an option: ");
            switch (choice) {
                case "1":
                    this.viewProfile(user, prompt);
                    break;
                case "2":
                    this.viewDishes(user, prompt);
                    break;
                case "3":
                    this.viewHistory(user, prompt);
                    break;
                case "4":
                    this.chatWithAdmin(user);
                    break;
                case "5":
                    console.log("Logged out successfully.");
                    return;
                default:
                    console.log("Invalid option. Try again.");
            }
        }
    }

    adminDashboard() {
        while (true) {
            console.log("\n--- Admin Dashboard ---");
            console.log("1. Create Menu");
            console.log("2. All History");
            console.log("3. Chat with Users");
            console.log("4. Logout");

            let choice = prompt("Choose an option: ");
            switch (choice) {
                case "1":
                    this.createMenu(prompt);
                    break;
                case "2":
                    this.viewAllHistory(prompt);
                    break;
                case "3":
                    this.chatWithUsers(prompt);
                    break;
                case "4":
                    console.log("Admin logged out successfully.");
                    return;
                default:
                    console.log("Invalid option. Try again.");
            }
        }
    }

    viewProfile(user, prompt) {
        console.log("\n--- Your Profile ---");
        console.log(`Username: ${user.username}`);
        console.log(`Email: ${user.email}`);
        let edit = prompt("Do you want to edit your profile? (yes/no): ");
        if (edit === "yes") {
            user.username = prompt("Enter new username: ");
            user.password = prompt("Enter new password: ");
            console.log("Profile updated successfully.");
        }
    }

    viewDishes(user, prompt) {
        console.log("\n--- All Dishes ---");
        if (this.dishes.length === 0) {
            console.log("No dishes available. Contact admin to add dishes.");
            return;
        }

        let filter = prompt("Do you want to filter dishes? (veg/non-veg/chinese/none): ");
        let filteredDishes = this.dishes;
        if (filter !== "none") {
            filteredDishes = this.dishes.filter(dish => dish.type === filter);
        }

        console.log("Available Dishes:");
        filteredDishes.forEach((dish, index) => {
            console.log(`${index + 1}. ${dish.name} - ₹${dish.price}`);
        });

        let choice = prompt("Enter the number of the dish to order: ");
        let selectedDish = filteredDishes[choice - 1];
        if (selectedDish) {
            try {
                let quantity = parseInt(prompt("Enter the quantity: "));
                Validation.validateOrderQuantity(quantity);
                let confirm = prompt(`Confirm order for ${quantity} ${selectedDish.name}(s) at ₹${selectedDish.price * quantity}? (yes/no): `);
                if (confirm.toLowerCase() === "yes") {
                    let time = new Date().toLocaleString();
                    user.orders.push(new Order(selectedDish.name, selectedDish.price, time, quantity));
                    console.log("Dish ordered successfully.");
                } else {
                    console.log("Order cancelled.");
                }
            } catch (error) {
                console.log(`Error: ${error.message}`);
            }
        } else {
            console.log("Invalid choice. Try again.");
        }  
    }
    viewHistory(user , prompt) {
        console.log("\n--- Your Order History ---");
        let orders = user.orders;
        if (orders.length === 0) {
            console.log("No orders found.");
            return;
        }

        orders.forEach((order, index) => {
            console.log(`${index + 1}. ${order.dish} - ${order.price} - ${order.time} - ${order.status}`);
            if (order.feedback) {
                console.log(`  Feedback: ${order.feedback}`);
            }
        });

        let choice = prompt("Enter the number of the order to view details: ");
        let selectedOrder = orders[choice - 1];
        if (selectedOrder) {
            console.log(`Dish: ${selectedOrder.dish}`);
            console.log(`Price: ${selectedOrder.price}`);
            console.log(`Time: ${selectedOrder.time}`);
            console.log(`Status: ${selectedOrder.status}`);
            console.log(`Info: ${selectedOrder.info}`);

            if (selectedOrder.status === "pending") {
                let cancel = prompt("Do you want to cancel this order? (yes/no): ");
                if (cancel.toLowerCase() === "yes") {
                    selectedOrder.status = "cancelled";
                    selectedOrder.info = prompt("Write a reason for cancellation: ");
                    console.log("Order cancelled.");
                }
            } else if (selectedOrder.status === "completed" && !selectedOrder.feedback) {
                let feedback = prompt("Provide feedback for this order: ");
                selectedOrder.feedback = feedback;
                console.log("Thank you for your feedback!");
            } else if (selectedOrder.feedback) {
                console.log("You have already provided feedback for this order.");
            }
        } else {
            console.log("Invalid choice. Try again.");
        }
    }

    chatWithAdmin(user, prompt) {
        console.log("\n--- Chat with Admin ---");
        const userEmail = user.email;

        if (!user.chatHistory) {
            user.chatHistory = [];
        }

        console.log("Chat History:");
        user.chatHistory.forEach(chat => {
            console.log(`${chat.sender === "user" ? "You" : "Admin"}: ${chat.message}`);
        });

        const chatLoop = () => {
            let message ;
            console.log(`Chat started with Admin for user ${user.username}.`);
            while ((message = prompt("Enter your message (or 'exit' to leave):")) !== "exit") {
                this.chatHistory.push({ sender: user.username, message });
            }            if (message.toLowerCase() === "exit") {
                console.log("Exiting chat...");
                return;
            }
            user.chatHistory.push({ sender: "user", message });
            console.log("Message sent to admin.");
            chatLoop();
        };

        chatLoop();
    }

    createMenu(prompt) {
        console.log("\n--- Create Menu ---");
        while (true) {
            try {
                let type = prompt("Enter dish type (veg/non-veg/chinese): ");
                let name = prompt("Enter dish name: ");
                let price = prompt("Enter dish price: ");

                Validation.validateDishType(type);
                Validation.validateDishName(name);
                Validation.validateDishPrice(price);

                this.dishes.push(new Dish(type, name, price));
                console.log("Dish added to the menu.");
            } catch (error) {
                console.log(`Error: ${error.message}`);
            }

            let addMore = prompt("Do you want to add more dishes? (yes/no): ");
            if (addMore !== "yes") {
                break;
            }
        }
    }
    viewAllHistory(prompt) {
        console.log("\n--- All Order History ---");
        this.users.forEach(user => {
            console.log(`User: ${user.email}`);
            user.orders.forEach((order, index) => {
                console.log(`${index + 1}. ${order.dish} - ₹${order.price * order.quantity} (Qty: ${order.quantity}) - ${order.time} - ${order.status}`);
                if (order.feedback) {
                    console.log(`  Feedback: ${order.feedback}`);
                }
                if (order.info) {
                    console.log(`  Info: ${order.info}`);
                }
            });
        });

        let email = prompt("Enter user email to view details: ");
        let user = this.users.find(u => u.email === email);
        if (user) {
            user.orders.forEach((order, index) => {
                console.log(`${index + 1}. ${order.dish} - ₹${order.price * order.quantity} (Qty: ${order.quantity}) - ${order.time} - ${order.status}`);
            });

            let choice = prompt("Enter the number of the order to update status: ");
            let selectedOrder = user.orders[choice - 1];
            if (selectedOrder) {
                if (selectedOrder.status === "completed" || selectedOrder.status === "cancelled") {
                    console.log("This order is already finalized and cannot be updated.");
                    return;
                }

                let status = prompt("Enter new status (in progress/completed/cancelled): ");
                selectedOrder.status = status;
                if (status === "in progress") {
                    selectedOrder.info = prompt("Provide additional info for the in-progress order: ");
                } else if (status === "cancelled") {
                    selectedOrder.info = prompt("Write about cancellation reason: ");
                } else if (status === "completed") {
                    selectedOrder.info = prompt("Write about order delivery: ");
                }
                console.log("Order status updated.");
            } else {
                console.log("Invalid choice. Try again.");
            }
        } else {
            console.log("No orders found for this user.");
        }
    }


    chatWithUsers(prompt) {
        console.log("\n--- Chat with Users ---");
        this.users.forEach((user, index) => {
            console.log(`${index + 1}. ${user.email}`);
        });

        let choice = prompt("Enter the number of the user to chat with: ");
        let selectedUser = this.users[choice - 1];
        if (selectedUser) {
            const userEmail = selectedUser.email;

            if (!selectedUser.chatHistory) {
                selectedUser.chatHistory = [];
            }

            console.log(`\nChat History with ${selectedUser.username}:`);
            selectedUser.chatHistory.forEach(chat => {
                console.log(`${chat.sender === "admin" ? "You" : "User"}: ${chat.message}`);
            });

            const chatLoop = () => {
                // let message = prompt("Enter your message (type 'exit' to end chat): ");
                 let message;
                 console.log("Admin is now chatting with users...");
                 while ((message = prompt("Enter admin message (or 'exit' to leave):")) !== "exit") {
                     this.chatHistory.push({ sender: "Admin", message });
                 }
                if (message.toLowerCase() === "exit") {
                    console.log("Exiting chat...");
                    return;
                }
                selectedUser.chatHistory.push({ sender: "admin", message });
                console.log("Message sent to user.");
                chatLoop();
            };

            chatLoop();
        } else {
            console.log("Invalid choice. Try again.");
        }
    }
}


module.exports = {
    User,
    Admin,
    Dish,
    Order,
    ZomotaoApp
};

