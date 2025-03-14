const crypto = require('crypto');

class Validator {
    constructor(id, stake, reputation, status = 'active') {
        if (!id || typeof id !== 'string') throw new Error('Invalid Validator id');
        if (typeof stake !== 'number' || stake < 0) throw new Error('Invalid Validator stake');
        if (typeof reputation !== 'number' || reputation < 0) throw new Error('Invalid Validator reputation');
        
        this.id = id;
        this.stake = stake;
        this.reputation = reputation;
        this.status = status;
    }

    penalize(penaltyAmount) {
        this.stake -= penaltyAmount;
        if (this.stake < 100) {
            this.status = 'inactive';
        }
    }
}
class GovernanceVote {
    constructor() {
        this.votes = { approve: 0, reject: 0 };
    }

    addVote(vote) {
        if (vote !== 'approve' && vote !== 'reject') throw new Error('Invalid vote');
        this.votes[vote]++;
    }

    getOutcome() {
        return this.votes.approve > this.votes.reject ? 'Proposal Approved' : 'Proposal Rejected';
    }
}
class Block {
    constructor(index, timestamp, transactions, previousHash) {
        if (typeof index !== 'number' || !timestamp || !transactions || !previousHash) {
            throw new Error('Invalid Block data');
        }

        this.index = index;
        this.timestamp = timestamp;
        this.transactions = transactions;
        this.previousHash = previousHash;
        this.hash = this.calculateHash();
    }

    calculateHash() {
        return crypto.createHash('sha256')
            .update(this.index + this.timestamp + JSON.stringify(this.transactions) + this.previousHash)
            .digest('hex');
    }
}
class Blockchain {
    constructor() {
        this.chain = [this.createGenesisBlock()];
        this.transactions = [];
        this.validators = {
            '0xvalidator1': new Validator('0xvalidator1', 1000, 10),
            '0xvalidator2': new Validator('0xvalidator2', 800, 8),
            '0xvalidator3': new Validator('0xvalidator3', 1200, 12)
        };
        this.blacklistedAddresses = new Set();
        this.pendingRewards = {};
        this.governanceVotes = {};
    }

    createGenesisBlock() {
        return new Block(0, Date.now(), [], "0".repeat(64));
    }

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

        return weightedValidators[0].id;
    }
    addTransaction(transaction) {
        if (!transaction.claimId || !transaction.status || !transaction.policyholderId || !transaction.claimAmount) {
            throw new Error("Invalid transaction data: missing required fields.");
        }
        if (transaction.claimAmount && typeof transaction.claimAmount === 'string') {
            transaction.claimAmount = parseFloat(transaction.claimAmount.replace(' USD', ''));
        }
    
        if (isNaN(transaction.claimAmount)) {
            throw new Error("Invalid claimAmount value.");
        }
        if (this.blacklistedAddresses.has(transaction.policyholderId)) {
            throw new Error("Blacklisted policyholder cannot submit transactions");
        }
        transaction.validator = this.selectValidator();
        this.transactions.push(transaction);
    }
    

    mineBlock() {
        const previousBlock = this.chain[this.chain.length - 1];
        const newBlock = new Block(this.chain.length, Date.now(), this.transactions, previousBlock.hash);
        this.chain.push(newBlock);
        this.transactions = [];
    }

    rewardValidator(validatorId, amount) {
        if (!this.pendingRewards[validatorId]) {
            this.pendingRewards[validatorId] = 0;
        }
        this.pendingRewards[validatorId] += amount;
    }

    distributeRewards() {
        for (let validatorId in this.pendingRewards) {
            console.log(`Rewarding ${validatorId} with ${this.pendingRewards[validatorId]} USD`);
        }
        this.pendingRewards = {};
    }

    penalizeValidator(validatorId, penaltyAmount) {
        const validator = this.validators[validatorId];
        if (validator) {
            validator.penalize(penaltyAmount);
            console.log(`Validator ${validatorId} penalized ${penaltyAmount} USD`);
            if (validator.status === 'inactive') {
                console.log(`Validator ${validatorId} marked as inactive due to low stake`);
            }
        }
    }

    voteOnProposal(validatorId, proposalId, vote) {
        if (!this.governanceVotes[proposalId]) {
            this.governanceVotes[proposalId] = new GovernanceVote();
        }

        const validator = this.validators[validatorId];
        if (validator && validator.status === 'active') {
            this.governanceVotes[proposalId].addVote(vote);
        }
    }

    getGovernanceVoteOutcome(proposalId) {
        const votes = this.governanceVotes[proposalId];
        if (votes) {
            return votes.getOutcome();
        }
        return 'No votes found';
    }
}
class Oracle {
    constructor(id, reputation) {
        if (!id || typeof id !== 'string') throw new Error('Invalid Oracle id');
        if (typeof reputation !== 'number' || reputation < 0) throw new Error('Invalid Oracle reputation');
        
        this.id = id;
        this.reputation = reputation;
    }
}

class Policyholder {
    constructor(id, balance, reputation) {
        if (!id || typeof id !== 'string') throw new Error('Invalid Policyholder id');
        if (typeof balance !== 'number' || balance < 0) throw new Error('Invalid Policyholder balance');
        if (typeof reputation !== 'number' || reputation < 0) throw new Error('Invalid Policyholder reputation');
        
        this.id = id;
        this.balance = balance;
        this.reputation = reputation;
    }
}
class Claim {
    constructor(claimId, policyholderId, claimAmount, eventDetails, insurancePolicy, expirationDate, signature) {
        if (!claimId || !policyholderId || !claimAmount || !eventDetails || !insurancePolicy) {
            throw new Error('Invalid Claim data');
        }

        this.claimId = claimId;
        this.policyholderId = policyholderId;
        this.claimAmount = claimAmount;
        this.eventDetails = eventDetails;
        this.insurancePolicy = insurancePolicy;
        this.verificationOracles = []; 
        this.status = 'Pending';
        this.expirationDate = expirationDate;
        this.signature = signature;
        this.auditTrail = [{ timestamp: Math.floor(Date.now() / 1000), status: 'Claim Submitted', amount: claimAmount }];
    }
}


class InsuranceClaimSystem {
    constructor(blockchain) {
        this.blockchain = blockchain;
        this.claims = [];
        this.oracles = {
            '0xoracle123': new Oracle('0xoracle123', 10),
            '0xoracle456': new Oracle('0xoracle456', 12),
            '0xoracle789': new Oracle('0xoracle789', 8)
        };
        this.policyholders = {
            "0xabc123": new Policyholder("0xabc123", 10000, 9)
        };
    }

    submitClaim(claimRequest, insurancePolicy) {
        if (this.policyholders[claimRequest.policyholderId].balance < 50) {
            throw new Error("Insufficient balance to submit claim (min gas fee: 50 USD)");
        }
    
        const claimId = crypto.randomBytes(16).toString('hex');
        const timestamp = Math.floor(Date.now() / 1000);
        const expirationDate = timestamp + 30 * 24 * 60 * 60; 
        const signature = crypto.createHash('sha256').update(JSON.stringify(claimRequest)).digest('hex');
    
        const claim = new Claim(claimId, claimRequest.policyholderId, claimRequest.claimAmount, claimRequest.eventDetails, insurancePolicy, expirationDate, signature);
        this.claims.push(claim);
    
        const transaction = {
            claimId: claim.claimId,
            status: claim.status,
            policyholderId: claim.policyholderId,
            claimAmount: claim.claimAmount.replace(' USD', '') 
        };
        
        try {
            this.blockchain.addTransaction(transaction);
        } catch (error) {
            throw new Error(`Invalid transaction data: ${error.message}`);
        }
    
        return claim;
    }
   
    validateAndApproveClaim(claimId) {
    const claim = this.claims.find(c => c.claimId === claimId);
    if (!claim) return { error: 'Claim not found' };

    const oracleVotes = Object.keys(this.oracles).map(oracle => ({
        oracle,
        vote: Math.random() < 0.7 ? 'approve' : 'reject',
        reputation: this.oracles[oracle].reputation
    }));

    claim.verificationOracles = oracleVotes;  

    const approvedVotes = oracleVotes.filter(v => v.vote === 'approve').reduce((sum, o) => sum + o.reputation, 0);
    const rejectedVotes = oracleVotes.filter(v => v.vote === 'reject').reduce((sum, o) => sum + o.reputation, 0);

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

        this.blockchain.rewardValidator(claim.verificationOracles[0].oracle, payoutAmount * 0.1);

        return { claimStatus: 'Approved', payoutAmount: `${payoutAmount} USD`, transactionHash };
    }

    fraudDetection() {
        this.claims.forEach(claim => {
            if (claim.verificationOracles.filter(o => o.vote === 'reject').length > 2) {
                this.blockchain.blacklistedAddresses.add(claim.policyholderId);
                console.log(`Policyholder ${claim.policyholderId} blacklisted due to suspicious claims`);
            }
        });
    }
}

module.exports = { Block, Validator, GovernanceVote, InsuranceClaimSystem, Claim, Policyholder, Oracle, Blockchain };

// // Main Execution
// const blockchain = new Blockchain();
// const insuranceSystem = new InsuranceClaimSystem(blockchain);

// const claimRequest = {
//     policyholderId: "0xabc123",
//     claimAmount: "5000 USD",
//     eventDetails: { eventType: "Car Accident", eventDate: "2025-01-01", damageReport: "vehicle_damages.jpg" }
// };

// const insurancePolicy = { policyId: "policy123", coverageAmount: "10000 USD", claimLimit: "5000 USD" };

// // Step 1: Submit claim
// let submittedClaim;
// try {
//     submittedClaim = insuranceSystem.submitClaim(claimRequest, insurancePolicy);
//     console.log("Claim Submitted:", submittedClaim);
// } catch (error) {
//     console.error("Error during claim submission:", error.message);
// }



// // Step 3: Fraud Detection
// try {
//     insuranceSystem.fraudDetection();
// } catch (error) {
//     console.error("Error during fraud detection:", error.message);
// }

// // Step 4: Mine transactions
// try {
//     blockchain.mineBlock();
//     blockchain.distributeRewards();
//     console.log("Blockchain:", JSON.stringify(blockchain.chain, null, 2));
// } catch (error) {
//     console.error("Error during blockchain mining and reward distribution:", error.message);
// }
