let users = []; 
let complaints = []; 
let leaderboard = {}; 
let sessions = {}; 

function generateID() {
    return Math.random().toString(36).substr(2, 9);
}

async function register(name, email, password, phone, location, role) {
    role = role.toLowerCase();
    if (!["user", "municipal staff", "cleanup worker"].includes(role)) {
        throw new Error("Invalid role! Try again.");
    }
    if (users.some(u => u.email === email)) {
        throw new Error("Email already registered!");
    }

    users.push({ id: generateID(), name, email, password, phone, location, role, reports: 0 });
    return "Registration successful! Please log in.";
}

async function login(email, password) {
    let user = users.find(u => u.email === email);
    if (!user) {
        throw new Error("User not found! Please register first.");
    }
    if (user.password !== password) {
        throw new Error("Incorrect password! Try again.");
    }
    let sessionID = generateID();
    sessions[sessionID] = user;
    return { message: `Welcome, ${user.name}!`, sessionID };
}

async function fileComplaint(sessionID, location, wasteType, severity, image, isEmergency = false) {
    // 
}

async function upvoteComplaint(sessionID, id) {

}

async function addComment(sessionID, id, comment) {

}

async function viewComplaintDetails(id) {
    let complaint = complaints.find(c => c.id == id);
    if (!complaint) {
        throw new Error("Invalid Complaint ID!");
    }

    let history = complaint.history.map(h => `${h.status} at ${h.timestamp.toLocaleString()}`).join("\n");
    let comments = complaint.comments.map(c => `${c.user}: ${c.text} (${c.timestamp.toLocaleString()})`).join("\n") || "None";

    return `Complaint Details:
ID: ${complaint.id}
Reporter: ${complaint.reporter}
Location: ${complaint.location}
Waste Type: ${complaint.wasteType}
Severity: ${complaint.severity}
Status: ${complaint.status}
Assigned To: ${complaint.assignedTo || "Not Assigned"}
Upvotes: ${complaint.upvotes}
Comments:\n${comments}
Status History:\n${history}`;
}

async function updateProfile(sessionID, newPhone, newLocation) {
 
}

async function giveFeedback(sessionID, id, rating, message) {
    }

async function generateReport(sessionID) {
   
}

async function viewComplaintsSorted() {
  
}

async function assignComplaint(sessionID, id, worker) {
    
}

async function updateComplaint(sessionID, id, status, images) {
   
}

async function logout(sessionID) {
    delete sessions[sessionID];
    return "Logged out successfully!";
}

async function showLeaderboard() {
    let sorted = Object.entries(leaderboard).sort((a, b) => b[1] - a[1]);
    let leaderboardSummary = sorted.map(([name, reports], index) => `${index + 1}. ${name} - ${reports} reports`).join("\n");
    return `Leaderboard - Top Reporters:\n${leaderboardSummary}`;
}

async function deleteComplaint(sessionID, id) {
  
}

async function searchComplaints(query) {
  
}

async function notifyResolved(id) {
    let complaint = complaints.find(c => c.id == id);
    if (!complaint) {
        throw new Error("Complaint not found!");
    }
    if (complaint.status !== "Resolved") {
        return "Complaint is not resolved yet!";
    }

    return `Notification sent to ${complaint.reporter}: Your complaint ${id} has been resolved.`;
}

async function workerPerformance(sessionID, worker) {
   
}

async function exportComplaintsToCSV(sessionID) {
    
}

async function resetPassword(email, newPassword) {
    let user = users.find(u => u.email === email);
    if (!user) {
        throw new Error("User not found!");
    }

    user.password = newPassword;
    return "Password reset successfully!";
}

async function viewMyComplaints(sessionID) {
  
}

async function markAsSpam(sessionID, id) {
   
}

async function viewFeedback(sessionID) {

}

module.exports = {viewMyComplaints, markAsSpam, viewFeedback,
    fileComplaint, upvoteComplaint,workerPerformance , exportComplaintsToCSV, addComment, register, login, sessions, users, complaints
}