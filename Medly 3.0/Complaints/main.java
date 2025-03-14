let users = []; // Stores user details
let complaints = []; // Stores complaints
let leaderboard = {}; // Tracks reports per user
let currentUser = null; // Stores logged-in user

// Function to register a user
function register(name, email, password, phone, location, role) {
    const validRoles = ["User", "Municipal Staff", "Cleanup Worker"];
    if (!validRoles.includes(role)) {
        return "Invalid role! Try again.";
    }
    users.push({ name, email, password, phone, location, role, reports: 0 });
    return "Registration successful! Please log in.";
}

// Function to log in a user
function login(email, password) {
    const user = users.find(u => u.email === email);
    if (!user) {
        return "User not found! Please register first.";
    }
    if (user.password !== password) {
        return "Incorrect password! Try again.";
    }
    currentUser = user;
    return `Welcome, ${user.name}!`;
}

// Function to file a complaint
function fileComplaint(location, wasteType, severity, image, isEmergency = false) {
    const complaintID = complaints.length + 1;
    const complaint = {
        id: complaintID,
        reporter: currentUser.name,
        location,
        wasteType,
        severity,
        image,
        status: isEmergency ? "Urgent" : "Received",
        assignedTo: null,
        beforeAfterImages: [],
        upvotes: 0,
        comments: [],
        history: [{ status: isEmergency ? "Urgent" : "Received", timestamp: new Date() }],
        feedback: null
    };

    complaints.push(complaint);
    currentUser.reports += 1;
    leaderboard[currentUser.name] = (leaderboard[currentUser.name] || 0) + 1;

    return `Complaint filed successfully! Complaint ID: ${complaintID}`;
}

// Upvote a complaint
function upvoteComplaint(id) {
    const complaint = complaints.find(c => c.id === id);
    if (!complaint) return "Invalid Complaint ID!";
    if (complaint.reporter === currentUser.name) return "You cannot upvote your own complaint!";
    
    complaint.upvotes += 1;
    return `Complaint ${id} upvoted successfully!`;
}

// Add comments to complaints
function addComment(id, comment) {
    const complaint = complaints.find(c => c.id === id);
    if (!complaint) return "Invalid Complaint ID!";
    
    complaint.comments.push({ user: currentUser.name, text: comment, timestamp: new Date() });
    return `Comment added to Complaint ${id}.`;
}

// View complaint details with history
function viewComplaintDetails(id) {
    const complaint = complaints.find(c => c.id == id);
    if (!complaint) return "Invalid Complaint ID!";
    
    const history = complaint.history.map(h => `${h.status} at ${h.timestamp.toLocaleString()}`).join("\n");
    const comments = complaint.comments.map(c => `${c.user}: ${c.text} (${c.timestamp.toLocaleString()})`).join("\n") || "None";
    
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

// Update user profile
function updateProfile(newPhone, newLocation) {
    if (!currentUser) return "Please log in!";
    
    currentUser.phone = newPhone || currentUser.phone;
    currentUser.location = newLocation || currentUser.location;
    return "Profile updated successfully!";
}

// Provide feedback on a resolved complaint
function giveFeedback(id, rating, message) {
    const complaint = complaints.find(c => c.id === id);
    if (!complaint) return "Invalid Complaint ID!";
    if (complaint.status !== "Resolved") return "Complaint is not resolved yet!";
    
    complaint.feedback = { rating, message };
    return `Thank you for your feedback on Complaint ${id}!`;
}

// Municipal Staff Report Generation
function generateReport() {
    if (currentUser.role !== "Municipal Staff") return "Unauthorized action!";
    
    const totalComplaints = complaints.length;
    const resolved = complaints.filter(c => c.status === "Resolved").length;
    const inProgress = complaints.filter(c => c.status === "In Progress").length;
    const urgent = complaints.filter(c => c.status === "Urgent").length;
    
    return `Municipal Report:
Total Complaints: ${totalComplaints}
Resolved: ${resolved}
In Progress: ${inProgress}
Urgent Complaints: ${urgent}`;
}

// View complaints sorted by urgency and upvotes
function viewComplaintsSorted() {
    const sortedComplaints = [...complaints].sort((a, b) => {
        if (a.status === "Urgent" && b.status !== "Urgent") return -1;
        if (b.status === "Urgent" && a.status !== "Urgent") return 1;
        return b.upvotes - a.upvotes;
    });

    if (sortedComplaints.length === 0) return "No complaints available.";
    
    const summary = sortedComplaints.map(c => `${c.id}. ${c.location} - ${c.status} (Severity: ${c.severity}, Upvotes: ${c.upvotes})`).join("\n");
    return `Sorted Complaints Summary:\n${summary}`;
}

// Assign/unassign complaints
function assignComplaint(id, worker) {
    if (currentUser.role !== "Municipal Staff") return "Unauthorized action!";

    const complaint = complaints.find(c => c.id == id);
    if (!complaint) return "Invalid Complaint ID!";
    if (complaint.status === "Resolved") return "Complaint is already resolved!";
    
    if (worker) {
        const workerExists = users.find(u => u.name === worker && u.role === "Cleanup Worker");
        if (!workerExists) return "Worker not found!";
        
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

// Update complaint status
function updateComplaint(id, status, images) {
    if (currentUser.role !== "Cleanup Worker") return "Unauthorized action!";

    const complaint = complaints.find(c => c.id === id && c.assignedTo === currentUser.name);
    if (!complaint) return "Complaint not found or not assigned to you!";
    if (complaint.status === "Resolved") return "Complaint is already resolved!";

    if (!["In Progress", "Resolved"].includes(status)) return "Invalid status!";
    
    complaint.status = status;
    complaint.beforeAfterImages = images.split(",");
    complaint.history.push({ status, timestamp: new Date() });
    return `Complaint ${id} updated to '${status}'.`;
}

// Log out
function logout() {
    currentUser = null;
    return "Logged out successfully!";
}

// Display the leaderboard
function showLeaderboard() {
    const sorted = Object.entries(leaderboard).sort((a, b) => b[1] - a[1]);
    const leaderboardSummary = sorted.map(([name, reports], index) => `${index + 1}. ${name} - ${reports} reports`).join("\n");
    return `Leaderboard - Top Reporters:\n${leaderboardSummary}`;
}

// Delete a complaint (only for Municipal Staff)
function deleteComplaint(id) {
    if (currentUser.role !== "Municipal Staff") return "Unauthorized action!";
    
    const index = complaints.findIndex(c => c.id == id);
    if (index === -1) return "Complaint not found!";
    
    complaints.splice(index, 1);
    return `Complaint ${id} deleted successfully.`;
}

// Search complaints by location or waste type
function searchComplaints(query) {
    const results = complaints.filter(c => 
        c.location.toLowerCase().includes(query.toLowerCase()) || 
        c.wasteType.toLowerCase().includes(query.toLowerCase())
    );
    
    if (results.length === 0) return "No matching complaints found.";
    
    const summary = results.map(c => `${c.id}. ${c.location} - ${c.wasteType} (Status: ${c.status})`).join("\n");
    return `Search Results:\n${summary}`;
}

// Notify users when their complaint is resolved
function notifyResolved(id) {
    const complaint = complaints.find(c => c.id == id);
    if (!complaint) return "Complaint not found!";
    if (complaint.status !== "Resolved") return "Complaint is not resolved yet!";
    
    return `Notification sent to ${complaint.reporter}: Your complaint ${id} has been resolved.`;
}

// Track cleanup worker performance
function workerPerformance(worker) {
    if (currentUser.role !== "Municipal Staff") return "Unauthorized action!";
    
    const workerExists = users.find(u => u.name === worker && u.role === "Cleanup Worker");
    if (!workerExists) return "Worker not found!";
    
    const assigned = complaints.filter(c => c.assignedTo === worker).length;
    const resolved = complaints.filter(c => c.assignedTo === worker && c.status === "Resolved").length;
    
    return `Performance Report for ${worker}:
Assigned Complaints: ${assigned}
Resolved Complaints: ${resolved}`;
}

// Export complaints data to CSV (for Municipal Staff)
function exportComplaintsToCSV() {
    if (currentUser.role !== "Municipal Staff") return "Unauthorized action!";
    
    let csv = "ID,Reporter,Location,Waste Type,Severity,Status,Assigned To\n";
    complaints.forEach(c => {
        csv += `${c.id},${c.reporter},${c.location},${c.wasteType},${c.severity},${c.status},${c.assignedTo || "Not Assigned"}\n`;
    });
    
    return csv;
}

// Reset password
function resetPassword(email, newPassword) {
    const user = users.find(u => u.email === email);
    if (!user) return "User not found!";
    
    user.password = newPassword;
    return "Password reset successfully!";
}

// View user's own complaints
function viewMyComplaints() {
    if (!currentUser) return "Please log in!";
    
    const myComplaints = complaints.filter(c => c.reporter === currentUser.name);
    if (myComplaints.length === 0) return "You have no complaints.";
    
    const summary = myComplaints.map(c => `${c.id}. ${c.location} - ${c.status} (Severity: ${c.severity})`).join("\n");
    return `Your Complaints:\n${summary}`;
}

// Mark a complaint as spam
function markAsSpam(id) {
    const complaint = complaints.find(c => c.id == id);
    if (!complaint) return "Complaint not found!";
    
    complaint.status = "Spam";
    complaint.history.push({ status: "Spam", timestamp: new Date() });
    return `Complaint ${id} marked as spam.`;
}

// View feedback for resolved complaints
function viewFeedback() {
    if (currentUser.role !== "Municipal Staff") return "Unauthorized action!";
    
    const resolvedComplaints = complaints.filter(c => c.status === "Resolved" && c.feedback);
    if (resolvedComplaints.length === 0) return "No feedback available.";
    
    const feedbackSummary = resolvedComplaints.map(c => 
        `Complaint ${c.id}: Rating - ${c.feedback.rating}, Message - ${c.feedback.message}`
    ).join("\n");
    
    return `Feedback Summary:\n${feedbackSummary}`;
}
