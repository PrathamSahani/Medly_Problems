import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

class Blockchain {
    private List<Map<String, Object>> chain;
    private int blockCounter;
    private int difficulty;
    private static final Logger logger = Logger.getLogger(Blockchain.class.getName());

    public Blockchain() {
        this.chain = new ArrayList<>();
        this.blockCounter = 0;
        this.difficulty = 3;
        createGenesisBlock();
    }

    private void createGenesisBlock() {
        Map<String, Object> genesisBlock = new HashMap<>();
        genesisBlock.put("index", 0);
        genesisBlock.put("block_number", blockCounter);
        genesisBlock.put("data", "Genesis Block");
        genesisBlock.put("previous_hash", "0");
        genesisBlock.put("nonce", 0);
        genesisBlock.put("hash", proofOfWork("0", "Genesis Block", 0));

        chain.add(genesisBlock);
        blockCounter++;
    }

    private String proofOfWork(String previousHash, String data, int nonce) {
        while (true) {
            String blockString = previousHash + data + nonce;
            String blockHash = sha256(blockString);
            if (blockHash.startsWith("0".repeat(difficulty))) {
                return blockHash;
            }
            nonce++;
        }
    }

    public void addBlock(String data) {
        Map<String, Object> lastBlock = chain.get(chain.size() - 1);
        int nonce = 0;
        String newHash = proofOfWork((String) lastBlock.get("hash"), data, nonce);

        Map<String, Object> newBlock = new HashMap<>();
        newBlock.put("index", chain.size());
        newBlock.put("block_number", blockCounter);
        newBlock.put("data", data);
        newBlock.put("previous_hash", lastBlock.get("hash"));
        newBlock.put("nonce", nonce);
        newBlock.put("hash", newHash);

        chain.add(newBlock);
        blockCounter++;
    }

    public List<Map<String, Object>> getChain() {
        return chain;
    }

    public boolean verifyChain() {
        for (int i = 1; i < chain.size(); i++) {
            Map<String, Object> currentBlock = chain.get(i);
            Map<String, Object> previousBlock = chain.get(i - 1);

            if (!currentBlock.get("previous_hash").equals(previousBlock.get("hash"))) {
                return false;
            }

            String calculatedHash = proofOfWork((String) previousBlock.get("hash"), 
                                                (String) currentBlock.get("data"), 
                                                (Integer) currentBlock.get("nonce"));
            if (!currentBlock.get("hash").equals(calculatedHash)) {
                return false;
            }
        }
        return true;
    }

    public void repairChain() {
        logger.warning("Blockchain integrity compromised! Repairing...");
        for (int i = 1; i < chain.size(); i++) {
            Map<String, Object> currentBlock = chain.get(i);
            Map<String, Object> previousBlock = chain.get(i - 1);

            if (!currentBlock.get("previous_hash").equals(previousBlock.get("hash"))) {
                currentBlock.put("previous_hash", previousBlock.get("hash"));
            }

            String newHash = proofOfWork((String) previousBlock.get("hash"), 
                                         (String) currentBlock.get("data"), 
                                         (Integer) currentBlock.get("nonce"));
            currentBlock.put("hash", newHash);
        }
        logger.info("Blockchain successfully repaired!");
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

class HealthMonitoringSystem {
    private final Blockchain blockchain;
    private static final Logger logger = Logger.getLogger(HealthMonitoringSystem.class.getName());

    public HealthMonitoringSystem() {
        this.blockchain = new Blockchain();
    }

    private Map<String, Integer> generateDeterministicData(int patientId, int counter) {
        String hashInput = patientId + String.valueOf(counter);
        String hashedValue = sha256(hashInput);

        return Map.of(
                "heart_rate", scaleValue(50, 180, hashedValue.substring(0, 6)),
                "blood_pressure", scaleValue(80, 160, hashedValue.substring(6, 12)),
                "oxygen_level", scaleValue(85, 100, hashedValue.substring(12, 18)),
                "temperature", 36 + (Integer.parseInt(hashedValue.substring(18, 20), 16) % 40) / 10
        );
    }

    private int scaleValue(int start, int end, String hashSub) {
        return start + (Integer.parseInt(hashSub, 16) % (end - start + 1));
    }

    private void processPatientData(int patientId) {
        int counter = 1;
        Map<String, Integer> data = generateDeterministicData(patientId, counter);
        logger.info("\nReal-time Data for Patient " + patientId + ": " + data);

        blockchain.addBlock(data.toString());

        if (!blockchain.verifyChain()) {
            logger.warning("\nWARNING: Blockchain integrity compromised! Repairing...");
            blockchain.repairChain();
        }

        counter++;
    }

    public void monitorPatient(int patientId) {
        logger.info("\nMonitoring Patient " + patientId + "...");
        processPatientData(patientId);
        logger.info("\nMonitoring Stopped for Patient " + patientId + " after 1 Data Point.");
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

public class HealthMonitoringApp {
    public static void monitorMultiplePatients(int numPatients) {
        HealthMonitoringSystem system = new HealthMonitoringSystem();
        ExecutorService executor = Executors.newFixedThreadPool(numPatients);

        for (int i = 1; i <= numPatients; i++) {
            final int patientId = i;
            executor.execute(() -> system.monitorPatient(patientId));
        }

        executor.shutdown();
    }

    public static void main(String[] args) {
        monitorMultiplePatients(5);
    }
}
