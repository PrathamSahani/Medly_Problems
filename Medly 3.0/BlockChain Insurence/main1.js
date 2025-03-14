const crypto = require('crypto');

// Blockchain class with enhanced features
class Blockchain {
    constructor() {
        this.chain = [];
        this.transactions = [];
        this.validators = {
            '0xvalidator1': { stake: 1000, reputation: 10, status: 'active' },
            '0xvalidator2': { stake: 800, reputation: 8, status: 'active' },
            '0xvalidator3': { stake: 1200, reputation: 12, status: 'active' }
        };
        this.blacklistedAddresses = new Set();
        this.pendingRewards = {};
        this.governanceVotes = {};
        this.createGenesisBlock();
    }

    // Create Genesis Block
    createGenesisBlock() {
        const genesisBlock = {
            index: 0,
            timestamp: Date.now(),
            transactions: [],
            previousHash: "0".repeat(64),
            hash: this.calculateBlockHash(0, Date.now(), [], "0".repeat(64)),
        };
        this.chain.push(genesisBlock);
    }

    // Select a Validator based on staking and reputation
    selectValidator() {
        const totalStake = Object.values(this.validators).reduce((sum, v) => sum + v.stake, 0);
        const weightedValidators = Object.entries(this.validators).map(([id, data]) => ({
            id,
            weight: (data.stake * data.reputation) / totalStake
        }));

        let random = Math.random();
        for (let v of weightedValidators) {
            if (random < v.weight) return v.id;
            random -= v.weight;
        }

        return weightedValidators[0].id; // Default to highest weighted validator
    }

    // Add Transaction to the Blockchain
    addTransaction(transaction) {
        if (this.blacklistedAddresses.has(transaction.policyholderId)) {
            throw new Error("Blacklisted policyholder cannot submit transactions");
        }
        transaction.validator = this.selectValidator();
        this.transactions.push(transaction);
    }

    // Mine a Block with transactions and add it to the chain
    mineBlock() {
        const previousBlock = this.chain[this.chain.length - 1];
        const newBlock = {
            index: this.chain.length,
            timestamp: Date.now(),
            transactions: this.transactions,
            previousHash: previousBlock.hash,
            hash: this.calculateBlockHash(this.chain.length, Date.now(), this.transactions, previousBlock.hash),
        };

        this.chain.push(newBlock);
        this.transactions = [];
    }

    // Calculate Block Hash using SHA256
    calculateBlockHash(index, timestamp, transactions, previousHash) {
        return crypto.createHash('sha256')
            .update(index + timestamp + JSON.stringify(transactions) + previousHash)
            .digest('hex');
    }

    // Reward Validators
    rewardValidator(validatorId, amount) {
        if (!this.pendingRewards[validatorId]) {
            this.pendingRewards[validatorId] = 0;
        }
        this.pendingRewards[validatorId] += amount;
    }

    // Distribute rewards to validators after a block is mined
    distributeRewards() {
        for (let validatorId in this.pendingRewards) {
            console.log(`Rewarding ${validatorId} with ${this.pendingRewards[validatorId]} USD`);
            // In a real system, we'd update the validator's balance here
        }
        this.pendingRewards = {}; // Reset pending rewards after distribution
    }

    // Penalize Malicious Validator
    penalizeValidator(validatorId, penaltyAmount) {
        const validator = this.validators[validatorId];
        if (validator) {
            validator.stake -= penaltyAmount;
            console.log(`Validator ${validatorId} penalized ${penaltyAmount} USD`);
            if (validator.stake < 100) {
                validator.status = 'inactive';
                console.log(`Validator ${validatorId} marked as inactive due to low stake`);
            }
        }
    }

    // Governance voting system
    voteOnProposal(validatorId, proposalId, vote) {
        if (!this.governanceVotes[proposalId]) {
            this.governanceVotes[proposalId] = { approve: 0, reject: 0 };
        }

        const validator = this.validators[validatorId];
        if (validator && validator.status === 'active') {
            this.governanceVotes[proposalId][vote]++;
        }
    }

    // Check the outcome of a governance vote
    getGovernanceVoteOutcome(proposalId) {
        const votes = this.governanceVotes[proposalId];
        if (votes) {
            return votes.approve > votes.reject ? 'Proposal Approved' : 'Proposal Rejected';
        }
        return 'No votes found';
    }
}

// Insurance Claim System with fraud detection and oracle-based validation
class InsuranceClaimSystem {
    constructor(blockchain) {
        this.blockchain = blockchain;
        this.claims = [];
        this.claimHistory = {};
        this.oracles = {
            '0xoracle123': { reputation: 10 },
            '0xoracle456': { reputation: 12 },
            '0xoracle789': { reputation: 8 }
        };
        this.policyholders = {
            "0xabc123": { balance: 10000, reputation: 9 }
        };
    }

    // Submit an Insurance Claim with fraud detection and validation
    submitClaim(claimRequest, insurancePolicy) {
        if (this.policyholders[claimRequest.policyholderId].balance < 50) {
            throw new Error("Insufficient balance to submit claim (min gas fee: 50 USD)");
        }

        const claimId = crypto.randomBytes(16).toString('hex');
        const timestamp = Math.floor(Date.now() / 1000);
        const expirationDate = timestamp + 30 * 24 * 60 * 60;
        const signature = crypto.createHash('sha256').update(JSON.stringify(claimRequest)).digest('hex');

        const claim = {
            claimId,
            policyholderId: claimRequest.policyholderId,
            claimAmount: claimRequest.claimAmount,
            eventDetails: claimRequest.eventDetails,
            insurancePolicy,
            verificationOracles: {},
            status: 'Pending',
            expirationDate,
            signature,
            auditTrail: [{ timestamp, status: 'Claim Submitted', amount: claimRequest.claimAmount }]
        };

        this.claims.push(claim);
        this.blockchain.addTransaction({ claimId, status: claim.status, amount: claimRequest.claimAmount });

        return claim;
    }

    // Validate and approve claim with oracle voting system
    validateAndApproveClaim(claimId) {
        const claim = this.claims.find(c => c.claimId === claimId);
        if (!claim) return { error: 'Claim not found' };

        const oracleVotes = Object.keys(this.oracles).map(oracle => ({
            oracle,
            vote: Math.random() < 0.7 ? 'approve' : 'reject',
            reputation: this.oracles[oracle].reputation
        }));

        const approvedVotes = oracleVotes.filter(v => v.vote === 'approve').reduce((sum, o) => sum + o.reputation, 0);
        const rejectedVotes = oracleVotes.filter(v => v.vote === 'reject').reduce((sum, o) => sum + o.reputation, 0);

        claim.verificationOracles = oracleVotes;

        if (approvedVotes > rejectedVotes) {
            claim.status = 'Approved';
            this.blockchain.addTransaction({ claimId, status: claim.status, amount: claim.claimAmount });
            return this.processPayout(claim);
        } else {
            claim.status = 'Rejected';
            this.blockchain.addTransaction({ claimId, status: claim.status, amount: claim.claimAmount });
            return { claimStatus: 'Rejected', payoutAmount: '0 USD', auditTrail: claim.auditTrail };
        }
    }

    // Process Payout for the Approved Claim
    processPayout(claim) {
        const feePercentage = 0.05;
        const payoutAmount = parseFloat(claim.claimAmount.replace(' USD', '')) * (1 - feePercentage);

        if (this.policyholders[claim.policyholderId].balance < payoutAmount) {
            claim.status = 'Payout Failed';
            return { claimStatus: 'Payout Failed', payoutAmount: '0 USD' };
        }

        this.policyholders[claim.policyholderId].balance -= payoutAmount;
        const transactionHash = '0x' + crypto.randomBytes(32).toString('hex');

        claim.auditTrail.push({ timestamp: Math.floor(Date.now() / 1000), status: 'Payout Processed', amount: payoutAmount });

        this.blockchain.rewardValidator(claim.verificationOracles[0].oracle, payoutAmount * 0.1); // Reward validator

        return { claimStatus: 'Approved', payoutAmount: `${payoutAmount} USD`, transactionHash };
    }

    // Fraud Detection using oracle votes
    fraudDetection() {
        this.claims.forEach(claim => {
            if (claim.verificationOracles.filter(o => o.vote === 'reject').length > 2) {
                this.blockchain.blacklistedAddresses.add(claim.policyholderId);
                console.log(`Policyholder ${claim.policyholderId} blacklisted due to suspicious claims`);
            }
        });
    }
}

// Main Execution
const blockchain = new Blockchain();
const insuranceSystem = new InsuranceClaimSystem(blockchain);

const claimRequest = {
    policyholderId: "0xabc123",
    claimAmount: "5000 USD",
    eventDetails: { eventType: "Car Accident", eventDate: "2025-01-01", damageReport: "vehicle_damages.jpg" }
};

const insurancePolicy = { policyId: "policy123", coverageAmount: "10000 USD", claimLimit: "5000 USD" };

// Step 1: Submit claim
const submittedClaim = insuranceSystem.submitClaim(claimRequest, insurancePolicy);
console.log("Claim Submitted:", submittedClaim);

// Step 2: Validate and approve claim
const claimResult = insuranceSystem.validateAndApproveClaim(submittedClaim.claimId);
console.log("Claim Result:", JSON.stringify(claimResult, null, 2));

// Step 3: Fraud Detection
insuranceSystem.fraudDetection();

// Step 4: Mine transactions
blockchain.mineBlock();
blockchain.distributeRewards();
console.log("Blockchain:", JSON.stringify(blockchain.chain, null, 2));
