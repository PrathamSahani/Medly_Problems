import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Device {
    private String deviceId;
    private String owner;
    private boolean isCompromised;
    private int riskLevel;
    private List<String> historyLogs;

    public Device(String deviceId, String owner, boolean isCompromised, int riskLevel) {
        this.deviceId = deviceId;
        this.owner = owner;
        this.isCompromised = isCompromised;
        this.riskLevel = riskLevel;
        this.historyLogs = new ArrayList<>();
        logHistory("Device initialized with Risk Level: " + riskLevel);
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getOwner() {
        return owner;
    }

    public boolean isCompromised() {
        return isCompromised;
    }

    public int getRiskLevel() {
        return riskLevel;
    }

    public void setCompromised(boolean status) {
        this.isCompromised = status;
        logHistory("Device compromised status set to: " + (status ? "Yes" : "No"));
        if (status) {
            increaseRiskLevel(5); // Increase risk if compromised
        }
    }

    public void setRiskLevel(int level) {
        this.riskLevel = level;
        logHistory("Risk Level updated to: " + level);
    }

    private void increaseRiskLevel(int increment) {
        this.riskLevel += increment;
        logHistory("Risk Level increased due to security incident: " + riskLevel);
    }

    private void logHistory(String event) {
        historyLogs.add(event);
    }

    public void displayHistoryLogs() {
        System.out.println("History for Device ID: " + deviceId);
        for (String log : historyLogs) {
            System.out.println(" - " + log);
        }
    }

    public void displayDeviceStatus() {
        System.out.println("Device ID: " + deviceId);
        System.out.println("Owner: " + owner);
        System.out.println("Compromised: " + (isCompromised ? "Yes" : "No"));
        System.out.println("Risk Level: " + riskLevel);
    }
}

class User {
    private String username;
    private String role;
    private boolean hasSecureAccess;
    private List<String> activityLogs;

    public User(String username, String role, boolean hasSecureAccess) {
        this.username = username;
        this.role = role;
        this.hasSecureAccess = hasSecureAccess;
        this.activityLogs = new ArrayList<>();
        logActivity("User account created with role: " + role);
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean hasSecureAccess() {
        return hasSecureAccess;
    }

    public void setSecureAccess(boolean access) {
        this.hasSecureAccess = access;
        logActivity("Secure Access changed to: " + (access ? "Enabled" : "Disabled"));
    }

    private void logActivity(String event) {
        activityLogs.add(event);
    }

    public void displayActivityLogs() {
        System.out.println("Activity Log for " + username + ":");
        for (String log : activityLogs) {
            System.out.println(" - " + log);
        }
    }

    public void displayUserInfo() {
        System.out.println("Username: " + username);
        System.out.println("Role: " + role);
        System.out.println("Secure Access: " + (hasSecureAccess ? "Enabled" : "Disabled"));
    }

    public boolean authenticate(String password) {
        if (password.equals("secure123")) { // Simulated password check
            logActivity("Successful authentication.");
            return true;
        } else {
            logActivity("Failed authentication attempt.");
            return false;
        }
    }

    public boolean multiFactorAuth(String code) {
        if (code.equals("123456")) { // Simulated MFA code
            logActivity("MFA successful.");
            return true;
        } else {
            logActivity("MFA failed.");
            return false;
        }
    }
}

class SecuritySystem {
    private List<Device> devices;
    private List<User> users;
    private Map<String, Integer> failedLoginAttempts;

    public SecuritySystem() {
        devices = new ArrayList<>();
        users = new ArrayList<>();
        failedLoginAttempts = new HashMap<>();
    }

    public void addDevice(String deviceId, String owner, boolean isCompromised, int riskLevel) {
        devices.add(new Device(deviceId, owner, isCompromised, riskLevel));
    }

    public void addUser(String username, String role, boolean hasSecureAccess) {
        users.add(new User(username, role, hasSecureAccess));
    }

    public void monitorDevices() {
        for (Device device : devices) {
            if (device.isCompromised()) {
                System.out.println("[ALERT] Device " + device.getDeviceId() + " is compromised!");
            } else {
                System.out.println("[INFO] Device " + device.getDeviceId() + " is secure.");
            }
        }
    }

    public void applyAccessControl() {
        for (User user : users) {
            if (user.hasSecureAccess()) {
                System.out.println("[ACCESS GRANTED] " + user.getUsername());
            } else {
                System.out.println("[ACCESS DENIED] " + user.getUsername());
            }
        }
    }

    public void detectIntrusion(String username, String password) {
        User user = getUserByUsername(username);
        if (user != null) {
            if (!user.authenticate(password)) {
                failedLoginAttempts.put(username, failedLoginAttempts.getOrDefault(username, 0) + 1);
                System.out.println("[SECURITY ALERT] Multiple failed login attempts for " + username);
            } else {
                failedLoginAttempts.put(username, 0);
            }
        } else {
            System.out.println("[WARNING] Unknown user attempted login: " + username);
        }
    }

    public void detectUnusualTraffic(int[] trafficPatterns) {
        int totalTraffic = 0;
        for (int traffic : trafficPatterns) {
            totalTraffic += traffic;
        }
        int avgTraffic = totalTraffic / trafficPatterns.length;

        for (int i = 0; i < trafficPatterns.length; i++) {
            if (trafficPatterns[i] > avgTraffic * 1.5) {
                System.out.println("[ALERT] Traffic spike detected on Node " + (i + 1) + " (Value: " + trafficPatterns[i] + ")");
            } else {
                System.out.println("[INFO] Normal traffic on Node " + (i + 1) + " (Value: " + trafficPatterns[i] + ")");
            }
        }
    }

    private User getUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public void displayAllDevices() {
        for (Device device : devices) {
            device.displayDeviceStatus();
            device.displayHistoryLogs();
            System.out.println("--------------------");
        }
    }

    public void displayAllUsers() {
        for (User user : users) {
            user.displayUserInfo();
            user.displayActivityLogs();
            System.out.println("--------------------");
        }
    }
}

public class Main {
    public static void main(String[] args) {
        SecuritySystem securitySystem = new SecuritySystem();

        securitySystem.addDevice("D-1001", "Alice", false, 2);
        securitySystem.addDevice("D-1002", "Bob", true, 7);

        securitySystem.addUser("alice", "Employee", true);
        securitySystem.addUser("bob", "Manager", false);

        securitySystem.monitorDevices();
        securitySystem.applyAccessControl();

        securitySystem.detectIntrusion("alice", "wrongpass");
        securitySystem.detectIntrusion("alice", "secure123");

        int[] trafficPatterns = {45, 100, 60, 150, 80};
        securitySystem.detectUnusualTraffic(trafficPatterns);

        securitySystem.displayAllDevices();
        securitySystem.displayAllUsers();
    }
}
