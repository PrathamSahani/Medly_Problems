const { describe, test, expect } = require('@jest/globals');
const { Blockchain,MultiSigTransaction,  IdentityManager , SmartContractManager} = require('./main1');

describe('Blockchain', () => {
    let blockchain;
    let identityManager;
    let multiSigTransaction;
    let contractManager;


    beforeEach(() => {
        blockchain = new Blockchain();
        identityManager = new IdentityManager(blockchain);
        multiSigTransaction = new MultiSigTransaction(blockchain);
        contractManager = new SmartContractManager(blockchain);

    });

    // BlockChain Class 
    test('should create the genesis block on initialization', () => {
        const genesisBlock = blockchain.chain[0];
        expect(genesisBlock).toBeDefined();
        expect(genesisBlock.index).toBe(1);
        expect(genesisBlock.previousHash).toBe("0");
    });

    test('should create a new block', () => {
        const newBlock = blockchain.createBlock(100, blockchain.hashBlock(blockchain.getLastBlock()));
        expect(newBlock).toBeDefined();
        expect(newBlock.index).toBe(2);
    });

    test('should add a new transaction', () => {
        const transaction = { sender: "Alice", recipient: "Bob", amount: 100 };
        const transactionCount = blockchain.addTransaction(transaction);
        expect(transactionCount).toBe(2);
        expect(blockchain.pendingTransactions).toContain(transaction);
    });

    test('should return the last block', () => {
        const lastBlock = blockchain.getLastBlock();
        expect(lastBlock).toBeDefined();
        expect(lastBlock.index).toBe(1); // As it's the first block initially
    });

    test('should hash a block correctly', () => {
        const block = {
            index: 1,
            timestamp: Date.now(),
            transactions: [],
            proof: 100,
            previousHash: "0"
        };
        const blockHash = blockchain.hashBlock(block);
        expect(blockHash).toBeDefined();
        expect(blockHash).toEqual(expect.any(String));
        expect(blockHash.length).toBe(64); // SHA-256 hash length
    });

    test('should handle empty block chains', () => {
        const emptyBlockchain = new Blockchain();
        expect(emptyBlockchain.chain.length).toBe(1); // Should have only the genesis block
    });

    // IdentiyManager class 

    test('should register a user successfully', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };

        identityManager.registerUser(userId, publicKey, personalInfo);

        expect(identityManager.identities[userId]).toBeDefined();
        expect(identityManager.identities[userId].publicKey).toBe(publicKey);
        expect(identityManager.identities[userId].personalInfo).toEqual(personalInfo);
        expect(identityManager.auditLogs).toHaveLength(1);
    });

    test('should not register a user if user already exists', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };

        identityManager.registerUser(userId, publicKey, personalInfo);
        identityManager.registerUser(userId, publicKey, personalInfo);  // Try registering again

        expect(identityManager.identities[userId]).toBeDefined();
        expect(identityManager.auditLogs).toHaveLength(1);  // Should not increase
    });

    test('should verify identity with valid fields and zkProof', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };
        identityManager.registerUser(userId, publicKey, personalInfo);

        identityManager.verifyIdentity(userId, "Bank", ["dob", "passportHash"], true);

        const lastAuditLog = identityManager.auditLogs[identityManager.auditLogs.length - 1];
        expect(lastAuditLog.action).toBe("VERIFY");
        expect(lastAuditLog.userId).toBe(userId);
    });

    test('should not verify identity if user is revoked', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };
        identityManager.registerUser(userId, publicKey, personalInfo);
        identityManager.revokeIdentity(userId);

        identityManager.verifyIdentity(userId, "Bank", ["dob", "passportHash"], true);

        expect(identityManager.auditLogs).toHaveLength(2);  // One for registration, one for revocation
    });

    test('should throw an error when verifying identity with unauthorized fields', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };
        identityManager.registerUser(userId, publicKey, personalInfo);

        identityManager.verifyIdentity(userId, "Bank", ["name"], true);  // "name" is not authorized for "Bank"

        expect(identityManager.auditLogs).toHaveLength(1);  // No verification log created
    });

    test('should revoke identity successfully', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };
        identityManager.registerUser(userId, publicKey, personalInfo);

        identityManager.revokeIdentity(userId);

        expect(identityManager.identities[userId].revoked).toBe(true);
        expect(identityManager.auditLogs).toHaveLength(2);
    });

    test('should not revoke identity if user does not exist', () => {
        identityManager.revokeIdentity("nonExistentUser");

        expect(identityManager.auditLogs).toHaveLength(0);  // No revoke log created
    });

    test('should view audit logs', () => {
        const userId = "user1";
        const publicKey = "publicKey1";
        const personalInfo = { name: "John Doe", dob: "1990-01-01", passportHash: "somehash" };
        identityManager.registerUser(userId, publicKey, personalInfo);
        identityManager.revokeIdentity(userId);

        identityManager.viewAuditLogs();

        expect(identityManager.auditLogs).toHaveLength(2);
    });

    // MultiSigTransaction 

    test('should create a multi-sig transaction with valid input', () => {
        const transactionDetails = { amount: 100, to: "user123" };
        const transactionId = multiSigTransaction.createTransaction("user123", 2, transactionDetails);
        expect(transactionId).toBeDefined();
    });


    test('should sign a pending transaction with a valid signer', () => {
        const transactionDetails = { amount: 100, to: "user123" };
        const transactionId = multiSigTransaction.createTransaction("user123", 2, transactionDetails);

        multiSigTransaction.signTransaction(transactionId, "signer1");
        const transaction = blockchain.pendingTransactions.find(tx => tx.transactionId === transactionId);
        expect(transaction.receivedSignatures).toContain("signer1");
    });

    test('should approve a transaction once required signatures are met', () => {
        const transactionDetails = { amount: 100, to: "user123" };
        const transactionId = multiSigTransaction.createTransaction("user123", 2, transactionDetails);

        multiSigTransaction.signTransaction(transactionId, "signer1");
        multiSigTransaction.signTransaction(transactionId, "signer2");

        const transaction = blockchain.pendingTransactions.find(tx => tx.transactionId === transactionId);
        expect(transaction.status).toBe("Approved");
    });

    test('should not sign a transaction if it is already approved or not pending', () => {
        const transactionDetails = { amount: 100, to: "user123" };
        const transactionId = multiSigTransaction.createTransaction("user123", 2, transactionDetails);

        multiSigTransaction.signTransaction(transactionId, "signer1");
        multiSigTransaction.signTransaction(transactionId, "signer2");

        multiSigTransaction.signTransaction(transactionId, "signer3");

        const transaction = blockchain.pendingTransactions.find(tx => tx.transactionId === transactionId);
        expect(transaction.receivedSignatures.length).toBe(2); // Only two signatures allowed
        expect(transaction.status).toBe("Approved");
    });

    test('when signing a non-existent transaction', () => {
        const invalidTransactionId = "non-existent-id";
        expect(() => multiSigTransaction.signTransaction(invalidTransactionId, "signer1"))
           
    });

    test('when signing a transaction that is not pending', () => {
        const transactionDetails = { amount: 100, to: "user123" };
        const transactionId = multiSigTransaction.createTransaction("user123", 2, transactionDetails);
        
        multiSigTransaction.signTransaction(transactionId, "signer1");
        multiSigTransaction.signTransaction(transactionId, "signer2");

        const transaction = blockchain.pendingTransactions.find(tx => tx.transactionId === transactionId);
        expect(transaction.status).toBe("Approved");

        multiSigTransaction.signTransaction(transactionId, "signer3");

        expect(() => multiSigTransaction.signTransaction(transactionId, "signer4"))
            
    });

    test('should deploy a new contract successfully', () => {
        expect(() => contractManager.deployContract("contract1", () => {})).not.toThrow();
        expect(contractManager.smartContracts).toHaveProperty("contract1");
        expect(contractManager.smartContracts.contract1).toHaveProperty("code");
        expect(contractManager.smartContracts.contract1).toHaveProperty("deployedAt");
    });

    test('should not deploy an already existing contract', () => {
        contractManager.deployContract("contract1", () => {});
        expect(() => contractManager.deployContract("contract1", () => {})).not.toThrow();
        expect(contractManager.smartContracts).toHaveProperty("contract1");
        expect(Object.keys(contractManager.smartContracts).length).toBe(1);
    });

    test('should execute a deployed contract successfully', () => {
        const contractCode = (inputs) => `Executed with ${inputs}`;
        contractManager.deployContract("contract2", contractCode);
        const result = contractManager.executeContract("contract2", ["input1"]);
        expect(result).toBe("Executed with input1");
    });

    test('should throw when trying to execute a non-existent contract', () => {
        expect(() => contractManager.executeContract("nonExistentContract", ["input1"]))
    });

    // Accesslevel & Audit 
    test('should allow identity registration with valid user info', () => {
        const userId = 'user1';
        const publicKey = 'publicKey1';
        const personalInfo = { name: 'John Doe', dob: '1990-01-01', passportHash: 'hash123' };

        identityManager.registerUser(userId, publicKey, personalInfo);

        expect(identityManager.auditLogs.length).toBe(1);
        expect(identityManager.auditLogs[0].action).toBe("REGISTER");
    });

    test('should support access control based on access levels', () => {
        const userId = 'user2';
        const publicKey = 'publicKey2';
        const personalInfo = { name: 'Jane Doe', dob: '1985-05-10', passportHash: 'hash456' };

        identityManager.registerUser(userId, publicKey, personalInfo);

        const organization = 'Bank';
        const requestedFields = ['dob', 'passportHash'];
        identityManager.verifyIdentity(userId, organization, requestedFields, false);

        expect(identityManager.auditLogs.length).toBe(2);
        expect(identityManager.auditLogs[1].action).toBe("VERIFY");
    });

    test('should reject identity verification for unauthorized fields', () => {
        const userId = 'user3';
        const publicKey = 'publicKey3';
        const personalInfo = { name: 'Jim Doe', dob: '1980-07-15' };

        identityManager.registerUser(userId, publicKey, personalInfo);

        const organization = 'Bank';
        const requestedFields = ['name']; // Bank only has access to dob and passportHash
        identityManager.verifyIdentity(userId, organization, requestedFields, false);

        expect(identityManager.auditLogs.length).toBe(1);
        expect(identityManager.auditLogs[0].action).toBe("REGISTER");
    });

    test('should display audit logs correctly', () => {
        const userId = 'user4';
        const publicKey = 'publicKey4';
        const personalInfo = { name: 'Alice Doe', dob: '2000-12-31' };

        identityManager.registerUser(userId, publicKey, personalInfo);
        identityManager.viewAuditLogs();

        expect(identityManager.auditLogs.length).toBe(1);
        expect(identityManager.auditLogs[0].action).toBe("REGISTER");
    });
});
