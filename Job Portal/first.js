let users = [];
let jobs = [];
let currentUser = null;

// Register a new user
function register(name, email, phone, address, username, password, role) {
  if (users.some((user) => user.username === username)) {
    return "Username already exists. Try again.";
  }
  if (role.toLowerCase() !== "job seeker" && role.toLowerCase() !== "employer") {
    return "Invalid role. Try again.";
  }
  users.push({ name, email, phone, address, username, password, role, resume: "", jobsApplied: [] });
  return "Registration successful!";
}

// Login user
function login(username, password) {
  const user = users.find((u) => u.username === username && u.password === password);
  if (!user) {
    return "Invalid username or password.";
  }
  currentUser = user;
  return `Welcome, ${currentUser.name}!`;
}

// View job seeker profile
function viewProfile() {
  return currentUser ? currentUser : "No user logged in.";
}

// Edit job seeker profile
function editProfile(phone, address) {
  if (!currentUser) return "No user logged in.";
  currentUser.phone = phone;
  currentUser.address = address;
  currentUser.email = email;
  return "Profile updated successfully!";
}

// Delete job seeker profile
function deleteProfile() {
  if (!currentUser) return "No user logged in.";
  users = users.filter((user) => user !== currentUser);
  currentUser = null;
  return "Profile deleted.";
}

// Upload resume
function uploadResume(resume) {
  if (!currentUser) return "No user logged in.";
  currentUser.resume = resume;
  return "Resume uploaded!";
}

// Search and apply for jobs
function searchJobs() {
  if (jobs.length === 0) return "No jobs available.";
  return jobs.map((job, index) => `${index + 1}. ${job.title} - ${job.company} - ${job.location} - ${job.salary}`);
}

function applyJob(jobIndex) {
  if (!currentUser) return "No user logged in.";
  if (jobIndex < 0 || jobIndex >= jobs.length) return "Invalid job selection.";

  const selectedJob = jobs[jobIndex];
  if (currentUser.jobsApplied.includes(selectedJob)) return "You have already applied for this job.";

  currentUser.jobsApplied.push(selectedJob);
  selectedJob.applicants.push({ name: currentUser.name, email: currentUser.email, resume: currentUser.resume });

  return "Application submitted!";
}

// View applied jobs
function viewAppliedJobs() {
  if (!currentUser || currentUser.jobsApplied.length === 0) {
    return "You haven't applied for any jobs yet.";
  }
  return currentUser.jobsApplied.map((job, index) => `${index + 1}. ${job.title} at ${job.company}`);
}

// Employer adds a job
function addJob(title, description, skills, salary, location, experience) {
  if (!currentUser) return "No user logged in.";
  if (currentUser.role.toLowerCase() !== "employer") return "Only employers can add jobs.";

  jobs.push({ title, description, skills, salary, location, experience, owner: currentUser.username, applicants: [] });
  return "Job added!";
}

// View employer's jobs
function viewEmployerJobs() {
    if (!currentUser) return "No user logged in.";
    if (currentUser.role.toLowerCase() !== "employer") return "Only employers can view jobs.";
  
    const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
    if (employerJobs.length === 0) return "You have not posted any jobs yet.";
  
    return employerJobs.map((job, index) => ({
      jobDetails: `${index + 1}. ${job.title} - ${job.description} - ${job.location} - ${job.salary}`,
      applicants: job.applicants.length > 0
        ? job.applicants.map((applicant, i) => `${i + 1}. Name: ${applicant.name}, Email: ${applicant.email}, Resume: ${applicant.resume}`).join("\n")
        : "No applicants yet.",
    }));
  }
  
// Edit employer job
function editJob(jobIndex, newDescription) {
  if (!currentUser) return "No user logged in.";
  if (currentUser.role.toLowerCase() !== "employer") return "Only employers can edit jobs.";

  const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
  if (jobIndex < 0 || jobIndex >= employerJobs.length) return "Invalid job selection.";

  employerJobs[jobIndex].description = newDescription;
  return "Job updated!";
}

// Delete employer job
function deleteJob(jobIndex) {
  if (!currentUser) return "No user logged in.";
  if (currentUser.role.toLowerCase() !== "employer") return "Only employers can delete jobs.";

  const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
  if (jobIndex < 0 || jobIndex >= employerJobs.length) return "Invalid job selection.";

  jobs = jobs.filter((job) => job !== employerJobs[jobIndex]);
  return "Job deleted.";
}

// Logout
function logout() {
  currentUser = null;
  return "Logged out.";
}


console.log("===== User Registration & Login =====");
console.log(register("Alice", "alice@example.com", "1234567890", "New York", "alice123", "pass123", "Job Seeker"));
console.log(register("Bob", "bob@example.com", "9876543210", "Los Angeles", "bobEmployer", "pass456", "Employer"));
console.log(register("Alice", "alice@example.com", "1234567890", "New York", "alice123", "pass123", "Job Seeker")); // Duplicate username
console.log(register("Eve", "eve@example.com", "1112223333", "Chicago", "eve99", "pass789", "Manager")); // Invalid role

console.log("\n===== User Login =====");
console.log(login("alice123", "pass123")); // Valid login
console.log(login("alice123", "wrongpass")); // Invalid login
console.log(login("bobEmployer", "pass456")); // Employer login

console.log("\n===== View & Edit Profile =====");
console.log(viewProfile()); // View logged-in user profile
console.log(editProfile("5554443333", "San Francisco")); // Edit profile
console.log(viewProfile()); // Check if profile is updated

console.log("\n===== Upload Resume =====");
console.log(uploadResume("Alice's Resume - Software Engineer.pdf"));
console.log(viewProfile()); // Check if resume is uploaded

console.log("\n===== Job Posting (Employer) =====");
console.log(addJob("Software Engineer", "Develop applications", "JavaScript, Python", "$100k", "NYC", "2+ years")); // Valid
console.log(addJob("Data Scientist", "Analyze data", "Python, SQL", "$120k", "LA", "3+ years")); // Valid
console.log(viewEmployerJobs()); // Check if jobs are added

console.log("\n===== Edit & Delete Job (Employer) =====");
console.log(editJob(0, "Develop applications with AI")); // Edit first job
console.log(viewEmployerJobs()); // Check if job description is updated
console.log(deleteJob(1)); // Delete second job
console.log(viewEmployerJobs()); // Check if job is deleted

console.log("\n===== Logout & Login as Job Seeker =====");
console.log(logout());
console.log(login("alice123", "pass123")); // Logging in as job seeker

console.log("\n===== Search & Apply for Jobs =====");
console.log(searchJobs()); // List available jobs
console.log(applyJob(0)); // Apply for the first job
console.log(applyJob(0)); // Try applying again (should not allow duplicate)
console.log(viewAppliedJobs()); // View applied jobs

console.log("\n===== Delete Profile (Job Seeker) =====");
console.log(deleteProfile()); // Delete Alice's profile
console.log(viewProfile()); // Should return "No user logged in."

console.log("\n===== Logout =====");
console.log(logout()); // Logging out


console.log("===== Register & Login as Employer =====");
console.log(register("Bob", "bob@example.com", "9876543210", "Los Angeles", "bobEmployer", "pass456", "Employer"));
console.log(login("bobEmployer", "pass456"));

console.log("\n===== Employer Adds Jobs =====");
console.log(addJob("Software Engineer", "Develop applications", "JavaScript, Python", "$100k", "NYC", "2+ years"));
console.log(addJob("Data Scientist", "Analyze data", "Python, SQL", "$120k", "LA", "3+ years"));

console.log("\n===== Logout & Register Job Seeker =====");
console.log(logout());
console.log(register("Alice", "alice@example.com", "1234567890", "New York", "alice123", "pass123", "Job Seeker"));
console.log(login("alice123", "pass123"));

console.log("\n===== Job Seeker Uploads Resume & Applies for Job =====");
console.log(uploadResume("Alice's Resume - Software Engineer.pdf"));
console.log(searchJobs()); // List available jobs
console.log(applyJob(0)); // Apply for the first job (Software Engineer)
console.log(viewAppliedJobs()); // Confirm applied jobs

console.log("\n===== Logout & Login as Employer to View Applicants =====");
console.log(logout());
console.log(login("bobEmployer", "pass456"));

console.log("\n===== Employer Views Jobs & Applicants =====");
console.log(viewEmployerJobs()); // Should show Alice as an applicant with her resume
