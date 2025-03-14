// AI-driven Automotive Cybersecurity System with Advanced Security Features

import java.util.ArrayList;
import java.util.List;

// Vehicle Security System Class
class VehicleSecuritySystem {

    private boolean aiMonitoringActive;
    private boolean otaUpdateSecure;
    private boolean gpsSecure;
    private boolean multiLayerAuthEnabled;
    private boolean threatDetected;
    private boolean firewallActive;
    private boolean idpsActive;
    private boolean biometricAuthEnabled;
    private boolean malwareProtectionActive;
    
    private int failedAttempts;
    private List<Integer> allowedPorts;
    
    // Constructor to initialize the security system
    public VehicleSecuritySystem() {
        this.aiMonitoringActive = false;
        this.otaUpdateSecure = false;
        this.gpsSecure = false;
        this.multiLayerAuthEnabled = false;
        this.threatDetected = false;
        this.firewallActive = false;
        this.idpsActive = false;
        this.biometricAuthEnabled = false;
        this.malwareProtectionActive = false;
        this.failedAttempts = 0;
        this.allowedPorts = new ArrayList<>();
    }

    // Enable AI monitoring of network traffic
    public void enableAIMonitoring() {
        this.aiMonitoringActive = true;
        System.out.println("AI Monitoring Activated: Analyzing vehicle network traffic.");
    }

    // Detect network traffic threats
    public void detectThreat(String trafficPattern) {
        if (aiMonitoringActive) {
            if (trafficPattern.contains("suspicious")) {
                this.threatDetected = true;
                System.out.println("ALERT: Anomaly detected in vehicle network traffic!");
                respondToThreat();
            } else {
                System.out.println("Traffic is normal. No threats detected.");
            }
        } else {
            System.out.println("AI Monitoring is disabled. Unable to analyze network traffic.");
        }
    }

    // Respond to detected threats
    private void respondToThreat() {
        if (threatDetected) {
            System.out.println("Initiating automated threat response...");
            isolateCompromisedSystem();
            resetThreatDetection();
        }
    }

    // Isolate compromised system
    private void isolateCompromisedSystem() {
        System.out.println("Compromised vehicle system is being isolated to prevent further damage.");
    }

    // Reset threat detection status
    private void resetThreatDetection() {
        this.threatDetected = false;
        System.out.println("Threat response completed. System secure.");
    }

    // Secure OTA updates
    public void secureOTAUpdate(boolean secure) {
        this.otaUpdateSecure = secure;
        if (secure) {
            System.out.println("OTA Updates secured: Preventing software hijacking.");
        } else {
            System.out.println("WARNING: OTA Updates are not secure!");
        }
    }

    // Enable GPS security
    public void enableGPSSecurity(boolean enabled) {
        this.gpsSecure = enabled;
        if (enabled) {
            System.out.println("AI-powered GPS security enabled: Protecting against spoofing attacks.");
        } else {
            System.out.println("WARNING: GPS security is disabled.");
        }
    }

    // Detect GPS spoofing
    public void detectGPSSpoofing(String gpsSignal) {
        if (gpsSecure) {
            if (gpsSignal.equals("spoofed")) {
                System.out.println("ALERT: GPS Spoofing detected! Taking countermeasures.");
                blockSpoofedSignal();
            } else {
                System.out.println("GPS signal is verified. No spoofing detected.");
            }
        } else {
            System.out.println("GPS security is disabled. Unable to detect spoofing.");
        }
    }

    // Block spoofed GPS signals
    private void blockSpoofedSignal() {
        System.out.println("Blocking spoofed GPS signals. Vehicle location remains secure.");
    }

    // Enable multi-layer authentication
    public void enableMultiLayerAuthentication(boolean enabled) {
        this.multiLayerAuthEnabled = enabled;
        if (enabled) {
            System.out.println("Multi-layer authentication enabled: Preventing unauthorized access.");
        } else {
            System.out.println("WARNING: Vehicle access security is weakened!");
        }
    }

    // Authenticate access
    public void authenticateAccess(String userRole, String providedKey) {
        if (multiLayerAuthEnabled) {
            if (userRole.equals("Admin") && providedKey.equals("SecureKey123")) {
                System.out.println("Access Granted: Secure authentication verified.");
                failedAttempts = 0;
            } else {
                failedAttempts++;
                System.out.println("ALERT: Unauthorized access attempt detected! Attempt #" + failedAttempts);
                if (failedAttempts >= 3) {
                    System.out.println("WARNING: Multiple failed attempts detected. Locking system temporarily.");
                }
            }
        } else {
            System.out.println("Authentication system is disabled. Access control is weak.");
        }
    }

    // Enable Firewall Protection
    public void enableFirewall(boolean enabled) {
        this.firewallActive = enabled;
        if (enabled) {
            System.out.println("Firewall enabled: Unauthorized ports will be blocked.");
        } else {
            System.out.println("WARNING: Firewall is disabled!");
        }
    }

    // Add allowed ports to Firewall
    public void allowCommunicationPort(int port) {
        if (firewallActive) {
            allowedPorts.add(port);
            System.out.println("Port " + port + " added to allowed communication list.");
        } else {
            System.out.println("Firewall is disabled. No ports are being protected.");
        }
    }

    // Enable IDPS (Intrusion Detection & Prevention System)
    public void enableIDPS(boolean enabled) {
        this.idpsActive = enabled;
        if (enabled) {
            System.out.println("IDPS enabled: Monitoring for intrusion attempts.");
        } else {
            System.out.println("WARNING: IDPS is disabled!");
        }
    }

    // Enable AI-powered malware detection
    public void enableMalwareProtection(boolean enabled) {
        this.malwareProtectionActive = enabled;
        if (enabled) {
            System.out.println("AI-based Malware Detection enabled: Scanning software updates.");
        } else {
            System.out.println("WARNING: Malware protection is disabled!");
        }
    }

    // Scan software for malware
    public void scanSoftware(String softwareName, boolean isMalicious) {
        if (malwareProtectionActive) {
            if (isMalicious) {
                System.out.println("ALERT: Malware detected in " + softwareName + "! Quarantining file.");
            } else {
                System.out.println(softwareName + " is safe for installation.");
            }
        } else {
            System.out.println("Malware protection is disabled. Unable to scan software.");
        }
    }

    // Enable Biometric Authentication
    public void enableBiometricAuthentication(boolean enabled) {
        this.biometricAuthEnabled = enabled;
        if (enabled) {
            System.out.println("Biometric authentication enabled: Fingerprint verification required.");
        } else {
            System.out.println("WARNING: Biometric authentication is disabled!");
        }
    }

    // Show system status
    public void showSystemStatus() {
        System.out.println("\n--- System Security Status ---");
        System.out.println("AI Monitoring Active: " + aiMonitoringActive);
        System.out.println("OTA Update Secure: " + otaUpdateSecure);
        System.out.println("GPS Security Enabled: " + gpsSecure);
        System.out.println("Multi-layer Authentication: " + multiLayerAuthEnabled);
        System.out.println("Firewall Active: " + firewallActive);
        System.out.println("IDPS Active: " + idpsActive);
        System.out.println("Malware Protection Active: " + malwareProtectionActive);
        System.out.println("Biometric Authentication: " + biometricAuthEnabled);
        System.out.println("-----------------------------");
    }
}

// **Main Class for Running the Program**
public class CyberSecurityMain {
    public static void main(String[] args) {
        VehicleSecuritySystem vehicleSecurity = new VehicleSecuritySystem();
        vehicleSecurity.enableAIMonitoring();
        vehicleSecurity.enableFirewall(true);
        vehicleSecurity.allowCommunicationPort(8080);
        vehicleSecurity.enableIDPS(true);
        vehicleSecurity.enableMalwareProtection(true);
        vehicleSecurity.scanSoftware("NavigationUpdate", false);
        vehicleSecurity.showSystemStatus();
    }
}
