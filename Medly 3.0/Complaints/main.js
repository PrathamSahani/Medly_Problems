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
    let user = sessions[sessionID];
    if (!user) {
        throw new Error("Please log in to file a complaint!");
    }

    let complaintID = generateID();
    complaints.push({
        id: complaintID,
        reporter: user.name,
        location,
        wasteType,
        severity,
        image,
        status: isEmergency ? "Urgent" : "Received",
        assignedTo: null,
        beforeAfterImages: [],
        upvotes: 0,
        upvoters: new Set(), 
        comments: [],
        history: [{ status: isEmergency ? "Urgent" : "Received", timestamp: new Date() }],
        feedback: null
    });

    user.reports += 1;
    leaderboard[user.name] = (leaderboard[user.name] || 0) + 1;

    return `Complaint filed successfully! Complaint ID: ${complaintID}`;
}

async function upvoteComplaint(sessionID, id) {
    let user = sessions[sessionID];
    if (!user) {
        throw new Error("Please log in to upvote!");
    }

    let complaint = complaints.find(c => c.id === id);
    if (!complaint) {
        throw new Error("Invalid Complaint ID!");
    }
    if (complaint.reporter === user.name) {
        throw new Error("You cannot upvote your own complaint!");
    }
    if (complaint.upvoters.has(user.name)) {
        throw new Error("You have already upvoted this complaint!");
    }

    complaint.upvotes += 1;
    complaint.upvoters.add(user.name);
    return `Complaint ${id} upvoted successfully!`;
}

async function addComment(sessionID, id, comment) {
    let user = sessions[sessionID];
    if (!user) {
        throw new Error("Please log in to comment!");
    }
    let complaint = complaints.find(c => c.id === id);
    if (!complaint) {
        throw new Error("Invalid Complaint ID!");
    }
    complaint.comments.push({ user: user.name, text: comment, timestamp: new Date() });
    return `Comment added to Complaint ${id}.`;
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
    let user = sessions[sessionID];
    if (!user) {
        throw new Error("Please log in!");
    }

    // Validate phone number (10 digits only)
    const phoneRegex = /^\d{10}$/;
    if (newPhone && !phoneRegex.test(newPhone)) {
        throw new Error("Invalid phone number! Must be exactly 10 digits.");
    }

    // Validate location (should not be empty)
    if (newLocation !== undefined && newLocation.trim() === "") {
        throw new Error("Location cannot be empty.");
    }

    user.phone = newPhone || user.phone;
    user.location = newLocation || user.location;

    return "Profile updated successfully!";
}


async function giveFeedback(sessionID, id, rating, message) {
    let user = sessions[sessionID];
    if (!user) {
        throw new Error("Please log in!");
    }

    let complaint = complaints.find(c => c.id === id);
    if (!complaint) {
        throw new Error("Invalid Complaint ID!");
    }
    if (complaint.status !== "Resolved") {
        return "Complaint is not resolved yet!";
    }

    complaint.feedback = { rating, message };
    return `Thank you for your feedback on Complaint ${id}!`;
}

async function generateReport(sessionID) {
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }

    let totalComplaints = complaints.length;
    let resolved = complaints.filter(c => c.status === "Resolved").length;
    let inProgress = complaints.filter(c => c.status === "In Progress").length;
    let urgent = complaints.filter(c => c.status === "Urgent").length;

    return `Municipal Report:
Total Complaints: ${totalComplaints}
Resolved: ${resolved}
In Progress: ${inProgress}
Urgent Complaints: ${urgent}`;
}

async function viewComplaintsSorted() {
    let sortedComplaints = [...complaints].sort((a, b) => {
        if (a.status === "Urgent" && b.status !== "Urgent") return -1;
        if (b.status === "Urgent" && a.status !== "Urgent") return 1;
        return b.upvotes - a.upvotes;
    });

    if (sortedComplaints.length === 0) return "No complaints available.";

    let summary = sortedComplaints.map(c => `${c.id}. ${c.location} - ${c.status} (Severity: ${c.severity}, Upvotes: ${c.upvotes})`).join("\n");
    return `Sorted Complaints Summary:\n${summary}`;
}

async function assignComplaint(sessionID, id, worker) {
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }

    let complaint = complaints.find(c => c.id == id);
    if (!complaint) {
        throw new Error("Invalid Complaint ID!");
    }
    if (complaint.status === "Resolved") {
        return "Complaint is already resolved!";
    }

    if (worker) {
        let workerExists = users.find(u => u.name === worker && u.role === "cleanup worker");
        if (!workerExists) {
            throw new Error("Worker not found!");
        }

        complaint.assignedTo = worker;
        complaint.status = "In Progress";
        complaint.history.push({ status: "In Progress", timestamp: new Date() });
        return `Complaint ${id} assigned to ${worker}.`;
    } else {
        complaint.assignedTo = null;
        complaint.status = "Received";
        complaint.history.push({ status: "Received", timestamp: new Date() });
        return `Complaint ${id} has been unassigned.`;
    }
}

async function updateComplaint(sessionID, id, status, images) {
    let user = sessions[sessionID];
    if (!user || user.role !== "cleanup worker") {
        throw new Error("Unauthorized action!");
    }

    let complaint = complaints.find(c => c.id == id && c.assignedTo === user.name);
    if (!complaint) {
        return "Complaint not found or not assigned to you!";
    }
    if (complaint.status === "Resolved") {
        return "Complaint is already resolved!";
    }

    if (!["In Progress", "Resolved"].includes(status)) {
        throw new Error("Invalid status!");
    }

    complaint.status = status;
    complaint.beforeAfterImages = images.split(",");
    complaint.history.push({ status, timestamp: new Date() });
    return `Complaint ${id} updated to '${status}'.`;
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
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }

    let index = complaints.findIndex(c => c.id == id);
    if (index === -1) {
        throw new Error("Complaint not found!");
    }

    complaints.splice(index, 1);
    return `Complaint ${id} deleted successfully.`;
}

async function searchComplaints(query) {
    let results = complaints.filter(c =>
        c.location.toLowerCase().includes(query.toLowerCase()) ||
        c.wasteType.toLowerCase().includes(query.toLowerCase())
    );

    if (results.length === 0) return "No matching complaints found.";

    let summary = results.map(c => `${c.id}. ${c.location} - ${c.wasteType} (Status: ${c.status})`).join("\n");
    return `Search Results:\n${summary}`;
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
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }

    let workerExists = users.find(u => u.name === worker && u.role === "cleanup worker");
    if (!workerExists) {
        throw new Error("Worker not found!");
    }

    let assigned = complaints.filter(c => c.assignedTo === worker).length;
    let resolved = complaints.filter(c => c.assignedTo === worker && c.status === "Resolved").length;

    return `Performance Report for ${worker}:
Assigned Complaints: ${assigned}
Resolved Complaints: ${resolved}`;
}

async function exportComplaintsToCSV(sessionID) {
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }

    let csv = "ID,Reporter,Location,Waste Type,Severity,Status,Assigned To\n";
    complaints.forEach(c => {
        csv += `${c.id},${c.reporter},${c.location},${c.wasteType},${c.severity},${c.status},${c.assignedTo || "Not Assigned"}\n`;
    });

    return csv;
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
    let user = sessions[sessionID];
    if (!user) {
        throw new Error("Please log in!");
    }

    let myComplaints = complaints.filter(c => c.reporter === user.name);
    if (myComplaints.length === 0) {
        return "You have no complaints.";
    }

    let summary = myComplaints.map(c => `${c.id}. ${c.location} - ${c.status} (Severity: ${c.severity})`).join("\n");
    return `Your Complaints:\n${summary}`;
}

async function markAsSpam(sessionID, id) {
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }

    let complaint = complaints.find(c => c.id == id);
    if (!complaint) {
        throw new Error("Complaint not found!");
    }

    complaint.status = "Spam";
    complaint.history.push({ status: "Spam", timestamp: new Date() });
    return `Complaint ${id} marked as spam.`;
}

async function viewFeedback(sessionID) {
    let user = sessions[sessionID];
    if (!user || user.role !== "municipal staff") {
        throw new Error("Unauthorized action!");
    }
    let resolvedComplaints = complaints.filter(c => c.status === "Resolved" && c.feedback);
    if (resolvedComplaints.length === 0) {
        return "No feedback available.";
    }
    let feedbackSummary = resolvedComplaints.map(c =>
        `Complaint ${c.id}: Rating - ${c.feedback.rating}, Message - ${c.feedback.message}`
    ).join("\n");
    return `Feedback Summary:\n${feedbackSummary}`;
}

module.exports = { viewMyComplaints, markAsSpam, viewFeedback,
    workerPerformance, exportComplaintsToCSV, fileComplaint, viewComplaintDetails,deleteComplaint, searchComplaints, generateID,  updateComplaint, showLeaderboard, addComment, assignComplaint,  updateProfile, giveFeedback, generateReport, viewComplaintsSorted, upvoteComplaint, register, login, sessions, users, complaints
}