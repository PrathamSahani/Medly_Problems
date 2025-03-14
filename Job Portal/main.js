const readline = require("readline");

const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout,
});

let users = [];
let jobs = [];
let currentUser = null;

function mainMenu() {
  console.log("\n=== JOB PORTAL ===");
  console.log("1. Register");
  console.log("2. Login");
  console.log("3. Exit");
  rl.question("Choose an option: ", (choice) => {
    switch (choice) {
      case "1":
        register();
        break;
      case "2":
        login();
        break;
      case "3":
        console.log("Exiting...");
        rl.close();
        break;
      default:
        console.log("Invalid choice. Try again.");
        mainMenu();
    }
  });
}

function register() {
  rl.question("Enter Name: ", (name) => {
    rl.question("Enter Email: ", (email) => {
      rl.question("Enter Phone Number: ", (phone) => {
        rl.question("Enter Address: ", (address) => {
          rl.question("Enter Username: ", (username) => {
            if (users.some((user) => user.username === username)) {
              console.log("Username already exists. Try again.");
              return register();
            }
            rl.question("Enter Password: ", (password) => {
              rl.question("Role (Job Seeker / Employer): ", (role) => {
                if (role.toLowerCase() !== "job seeker" && role.toLowerCase() !== "employer") {
                  console.log("Invalid role. Try again.");
                  return register();
                }
                users.push({ name, email, phone, address, username, password, role, resume: "", jobsApplied: [] });
                console.log("Registration successful!");
                mainMenu();
              });
            });
          });
        });
      });
    });
  });
}

function login() {
  rl.question("Enter Username: ", (username) => {
    rl.question("Enter Password: ", (password) => {
      const user = users.find((u) => u.username === username && u.password === password);
      if (!user) {
        console.log("Invalid username or password.");
        return mainMenu();
      }
      currentUser = user;
      console.log(`Welcome, ${currentUser.name}!`);
      currentUser.role.toLowerCase() === "job seeker" ? jobSeekerMenu() : employerMenu();
    });
  });
}

function jobSeekerMenu() {
  console.log("\n=== JOB SEEKER MENU ===");
  console.log("1. View Profile");
  console.log("2. Edit Profile");
  console.log("3. Delete Profile");
  console.log("4. Search Jobs");
  console.log("5. View Applied Jobs");
  console.log("6. Upload Resume");
  console.log("7. Logout");
  rl.question("Choose an option: ", (choice) => {
    switch (choice) {
      case "1":
        console.log(currentUser);
        jobSeekerMenu();
        break;
      case "2":
        editProfile();
        break;
      case "3":
        deleteProfile();
        break;
      case "4":
        searchJobs();
        break;
       case "5":
            if (currentUser.jobsApplied.length === 0) {
              console.log("You haven't applied for any jobs yet.");
            } else {
              console.log("\n=== Applied Jobs ===");
              currentUser.jobsApplied.forEach((job, index) => {
                console.log(`${index + 1}. ${job.title} at ${job.company}`);
                console.log(`   Location: ${job.location}`);
                console.log(`   Salary: ${job.salary}`);
              });
            }
            jobSeekerMenu();
            break;
          
      case "6":
        uploadResume();
        break;
      case "7":
        logout();
        break;
      default:
        console.log("Invalid choice. Try again.");
        jobSeekerMenu();
    }
  });
}

function editProfile() {
  rl.question("Enter new Phone Number: ", (phone) => {
    rl.question("Enter new Address: ", (address) => {
      currentUser.phone = phone;
      currentUser.address = address;
      console.log("Profile updated successfully!");
      jobSeekerMenu();
    });
  });
}

function deleteProfile() {
  users = users.filter((user) => user !== currentUser);
  console.log("Profile deleted.");
  logout();
}

function searchJobs() {
    if (jobs.length === 0) {
      console.log("No jobs available.");
      return jobSeekerMenu();
    }
  
    console.log("Available Jobs:");
    jobs.forEach((job, index) => {
      console.log(`${index + 1}. ${job.title} - ${job.company} - ${job.location} - ${job.salary}`);
    });
  
    rl.question("Enter job number to apply (or 'b' to go back): ", (choice) => {
      if (choice.toLowerCase() === "b") return jobSeekerMenu();
  
      const jobIndex = parseInt(choice) - 1;
      if (jobIndex >= 0 && jobIndex < jobs.length) {
        const selectedJob = jobs[jobIndex];
  
        // Check if already applied
        if (currentUser.jobsApplied.includes(selectedJob)) {
          console.log("You have already applied for this job.");
          return jobSeekerMenu();
        }
  
        // Confirm application
        rl.question("Confirm resume upload (yes/no): ", (confirm) => {
          if (confirm.toLowerCase() === "yes") {
            currentUser.jobsApplied.push(selectedJob);
            selectedJob.applicants.push({
              name: currentUser.name,
              email: currentUser.email,
              resume: currentUser.resume,
            });
            console.log("Application submitted!");
          }
          jobSeekerMenu();
        });
      } else {
        console.log("Invalid choice.");
        searchJobs();
      }
    });
  }
  

function uploadResume() {
  rl.question("Enter Resume Details: ", (resume) => {
    currentUser.resume = resume;
    console.log("Resume uploaded!");
    jobSeekerMenu();
  });
}

function employerMenu() {
  console.log("\n=== EMPLOYER MENU ===");
  console.log("1. Add Job");
  console.log("2. View Jobs");
  console.log("3. Edit Job");
  console.log("4. Delete Job");
  console.log("5. Logout");
  rl.question("Choose an option: ", (choice) => {
    switch (choice) {
      case "1":
        addJob();
        break;
        case "2":
            const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
          
            if (employerJobs.length === 0) {
              console.log("You have not posted any jobs yet.");
            } else {
              console.log("\n=== Your Jobs ===");
              employerJobs.forEach((job, index) => {
                console.log(`${index + 1}. ${job.title}`);
                console.log(`   Description: ${job.description}`);
                console.log(`   Location: ${job.location}`);
                console.log(`   Salary: ${job.salary}`);
          
                // Display applicants
                if (job.applicants.length > 0) {
                  console.log("   Applicants:");
                  job.applicants.forEach((applicant, appIndex) => {
                    console.log(`     ${appIndex + 1}. Name: ${applicant.name}, Email: ${applicant.email}`);
                    console.log(`        Resume: ${applicant.resume}`);
                  });
                } else {
                  console.log("   No applicants yet.");
                }
              });
            }
            employerMenu();
            break;          
      case "3":
        editJob();
        break;
      case "4":
        deleteJob();
        break;
      case "5":
        logout();
        break;
      default:
        console.log("Invalid choice. Try again.");
        employerMenu();
    }
  });
}

function addJob() {
  rl.question("Enter Job Title: ", (title) => {
    rl.question("Enter Description: ", (description) => {
      rl.question("Enter Required Skills: ", (skills) => {
        rl.question("Enter Salary: ", (salary) => {
          rl.question("Enter Location: ", (location) => {
            rl.question("Enter Experience Level: ", (experience) => {
              jobs.push({ title, description, skills, salary, location, experience, owner: currentUser.username, applicants: [] });
              console.log("Job added!");
              employerMenu();
            });
          });
        });
      });
    });
  });
}

function editJob() {
  console.log("Your Jobs:");
  const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
  employerJobs.forEach((job, index) => console.log(`${index + 1}. ${job.title}`));
  rl.question("Enter job number to edit (or 'b' to go back): ", (choice) => {
    if (choice.toLowerCase() === "b") return employerMenu();
    const jobIndex = parseInt(choice) - 1;
    if (jobIndex >= 0 && jobIndex < employerJobs.length) {
      rl.question("Enter new Job Description: ", (description) => {
        employerJobs[jobIndex].description = description;
        console.log("Job updated!");
        employerMenu();
      });
    } else {
      console.log("Invalid choice.");
      editJob();
    }
  });
}

function deleteJob() {
  console.log("Your Jobs:");
  const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
  employerJobs.forEach((job, index) => console.log(`${index + 1}. ${job.title}`));
  rl.question("Enter job number to delete (or 'b' to go back): ", (choice) => {
    if (choice.toLowerCase() === "b") return employerMenu();
    const jobIndex = parseInt(choice) - 1;
    if (jobIndex >= 0 && jobIndex < employerJobs.length) {
      jobs = jobs.filter((job) => job !== employerJobs[jobIndex]);
      console.log("Job deleted.");
      employerMenu();
    } else {
      console.log("Invalid choice.");
      deleteJob();
    }
  });
}

function logout() {
  console.log("Logged out.");
  currentUser = null;
  mainMenu();
}

mainMenu();
