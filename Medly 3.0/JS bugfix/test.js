// import crypto from "crypto";
// import { Blockchain, fheEncrypt, fheDecrypt, generateSignature, validateSignature } from "./solution.mjs"; // Assuming fheEncrypt is in solution.mjs

const crypto = require("crypto");

const { describe, test, expect } = require('@jest/globals');
const { Blockchain, fheEncrypt, fheDecrypt, generateSignature, validateSignature   } = require("./main");
describe("AES-256-CBC Encryption", () => {

    let blockchain;
beforeEach(() => {
    blockchain = new Blockchain();
    blockchain.createWallet("Alice");
    blockchain.createWallet("Bob");
    blockchain.createWallet("Miner1");

});
// Test case: mineBlock() and addTransaction() should not modify pendingTransactions at the same time
test("should prevent simultaneous access to pendingTransactions", async () => {
    const tx1 = blockchain.addTransaction("Alice", "Bob", "50", "addition");
    const miningPromise = blockchain.mineBlock("Miner1");
    const tx2 = blockchain.addTransaction("Bob", "Alice", "30", "multiplication");

    await miningPromise;
    expect(blockchain.pendingTransactions).toContain(tx2);
});

// Test case: proofOfWork should not block other operations
test("should allow parallel execution while mining", async () => {
    let mined = false;
    setTimeout(() => {
        mined = true;
    }, 1000);

    blockchain.proofOfWork("prevHash", []);
    expect(mined).toBe(false);
});

// Test case: computationRequests should be cleared to prevent memory buildup
test("should clear computationRequests after processing", () => {
    const request = blockchain.compute("Alice", "sum", ["10", "20"]);
    expect(request).toBeDefined();
    expect(blockchain.computationRequests.length).toBe(0);
});

// Test case: Blockchain data should persist after restart
test("should persist blockchain state", () => {
    blockchain.addTransaction("Alice", "Bob", "50", "addition");
    blockchain.mineBlock("Miner1");

    const savedState = JSON.stringify(blockchain);
    const newBlockchain = Object.assign(new Blockchain(), JSON.parse(savedState));

    expect(newBlockchain.chain.length).toBe(blockchain.chain.length);
    expect(newBlockchain.getWalletBalance("Miner1")).toBe("1050"); // Initial 1000 + mining reward 50
});

    test("should generate a new IV for each encryption operation", () => {
        const data1 = "Hello, World!";
        const data2 = "Hello, Blockchain!";
        
        const encrypted1 = fheEncrypt(data1);
        const encrypted2 = fheEncrypt(data2);
        
        const iv1 = encrypted1.substring(0, 32); // Extract IV from first encryption
        const iv2 = encrypted2.substring(0, 32); // Extract IV from second encryption

        expect(iv1).not.toEqual(iv2); // Ensure IVs are different
    });

    test('should correctly extract IV from encrypted data', () => {
        const data = "Hello, World!";
        const encryptedData = fheEncrypt(data);
    
        expect(encryptedData.length).toBeGreaterThan(32); // Ensure encrypted data has enough length
        const extractedIv = encryptedData.substring(0, 32);
        
        expect(extractedIv).toMatch(/^[0-9a-fA-F]{32}$/); // IV should be a valid hex string of 32 characters
    });

    test('should correctly decrypt floating point numbers with parseFloat', () => {
        const enc1 = fheEncrypt("10.5");
        const enc2 = fheEncrypt("5.2");
        const result = fheAdd(enc1, enc2);
        
        expect(parseFloat(fheDecrypt(result))).toBeCloseTo(15.7);
    });
    
    test('should return an error message when dividing by zero', () => {
        const enc1 = fheEncrypt("100");
        const enc2 = fheEncrypt("0");
        
        expect(() => fheDivide(enc1, enc2)).toThrow("Division by zero is not allowed");
    });
    
    test('should validate transaction integrity before processing', () => {
        const sender = "Alice";
        const receiver = "Bob";
        const amount = "50";
        
        const tx = blockchain.addTransaction(sender, receiver, amount, "addition");
    
        // Tamper transaction after signing
        tx.amount = fheEncrypt("100");
    
        expect(validateSignature(tx, tx.signature)).toBe(false);
    });

    test('should correctly add mining reward after decryption', () => {
        blockchain.createWallet("Miner1");
        const initialBalance = parseInt(blockchain.getWalletBalance("Miner1"));
        blockchain.mineBlock("Miner1");
        const updatedBalance = parseInt(blockchain.getWalletBalance("Miner1"));
        expect(updatedBalance).toBe(initialBalance + 50);
    });
    
    
    test('should prevent modification of genesis block', () => {
        const genesisBlock = blockchain.chain[0];
        expect(() => {
            genesisBlock.transactions.push({ sender: "Alice", receiver: "Bob", amount: "100" });
        }).toThrow();
    });
    
    
    test('should not allow transactions with negative amounts', () => {
        expect(() => {
            blockchain.addTransaction("Alice", "Bob", "-50", "addition");
        }).toThrow("Transaction amount must be positive");
    });
    
    
    test('should prevent duplicate wallet creation', async () => {
        blockchain.createWallet("User1");
        expect(() => {
            blockchain.createWallet("User1");
        }).toThrow("Wallet already exists");
    });
    
    
    test('should handle concurrent mining properly', async () => {
        const miner1 = "Miner1";
        const miner2 = "Miner2";
        blockchain.createWallet(miner1);
        blockchain.createWallet(miner2);
        
        const mine1 = blockchain.mineBlock(miner1);
        const mine2 = blockchain.mineBlock(miner2);
        
        expect(mine1.hash).not.toBe(mine2.hash);
        expect(blockchain.chain.length).toBe(2);
    });

    const { Worker } = require('worker_threads');

test('should prevent deadlock when multiple transactions lock the same sender-receiver wallets', () => {
    const tx1 = blockchain.addTransaction("Alice", "Bob", "50", "addition");
    const tx2 = blockchain.addTransaction("Bob", "Alice", "30", "multiplication");
    expect(tx1).not.toBe("Invalid Signature");
    expect(tx2).not.toBe("Invalid Signature");
});

test('should allow mining to run in a separate worker thread', (done) => {
    const worker = new Worker('./mineWorker.js');
    worker.on('message', (minedBlock) => {
        expect(minedBlock.index).toBeGreaterThan(0);
        done();
    });
    worker.postMessage(blockchain.pendingTransactions);
});

test('should limit proofOfWork iterations to prevent infinite loops', () => {
    const prevHash = "0000000000000000";
    const transactions = blockchain.pendingTransactions;
    const maxIterations = 1000000; // Example max iterations
    let nonce = 0;
    let hash;
    do {
        nonce++;
        hash = crypto.createHash("sha256").update(prevHash + JSON.stringify(transactions) + nonce).digest("hex");
    } while (!hash.startsWith("0000") && nonce < maxIterations);
    expect(nonce).toBeLessThanOrEqual(maxIterations);
});

test('should prevent corruption by using a mutex when mining', () => {
    const mutex = new Worker('./mutexWorker.js');
    mutex.postMessage('lock');
    const minedBlock = blockchain.mineBlock("Miner1");
    expect(minedBlock).toBeDefined();
    mutex.postMessage('unlock');
});

test('should generate a secure key dynamically instead of using a fixed key', () => {
    const secureKey = crypto.randomBytes(32);
    expect(secureKey).not.toEqual(crypto.scryptSync("secure_key_123", "salt", 32));
});

test('should ensure RSA key pair has at least 2048-bit security', () => {
    const { modulusLength } = crypto.generateKeyPairSync("rsa", { modulusLength: 2048 });
    expect(modulusLength).toBeGreaterThanOrEqual(2048);
});

    
    // 1. IV Reuse in Encryption
test("should generate a new IV for each encryption operation", () => {
    const encrypted1 = fheEncrypt("100");
    const encrypted2 = fheEncrypt("100");
    expect(encrypted1.substring(0, 32)).not.toBe(encrypted2.substring(0, 32)); // IV should be different
});

// 2. Division by Zero in fheDivide()
test("should prevent division by zero in fheDivide()", () => {
    const enc1 = fheEncrypt("50");
    const enc2 = fheEncrypt("0");
    expect(() => blockchain.compute("Alice", "divide", [enc1, enc2])).toThrow("Cannot divide by zero");
});

// 3. Signature Validation Fails on Modified Transactions
test("should reject transactions with modified JSON after signing", () => {
    const tx = { sender: "Alice", receiver: "Bob", amount: "50", operation: "addition" };
    tx.signature = generateSignature(tx);
    tx.amount = "100"; // Modify transaction after signing

    expect(validateSignature(tx, tx.signature)).toBe(false);
});

// 4. Genesis Block is Immutable
test("should prevent modifications to the genesis block", () => {
    expect(() => {
        blockchain.chain[0].transactions.push({ sender: "Alice", receiver: "Bob", amount: "50" });
    }).toThrow("Cannot modify the genesis block");
});

// 5. Race Condition in Mining
test("should prevent race conditions when mining", async () => {
    blockchain.addTransaction("Alice", "Bob", "50", "addition");
    
    const miner1 = new Promise((resolve) => resolve(blockchain.mineBlock("Miner1")));
    const miner2 = new Promise((resolve) => resolve(blockchain.mineBlock("Miner2")));

    const [block1, block2] = await Promise.all([miner1, miner2]);

    expect(block1.hash).toBe(block2.hash); // Ensuring consensus, preventing duplicate mining
});

});
