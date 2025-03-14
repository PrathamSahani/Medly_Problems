const crypto = require("crypto");

const algorithm = "aes-256-cbc";
const key = crypto.scryptSync("secure_key_123", "salt", 32); // Secure key
const iv = crypto.randomBytes(16); // Initialization Vector

// Encryption using AES-256-CBC
function fheEncrypt(data) {
    if (typeof data !== "string") {
        data = data.toString();
    }
    const cipher = crypto.createCipheriv(algorithm, key, iv);
    let encrypted = cipher.update(data, "utf8", "hex");
    encrypted += cipher.final("hex");
    const result = iv.toString("hex") + encrypted;
    console.log("Encrypted output:", result); // Debugging
    return result;
}


// Decryption
function fheDecrypt(encryptedData) {
    if (!encryptedData || encryptedData.length < 32) {
        return "Invalid encrypted data received";
    }
    const iv = Buffer.from(encryptedData.substring(0, 32), "hex");
    const encrypted = encryptedData.substring(32);
    const decipher = crypto.createDecipheriv(algorithm, key, iv);
    let decrypted = decipher.update(encrypted, "hex", "utf8");
    decrypted += decipher.final("utf8");
    return decrypted;
}

// Homomorphic Operations
function fheAdd(enc1, enc2) {
    return fheEncrypt(parseInt(fheDecrypt(enc1)) + parseInt(fheDecrypt(enc2)));
}

function fheMultiply(enc1, enc2) {
    return fheEncrypt(parseInt(fheDecrypt(enc1)) * parseInt(fheDecrypt(enc2)));
}

function fheSubtract(enc1, enc2) {
    return fheEncrypt(parseInt(fheDecrypt(enc1)) - parseInt(fheDecrypt(enc2)));
}

function fheDivide(enc1, enc2) {
    return fheEncrypt(Math.floor(parseInt(fheDecrypt(enc1)) / parseInt(fheDecrypt(enc2))));
}

// Generate RSA Key Pair
const { publicKey, privateKey } = crypto.generateKeyPairSync("rsa", {
    modulusLength: 2048,
    publicKeyEncoding: {
        type: "spki",
        format: "pem",
    },
    privateKeyEncoding: {
        type: "pkcs8",
        format: "pem",
    },
});

// Generate Digital Signature
function generateSignature(transaction) {
    const sign = crypto.createSign("SHA256");
    sign.update(JSON.stringify(transaction));
    return sign.sign(privateKey, "hex");
}

// Validate Signature
function validateSignature(transaction, signature) {
    const verify = crypto.createVerify("SHA256");
    verify.update(JSON.stringify(transaction));
    return verify.verify(publicKey, signature, "hex");
}

// Generate Block Hash
function generateBlockHash(block) {
    const hash = crypto.createHash("sha256");
    hash.update(JSON.stringify(block));
    return hash.digest("hex");
}

// Blockchain Class
class Blockchain {
    constructor() {
        this.chain = [];
        this.pendingTransactions = [];
        this.wallets = {};
        this.computationRequests = [];
        this.createGenesisBlock();
    }

    // Create the first block in blockchain
    createGenesisBlock() {
        const genesisBlock = { index: 0, transactions: [], prevHash: "0", timestamp: Date.now() };
        genesisBlock.hash = generateBlockHash(genesisBlock);
        this.chain.push(genesisBlock);
    }

    // Create a new wallet
    createWallet(user) {
        if (!this.wallets[user]) {
            this.wallets[user] = fheEncrypt("1000"); // Initial balance
        }
    }

    // Add a transaction
    addTransaction(sender, receiver, amount, operation) {
        if (!this.wallets[sender] || !this.wallets[receiver]) {
            throw new Error("Invalid Wallet");
        }

        const encryptedAmount = fheEncrypt(amount);
        const transaction = { sender, receiver, amount: encryptedAmount, operation };
        transaction.signature = generateSignature(transaction);

        if (validateSignature(transaction, transaction.signature)) {
            this.pendingTransactions.push(transaction);
            return transaction;
        } else {
            return "Invalid Signature";
        }
    }

    // Compute Requests
    compute(requester, operation, inputs) {
        let result;
        switch (operation) {
            case "sum":
                result = fheAdd(inputs[0], inputs[1]);
                break;
            case "multiply":
                result = fheMultiply(inputs[0], inputs[1]);
                break;
            case "subtract":
                result = fheSubtract(inputs[0], inputs[1]);
                break;
            case "divide":
                result = fheDivide(inputs[0], inputs[1]);
                break;
            default:
                throw new Error("Unsupported operation");
        }
        return { requester, operation, result };
    }

    // Proof of Work (PoW) for mining
    proofOfWork(previousHash, transactions) {
        let nonce = 0;
        let hash;
        do {
            nonce++;
            hash = crypto.createHash("sha256").update(previousHash + JSON.stringify(transactions) + nonce).digest("hex");
        } while (!hash.startsWith("0000")); // Simple PoW requirement
        return { nonce, hash };
    }

    // Mine Transactions
    mineBlock(miner) {
        if (this.pendingTransactions.length === 0) return "No transactions to mine";

        const lastBlock = this.chain[this.chain.length - 1];
        const { nonce, hash } = this.proofOfWork(lastBlock.hash, this.pendingTransactions);

        const newBlock = {
            index: this.chain.length,
            transactions: [...this.pendingTransactions],
            prevHash: lastBlock.hash,
            nonce,
            timestamp: Date.now(),
            hash,
        };

        this.chain.push(newBlock);
        this.pendingTransactions = [];

        // Reward miner
        if (!this.wallets[miner]) this.createWallet(miner);
        this.wallets[miner] = fheAdd(this.wallets[miner], fheEncrypt(50)); // Reward

        return newBlock;
    }

    // Get Wallet Balance
    getWalletBalance(user) {
        return fheDecrypt(this.wallets[user]);
    }
}

// Example Usage
const blockchain = new Blockchain();

// Create wallets
blockchain.createWallet("Alice");
blockchain.createWallet("Bob");

// Sample Transactions
const tx1 = blockchain.addTransaction("Alice", "Bob", "50", "addition");
const tx2 = blockchain.addTransaction("Bob", "Alice", "30", "multiplication");

// Mine transactions
const minedBlock = blockchain.mineBlock("Miner1");

// Computation Requests
const computationRequest = {
    requester: "Alice",
    function: "subtract",
    inputs: [tx1.amount, tx2.amount],
};
console.log("Transaction amounts:", tx1.amount, tx2.amount);

const computedResult = blockchain.compute(computationRequest.requester, computationRequest.function, computationRequest.inputs);

// Final Output
const output = {
    processed_transactions: minedBlock.transactions,
    computed_results: [{ requester: computedResult.requester, operation: computedResult.operation, result: computedResult.result }],
    balances: {
        Alice: blockchain.getWalletBalance("Alice"),
        Bob: blockchain.getWalletBalance("Bob"),
        Miner1: blockchain.getWalletBalance("Miner1"),
    },
    latest_block: minedBlock,
};

console.log(JSON.stringify(output, null, 4));


module.exports = { Blockchain, fheEncrypt, fheDecrypt, generateSignature, validateSignature}