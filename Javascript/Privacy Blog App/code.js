
const prompt = require("prompt-sync")();

class InputValidator {
  static validateUsername(username) {
    return username !== null && username.length >= 3;
  }
  static validateEmail(email) {
    if (email === null) return false;
    const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/;
    return emailRegex.test(email);
  }
  static validatePassword(password) {
    return password !== null && password.length >= 6;
  }
  static isNotEmpty(input) {
    return input !== null && input.trim() !== '';
  }
}

function generateBlogID() {
  return '_' + Math.random().toString(36).substr(2, 9);
}

class Blog {
  constructor(blogTitle, blogType, blogDescription, isPrivate, createdBy) {
    this.id = generateBlogID();
    this.metadata = {
      blogTitle,
      blogType,
      blogDescription
    };
    this.flags = {
      isPrivate
    };
    this.createdBy = createdBy;
  }
}

class UserManager {
    static users = new Map();
    static loggedInUser = null;
  
    static register(username, email, password) {
      if (this.users.has(username)) {
        return false;
      }
      const userProfile = {
        username: username,
        email: email,
        password: password,
        additionalData: {
          createdOn: new Date()
        }
      };
      this.users.set(username, userProfile);
      return true;
    }
  
    static login(username, password) {
      if (this.users.has(username)) {
        const user = this.users.get(username);
        if (user.password === password) {
          this.loggedInUser = username;
          return true;
        }
      }
      return false;
    }
  
    static getLoggedInUser() {
      return this.loggedInUser;
    }
  
    static logout() {
      this.loggedInUser = null;
    }
  
    static updateProfile(oldUsername, newUsername, newEmail) {
      if (!this.users.has(oldUsername)) return false;
      const userProfile = this.users.get(oldUsername);
      userProfile.username = newUsername;
      userProfile.email = newEmail;
      
      if (oldUsername !== newUsername) {
        this.users.delete(oldUsername);
        this.users.set(newUsername, userProfile);
        this.loggedInUser = newUsername;
        BlogManager.updateBlogCreator(oldUsername, newUsername);
      }
      return true;
    }
  
    static deleteProfile(username) {
      if (!this.users.has(username)) {
        console.log("User does not exist.");
        return false;
      }
  
      // Remove user's blogs
      BlogManager.deleteAllUserBlogs(username);
  
      // Remove user profile
      this.users.delete(username);
  
      // Log out user
      if (this.loggedInUser === username) {
        this.logout();
      }
  
      console.log(`Profile of ${username} has been permanently deleted.`);
      return true;
    }
  }
  

class BlogManager {
  static publicBlogs = new Map();
  static privateBlogs = new Map();
  static createBlog(blogTitle, blogType, blogDescription, isPrivate, createdBy) {
    const blog = new Blog(blogTitle, blogType, blogDescription, isPrivate, createdBy);
    if (isPrivate) {
      if (!this.privateBlogs.has(createdBy)) {
        this.privateBlogs.set(createdBy, new Map());
      }
      this.privateBlogs.get(createdBy).set(blog.id, blog);
    } else {
      this.publicBlogs.set(blog.id, blog);
    }
  }

  static getPublicBlogs() {
    return Array.from(this.publicBlogs.values());
  }

  static getPrivateBlogs(username) {
    if (this.privateBlogs.has(username)) {
      return Array.from(this.privateBlogs.get(username).values());
    }
    return [];
  }

  static moveToPublic(blog) {
    blog.flags.isPrivate = false;
    if (this.privateBlogs.has(blog.createdBy)) {
      this.privateBlogs.get(blog.createdBy).delete(blog.id);
    }
    this.publicBlogs.set(blog.id, blog);
  }

  static moveToPrivate(blog) {
    blog.flags.isPrivate = true;
    this.publicBlogs.delete(blog.id);
    if (!this.privateBlogs.has(blog.createdBy)) {
      this.privateBlogs.set(blog.createdBy, new Map());
    }
    this.privateBlogs.get(blog.createdBy).set(blog.id, blog);
  }

  static deleteBlog(blog) {
    if (blog.flags.isPrivate) {
      if (this.privateBlogs.has(blog.createdBy)) {
        this.privateBlogs.get(blog.createdBy).delete(blog.id);
      }
    } else {
      this.publicBlogs.delete(blog.id);
    }
  }
    static deleteAllUserBlogs(username) {
      // Delete user's private blogs
      if (this.privateBlogs.has(username)) {
        this.privateBlogs.delete(username);
      }
  
      // Delete user's public blogs
      for (let [blogID, blog] of this.publicBlogs.entries()) {
        if (blog.createdBy === username) {
          this.publicBlogs.delete(blogID);
        }
      }
    }
  
  static updateBlogCreator(oldUsername, newUsername) {
    for (let blog of this.publicBlogs.values()) {
      if (blog.createdBy === oldUsername) {
        blog.createdBy = newUsername;
      }
    }
    if (this.privateBlogs.has(oldUsername)) {
      const blogsMap = this.privateBlogs.get(oldUsername);
      for (let blog of blogsMap.values()) {
        blog.createdBy = newUsername;
      }
      this.privateBlogs.delete(oldUsername);
      this.privateBlogs.set(newUsername, blogsMap);
    }
  }
}

class BlogApp {
  static main() {
    while (true) {
      if (UserManager.getLoggedInUser() === null) {
        this.showWelcomeMenu();
      } else {
        this.showDashboard();
      }
    }
  }

  static showWelcomeMenu() {
    console.log("Welcome to Blog App");
    console.log("1. Register");
    console.log("2. Login");
    const choice = prompt("Choose an option: ");

    switch (choice) {
      case '1':
        this.register(prompt);
        break;
      case '2':
        this.login();
        break;
      default:
        console.log("Invalid option. Try again.");
    }
  }

 static register() {
    const username = prompt("Enter username: ");
    const email = prompt("Enter email: ");
    const password = prompt("Enter password: ");
    if (!InputValidator.validateUsername(username)) {
      console.log("Username must be at least 3 characters long.");
    } else if (!InputValidator.validateEmail(email)) {
      console.log("Invalid email format.");
    } else if (!InputValidator.validatePassword(password)) {
      console.log("Password must be at least 6 characters long.");
    } else if (!UserManager.register(username, email, password)) {
      console.log("Username already exists. Try another.");
    } else {
      console.log("Registration successful. Please login.");
    }
  }

  static login() {
    const username = prompt("Enter username: ");
    const password = prompt("Enter password: ");

    if (UserManager.login(username, password)) {
      console.log("Login successful. Welcome " + username + "!");
    } else {
      console.log("Invalid username or password.");
    }
  }

  static showDashboard() {
    console.log("\nDashboard");
    console.log("1. Create Blog");
    console.log("2. View Private Blogs");
    console.log("3. View Public Blogs");
    console.log("4. Edit Blog");
    console.log("5. Delete Blog");
    console.log("6. View Profile");
    console.log("7. Logout");
    const choice = prompt("Choose an option: ");
    switch (choice) {
      case '1':
        this.createBlog();
        break;
      case '2':
        this.viewPrivateBlogs();
        break;
      case '3':
        this.viewPublicBlogs();
        break;
      case '4':
        this.editBlog();
        break;
      case '5':
        this.deleteBlog();
        break;
      case '6':
        this.viewProfile();
        break;
      case '7':
        this.logout();
        break;
      default:
        console.log("Invalid option. Try again.");
    }
  }

  static createBlog() {
    const blogTitle = prompt("Enter blog title: ");
    const blogType = prompt("Enter blog type: ");
    const blogDescription = prompt("Enter blog description: ");
    const isPrivate = prompt("Do you want to make it private? (yes/no)") === 'yes';

    if (
      !InputValidator.isNotEmpty(blogTitle) ||
      !InputValidator.isNotEmpty(blogType) ||
      !InputValidator.isNotEmpty(blogDescription)
    ) {
      console.log("All fields must be filled in.");
      return;
    }
    BlogManager.createBlog(
      blogTitle,
      blogType,
      blogDescription,
      isPrivate,
      UserManager.getLoggedInUser()
    );
    console.log("Blog created successfully.");
  }

  static viewPrivateBlogs() {
    const userPrivateBlogs = BlogManager.getPrivateBlogs(UserManager.getLoggedInUser());
    if (userPrivateBlogs.length === 0) {
      console.log("No private blogs found.");
      return;
    }
    this.displayBlogs(userPrivateBlogs);
    const index = parseInt(prompt("Enter blog number to view details: ")) - 1;
    if (index >= 0 && index < userPrivateBlogs.length) {
      const blog = userPrivateBlogs[index];
      this.displayBlogDetails(blog);
      if (prompt("Do you want to make it public? (yes/no)") === 'yes') {
        BlogManager.moveToPublic(blog);
        console.log("Blog is now public.");
      }
    } else {
      console.log("Invalid blog number.");
    }
  }

  static viewPublicBlogs() {
    const blogs = BlogManager.getPublicBlogs();
    if (blogs.length === 0) {
      console.log("No public blogs found.");
      return;
    }
    this.displayBlogs(blogs);
    const index = parseInt(prompt("Enter blog number to view details: ")) - 1;
    if (index >= 0 && index < blogs.length) {
      const blog = blogs[index];
      this.displayBlogDetails(blog);
      if (blog.createdBy === UserManager.getLoggedInUser()) {
        if (prompt("Do you want to make it private? (yes/no)") === 'yes') {
          BlogManager.moveToPrivate(blog);
          console.log("Blog is now private.");
        }
      }
    } else {
      console.log("Invalid blog number.");
    }
  }

  static viewProfile() {
    const currentUsername = UserManager.getLoggedInUser();
    const userProfile = UserManager.users.get(currentUsername);
  
    console.log(`Profile of ${userProfile.username}:`);
    console.log("Email: " + userProfile.email);
  
    const userPrivateBlogs = BlogManager.getPrivateBlogs(userProfile.username);
    const userPublicBlogs = BlogManager.getPublicBlogs().filter(blog => blog.createdBy === userProfile.username);
  
    console.log("Private Blogs: ", userPrivateBlogs.map(b => b.metadata.blogTitle));
    console.log("Public Blogs: ", userPublicBlogs.map(b => b.metadata.blogTitle));
  
    const editChoice = prompt("Do you want to edit your profile? (yes/no)");
  
    if (editChoice === 'yes') {
      const newUsername = prompt("Enter new username: ");
      const newEmail = prompt("Enter new email: ");
      if (InputValidator.validateUsername(newUsername) && InputValidator.validateEmail(newEmail)) {
        if (UserManager.updateProfile(currentUsername, newUsername, newEmail)) {
          console.log("Profile updated successfully.");
        } else {
          console.log("Failed to update profile.");
        }
      } else {
        console.log("Invalid username or email.");
      }
    } else if (prompt("Do you want to delete your profile? (yes/no)") === 'yes') {
      if (UserManager.deleteProfile(currentUsername)) {
        console.log("Profile deleted successfully.");
      } else {
        console.log("Error deleting profile.");
      }
    }
  }
  

  static  editBlog() {
    console.log("\nEdit Blog");
    console.log("1. Edit Private Blogs");
    console.log("2. Edit Public Blogs");
    const choice = prompt("Choose an option: ");

    let blogsToEdit = choice === '1'
      ? BlogManager.getPrivateBlogs(UserManager.getLoggedInUser())
      : BlogManager.getPublicBlogs();
    if (blogsToEdit.length === 0) {
      console.log("No blogs available to edit.");
      return;
    }
    this.displayBlogs(blogsToEdit);
    const index = parseInt(prompt("Enter blog number to edit: ")) - 1;

    if (index >= 0 && index < blogsToEdit.length) {
      const blog = blogsToEdit[index];
      console.log("Editing blog: ", blog.metadata.blogTitle);
      const newTitle = prompt("Enter new title");
      const newType = prompt("Enter new type: ");
      const newDescription = prompt("Enter new description: ");
      blog.metadata.blogTitle = newTitle || blog.metadata.blogType;
      blog.metadata.blogType = newType || blog.metadata.blogType;
      blog.metadata.blogDescription = newDescription || blog.metadata.blogDescription;
      console.log("Blog updated successfully.");
    } else {
      console.log("Invalid blog number.");
    }
  }

  static  deleteBlog() {
    console.log("\nDelete Blog");
    console.log("1. Delete Private Blogs");
    console.log("2. Delete Public Blogs");
    const choice = prompt("Choose an option: ");

    let blogsToDelete = choice === '1'
      ? BlogManager.getPrivateBlogs(UserManager.getLoggedInUser())
      : BlogManager.getPublicBlogs();
    if (blogsToDelete.length === 0) {
      console.log("No blogs available to delete.");
      return;
    }
    this.displayBlogs(blogsToDelete);
    const index = parseInt(prompt("Enter blog number to delete: ")) - 1;

    if (index >= 0 && index < blogsToDelete.length) {
      const blog = blogsToDelete[index];
       // Check if the blog is public and if the logged-in user is the creator
       if (!blog.flags.isPrivate && blog.createdBy !== UserManager.getLoggedInUser()) {
        console.log("You cannot delete a public blog created by someone else.");
        return;
      }
      BlogManager.deleteBlog(blog);
      console.log("Blog deleted successfully.");
    } else {
      console.log("Invalid blog number.");
    }
  }

  static logout() {
    UserManager.logout();
    console.log("Logged out successfully.");
  }

  static  displayBlogs(blogs) {
    blogs.forEach((blog, index) => {
      console.log(`${index + 1}. ${blog.metadata.blogTitle} (Type: ${blog.metadata.blogType})`);
    });
  }

  static displayBlogDetails(blog) {
    console.log("\nBlog Title: ", blog.metadata.blogTitle);
    console.log("Type: ", blog.metadata.blogType);
    console.log("Description: ", blog.metadata.blogDescription);
    console.log("Created By: ", blog.createdBy);
  }
}

// Start the Blog App
BlogApp.main();

// module.exports = { UserManager, BlogManager, BlogApp, InputValidator}
// const prompt = require("prompt-sync")();

// class InputValidator {
//    // Implement InputValidator Method
// }

// function generateBlogID() {
//   return '_' + Math.random().toString(36).substr(2, 9);
// }

// class Blog {
//    // Implement Blog 
// }

// class UserManager {
//     // Implement UserManager 
//   }
  

// class BlogManager {
//  // Implement BlogManager
// }

// class BlogApp {
//   static main() {
//     while (true) {
//       if (UserManager.getLoggedInUser() === null) {
//         this.showWelcomeMenu();
//       } else {
//         this.showDashboard();
//       }
//     }
//   }

//   static showWelcomeMenu() {
//     console.log("Welcome to Blog App");
//     console.log("1. Register");
//     console.log("2. Login");
//     const choice = prompt("Choose an option: ");

//     switch (choice) {
//       case '1':
//         this.register(prompt);
//         break;
//       case '2':
//         this.login();
//         break;
//       default:
//         console.log("Invalid option. Try again.");
//     }
//   }

//   register(prompt) {
//     const username = prompt("Enter username: ");
//     const email = prompt("Enter email: ");
//     const password = prompt("Enter password: ");
//     if (!InputValidator.validateUsername(username)) {
//       console.log("Username must be at least 3 characters long.");
//     } else if (!InputValidator.validateEmail(email)) {
//       console.log("Invalid email format.");
//     } else if (!InputValidator.validatePassword(password)) {
//       console.log("Password must be at least 6 characters long.");
//     } else if (!UserManager.register(username, email, password)) {
//       console.log("Username already exists. Try another.");
//     } else {
//       console.log("Registration successful. Please login.");
//     }
//   }

//   login(prompt) {
//     const username = prompt("Enter username: ");
//     const password = prompt("Enter password: ");

//     if (UserManager.login(username, password)) {
//       console.log("Login successful. Welcome " + username + "!");
//     } else {
//       console.log("Invalid username or password.");
//     }
//   }

//   static showDashboard() {
//     console.log("\nDashboard");
//     console.log("1. Create Blog");
//     console.log("2. View Private Blogs");
//     console.log("3. View Public Blogs");
//     console.log("4. Edit Blog");
//     console.log("5. Delete Blog");
//     console.log("6. View Profile");
//     console.log("7. Logout");
//     const choice = prompt("Choose an option: ");
//     switch (choice) {
//       case '1':
//         this.createBlog();
//         break;
//       case '2':
//         this.viewPrivateBlogs();
//         break;
//       case '3':
//         this.viewPublicBlogs();
//         break;
//       case '4':
//         this.editBlog();
//         break;
//       case '5':
//         this.deleteBlog();
//         break;
//       case '6':
//         this.viewProfile();
//         break;
//       case '7':
//         this.logout();
//         break;
//       default:
//         console.log("Invalid option. Try again.");
//     }
//   }

//   createBlog(prompt) {
//     const blogTitle = prompt("Enter blog title: ");
//     const blogType = prompt("Enter blog type: ");
//     const blogDescription = prompt("Enter blog description: ");
//     const isPrivate = prompt("Do you want to make it private? (yes/no)") === 'yes';

//     if (
//       !InputValidator.isNotEmpty(blogTitle) ||
//       !InputValidator.isNotEmpty(blogType) ||
//       !InputValidator.isNotEmpty(blogDescription)
//     ) {
//       console.log("All fields must be filled in.");
//       return;
//     }
//     BlogManager.createBlog(
//       blogTitle,
//       blogType,
//       blogDescription,
//       isPrivate,
//       UserManager.getLoggedInUser()
//     );
//     console.log("Blog created successfully.");
//   }

//   viewPrivateBlogs(prompt) {
//       // Implement viewPrivateBlogs 
//   }

//   viewPublicBlogs(prompt) {
//    // Implement viewPublicBlogs 
//   }

//   viewProfile(prompt) {
//     // Implement viewprofile   
//   }
  

//   editBlog(prompt) {
//    // Implement editBlog Method
//   }

//   deleteBlog(prompt) {
//     // Implement deleteBlog   
//   }

//   logout() {
//     UserManager.logout();
//     console.log("Logged out successfully.");
//   }

//   displayBlogs(blogs) {
//     blogs.forEach((blog, index) => {
//       console.log(`${index + 1}. ${blog.metadata.blogTitle} (Type: ${blog.metadata.blogType})`);
//     });
//   }

//   displayBlogDetails(blog) {
//     console.log("\nBlog Title: ", blog.metadata.blogTitle);
//     console.log("Type: ", blog.metadata.blogType);
//     console.log("Description: ", blog.metadata.blogDescription);
//     console.log("Created By: ", blog.createdBy);
//   }
// }

// exports = { UserManager, BlogManager, BlogApp, InputValidator}