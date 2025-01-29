// Simple LinkedIn-like app in JavaScript
const readline = require('readline');

const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout
});

let users = [];
let currentUser = null;
let posts = [];
let postIdCounter = 1;


function prompt(question) {
  return new Promise(resolve => rl.question(question, resolve));
}

async function register() {
  const username = await prompt("Enter username: ");
  if (users.some(user => user.username === username)) {
    console.log("Username already exists. Please choose another username.");
    return;
  }
  const email = await prompt("Enter email: ");
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email)) {
    console.log("Invalid email format. Please enter a valid email.");
    return;
  }
  if (users.some(user => user.email === email)) {
    console.log("Email already registered. Please use another email.");
    return;
  }
  const password = await prompt("Enter password: ");
  if (password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password) || !/[!@#$%^&*]/.test(password)) {
    console.log(
      "Password must be at least 8 characters long and include letters, numbers, and a special character."
    );
    return;
  }
  users.push({ username, email, password, profile: {} });
  console.log("Registration successful!");
}

async function login() {
  const username = await prompt("Enter username: ");
  const password = await prompt("Enter password: ");
  if (!username || !password) {
    console.log("Username and password cannot be empty.");
    return;
  }
  const user = users.find(u => u.username === username && u.password === password);
  if (user) {
    currentUser = user;
    console.log("Login successful!");
  } else {
    console.log("Invalid username or password.");
  }
}

function logout() {
  currentUser = null;
  console.log("Logged out successfully.");
}

function displayProfile(profile) {
  console.log("\n--- Profile Details ---");
  console.log(`Username: ${currentUser.username}`);
  console.log(`Email: ${currentUser.email}`);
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



async function viewProfile() {
    if (!currentUser.profile) currentUser.profile = {};
  
    if (Object.keys(currentUser.profile).length > 0) {
      displayProfile(currentUser.profile);
      const editOption = await prompt("Do you want to edit your profile? (yes/no): ");
      if (editOption.toLowerCase() === "yes") {
        await editProfile();
      } else {
        const deleteOption = await prompt("Do you want to delete your complete profile? (yes/no): ");
        if (deleteOption.toLowerCase() === "yes") {
          currentUser.profile = {};
          console.log("Profile deleted successfully. Returning to the main menu.");
        }
      }
      return;
    }
  
    const isStudent = await prompt("Are you a student or looking for a job? (student/job): ");
    currentUser.profile.status = isStudent;
  
    const tagline = await prompt("Enter your profile tagline: ");
    currentUser.profile.tagline = tagline;
  
    const addDescription = await prompt("Do you want to add a description? (yes/no): ");
    if (addDescription.toLowerCase() === "yes") {
      const description = await prompt("Enter your description: ");
      currentUser.profile.description = description;
    }
  
    const addExperience = await prompt("Do you want to add experience? (yes/no): ");
    if (addExperience.toLowerCase() === "yes") {
      currentUser.profile.experience = [];
      while (true) {
        const company = await prompt("Enter company name: ");
        const jobDescription = await prompt("Enter job description: ");
        const mode = await prompt("Enter mode (e.g., remote/on-site): ");
        const joinDate = await prompt("Enter join date: ");
        const endDate = await prompt("Enter end date (or 'present'): ");
  
        currentUser.profile.experience.push({ company, jobDescription, mode, joinDate, endDate });
  
        const addMore = await prompt("Do you want to add more experiences? (yes/no): ");
        if (addMore.toLowerCase() === "no") break;
      }
    }
  
    const addEducation = await prompt("Do you want to add education? (yes/no): ");
    if (addEducation.toLowerCase() === "yes") {
      currentUser.profile.education = [];
      while (true) {
        const school = await prompt("Enter school/college name: ");
        const className = await prompt("Enter class/degree: ");
        const percentage = await prompt("Enter percentage: ");
        const yearFrom = await prompt("Enter year from: ");
        const yearTo = await prompt("Enter year to: ");
  
        currentUser.profile.education.push({ school, className, percentage, yearFrom, yearTo });
  
        const addMore = await prompt("Do you want to add more education? (yes/no): ");
        if (addMore.toLowerCase() === "no") break;
      }
    }
  
    const addSkills = await prompt("Do you want to add skills? (yes/no): ");
    if (addSkills.toLowerCase() === "yes") {
      const skills = await prompt("Enter skills (comma-separated): ");
      currentUser.profile.skills = skills.split(",").map(skill => skill.trim());
    }
  
    const confirm = await prompt("Do you want to confirm all details? (yes/no): ");
    if (confirm.toLowerCase() === "yes") {
      console.log("Profile updated successfully!");
    } else {
      console.log("Profile update canceled.");
    }
  }

async function editProfile() {
    displayProfile(currentUser.profile);
    const editOption = await prompt("What do you want to edit? (username/email/tagline/description/experience/education/skills): ");
  
    switch (editOption) {
      case "username":
        currentUser.username = await prompt("Enter new username: ");
        break;
      case "email":
        currentUser.email = await prompt("Enter new email: ");
        break;
      case "tagline":
        currentUser.profile.tagline = await prompt("Enter new tagline: ");
        break;
      case "description":
        currentUser.profile.description = await prompt("Enter new description: ");
        break;
      case "experience":
        console.log("Current Experiences:");
        currentUser.profile.experience.forEach((exp, index) => {
          console.log(`  ${index + 1}. Company: ${exp.company}, Job Description: ${exp.jobDescription}, Mode: ${exp.mode}, Join Date: ${exp.joinDate}, End Date: ${exp.endDate}`);
        });
        const experienceIndex = await prompt("Enter the index of the experience to edit: ");
        const updatedExperience = {
          company: await prompt("Enter company name: "),
          jobDescription: await prompt("Enter job description: "),
          mode: await prompt("Enter mode: "),
          joinDate: await prompt("Enter join date: "),
          endDate: await prompt("Enter end date: ")
        };
        currentUser.profile.experience[experienceIndex - 1] = updatedExperience;
        break;
      case "education":
        console.log("Current Education:");
        currentUser.profile.education.forEach((edu, index) => {
          console.log(`  ${index + 1}. School: ${edu.school}, Class: ${edu.className}, Percentage: ${edu.percentage}, Year: ${edu.yearFrom} to ${edu.yearTo}`);
        });
        const educationIndex = await prompt("Enter the index of the education to edit: ");
        const updatedEducation = {
          school: await prompt("Enter school/college name: "),
          className: await prompt("Enter class/degree: "),
          percentage: await prompt("Enter percentage: "),
          yearFrom: await prompt("Enter year from: "),
          yearTo: await prompt("Enter year to: ")
        };
        currentUser.profile.education[educationIndex - 1] = updatedEducation;
        break;
      case "skills":
        currentUser.profile.skills = (await prompt("Enter new skills (comma-separated): ")).split(",").map(skill => skill.trim());
        break;
      default:
        console.log("Invalid option.");
    }
    console.log("Profile updated successfully!");
  }
  
  async function createPost() {
    if (!currentUser) {
        console.log("Please log in to create a post.");
        return;
    }

    const existingPostChoice = await prompt("Do you want to create a new post? (yes/no): ");
    if (existingPostChoice.toLowerCase() === "no") {
        console.log("Redirecting to your dashboard...");
        return; // No options are shown; user is redirected.
    }

    const name = await prompt("Enter post name: ");
    const postType = await prompt("Enter post type: ");
    const description = await prompt("Enter post description: ");

    const newPost = {
        id: postIdCounter++,
        name,
        postType,
        description,
        author: currentUser.username,
        likes: 0,
        comments: []
    };

    posts.push(newPost);
    console.log("Post created successfully!");
}

  async function displayAllPosts() {
    if (posts.length === 0) {
        console.log("No posts available.");
        return;
    }

    console.log("\n--- All Posts ---");
    posts.forEach(post => {
        console.log(`${post.id}. ${post.name} (${post.postType}) by ${post.author}`);
    });

    const postId = parseInt(await prompt("Enter the post number to view details: "), 10);
    const post = posts.find(p => p.id === postId);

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
        if (post.author === currentUser.username) {
            actions.push("edit", "delete");
        }

        const actionChoice = await prompt(`Do you want to ${actions.join("/")} this post? (none to skip): `);
        switch (actionChoice.toLowerCase()) {
            case "like":
                if (!post.likedBy || !post.likedBy.includes(currentUser.username)) {
                    post.likes++;
                    post.likedBy = post.likedBy || [];
                    post.likedBy.push(currentUser.username);
                    console.log("You liked this post!");
                } else {
                    console.log("You have already liked this post.");
                }
                break;

            case "comment":
                const comment = await prompt("Enter your comment: ");
                post.comments.push(`${currentUser.username}: ${comment}`);
                console.log("Comment added successfully!");
                break;

            case "edit":
                if (post.author === currentUser.username) {
                    post.name = await prompt("Enter new post name: ");
                    post.postType = await prompt("Enter new post type: ");
                    post.description = await prompt("Enter new post description: ");
                    console.log("Post updated successfully!");
                } else {
                    console.log("You are not authorized to edit this post.");
                }
                break;

            case "delete":
                if (post.author === currentUser.username) {
                    const confirmDelete = await prompt("Are you sure you want to delete this post? (yes/no): ");
                    if (confirmDelete.toLowerCase() === "yes") {
                        posts = posts.filter(p => p.id !== post.id);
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

const messengerChats = new Map();

async function messengerChat() {
    if (!currentUser) {
        console.log("Please log in to chat.");
        return;
    }

    console.log("\n--- Registered Users ---");
    users.forEach((user, index) => {
        if (user.username !== currentUser.username) {
            console.log(`${index + 1}. ${user.username}`);
        }
    });

    const recipientIndex = parseInt(await prompt("Enter the number of the user to start chat with: "), 10) - 1;
    const recipient = users[recipientIndex];

    if (!recipient || recipient.username === currentUser.username) {
        console.log("Invalid selection. Exiting chat.");
        return;
    }

    let chatKey = `${currentUser.username}_${recipient.username}`;
    let chat = messengerChats.get(chatKey);

    if (!chat) {
        chatKey = `${recipient.username}_${currentUser.username}`;
        chat = messengerChats.get(chatKey);
    }

    if (!chat) {
        chat = new MessengerChat(currentUser.username, recipient.username);
        messengerChats.set(chatKey, chat);
    }

    console.log(`\nChat with ${recipient.username}:`);
    chat.displayChat();

    let exitChat = false;
    while (!exitChat) {
        const message = await prompt("Enter your message: ");
        if (message.toLowerCase() === 'exit') {
            exitChat = true;
        } else {
            chat.addMessage(currentUser.username, message);
            chat.displayChat();
        }
    }

    console.log("Exiting chat.");
}

async function displayAllUsers() {
  if (users.length === 0) {
      console.log("No users registered.");
      return;
  }

  console.log("\n--- Registered Users ---");
  users.forEach((user, index) => {
      console.log(`${index + 1}. ${user.username} - ${user.profile.tagline || "No tagline available"}`);
  });

  const userIndex = parseInt(await prompt("Enter the number of the user to view their profile: "), 10) - 1;

  if (userIndex >= 0 && userIndex < users.length) {
      const selectedUser = users[userIndex];
      console.log(`\n--- Profile of ${selectedUser.username} ---`);

      if (Object.keys(selectedUser.profile).length > 0) {
          displayProfile(selectedUser.profile);
      } else {
          console.log("This user has not set up their profile yet.");
      }
  } else {
      console.log("Invalid selection.");
  }
}
  async function mainMenu() {
    while (true) {
      console.log("\n--- LinkedIn App ---");
      if (!currentUser) {
        console.log("1. Register\n2. Login\n3. Exit");
        const choice = await prompt("Choose an option: ");
  
        if (choice === "1") await register();
        else if (choice === "2") await login();
        else if (choice === "3") break;
        else console.log("Invalid choice.");
      } else {
        console.log("1. View Profile\n2. Create Post\n3. View All Posts\n4. View all Users\n5. Messengers\n6. Logout");
        const choice = await prompt("Choose an option: ");
  
        if (choice === "1") await viewProfile();
        else if (choice === "2") await createPost();
        else if (choice === "3") await displayAllPosts();
        else if (choice === "4") await displayAllUsers();
        else if (choice== "5")  await messengerChat();
        else if (choice === "6") logout();
        else console.log("Invalid choice.");
      }
    }
  }

mainMenu();




// +++++++++++++++++++++++++++++++

// const readline = require('readline');

// const rl = readline.createInterface({
//   input: process.stdin,
//   output: process.stdout
// });

// class User {
//   constructor(username, email, password) {
//     this.username = username;
//     this.email = email;
//     this.password = password;
//     this.profile = {};
//   }
// }

// class Post {
//   constructor(id, name, postType, description, author) {
//     this.id = id;
//     this.name = name;
//     this.postType = postType;
//     this.description = description;
//     this.author = author;
//     this.likes = 0;
//     this.comments = [];
//   }
// }

// class MessengerChat {
//   constructor(userId1, userId2) {
//     this.users = [userId1, userId2];
//     this.messages = [];
//   }

//   addMessage(sender, message) {
//     this.messages.push({ sender, message });
//   }

//   displayChat() {
//     console.log("\nChat History:");
//     this.messages.forEach(msg => {
//       console.log(`${msg.sender}: ${msg.message}`);
//     });
//   }

//   hasUser(userId) {
//     return this.users.includes(userId);
//   }
// }

// class LinkedInApp {
//   constructor() {
//     this.users = [];
//     this.currentUser = null;
//     this.posts = [];
//     this.postIdCounter = 1;
//     this.messengerChats = new Map();
//   }

//   prompt(question) {
//     return new Promise(resolve => rl.question(question, resolve));
//   }

//   async register() {
//     const username = await this.prompt("Enter username: ");
//     if (this.users.some(user => user.username === username)) {
//       console.log("Username already exists. Please choose another username.");
//       return;
//     }
//     const email = await this.prompt("Enter email: ");
//     const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
//     if (!emailRegex.test(email)) {
//       console.log("Invalid email format. Please enter a valid email.");
//       return;
//     }
//     if (this.users.some(user => user.email === email)) {
//       console.log("Email already registered. Please use another email.");
//       return;
//     }
//     const password = await this.prompt("Enter password: ");
//     if (this.validatePassword(password)) {
//       this.users.push(new User(username, email, password));
//       console.log("Registration successful!");
//     }
//   }

//   validatePassword(password) {
//     if (password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password) || !/[!@#$%^&*]/.test(password)) {
//       console.log("Password must be at least 8 characters long and include letters, numbers, and a special character.");
//       return false;
//     }
//     return true;
//   }

//   async login() {
//     const username = await this.prompt("Enter username: ");
//     const password = await this.prompt("Enter password: ");
//     if (!username || !password) {
//       console.log("Username and password cannot be empty.");
//       return;
//     }
//     const user = this.users.find(u => u.username === username && u.password === password);
//     if (user) {
//       this.currentUser = user;
//       console.log("Login successful!");
//     } else {
//       console.log("Invalid username or password.");
//     }
//   }

//   logout() {
//     this.currentUser = null;
//     console.log("Logged out successfully.");
//   }

//   displayProfile() {
//     const profile = this.currentUser.profile;
//     console.log("\n--- Profile Details ---");
//     console.log(`Username: ${this.currentUser.username}`);
//     console.log(`Email: ${this.currentUser.email}`);
//     console.log(`Status: ${profile.status || "N/A"}`);
//     console.log(`Tagline: ${profile.tagline || "N/A"}`);
//     console.log(`Description: ${profile.description || "N/A"}`);
//     this.displayExperience(profile);
//     this.displayEducation(profile);
//     console.log(`\nSkills: ${profile.skills ? profile.skills.join(", ") : "N/A"}`);
//   }

//   displayExperience(profile) {
//     if (profile.experience && profile.experience.length > 0) {
//       console.log("\nExperience:");
//       profile.experience.forEach((exp, index) => {
//         console.log(`  ${index + 1}. Company: ${exp.company}, Job Description: ${exp.jobDescription}, Mode: ${exp.mode}, Join Date: ${exp.joinDate}, End Date: ${exp.endDate}`);
//       });
//     } else {
//       console.log("Experience: N/A");
//     }
//   }

//   displayEducation(profile) {
//     if (profile.education && profile.education.length > 0) {
//       console.log("\nEducation:");
//       profile.education.forEach((edu, index) => {
//         console.log(`  ${index + 1}. School: ${edu.school}, Class: ${edu.className}, Percentage: ${edu.percentage}, Year: ${edu.yearFrom} to ${edu.yearTo}`);
//       });
//     } else {
//       console.log("Education: N/A");
//     }
//   }

//   async viewProfile() {
//     if (!this.currentUser.profile) this.currentUser.profile = {};
//     if (Object.keys(this.currentUser.profile).length > 0) {
//       this.displayProfile();
//       const editOption = await this.prompt("Do you want to edit your profile? (yes/no): ");
//       if (editOption === "yes") {
//         await this.editProfile();
//       } else {
//         const deleteOption = await this.prompt("Do you want to delete your complete profile? (yes/no): ");
//         if (deleteOption === "yes") {
//           this.currentUser.profile = {};
//           console.log("Profile deleted successfully. Returning to the main menu.");
//         }
//       }
//       return;
//     }
//     await this.createProfile();
//   }

//   async createProfile() {
//     const isStudent = await this.prompt("Are you a student or looking for a job? (student/job): ");
//     this.currentUser.profile.status = isStudent;
//     this.currentUser.profile.tagline = await this.prompt("Enter your profile tagline: ");
//     if (await this.prompt("Do you want to add a description? (yes/no): ") === "yes") {
//       this.currentUser.profile.description = await this.prompt("Enter your description: ");
//     }
//     await this.addExperience();
//     await this.addEducation();
//     await this.addSkills();
//     if (await this.prompt("Do you want to confirm all details? (yes/no): ") === "yes") {
//       console.log("Profile updated successfully!");
//     } else {
//       console.log("Profile update canceled.");
//     }
//   }

//   async addExperience() {
//     if (await this.prompt("Do you want to add experience? (yes/no): ") === "yes") {
//       this.currentUser.profile.experience = [];
//       while (true) {
//         const company = await this.prompt("Enter company name: ");
//         const jobDescription = await this.prompt("Enter job description: ");
//         const mode = await this.prompt("Enter mode (e.g., remote/on-site): ");
//         const joinDate = await this.prompt("Enter join date: ");
//         const endDate = await this.prompt("Enter end date (or 'present'): ");
//         this.currentUser.profile.experience.push({ company, jobDescription, mode, joinDate, endDate });
//         if (await this.prompt("Do you want to add more experiences? (yes/no): ") === "no") break;
//       }
//     }
//   }

//   async addEducation() {
//     if (await this.prompt("Do you want to add education? (yes/no): ") === "yes") {
//       this.currentUser.profile.education = [];
//       while (true) {
//         const school = await this.prompt("Enter school/college name: ");
//         const className = await this.prompt("Enter class/degree: ");
//         const percentage = await this.prompt("Enter percentage: ");
//         const yearFrom = await this.prompt("Enter year from: ");
//         const yearTo = await this.prompt("Enter year to: ");
//         this.currentUser.profile.education.push({ school, className, percentage, yearFrom, yearTo });
//         if (await this.prompt("Do you want to add more education? (yes/no): ") === "no") break;
//       }
//     }
//   }

//   async addSkills() {
//     if (await this.prompt("Do you want to add skills? (yes/no): ")  === "yes") {
//       const skills = await this.prompt("Enter skills (comma-separated): ");
//       this.currentUser.profile.skills = skills.split(",").map(skill => skill.trim());
//     }
//   }

//   async editProfile() {
//     this.displayProfile();
//     const editOption = await this.prompt("What do you want to edit? (username/email/tagline/description/experience/education/skills): ");
//     switch (editOption) {
//       case "username":
//         this.currentUser.username = await this.prompt("Enter new username: ");
//         break;
//       case "email":
//         this.currentUser.email = await this.prompt("Enter new email: ");
//         break;
//       case "tagline":
//         this.currentUser.profile.tagline = await this.prompt("Enter new tagline: ");
//         break;
//       case "description":
//         this.currentUser.profile.description = await this.prompt("Enter new description: ");
//         break;
//       case "experience":
//         await this.editExperience();
//         break;
//       case "education":
//         await this.editEducation();
//         break;
//       case "skills":
//         this.currentUser.profile.skills = (await this.prompt("Enter new skills (comma-separated): ")).split(",").map(skill => skill.trim());
//         break;
//       default:
//         console.log("Invalid option.");
//     }
//     console.log("Profile updated successfully!");
//   }

//   async editExperience() {
//     console.log("Current Experiences:");
//     this.currentUser.profile.experience.forEach((exp, index) => {
//       console.log(`  ${index + 1}. Company: ${exp.company}, Job Description: ${exp.jobDescription}, Mode: ${exp.mode}, Join Date: ${exp.joinDate}, End Date: ${exp.endDate}`);
//     });
//     const experienceIndex = await this.prompt("Enter the index of the experience to edit: ");
//     const updatedExperience = {
//       company: await this.prompt("Enter company name: "),
//       jobDescription: await this.prompt("Enter job description: "),
//       mode: await this.prompt("Enter mode: "),
//       joinDate: await this.prompt("Enter join date: "),
//       endDate: await this.prompt("Enter end date: ")
//     };
//     this.currentUser.profile.experience[experienceIndex - 1] = updatedExperience;
//   }

//   async editEducation() {
//     console.log("Current Education:");
//     this.currentUser.profile.education.forEach((edu, index) => {
//       console.log(`  ${index + 1}. School: ${edu.school}, Class: ${edu.className}, Percentage: ${edu.percentage}, Year: ${edu.yearFrom} to ${edu.yearTo}`);
//     });
//     const educationIndex = await this.prompt("Enter the index of the education to edit: ");
//     const updatedEducation = {
//       school: await this.prompt("Enter school/college name: "),
//       className: await this.prompt("Enter class/degree: "),
//       percentage: await this.prompt("Enter percentage: "),
//       yearFrom: await this.prompt("Enter year from: "),
//       yearTo: await this.prompt("Enter year to: ")
//     };
//     this.currentUser.profile.education[educationIndex - 1] = updatedEducation;
//   }

//   async createPost() {
//     if (!this.currentUser) {
//       console.log("Please log in to create a post.");
//       return;
//     }
//     if (await this.prompt("Do you want to create a new post? (yes/no): ") === "no") {
//       console.log("Redirecting to your dashboard...");
//       return;
//     }
//     const name = await this.prompt("Enter post name: ");
//     const postType = await this.prompt("Enter post type: ");
//     const description = await this.prompt("Enter post description: ");
//     const newPost = new Post(this.postIdCounter++, name, postType, description, this.currentUser.username);
//     this.posts.push(newPost);
//     console.log("Post created successfully!");
//   }

//   async displayAllPosts() {
//     if (this.posts.length === 0) {
//       console.log("No posts available.");
//       return;
//     }
//     console.log("\n--- All Posts ---");
//     this.posts.forEach(post => {
//       console.log(`${post.id}. ${post.name} (${post.postType}) by ${post.author}`);
//     });
//     const postId = parseInt(await this.prompt("Enter the post number to view details: "), 10);
//     const post = this.posts.find(p => p.id === postId);
//     if (post) {
//       await this.handlePostActions(post);
//     } else {
//       console.log("Post not found.");
//     }
//   }

//   async handlePostActions(post) {
//     console.log(`\n--- Post Details ---`);
//     console.log(`Name: ${post.name}`);
//     console.log(`Type: ${post.postType}`);
//     console.log(`Description: ${post.description}`);
//     console.log(`Author: ${post.author}`);
//     console.log(`Likes: ${post.likes}`);
//     console.log("Comments:");
//     post.comments.forEach((comment, index) => {
//       console.log(`  ${index + 1}. ${comment}`);
//     });
//     let actions = ["like", "comment"];
//     if (post.author === this.currentUser.username) {
//       actions.push("edit", "delete");
//     }
//     const actionChoice = await this.prompt(`Do you want to ${actions.join("/")} this post? (none to skip): `);
//     await this.performPostAction(actionChoice, post);
//   }

//   async performPostAction(actionChoice, post) {
//     switch (actionChoice ) {
//       case "like":
//         if (!post.likedBy || !post.likedBy.includes(this.currentUser.username)) {
//           post.likes++;
//           post.likedBy = post.likedBy || [];
//           post.likedBy.push(this.currentUser.username);
//           console.log("You liked this post!");
//         } else {
//           console.log("You have already liked this post.");
//         }
//         break;
//       case "comment":
//         const comment = await this.prompt("Enter your comment: ");
//         post.comments.push(`${this.currentUser.username}: ${comment}`);
//         console.log("Comment added successfully!");
//         break;
//       case "edit":
//         if (post.author === this.currentUser.username) {
//           post.name = await this.prompt("Enter new post name: ");
//           post.postType = await this.prompt("Enter new post type: ");
//           post.description = await this.prompt("Enter new post description: ");
//           console.log("Post updated successfully!");
//         } else {
//           console.log("You are not authorized to edit this post.");
//         }
//         break;
//       case "delete":
//         if (post.author === this.currentUser.username) {
//           const confirmDelete = await this.prompt("Are you sure you want to delete this post? (yes/no): ");
//           if (confirmDelete === "yes") {
//             this.posts = this.posts.filter(p => p.id !== post.id);
//             console.log("Post deleted successfully!");
//           }
//         } else {
//           console.log("You are not authorized to delete this post.");
//         }
//         break;
//       case "none":
//         console.log("No action performed.");
//         break;
//       default:
//         console.log("Invalid option.");
//     }
//   }

//   async messengerChat() {
//     if (!this.currentUser) {
//       console.log("Please log in to chat.");
//       return;
//     }
//     console.log("\n--- Registered Users ---");
//     this.users.forEach((user, index) => {
//       if (user.username !== this.currentUser.username) {
//         console.log(`${index + 1}. ${user.username}`);
//       }
//     });
//     const recipientIndex = parseInt(await this.prompt("Enter the number of the user to start chat with: "), 10) - 1;
//     const recipient = this.users[recipientIndex];
//     if (!recipient || recipient.username === this.currentUser.username) {
//       console.log("Invalid selection. Exiting chat.");
//       return;
//     }
//     let chatKey = `${this.currentUser.username}_${recipient.username}`;
//     let chat = this.messengerChats.get(chatKey);
//     if (!chat) {
//       chatKey = `${recipient.username}_${this.currentUser.username}`;
//       chat = this.messengerChats.get(chatKey);
//     }
//     if (!chat) {
//       chat = new MessengerChat(this.currentUser.username, recipient.username);
//       this.messengerChats.set(chatKey, chat);
//     }
//     console.log(`\nChat with ${recipient.username}:`);
//     chat.displayChat();
//     await this.chatLoop(chat);
//   }

//   async chatLoop(chat) {
//     let exitChat = false;
//     while (!exitChat) {
//       const message = await this.prompt("Enter your message: ");
//       if (message === 'exit') {
//         exitChat = true;
//       } else {
//         chat.addMessage(this.currentUser.username, message);
//         chat.displayChat();
//       }
//     }
//     console.log("Exiting chat.");
//   }

//   async mainMenu() {
//     while (true) {
//       console.log("\n--- LinkedIn App ---");
//       if (!this.currentUser) {
//         console.log("1. Register\n2. Login\n3. Exit");
//         const choice = await this.prompt("Choose an option: ");
//         if (choice === "1") await this.register();
//         else if (choice === "2") await this.login();
//         else if (choice === "3") break;
//         else console.log("Invalid choice.");
//       } else {
//         console.log("1. View Profile\n2. Create Post\n3. View All Posts\n4. Messengers\n5. Logout");
//         const choice = await this.prompt("Choose an option: ");
//         if (choice === "1") await this.viewProfile();
//         else if (choice === "2") await this.createPost();
//         else if (choice === "3") await this.displayAllPosts();
//         else if (choice === "4") await this.messengerChat();
//         else if (choice === "5") this.logout();
//         else console.log("Invalid choice.");
//       }
//     }
//   }
// }

// const app = new LinkedInApp();
// app.mainMenu();
