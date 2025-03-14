let users = [];
let jobs = [];
let currentUser = null;

// Helper functions for validation
function isValidEmail(email) {
    return /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email);
}

function isValidPhone(phone) {
    return /^\d{10}$/.test(phone); // Ensures exactly 10 digits
}

function isValidPassword(password) {
    return password && password.length >= 8;
}


// Register a new user
async function register(name, email, phone, address, username, password, role) {

     // Introduce artificial delay to simulate race conditions
    await new Promise(resolve => setTimeout(resolve, 100)); 

    if (users.some((user) => user.username === username)) {
        return "Username already exists. Try again.";
    }
    if (users.some((user) => user.email === email)) {
        return "Email already registered. Try another one.";
    }
    if (users.some((user) => user.phone === phone)) {
        return "Phone number already registered. Try another one.";
    }
    if (!isValidEmail(email)) {
        return "Invalid email format. Try again.";
    }
    if (!isValidPhone(phone)) {
        return "Invalid phone number. Must be 10 digits.";
    }
    if (!isValidPassword(password)) {
        return "Password must be at least 8 characters long.";
    }
    if (role.toLowerCase() !== "job seeker" && role.toLowerCase() !== "employer") {
        return "Invalid role. Choose 'Job Seeker' or 'Employer'.";
    }


    users.push({ name, email, phone, address, username, password, role, resume: "", jobsApplied: [] });
    return "Registration successful!";
}

// Login user
async function login(username, password) {
    await new Promise(resolve => setTimeout(resolve, 100)); // Simulate network delay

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

let profileLock = false;

// Edit job seeker profile
async function editProfile(email, phone, address) {
    if (profileLock) return "Another profile update is in progress. Try again later.";
    if (!currentUser) return "No user logged in.";

    profileLock = true;  // Lock the profile to prevent concurrent updates

    // Validation checks
    if (!email || !phone || !address) {
        profileLock = false;
        return "All fields (email, phone, address) must be provided.";
    }
    if (!isValidEmail(email)) {
        profileLock = false;
        return "Invalid email format.";
    }
    if (!isValidPhone(phone)) {
        profileLock = false;
        return "Invalid phone number. Must be 10 digits.";
    }
    if (users.some((user) => user.email === email && user !== currentUser)) {
        profileLock = false;
        return "Email already registered. Try another one.";
    }
    if (users.some((user) => user.phone === phone && user !== currentUser)) {
        profileLock = false;
        return "Phone number already registered. Try another one.";
    }

    // Check if any changes were actually made
    if (currentUser.email === email && currentUser.phone === phone && currentUser.address === address) {
        profileLock = false;
        return "No changes detected. Profile remains the same.";
    }

    // Simulate a delay for async operations
    await new Promise(resolve => setTimeout(resolve, 100));

    // Update user details
    currentUser.email = email;
    currentUser.phone = phone;
    currentUser.address = address;

    profileLock = false;  // Release the lock after updating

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
let resumeUploadLock = false;

async function uploadResume(resume) {
    if (!currentUser) return "No user logged in.";
    if (resumeUploadLock) return "Another resume upload in progress. Try again.";

    resumeUploadLock = true;

    await new Promise(resolve => setTimeout(resolve, 100)); // Simulate delay

    currentUser.resume = resume;
    resumeUploadLock = false;

    return "Resume uploaded!";
}


function allJobs() {
    if (jobs.length === 0) return "No jobs available.";
    return jobs.map((job, index) => `${index + 1}. ${job.title} - ${job.company} - ${job.location} - ${job.salary}`);
}

async function applyJob(jobIndex) {
    if (!currentUser) return "No user logged in.";
    if (currentUser.role.toLowerCase() !== "job seeker") return "Only job seekers can apply for jobs.";
    if (!currentUser.resume) return "You must upload your resume before applying for jobs.";
    if (jobIndex < 0 || jobIndex >= jobs.length) return "Invalid job selection.";

    const selectedJob = jobs[jobIndex];
    
    // Simulate delay
    await new Promise(resolve => setTimeout(resolve, 100)); 

    // Ensure jobsApplied is initialized
    if (!currentUser.jobsApplied) {
        currentUser.jobsApplied = [];
    }

    if (currentUser.jobsApplied.includes(selectedJob)) return "You have already applied for this job.";

    currentUser.jobsApplied.push(selectedJob);
    selectedJob.applicants.push({ name: currentUser.name, email: currentUser.email, resume: currentUser.resume });

    return "Application submitted!";
}

// View applied jobs
function viewAppliedJobs() {
    if (!currentUser.jobsApplied || currentUser.jobsApplied.length === 0) {
        return "You haven't applied for any jobs yet.";
    }
    return currentUser.jobsApplied.map((job, index) => `${index + 1}. ${job.title} at ${job.company}`);
}

// Employer adds a job
function addJob(title, description, skills, salary, location, experience) {
    if (!currentUser) return "No user logged in.";
    if (currentUser.role.toLowerCase() !== "employer") return "Only employers can add jobs.";
    if (!title || !description || !skills || !salary || !location || !experience) {
        return "All job fields must be filled.";
    }

    jobs.push({ title, description, skills, salary, location, experience, owner: currentUser.username, applicants: [] });
    return "Job added successfully!";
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
let jobEditLock = false;

async function editJob(jobIndex, newDescription) {
    if (!currentUser) return "No user logged in.";
    if (currentUser.role.toLowerCase() !== "employer") return "Only employers can edit jobs.";

    if (jobEditLock) return "Another job edit is in progress. Try again later.";
    jobEditLock = true;

    const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
    if (jobIndex < 0 || jobIndex >= employerJobs.length) return "Invalid job selection.";

    await new Promise(resolve => setTimeout(resolve, 100)); // Simulate delay

    if (employerJobs[jobIndex].applicants.length > 0) {
        jobEditLock = false;
        return "Cannot edit job details after applicants have applied.";
    }

    employerJobs[jobIndex].description = newDescription;
    jobEditLock = false;

    return "Job updated!";
}


let jobDeletionInProgress = false;


// Delete employer job
async function deleteJob(jobIndex) {
    if (!currentUser) return "No user logged in.";
    if (currentUser.role.toLowerCase() !== "employer") return "Only employers can delete jobs.";

    if (jobDeletionInProgress) return "Job deletion in progress. Try again later.";
    jobDeletionInProgress = true;

    const employerJobs = jobs.filter((job) => job.owner === currentUser.username);
    if (jobIndex < 0 || jobIndex >= employerJobs.length) return "Invalid job selection.";

    const jobToDelete = employerJobs[jobIndex];
    jobToDelete.applicants.forEach(applicant => {
        const user = users.find(user => user.email === applicant.email);
        if (user) {
            user.jobsApplied = user.jobsApplied.filter(job => job !== jobToDelete);
        }
    });

    await new Promise(resolve => setTimeout(resolve, 100)); // Simulate delay

    jobs = jobs.filter((job) => job !== jobToDelete);
    jobDeletionInProgress = false;
    return "Job deleted.";
}

// Logout
function logout() {
    currentUser = null;
    return "Logged out.";
}


module.exports = {uploadResume, allJobs, editJob, viewAppliedJobs, addJob,applyJob, register, logout, editJob, editProfile, register, login, applyJob, deleteJob, deleteProfile };
