const crypto = require('crypto');

// Blockchain and Identity Storage
class Blockchain {
    constructor() {
        this.chain = [];
        this.pendingTransactions = [];
        this.createBlock(1, "0"); // Genesis block
    }

    createBlock(proof, previousHash) {
        const block = {
            index: this.chain.length + 1,
            timestamp: Date.now(),
            transactions: this.pendingTransactions,
            proof,
            previousHash
        };
        this.pendingTransactions = [];
        this.chain.push(block);
        return block;
    }

    addTransaction(transaction) {
        this.pendingTransactions.push(transaction);
        return this.chain.length + 1;
    }

    getLastBlock() {
        return this.chain[this.chain.length - 1];
    }

    hashBlock(block) {
        return crypto.createHash('sha256').update(JSON.stringify(block)).digest('hex');
    }
}

const blockchain = new Blockchain();
const identities = {}; // Store user identities in-memory
const smartContracts = {}; // Store deployed smart contracts
const auditLogs = []; // Store audit logs

// Generate Zero-Knowledge Proof (Simple Hash-Based Simulation)
function generateZKProof(data) {
    return crypto.createHash('sha256').update(JSON.stringify(data)).digest('hex');
}

// **Role-Based Access Control**
const accessLevels = {
    "Bank": ["dob", "passportHash"],
    "Hospital": ["name", "dob"],
    "Government": ["name", "dob", "passportHash"]
};

// **User Registers a Self-Sovereign Identity**
function registerUser(userId, publicKey, personalInfo) {
    if (identities[userId]) {
        console.log("User already exists!");
        return;
    }

    const identityHash = generateZKProof(personalInfo);
    identities[userId] = { publicKey, personalInfo, identityHash, revoked: false };

    blockchain.addTransaction({
        type: "IDENTITY_REGISTRATION",
        userId,
        identityHash,
        timestamp: Date.now()
    });

    auditLogs.push({ action: "REGISTER", userId, timestamp: Date.now() });

    console.log("User registered successfully!");
}

// **Organization Requests Identity Verification with Role-Based Access**
function verifyIdentity(userId, organization, requestedFields, useZeroKnowledgeProof) {
    const user = identities[userId];
    if (!user || user.revoked) {
        console.log("User not found or identity revoked!");
        return;
    }

    let allowedFields = accessLevels[organization] || [];
    let verifiedData = {};

    requestedFields.forEach(field => {
        if (user.personalInfo[field] && allowedFields.includes(field)) {
            verifiedData[field] = user.personalInfo[field];
        }
    });

    if (Object.keys(verifiedData).length === 0) {
        console.log("Organization not authorized for the requested fields.");
        return;
    }

    const zkProof = useZeroKnowledgeProof ? generateZKProof(verifiedData) : null;

    const verificationRecord = {
        verificationStatus: "Verified",
        verifiedFields: Object.keys(verifiedData),
        zkProof,
        auditTrail: [{ timestamp: Date.now(), organization, status: "Approved" }]
    };

    blockchain.addTransaction({
        type: "IDENTITY_VERIFICATION",
        userId,
        organization,
        verifiedFields: Object.keys(verifiedData),
        zkProof,
        timestamp: Date.now()
    });

    auditLogs.push({ action: "VERIFY", userId, organization, timestamp: Date.now() });

    console.log("Verification Successful:", JSON.stringify(verificationRecord, null, 2));
}

// **Multi-Signature Transactions**
function createMultiSigTransaction(userId, requiredSignatures, transactionDetails) {
    const transactionId = crypto.randomUUID();
    const transaction = {
        transactionId,
        userId,
        requiredSignatures,
        receivedSignatures: [],
        transactionDetails,
        status: "Pending"
    };

    blockchain.addTransaction(transaction);
    console.log(`Multi-Sig Transaction Created: ${transactionId}`);
    return transactionId;
}

function signMultiSigTransaction(transactionId, signer) {
    const transaction = blockchain.pendingTransactions.find(tx => tx.transactionId === transactionId);
    if (!transaction || transaction.status !== "Pending") {
        console.log("Transaction not found or already processed.");
        return;
    }

    if (!transaction.receivedSignatures.includes(signer)) {
        transaction.receivedSignatures.push(signer);
    }

    if (transaction.receivedSignatures.length >= transaction.requiredSignatures) {
        transaction.status = "Approved";
        console.log(`Transaction ${transactionId} Approved`);
    } else {
        console.log(`Transaction ${transactionId} waiting for more signatures.`);
    }
}

// **Decentralized Identity Revocation**
function revokeIdentity(userId) {
    if (!identities[userId]) {
        console.log("User not found!");
        return;
    }

    identities[userId].revoked = true;
    blockchain.addTransaction({
        type: "IDENTITY_REVOCATION",
        userId,
        timestamp: Date.now()
    });

    auditLogs.push({ action: "REVOKE", userId, timestamp: Date.now() });

    console.log("Identity revoked successfully!");
}

// **Smart Contracts Simulation**
function deploySmartContract(contractName, contractCode) {
    if (smartContracts[contractName]) {
        console.log("Contract already exists!");
        return;
    }

    smartContracts[contractName] = {
        code: contractCode,
        deployedAt: Date.now()
    };

    blockchain.addTransaction({
        type: "SMART_CONTRACT_DEPLOYMENT",
        contractName,
        deployedAt: Date.now()
    });

    console.log(`Smart Contract ${contractName} Deployed`);
}

function executeSmartContract(contractName, inputs) {
    if (!smartContracts[contractName]) {
        console.log("Contract not found!");
        return;
    }

    console.log(`Executing Smart Contract ${contractName} with inputs:`, inputs);
    // Simulated execution (In reality, you'd have a smart contract engine)
    return smartContracts[contractName].code(inputs);
}

// **Audit Log Viewer**
function viewAuditLogs() {
    console.log("Audit Logs:");
    console.table(auditLogs);
}

// **Test the Enhanced System**
const userId = "12345";
registerUser(userId, "0xabc123", {
    name: "John Doe",
    dob: "1990-01-01",
    passportHash: "7a89bc..."
});

verifyIdentity(userId, "Bank", ["dob", "passportHash"], true);
verifyIdentity(userId, "Hospital", ["passportHash"], true); // Should fail due to access control
revokeIdentity(userId);
verifyIdentity(userId, "Bank", ["dob", "passportHash"], true); // Should fail due to identity revocation

// Multi-Sig Test
const txId = createMultiSigTransaction(userId, 2, { type: "TRANSFER", amount: 100 });
signMultiSigTransaction(txId, "signer1");
signMultiSigTransaction(txId, "signer2");

// Smart Contract Test
deploySmartContract("SimpleContract", (inputs) => `Processed: ${JSON.stringify(inputs)}`);
executeSmartContract("SimpleContract", { key: "value" });

// View Audit Logs
viewAuditLogs();
