const crypto = require('crypto');

// Advanced Hash Function (Using SHA-256)
function advancedHash(data) {
    return crypto.createHash('sha256').update(data).digest('hex');
}

// Get current timestamp (Unix timestamp for consistency)
function getCurrentTimestamp() {
    return Date.now();
}

// Multi-character XOR Encryption
function encryptData(data, key) {
    let encrypted = data.split('');
    for (let i = 0; i < data.length; i++) {
        encrypted[i] = String.fromCharCode(data.charCodeAt(i) ^ key.charCodeAt(i % key.length));
    }
    return encrypted.join('');
}

// Blockchain Block Structure
class Block {
    constructor(idx, prevHash, transactionData, key) {
        this.index = idx;
        this.previousHash = prevHash;
        this._data = encryptData(transactionData, key); // Encrypted and immutable
        this.timestamp = getCurrentTimestamp();
        this.hash = advancedHash(this.index + this.previousHash + transactionData + this.timestamp); // Hash decrypted data
        this.signatures = [];
    }

    get data() {
        return this._data; // Encrypted data is immutable
    }

    addSignature(rangerName, privateKey) {
        const signature = crypto.createSign('SHA256').update(this.hash).sign(privateKey, 'hex');
        this.signatures.push({ rangerName, signature });
    }
}

// Blockchain Class
class Blockchain {
    constructor(key) {
        this.chain = [new Block(0, "0", "Genesis Block", key)];
        this.encryptionKey = key;
    }

    addBlock(data) {
        const lastBlock = this.chain[this.chain.length - 1];
        const newBlock = new Block(this.chain.length, lastBlock.hash, data, this.encryptionKey);
        if (newBlock.previousHash === lastBlock.hash) {
            this.chain.push(newBlock);
        } else {
            console.log("Invalid block: Previous hash mismatch.");
        }
    }

    getLastBlockHash() {
        return this.chain[this.chain.length - 1].hash;
    }

    verifyIntegrity() {
        for (let i = 1; i < this.chain.length; i++) {
            const block = this.chain[i];
            const expectedHash = advancedHash(block.index + block.previousHash + block.data + block.timestamp);
            if (expectedHash !== block.hash || block.previousHash !== this.chain[i - 1].hash) {
                console.log(`Blockchain integrity compromised at block ${i}!`);
                return;
            }
            // Validate timestamps (ensure chronological order)
            if (block.timestamp < this.chain[i - 1].timestamp) {
                console.log(`Invalid timestamp at block ${i}!`);
                return;
            }
        }
        console.log("Blockchain integrity verified.");
    }

    displayChain() {
        for (const block of this.chain) {
            console.log(`Block ${block.index}:`);
            console.log(`    Previous Hash: ${block.previousHash}`);
            console.log(`    Data: ${block.data} (Encrypted)`);
            console.log(`    Timestamp: ${block.timestamp}`);
            console.log(`    Hash: ${block.hash}`);
            console.log(`    Signatures: ${block.signatures.map(s => s.rangerName).join(' ')}`);
            console.log();
        }
    }

    rotateEncryptionKey(newKey) {
        for (const block of this.chain) {
            block._data = encryptData(decryptData(block._data, this.encryptionKey), newKey);
        }
        this.encryptionKey = newKey;
    }
}

// Ranger Structure
class Ranger {
    constructor(id, name, location, gpsCoordinates) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.gpsCoordinates = gpsCoordinates;
        this.patrolLogs = [];
    }
}

// Poacher Structure
class Poacher {
    constructor(name, description) {
        this.name = name;
        this.description = description;
        this.incidents = 0;
        this.logs = [];
    }
}

// Poaching Prevention System
class PoachingPreventionSystem {
    constructor() {
        this.blockchain = new Blockchain("SecureKey2025");
        this.rangers = [
            new Ranger("R001", "John Doe", "Serengeti Reserve", "GPS: -2.154,34.685"),
            new Ranger("R002", "Alice Smith", "Amazon Rainforest", "GPS: -3.465, -62.215")
        ];
        this.poacherBlacklist = {};
    }

    detectSuspiciousActivity(cameraID, location, activityLevel, gpsCoords) {
        const severity = (activityLevel === "Confirmed") ? "High" : "Medium";
        const evidence = `Camera: ${cameraID}, Location: ${location}, GPS: ${gpsCoords}, Activity Level: ${activityLevel}, Severity: ${severity}, Time: ${getCurrentTimestamp()}`;
        this.blockchain.addBlock(evidence);
        this.alertRanger(location, this.blockchain.getLastBlockHash(), severity);
    }

    rangerReport(rangerID, details) {
        const ranger = this.rangers.find(r => r.id === rangerID);
        if (!ranger) {
            console.log("Ranger ID not found.");
            return;
        }
        const report = `Ranger: ${ranger.name}, Location: ${ranger.location}, GPS: ${ranger.gpsCoordinates}, Report: ${details}, Time: ${getCurrentTimestamp()}`;
        this.blockchain.addBlock(report);
        ranger.patrolLogs.push(report);
        console.log("Ranger report added to blockchain.");
    }

    alertRanger(location, evidenceHash, severity) {
        let assignedRanger = "None";
        let rangerGPS = "Unknown";

        for (const ranger of this.rangers) {
            if (ranger.location === location) {
                assignedRanger = ranger.name;
                rangerGPS = ranger.gpsCoordinates;
                break;
            }
        }

        console.log(`{
    "alert_status": "Triggered",
    "severity": "${severity}",
    "ranger_notified": "${assignedRanger}",
    "ranger_gps": "${rangerGPS}",
    "evidence_hash": "${evidenceHash}"
}`);
    }

    addPoacherToBlacklist(name, description) {
        if (this.poacherBlacklist[name]) {
            this.poacherBlacklist[name].incidents += 1;
            this.poacherBlacklist[name].logs.push(`${getCurrentTimestamp()}: New incident reported.`);
        } else {
            this.poacherBlacklist[name] = new Poacher(name, description);
            this.poacherBlacklist[name].incidents = 1;
            this.poacherBlacklist[name].logs.push(`${getCurrentTimestamp()}: Added to blacklist.`);
        }
        console.log(`Poacher ${name} added to the blacklist.`);
    }

    displayBlacklist() {
        console.log("\nPoacher Blacklist:");
        for (const [name, poacher] of Object.entries(this.poacherBlacklist)) {
            console.log(`Name: ${name}, Description: ${poacher.description}, Incidents: ${poacher.incidents}`);
            console.log("    Incident Logs:");
            for (const log of poacher.logs) {
                console.log(`        - ${log}`);
            }
        }
    }

    displayIncidentHistory() {
        console.log("\nIncident History:");
        this.blockchain.displayChain();
    }

    verifySystemIntegrity() {
        this.blockchain.verifyIntegrity();
    }
}

module.exports = {PoachingPreventionSystem, Ranger, Poacher, Block,getCurrentTimestamp, advancedHash, encryptData, Blockchain}
