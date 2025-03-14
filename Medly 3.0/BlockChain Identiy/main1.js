const crypto = require('crypto');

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

class IdentityManager {
    constructor(blockchain) {
        this.identities = {};
        this.blockchain = blockchain;
        this.auditLogs = [];
    }

    generateZKProof(data) {
        return crypto.createHash('sha256').update(JSON.stringify(data)).digest('hex');
    }

    registerUser(userId, publicKey, personalInfo) {
        if (this.identities[userId]) {
            console.log("User already exists!");
            return;
        }

        const identityHash = this.generateZKProof(personalInfo);
        this.identities[userId] = { publicKey, personalInfo, identityHash, revoked: false };

        this.blockchain.addTransaction({
            type: "IDENTITY_REGISTRATION",
            userId,
            identityHash,
            timestamp: Date.now()
        });

        this.auditLogs.push({ action: "REGISTER", userId, timestamp: Date.now() });
        console.log("User registered successfully!");
    }

    verifyIdentity(userId, organization, requestedFields, useZeroKnowledgeProof) {
        const user = this.identities[userId];
        if (!user || user.revoked) {
            console.log("User not found or identity revoked!");
            return;
        }

        const allowedFields = accessLevels[organization] || [];
        const verifiedData = {};

        requestedFields.forEach(field => {
            if (user.personalInfo[field] && allowedFields.includes(field)) {
                verifiedData[field] = user.personalInfo[field];
            }
        });

        if (Object.keys(verifiedData).length === 0) {
            console.log("Organization not authorized for the requested fields.");
            return;
        }

        const zkProof = useZeroKnowledgeProof ? this.generateZKProof(verifiedData) : null;

        const verificationRecord = {
            verificationStatus: "Verified",
            verifiedFields: Object.keys(verifiedData),
            zkProof,
            auditTrail: [{ timestamp: Date.now(), organization, status: "Approved" }]
        };

        this.blockchain.addTransaction({
            type: "IDENTITY_VERIFICATION",
            userId,
            organization,
            verifiedFields: Object.keys(verifiedData),
            zkProof,
            timestamp: Date.now()
        });

        this.auditLogs.push({ action: "VERIFY", userId, organization, timestamp: Date.now() });
        console.log("Verification Successful:", JSON.stringify(verificationRecord, null, 2));
    }

    revokeIdentity(userId) {
        if (!this.identities[userId]) {
            console.log("User not found!");
            return;
        }

        this.identities[userId].revoked = true;
        this.blockchain.addTransaction({
            type: "IDENTITY_REVOCATION",
            userId,
            timestamp: Date.now()
        });

        this.auditLogs.push({ action: "REVOKE", userId, timestamp: Date.now() });
        console.log("Identity revoked successfully!");
    }

    viewAuditLogs() {
        console.log("Audit Logs:");
        console.table(this.auditLogs);
    }
}

class MultiSigTransaction {
    constructor(blockchain) {
        this.blockchain = blockchain;
    }

    createTransaction(userId, requiredSignatures, transactionDetails) {
        const transactionId = crypto.randomUUID();
        const transaction = {
            transactionId,
            userId,
            requiredSignatures,
            receivedSignatures: [],
            transactionDetails,
            status: "Pending"
        };

        this.blockchain.addTransaction(transaction);
        console.log(`Multi-Sig Transaction Created: ${transactionId}`);
        return transactionId;
    }

    signTransaction(transactionId, signer) {
        const transaction = this.blockchain.pendingTransactions.find(tx => tx.transactionId === transactionId);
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
}

class SmartContractManager {
    constructor(blockchain) {
        this.blockchain = blockchain;
        this.smartContracts = {};
    }

    deployContract(contractName, contractCode) {
        if (this.smartContracts[contractName]) {
            console.log("Contract already exists!");
            return;
        }

        this.smartContracts[contractName] = {
            code: contractCode,
            deployedAt: Date.now()
        };

        this.blockchain.addTransaction({
            type: "SMART_CONTRACT_DEPLOYMENT",
            contractName,
            deployedAt: Date.now()
        });

        console.log(`Smart Contract ${contractName} Deployed`);
    }

    executeContract(contractName, inputs) {
        if (!this.smartContracts[contractName]) {
            console.log("Contract not found!");
            return;
        }

        console.log(`Executing Smart Contract ${contractName} with inputs:`, inputs);
        return this.smartContracts[contractName].code(inputs);
    }
}

// Role-Based Access Control
const accessLevels = {
    "Bank": ["dob", "passportHash"],
    "Hospital": ["name", "dob"],
    "Government": ["name", "dob", "passportHash"]
};

module.exports = {Blockchain, MultiSigTransaction, IdentityManager, SmartContractManager}

// // Test the Enhanced System
// const blockchain = new Blockchain();
// const identityManager = new IdentityManager(blockchain);
// const multiSigTransaction = new MultiSigTransaction(blockchain);
// const smartContractManager = new SmartContractManager(blockchain);

// const userId = "12345";
// identityManager.registerUser(userId, "0xabc123", {
//     name: "John Doe",
//     dob: "1990-01-01",
//     passportHash: "7a89bc..."
// });

// identityManager.verifyIdentity(userId, "Bank", ["dob", "passportHash"], true);
// identityManager.verifyIdentity(userId, "Hospital", ["passportHash"], true); // Should fail due to access control
// identityManager.revokeIdentity(userId);
// identityManager.verifyIdentity(userId, "Bank", ["dob", "passportHash"], true); // Should fail due to identity revocation

// // Multi-Sig Test
// const txId = multiSigTransaction.createTransaction(userId, 2, { type: "TRANSFER", amount: 100 });
// multiSigTransaction.signTransaction(txId, "signer1");
// multiSigTransaction.signTransaction(txId, "signer2");

// // Smart Contract Test
// smartContractManager.deployContract("SimpleContract", (inputs) => `Processed: ${JSON.stringify(inputs)}`);
// smartContractManager.executeContract("SimpleContract", { key: "value" });

// // View Audit Logs
// identityManager.viewAuditLogs();
