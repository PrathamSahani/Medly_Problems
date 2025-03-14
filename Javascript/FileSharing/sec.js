class User {
    constructor(username, email, password, role = "user") {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
        this.mfaEnabled = false;
        this.mfaCode = null;
        this.lock = false; // Lock for synchronization
    }

    async enableMFA() {
        if (this.lock) return "Operation in progress.";
        this.lock = true;
        this.mfaEnabled = true;
        this.mfaCode = Math.floor(100000 + Math.random() * 900000); // 6-digit MFA code
        this.lock = false;
        return `MFA Enabled. Your code: ${this.mfaCode}`;
    }

    async verifyMFA(code) {
        if (this.lock) return "Operation in progress.";
        this.lock = true;
        const result = this.mfaEnabled ? this.mfaCode === code : true;
        this.lock = false;
        return result;
    }
}

class File {
    constructor(title, type, description, isPrivate, password) {
        this.title = title;
        this.type = type;
        this.description = description;
        this.isPrivate = isPrivate;
        this.password = password;
        this.version = 1;
        this.history = [];
        this.category = "General";
        this.lock = false; // Lock for synchronization
    }

    async updateFile(newDescription) {
        if (this.lock) return "Operation in progress.";
        this.lock = true;
        this.history.push({
            version: this.version,
            description: this.description,
            timestamp: new Date().toISOString(),
        });
        this.description = newDescription;
        this.version += 1;
        this.lock = false;
    }
}

const users = [];
const userFiles = {};
const sharedFiles = {};
let loggedInUser = null;

const EMAIL_PATTERN = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;
const logs = [];

function simpleHash(str) {
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
        hash = (hash * 31 + str.charCodeAt(i)) % 1000000007;
    }
    return hash.toString();
}

function logAction(action) {
    logs.push({ user: loggedInUser?.username || "System", action, timestamp: new Date().toISOString() });
}

async function register(username, email, password, role = "user") {
    if (!username || !email || !password) return "All fields are required.";
    if (!EMAIL_PATTERN.test(email)) return "Invalid email format.";
    if (users.some(user => user.email.toLowerCase() === email.toLowerCase())) return "Email already exists.";

    users.push(new User(username, email, password, role));
    userFiles[username] = [];
    sharedFiles[username] = [];

    logAction(`User registered: ${username}`);
    return "Registration Successful!";
}

async function login(username, password, mfaCode = null) {
    const user = users.find(user => user.username === username && user.password === password);
    if (!user) return "Invalid Credentials";

    if (user.mfaEnabled && !(await user.verifyMFA(mfaCode))) return "MFA Verification Failed.";

    loggedInUser = user;
    logAction("User logged in.");
    return "Login Successful!";
}

async function logout() {
    if (!loggedInUser) return "No user logged in.";
    
    logAction("User logged out.");
    loggedInUser = null;
    return "Logout Successful!";
}

async function viewProfile(editEmail = null, deleteProfile = false) {
    if (!loggedInUser) return "No user logged in.";

    if (editEmail) {
        if (!EMAIL_PATTERN.test(editEmail)) return "Invalid email format.";
        if (users.some(u => u.email.toLowerCase() === editEmail.toLowerCase())) return "Email already exists.";
        loggedInUser.email = editEmail;
        logAction("Profile updated.");
        return "Profile Updated!";
    }

    if (deleteProfile) {
        users.splice(users.indexOf(loggedInUser), 1);
        delete userFiles[loggedInUser.username];
        delete sharedFiles[loggedInUser.username];
        logAction("Profile deleted.");
        loggedInUser = null;
        return "Profile Deleted!";
    }

    return `Username: ${loggedInUser.username}, Email: ${loggedInUser.email}, Role: ${loggedInUser.role}`;
}

async function createFile(title, type, description, isPrivate, password = "") {
    if (!loggedInUser) return "No user logged in.";
    if (!title || !type || !description) return "All file fields must be filled.";
    if (isPrivate && !password) return "Password is required for private files.";

    const encryptedPassword = simpleHash(password);
    userFiles[loggedInUser.username].push(new File(title, type, description, isPrivate, encryptedPassword));
    
    logAction(`File created: ${title}`);
    return "File Created!";
}

async function updateFile(fileIndex, newDescription) {
    if (!loggedInUser) return "No user logged in.";

    const files = userFiles[loggedInUser.username];
    if (!files || fileIndex < 0 || fileIndex >= files.length) return "Invalid file index.";

    await files[fileIndex].updateFile(newDescription);
    logAction(`File updated: ${files[fileIndex].title}`);
    return "File Updated!";
}

async function viewFiles(fileIndex, filePassword = null) {
    if (!loggedInUser) return "No user logged in.";

    const files = userFiles[loggedInUser.username];
    if (!files || files.length === 0) return "No files available.";
    if (fileIndex < 0 || fileIndex >= files.length) return "Invalid file index.";

    const file = files[fileIndex];
    const encryptedInputPassword = filePassword ? simpleHash(filePassword) : null;
    
    if (file.isPrivate && file.password !== encryptedInputPassword) return "Incorrect Password.";

    return `Title: ${file.title}, Type: ${file.type}, Description: ${file.description}, Version: ${file.version}`;
}

async function shareFile(fileIndex, receiverUsername) {
    if (!loggedInUser) return "No user logged in.";

    const files = userFiles[loggedInUser.username];
    if (!files || fileIndex < 0 || fileIndex >= files.length) return "Invalid file index.";

    const receiver = users.find(user => user.username === receiverUsername);
    if (!receiver) return "Receiver not found.";

    if (!sharedFiles[receiver.username]) {
        sharedFiles[receiver.username] = [];
    }
    sharedFiles[receiver.username].push(files[fileIndex]);
    
    logAction(`File shared: ${files[fileIndex].title} to ${receiverUsername}`);
    return "File Shared Successfully!";
}

async function receiveFiles() {
    if (!loggedInUser) return "No user logged in.";

    const received = sharedFiles[loggedInUser.username];
    if (!received || received.length === 0) return "No shared files available.";

    return `Received Files: ${received.map(file => file.title).join(", ")}`;
}

async function viewLogs() {
    if (!loggedInUser || loggedInUser.role !== "admin") return "Access Denied.";

    return logs.map(log => `${log.timestamp} - ${log.user}: ${log.action}`).join("\n");
}

async function deleteFile(fileIndex) {
    if (!loggedInUser) return "No user logged in.";

    const files = userFiles[loggedInUser.username];
    if (!files || fileIndex < 0 || fileIndex >= files.length) return "Invalid file index.";

    const deletedFile = files.splice(fileIndex, 1);
    logAction(`File deleted: ${deletedFile.title}`);
    return "File Deleted!";
}

module.exports = { deleteFile,shareFile, viewLogs, receiveFiles, sharedFiles,  updateFile, viewFiles, viewProfile, createFile, User, register, login, logout, logs, loggedInUser,logAction,  users, userFiles}