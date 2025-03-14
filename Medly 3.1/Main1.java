import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

class Device {
    private String deviceId;
    private String owner;
    private volatile boolean isCompromised;
    private AtomicInteger riskLevel;
    private List<String> historyLogs;

    public Device(String deviceId, String owner, boolean isCompromised, int riskLevel) {
        this.deviceId = deviceId;
        this.owner = owner;
        this.isCompromised = isCompromised;
        this.riskLevel = new AtomicInteger(riskLevel);
        this.historyLogs = new CopyOnWriteArrayList<>();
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
        return riskLevel.get();
    }

    public synchronized void setCompromised(boolean status) {
        if (this.isCompromised != status) {
            this.isCompromised = status;
            logHistory("Device compromised status set to: " + (status ? "Yes" : "No"));
            if (status) {
                increaseRiskLevel(5); // Increase risk if compromised
            }
        }
    }

    public void setRiskLevel(int level) {
        this.riskLevel.set(level);
        logHistory("Risk Level updated to: " + level);
    }

    private void increaseRiskLevel(int increment) {
        int currentRisk = riskLevel.get();
        int newRisk = currentRisk + increment;
        if (newRisk < currentRisk) { // Check for integer overflow
            newRisk = Integer.MAX_VALUE;
        }
        riskLevel.set(newRisk);
        logHistory("Risk Level increased due to security incident: " + newRisk);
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
        System.out.println("Risk Level: " + riskLevel.get());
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
        this.activityLogs = new CopyOnWriteArrayList<>();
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
        // Simulated password check (should use secure hashing in real-world scenarios)
        if (password != null && password.equals("secure123")) {
            logActivity("Successful authentication.");
            return true;
        } else {
            logActivity("Failed authentication attempt.");
            return false;
        }
    }

    public boolean multiFactorAuth(String code) {
        // Simulated MFA code (should use secure mechanisms in real-world scenarios)
        if (code != null && code.equals("123456")) {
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
    private Map<String, User> users;
    private Map<String, AtomicInteger> failedLoginAttempts;

    public SecuritySystem() {
        devices = new CopyOnWriteArrayList<>();
        users = new ConcurrentHashMap<>();
        failedLoginAttempts = new ConcurrentHashMap<>();
    }

    public void addDevice(String deviceId, String owner, boolean isCompromised, int riskLevel) {
        if (deviceId != null && !deviceId.isEmpty() && owner != null && !owner.isEmpty()) {
            devices.add(new Device(deviceId, owner, isCompromised, riskLevel));
        } else {
            System.out.println("[ERROR] Invalid device details provided.");
        }
    }

    public void addUser(String username, String role, boolean hasSecureAccess) {
        if (username != null && !username.isEmpty() && role != null && !role.isEmpty()) {
            if (!users.containsKey(username)) {
                users.put(username, new User(username, role, hasSecureAccess));
            } else {
                System.out.println("[ERROR] User with username " + username + " already exists.");
            }
        } else {
            System.out.println("[ERROR] Invalid user details provided.");
        }
    }

    public void removeDevice(String deviceId) {
        devices.removeIf(device -> device.getDeviceId().equals(deviceId));
    }

    public void removeUser(String username) {
        users.remove(username);
    }

    public synchronized void monitorDevices() {
        for (Device device : devices) {
            if (device.isCompromised()) {
                System.out.println("[ALERT] Device " + device.getDeviceId() + " is compromised!");
            } else {
                System.out.println("[INFO] Device " + device.getDeviceId() + " is secure.");
            }
        }
    }

    public synchronized void applyAccessControl() {
        for (User user : users.values()) {
            if (user.hasSecureAccess() && user.getRole().equals("Admin")) {
                System.out.println("[ACCESS GRANTED] " + user.getUsername());
            } else {
                System.out.println("[ACCESS DENIED] " + user.getUsername());
            }
        }
    }

    public synchronized void detectIntrusion(String username, String password) {
        User user = users.get(username);
        if (user != null) {
            if (!user.authenticate(password)) {
                failedLoginAttempts.putIfAbsent(username, new AtomicInteger(0));
                int count = failedLoginAttempts.get(username).incrementAndGet();
                if (count >= 3) {
                    System.out.println("[SECURITY ALERT] Account locked due to multiple failed login attempts for " + username);
                    user.setSecureAccess(false); // Lock account
                } else {
                    System.out.println("[WARNING] Failed login attempt for " + username);
                }
            } else {
                failedLoginAttempts.put(username, new AtomicInteger(0));
            }
        } else {
            System.out.println("[WARNING] Unknown user attempted login: " + username);
        }
    }

    public void detectUnusualTraffic(int[] trafficPatterns) {
        if (trafficPatterns == null || trafficPatterns.length == 0) {
            System.out.println("[ERROR] No traffic data provided.");
            return;
        }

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

    public void displayAllDevices() {
        for (Device device : devices) {
            device.displayDeviceStatus();
            device.displayHistoryLogs();
            System.out.println("--------------------");
        }
    }

    public void displayAllUsers() {
        for (User user : users.values()) {
            user.displayUserInfo();
            user.displayActivityLogs();
            System.out.println("--------------------");
        }
    }
}

public class Main1 {
    public static void main(String[] args) {
        SecuritySystem securitySystem = new SecuritySystem();

        securitySystem.addDevice("D-1001", "Alice", false, 2);
        securitySystem.addDevice("D-1002", "Bob", true, 7);

        securitySystem.addUser("alice", "Admin", true);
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