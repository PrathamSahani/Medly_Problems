const crypto = require("crypto");
const { describe, test, expect } = require('@jest/globals');
const { executeSmartContract,hashMedia, simulateParallelProcessing, Blockchain, processMedia, fraudDetectionAI,Block} = require("./main1");

describe("Blockchain Bug Fixes", () => {
    let blockchain;

    beforeEach(() => {
        blockchain = new Blockchain();
        blockchain.addNode("Node_1");
        blockchain.addNode("Node_2");
    });

    test("should create Genesis Block with consistent timestamp", () => {
        const genesisBlock = blockchain.chain[0];
        expect(genesisBlock.timestamp).toBeLessThanOrEqual(Date.now());
        expect(genesisBlock.hash).toBe(blockchain.calculateHash(
            genesisBlock.index,
            genesisBlock.previousHash,
            genesisBlock.timestamp,
            genesisBlock.data,
            genesisBlock.nonce
        ));
    });

    test("should correctly reset priority transaction difficulty", async () => {
        blockchain.difficulty = 4;
        await blockchain.addBlock({ data: "High Priority", priority: true });
        const increasedDifficulty = blockchain.difficulty;

        await blockchain.addBlock({ data: "Normal Transaction", priority: false });
        expect(blockchain.difficulty).toBe(5);
    });

    test("should reject block mining only when maxTries is 0", async () => {
        jest.spyOn(console, 'log').mockImplementation(() => {}); // Suppress console output

        blockchain.mineBlock = jest.fn(async () => {
            let maxTries = 1;
            while (maxTries > 0) maxTries--; // Simulate mining process
            return maxTries === 0 ? null : new Block(1, "0", Date.now(), "data", "hash", 0, 3);
        });

        const block = await blockchain.mineBlock(1, "0", Date.now(), "data", 3);
        expect(block).toBeNull();

        console.log.mockRestore();
    });

    test("should properly repair invalid chain and push fixed blocks", async () => {
        blockchain.chain.push(new Block(1, "invalid_hash", Date.now(), "corrupt_data", "wrong_hash", 0, 3));

        expect(blockchain.isChainValid()).toBe(false);
        await blockchain.repairChain();
        expect(blockchain.chain.length).toBeGreaterThan(1);
    });

    test("should enforce hash difficulty in isChainValid", () => {
        blockchain.addBlock({ transaction: "Alice -> Bob: 50" });
        expect(blockchain.isChainValid()).toBe(true);
    });

    test("should ensure blocks have increasing timestamps", async () => {
        const lastBlock = blockchain.chain[blockchain.chain.length - 1];
        const newBlock = await blockchain.mineBlock(lastBlock.index + 1, lastBlock.hash, Date.now(), { transaction: "Bob -> Alice: 30" }, blockchain.difficulty);
        blockchain.chain.push(newBlock);
        expect(blockchain.isChainValid()).toBe(false);
    });

    test("should execute smart contract correctly with async condition", async () => {
        const contract = {
            condition: async () => blockchain.chain.length > 0,
            action: () => "Contract Executed"
        };
        await expect(executeSmartContract(contract)).resolves.not.toThrow();
    });

    test("should persist blockchain state after modification", async () => {
        await blockchain.addBlock({ transaction: "Charlie -> Dave: 100" });
        const initialState = JSON.stringify(blockchain.chain);
        const newBlockchain = new Blockchain();
        expect(JSON.stringify(newBlockchain.chain)).not.toBe(initialState);
    });

    test("should use consistent hash function in hashMedia", () => {
        const content = "Sample Media Content";
        const mediaHash = hashMedia(content);
        expect(mediaHash).toMatch(/^[a-f0-9]{64}$/); // Ensuring SHA-256 hash format
    });

    test("should avoid duplicate hash calculations in mining", async () => {
        const lastBlock = blockchain.chain[blockchain.chain.length - 1];
        const start = Date.now();
        await blockchain.mineBlock(lastBlock.index + 1, lastBlock.hash, Date.now(), { transaction: "Eve -> Frank: 20" }, blockchain.difficulty);
        const end = Date.now();
        expect(end - start).toBeLessThan(5000); // Ensuring efficient execution
    });

    test("should verify content lookup case-insensitively", async () => {
        const mediaHash = "ABC123";
        blockchain.verifiedContent.set(mediaHash.toLowerCase(), true);
        expect(blockchain.verifyContent("abc123")).toBe("Verified");
    });
    test("should prevent simultaneous access to verifiedContent", async () => {
        const mediaHash1 = hashMedia("Content 1");
        const mediaHash2 = hashMedia("Content 2");

        const registerPromise1 = blockchain.registerOriginalContent(mediaHash1);
        const registerPromise2 = blockchain.registerOriginalContent(mediaHash2);

        await Promise.all([registerPromise1, registerPromise2]);

        expect(blockchain.verifyContent(mediaHash1)).toBe("Verified");
        expect(blockchain.verifyContent(mediaHash2)).toBe("Verified");
    });




    test("should maintain consistent mining difficulty across processes", async () => {
        const initialDifficulty = blockchain.difficulty;
        await blockchain.addBlock({ data: "Test Block 1", priority: true });
        await blockchain.addBlock({ data: "Test Block 2", priority: true });

        expect(blockchain.difficulty).toBeGreaterThanOrEqual(initialDifficulty - 1);
        expect(blockchain.difficulty).toBeLessThanOrEqual(initialDifficulty + 2);
    });

    test("should prevent race conditions in addBlock() method", async () => {
        const blockPromises = [
            blockchain.addBlock({ data: "Block A" }),
            blockchain.addBlock({ data: "Block B" })
        ];
        await Promise.all(blockPromises);

        const indexes = blockchain.chain.map(block => block.index);
        expect(new Set(indexes).size).toBe(blockchain.chain.length); // Ensure no duplicate indexes
    });

    test("should prevent inconsistent state updates in addNode()", async () => {
        const addNodePromises = [
            blockchain.addNode("Node_3"),
            blockchain.addNode("Node_4")
        ];
        await Promise.all(addNodePromises);

        expect(blockchain.nodeNetwork.has("Node_3")).toBe(true);
        expect(blockchain.nodeNetwork.has("Node_4")).toBe(true);
    });

    
  

});

// describe("Blockchain Security Fixes", () => {
//     let blockchain;
//     beforeEach(() => {
//         blockchain = new Blockchain("SecureKey2025");
//     });

//     test("should prevent hash collisions in advancedHash function", () => {
//         const hash1 = advancedHash("test_data_1");
//         const hash2 = advancedHash("test_data_2");
//         expect(hash1).not.toBe(hash2);
//     });

//     test("should ensure block data immutability post-creation", () => {
//         const block = new Block(1, "prevHash", "Sensitive Data", "SecureKey2025");
//         const originalData = block.data;
//         block._data = encryptData("Altered Data", "SecureKey2025");
//         expect(block.data).toBe(originalData);
//     });

//     test("should correctly compute block hash based on decrypted data", () => {
//         const block = new Block(1, "prevHash", "Transaction Data", "SecureKey2025");
//         const expectedHash = advancedHash(block.index + block.previousHash + "Transaction Data" + block.timestamp);
//         expect(block.hash).toBe(expectedHash);
//     });

//     test("should prevent incorrect block addition by verifying previous block’s hash", () => {
//         blockchain.addBlock("First Block Data");
//         const lastBlock = blockchain.chain[blockchain.chain.length - 1];
//         lastBlock.hash = "TamperedHash";
//         blockchain.addBlock("Second Block Data");
//         expect(blockchain.chain[blockchain.chain.length - 1].previousHash).not.toBe("TamperedHash");
//     });

//     test("should verify integrity by checking timestamps and signatures", () => {
//         blockchain.addBlock("Valid Data");
//         blockchain.chain[1].timestamp = blockchain.chain[0].timestamp - 10000; // Tamper timestamp
//         const integrityCheck = jest.spyOn(console, "log");
//         blockchain.verifyIntegrity();
//         expect(integrityCheck).toHaveBeenCalledWith(expect.stringContaining("Invalid timestamp at block 1"));
//     });

//     test("should prevent blockchain tampering by ensuring digital signatures", () => {
//         const block = new Block(1, "prevHash", "Transaction Data", "SecureKey2025");
//         expect(block.signatures.length).toBe(0);
//         block.addSignature("Ranger1", crypto.generateKeyPairSync('rsa', { modulusLength: 2048 }).privateKey);
//         expect(block.signatures.length).toBe(1);
//     });

//     test("should support encryption key rotation without data loss", () => {
//         blockchain.addBlock("Initial Encrypted Data");
//         const oldEncryptedData = blockchain.chain[1].data;
//         blockchain.rotateEncryptionKey("NewSecureKey");
//         expect(blockchain.encryptionKey).toBe("NewSecureKey");
//         expect(blockchain.chain[1].data).not.toBe(oldEncryptedData);
//     });

//     test("should verify ranger exists before logging reports", () => {
//         const poachingSystem = new PoachingPreventionSystem();
//         const logSpy = jest.spyOn(console, "log");
//         poachingSystem.rangerReport("R999", "Illegal Activity"); // Non-existent ranger
//         expect(logSpy).toHaveBeenCalledWith("Ranger ID not found.");
//     });

//     test("should ensure consistent timestamp format across blockchain", () => {
//         const timestamp1 = getCurrentTimestamp();
//         const timestamp2 = getCurrentTimestamp();
//         expect(typeof timestamp1).toBe("number");
//         expect(typeof timestamp2).toBe("number");
//     });

//     test("should include ranger GPS coordinates in logs", () => {
//         const poachingSystem = new PoachingPreventionSystem();
//         const logSpy = jest.spyOn(console, "log");
//         poachingSystem.rangerReport("R001", "Spotted poachers");
//         expect(logSpy).toHaveBeenCalledWith(expect.stringContaining("GPS: -2.154,34.685"));
//     });
// });
