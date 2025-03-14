// prompt function
function prompt(query) {
  return new Promise((resolve) => rl.question(query, resolve));
}

class User {
  constructor(username, email, password) {
    this.username = username;
    this.email = email;
    this.password = password;
    this.profile = {};
  }
}

class Post {
  constructor(id, name, postType, description, author) {
    this.id = id;
    this.name = name;
    this.postType = postType;
    this.description = description;
    this.author = author;
    this.likes = 0;
    this.comments = [];
  }
}

class MessengerChat {
  constructor(userId1, userId2) {
    this.users = [userId1, userId2];
    this.messages = [];
  }

  addMessage(sender, message) {
    this.messages.push({ sender, message });
  }

  displayChat() {
    console.log("\nChat History:");
    this.messages.forEach(msg => {
      console.log(`${msg.sender}: ${msg.message}`);
    });
  }

  hasUser(userId) {
    return this.users.includes(userId);
  }
}

class LinkedInApp {
  constructor() {
    this.users = [];
    this.currentUser = null;
    this.posts = [];
    this.postIdCounter = 1;
    this.messengerChats = new Map();
  }

 

  register(prompt) {
    const username = prompt("Enter username: ");
    if (this.users.some(user => user.username === username)) {
      console.log("Username already exists. Please choose another username.");
      return;
    }
    const email = prompt("Enter email: ");
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      console.log("Invalid email format. Please enter a valid email.");
      return;
    }
    if (this.users.some(user => user.email === email)) {
      console.log("Email already registered. Please use another email.");
      return;
    }
    const password = prompt("Enter password: ");
    if (password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password) || !/[!@#$%^&*]/.test(password)) {
      console.log("Password must be at least 8 characters long and include letters, numbers, and a special character.");
      return;
    }
    this.users.push(new User(username, email, password));
    console.log("Registration successful!");
  }

  login(prompt) {
    const username = prompt("Enter username: ");
    const password = prompt("Enter password: ");
    if (!username || !password) {
      console.log("Username and password cannot be empty.");
      return;
    }
    const user = this.users.find(u => u.username === username && u.password === password);
    if (user) {
      this.currentUser = user;
      console.log("Login successful!");
    } else {
      console.log("Invalid username or password.");
    }
  }

  logout() {
    this.currentUser = null;
    console.log("Logged out successfully.");
  }

  displayProfile(profile) {
    console.log("\n--- Profile Details ---");
    console.log(`Username: ${this.currentUser.username}`);
    console.log(`Email: ${this.currentUser.email}`);
    console.log(`Status: ${profile.status || "N/A"}`);
    console.log(`Tagline: ${profile.tagline || "N/A"}`);
    console.log(`Description: ${profile.description || "N/A"}`);

    if (profile.experience && profile.experience.length > 0) {
      console.log("\nExperience:");
      profile.experience.forEach((exp, index) => {
        console.log(`  ${index + 1}. Company: ${exp.company}, Job Description: ${exp.jobDescription}, Mode: ${exp.mode}, Join Date: ${exp.joinDate}, End Date: ${exp.endDate}`);
      });
    } else {
      console.log("Experience: N/A");
    }

    if (profile.education && profile.education.length > 0) {
      console.log("\nEducation:");
      profile.education.forEach((edu, index) => {
        console.log(`  ${index + 1}. School: ${edu.school}, Class: ${edu.className}, Percentage: ${edu.percentage}, Year: ${edu.yearFrom} to ${edu.yearTo}`);
      });
    } else {
      console.log("Education: N/A");
    }

    console.log(`\nSkills: ${profile.skills ? profile.skills.join(", ") : "N/A"}`);
  }

  viewProfile(prompt) {
    if (!this.currentUser.profile) this.currentUser.profile = {};

    if (Object.keys(this.currentUser.profile).length > 0) {
      this.displayProfile(this.currentUser.profile);
      const editOption = prompt("Do you want to edit your profile? (yes/no): ");
      if (editOption === "yes") {
        this.editProfile();
      } else {
        const deleteOption = prompt("Do you want to delete your complete profile? (yes/no): ");
        if (deleteOption === "yes") {
          this.currentUser.profile = {};
          console.log("Profile deleted successfully. Returning to the main menu.");
        }
      }
      return;
    }

    const isStudent = prompt("Are you a student or looking for a job? (student/job): ");
    this.currentUser.profile.status = isStudent;

    const tagline = prompt("Enter your profile tagline: ");
    this.currentUser.profile.tagline = tagline;

    const addDescription = prompt("Do you want to add a description? (yes/no): ");
    if (addDescription.toLowerCase() === "yes") {
      const description = prompt("Enter your description: ");
      this.currentUser.profile.description = description;
    }

    const addExperience = prompt("Do you want to add experience? (yes/no): ");
    if (addExperience.toLowerCase() === "yes") {
      this.currentUser.profile.experience = [];
      while (true) {
        const company = prompt("Enter company name: ");
        const jobDescription = prompt("Enter job description: ");
        const mode = prompt("Enter mode (e.g., remote/on-site): ");
        const joinDate = prompt("Enter join date: ");
        const endDate = prompt("Enter end date (or 'present'): ");

        this.currentUser.profile.experience.push({ company, jobDescription, mode, joinDate, endDate });

        const addMore = prompt("Do you want to add more experiences? (yes/no): ");
        if (addMore.toLowerCase() === "no") break;
      }
    }

    const addEducation = prompt("Do you want to add education? (yes/no): ");
    if (addEducation.toLowerCase() === "yes") {
      this.currentUser.profile.education = [];
      while (true) {
        const school = prompt("Enter school/college name: ");
        const className = prompt("Enter class/degree: ");
        const percentage = prompt("Enter percentage: ");
        const yearFrom = prompt("Enter year from: ");
        const yearTo = prompt("Enter year to: ");

        this.currentUser.profile.education.push({ school, className, percentage, yearFrom, yearTo });

        const addMore = prompt("Do you want to add more education? (yes/no): ");
        if (addMore.toLowerCase() === "no") break;
      }
    }

    const addSkills = prompt("Do you want to add skills? (yes/no): ");
    if (addSkills.toLowerCase() === "yes") {
      const skills = prompt("Enter skills (comma-separated): ");
      this.currentUser.profile.skills = skills.split(",").map(skill => skill.trim());
    }

    const confirm = prompt("Do you want to confirm all details? (yes/no): ");
    if (confirm.toLowerCase() === "yes") {
      console.log("Profile updated successfully!");
    } else {
      console.log("Profile update canceled.");
    }
  }

  editProfile(prompt) {
    this.displayProfile(this.currentUser.profile);
    const editOption = prompt("What do you want to edit? (username/email/tagline/description/experience/education/skills): ");

    switch (editOption) {
      case "username":
        this.currentUser.username = prompt("Enter new username: ");
        break;
      case "email":
        this.currentUser.email = prompt("Enter new email: ");
        break;
      case "tagline":
        this.currentUser.profile.tagline = prompt("Enter new tagline: ");
        break;
      case "description":
        this.currentUser.profile.description = prompt("Enter new description: ");
        break;
      case "experience":
        console.log("Current Experiences:");
        this.currentUser.profile.experience.forEach((exp, index) => {
          console.log(`  ${index + 1}. Company: ${exp.company}, Job Description: ${exp.jobDescription}, Mode: ${exp.mode}, Join Date: ${exp.joinDate}, End Date: ${exp.endDate}`);
        });
        const experienceIndex = prompt("Enter the index of the experience to edit: ");
        const updatedExperience = {
          company: prompt("Enter company name: "),
          jobDescription: prompt("Enter job description: "),
          mode: prompt("Enter mode: "),
          joinDate: prompt("Enter join date: "),
          endDate: prompt("Enter end date: ")
        };
        this.currentUser.profile.experience[experienceIndex - 1] = updatedExperience;
        break;
      case "education":
        console.log("Current Education:");
        this.currentUser.profile.education.forEach((edu, index) => {
          console.log(`  ${index + 1}. School: ${edu.school}, Class: ${edu.className}, Percentage: ${edu.percentage}, Year: ${edu.yearFrom} to ${edu.yearTo}`);
        });
        const educationIndex = prompt("Enter the index of the education to edit: ");
        const updatedEducation = {
          school: prompt("Enter school/college name: "),
          className: prompt("Enter class/degree: "),
          percentage: prompt("Enter percentage: "),
          yearFrom: prompt("Enter year from: "),
          yearTo: prompt("Enter year to: ")
        };
        this.currentUser.profile.education[educationIndex - 1] = updatedEducation;
        break;
      case "skills":
        this.currentUser.profile.skills = (prompt("Enter new skills (comma-separated): ")).split(",").map(skill => skill.trim());
        break;
      default:
        console.log("Invalid option.");
    }
    console.log("Profile updated successfully!");
  }

  createPost(prompt) {
    if (!this.currentUser) {
      console.log("Please log in to create a post.");
      return;
    }

    const existingPostChoice = prompt("Do you want to create a new post? (yes/no): ");
    if (existingPostChoice.toLowerCase() === "no") {
      console.log("Redirecting to your dashboard...");
      return; // No options are shown; user is redirected.
    }

    const name = prompt("Enter post name: ");
    const postType = prompt("Enter post type: ");
    const description = prompt("Enter post description: ");

    const newPost = new Post(this.postIdCounter++, name, postType, description, this.currentUser.username);
    this.posts.push(newPost);
    console.log("Post created successfully!");
  }

  displayAllPosts(prompt) {
    if (this.posts.length === 0) {
      console.log("No posts available.");
      return;
    }

    console.log("\n--- All Posts ---");
    this.posts.forEach(post => {
      console.log(`${post.id}. ${post.name} (${post.postType}) by ${post.author}`);
    });

    const postId = parseInt(prompt("Enter the post number to view details: "), 10);
    const post = this.posts.find(p => p.id === postId);

    if (post) {
      console.log(`\n--- Post Details ---`);
      console.log(`Name: ${post.name}`);
      console.log(`Type: ${post.postType}`);
      console.log(`Description: ${post.description}`);
      console.log(`Author: ${post.author}`);
      console.log(`Likes: ${post.likes}`);
      console.log("Comments:");
      post.comments.forEach((comment, index) => {
        console.log(`  ${index + 1}. ${comment}`);
      });

      let actions = ["like", "comment"];
      if (post.author === this.currentUser.username) {
        actions.push("edit", "delete");
      }

      const actionChoice = prompt(`Do you want to ${actions.join("/")} this post? (none to skip): `);
      switch (actionChoice.toLowerCase()) {
        case "like":
          if (!post.likedBy || !post.likedBy.includes(this.currentUser.username)) {
            post.likes++;
            post.likedBy = post.likedBy || [];
            post.likedBy.push(this.currentUser.username);
            console.log("You liked this post!");
          } else {
            console.log("You have already liked this post.");
          }
          break;

        case "comment":
          const comment = prompt("Enter your comment: ");
          post.comments.push(`${this.currentUser.username}: ${comment}`);
          console.log("Comment added successfully!");
          break;

        case "edit":
          if (post.author === this.currentUser.username) {
            post.name = prompt("Enter new post name: ");
            post.postType = prompt("Enter new post type: ");
            post.description = prompt("Enter new post description: ");
            console.log("Post updated successfully!");
          } else {
            console.log("You are not authorized to edit this post.");
          }
          break;

        case "delete":
          if (post.author === this.currentUser.username) {
            const confirmDelete = prompt("Are you sure you want to delete this post? (yes/no): ");
            if (confirmDelete.toLowerCase() === "yes") {
              this.posts = this.posts.filter(p => p.id !== post.id);
              console.log("Post deleted successfully!");
            }
          } else {
            console.log("You are not authorized to delete this post.");
          }
          break;

        case "none":
          console.log("No action performed.");
          break;

        default:
          console.log("Invalid option.");
      }
    } else {
      console.log("Post not found.");
    }
  }

  messengerChat(prompt) {
    if (!this.currentUser) {
      console.log("Please log in to chat.");
      return;
    }

    console.log("\n--- Registered Users ---");
    this.users.forEach((user, index) => {
      if (user.username !== this.currentUser.username) {
        console.log(`${index + 1}. ${user.username}`);
      }
    });

    const recipientIndex = parseInt(prompt("Enter the number of the user to start chat with: "), 10) - 1;
    const recipient = this.users[recipientIndex];

    if (!recipient || recipient.username === this.currentUser.username) {
      console.log("Invalid selection. Exiting chat.");
      return;
    }

    let chatKey = `${this.currentUser.username}_${recipient.username}`;
    let chat = this.messengerChats.get(chatKey);

    if (!chat) {
      chatKey = `${recipient.username}_${this.currentUser.username}`;
      chat = this.messengerChats.get(chatKey);
    }

    if (!chat) {
      chat = new MessengerChat(this.currentUser.username, recipient.username);
      this.messengerChats.set(chatKey, chat);
    }

    console.log(`\nChat with ${recipient.username}:`);
    chat.displayChat();

    let exitChat = false;
    while (!exitChat) {
      const message = prompt("Enter your message: ");
      if (message.toLowerCase() === 'exit') {
        exitChat = true;
      } else {
        chat.addMessage(this.currentUser.username, message);
        chat.displayChat();
      }
    }

    console.log("Exiting chat.");
  }

  displayAllUsers() {
    if (this.users.length === 0) {
      console.log("No users registered.");
      return;
    }

    console.log("\n--- Registered Users ---");
    this.users.forEach((user, index) => {
      console.log(`${index + 1}. ${user.username} - ${user.profile.tagline || "No tagline available"}`);
    });

    const userIndex = parseInt(prompt("Enter the number of the user to view their profile: "), 10) - 1;

    if (userIndex >= 0 && userIndex < this.users.length) {
      const selectedUser = this.users[userIndex];
      console.log(`\n--- Profile of ${selectedUser.username} ---`);

      if (Object.keys(selectedUser.profile).length > 0) {
        this.displayProfile(selectedUser.profile);
      } else {
        console.log("This user has not set up their profile yet.");
      }
    } else {
      console.log("Invalid selection.");
    }
  }

  mainMenu() {
    while (true) {
      console.log("\n--- LinkedIn App ---");
      if (!this.currentUser) {
        console.log("1. Register\n2. Login\n3. Exit");
        const choice = prompt("Choose an option: ");

        if (choice === "1") this.register();
        else if (choice === "2") this.login();
        else if (choice === "3") break;
        else console.log("Invalid choice.");
      } else {
        console.log("1. View Profile\n2. Create Post\n3. View All Posts\n4. View all Users\n5. Messengers\n6. Logout");
        const choice = prompt("Choose an option: ");

        if (choice === "1") this.viewProfile();
        else if (choice === "2") this.createPost();
        else if (choice === "3") this.displayAllPosts();
        else if (choice === "4") this.displayAllUsers();
        else if (choice === "5") this.messengerChat();
        else if (choice === "6") this.logout();
        else console.log("Invalid choice.");
      }
    }
  }
}

// const app = new LinkedInApp();
// app.mainMenu();
export  { LinkedInApp, Post, User};

