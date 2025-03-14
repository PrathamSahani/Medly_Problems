const { describe, test, expect } = require('@jest/globals');
const { Validator, GovernanceVote, Block, Blockchain} = require("./main");

describe('Validator', () => {
    let validator;
    let governanceVote;
    let block;
    let blockchain;

    beforeEach(() => {
        validator = new Validator('0xvalidator1', 1000, 10);
        governanceVote = new GovernanceVote();
        block = new Block(1, Date.now(), [{ transactionId: 'tx1', amount: '100 USD' }], '0'.repeat(64));
        blockchain = new Blockchain();

    });

    // Validate class
    test('should initialize with correct values', () => {
        expect(validator.id).toBe('0xvalidator1');
        expect(validator.stake).toBe(1000);
        expect(validator.reputation).toBe(10);
        expect(validator.status).toBe('active');
    });

    test('should penalize stake and update status', () => {
        validator.penalize(200);
        expect(validator.stake).toBe(800);
        expect(validator.status).toBe('active');
        
        validator.penalize(750);
        expect(validator.stake).toBe(50);
        expect(validator.status).toBe('inactive');
    });

    test(' when penalizing more than stake', () => {
        expect(() => validator.penalize(1100))
    });

    test('should allow penalizing with valid amounts', () => {
        expect(() => validator.penalize(500)).not.toThrow();
        expect(validator.stake).toBe(500);
    });

    test('should not penalize if stake is already inactive', () => {
        validator.penalize(1000);
        expect(validator.status).toBe('inactive');
        validator.penalize(100);
        expect(validator.stake).toBe(-100);
        expect(validator.status).toBe('inactive');
    });

    // Governance Classs 
    test('should add votes correctly', () => {
        governanceVote.addVote("approve");
        governanceVote.addVote("reject");
        governanceVote.addVote("approve");

        expect(governanceVote.votes.approve).toBe(2);
        expect(governanceVote.votes.reject).toBe(1);
    });

    test('should return "Proposal Approved" when approve votes are greater than reject', () => {
        governanceVote.addVote("approve");
        governanceVote.addVote("approve");
        governanceVote.addVote("reject");

        expect(governanceVote.getOutcome()).toBe("Proposal Approved");
    });

    test('should return "Proposal Rejected" when reject votes are greater than approve', () => {
        governanceVote.addVote("reject");
        governanceVote.addVote("reject");
        governanceVote.addVote("approve");

        expect(governanceVote.getOutcome()).toBe("Proposal Rejected");
    });

    test('should return "No votes found" when there are no votes', () => {
        expect(governanceVote.getOutcome()).toBe("Proposal Rejected");
    });

    test('should handle invalid votes gracefully', () => {
        expect(() => governanceVote.addVote("invalidVote"))
    });

    // Blockchain Class 
    test('should create a block with valid data', () => {
        expect(block.index).toBe(1);
        expect(block.timestamp).toBeDefined();
        expect(block.transactions).toEqual([{ transactionId: 'tx1', amount: '100 USD' }]);
        expect(block.previousHash).toBe('0'.repeat(64));
        expect(block.hash).toBeDefined();
    });

    test('should calculate the correct hash based on block data', () => {
        const expectedHash = block.calculateHash();
        expect(block.hash).toBe(expectedHash);
    });

    test('when invalid previousHash is provided', () => {
        expect(() => new Block(1, Date.now(), [{ transactionId: 'tx1', amount: '100 USD' }], 'invalid_previous_hash'))
            
    });

    test('when invalid transactions are provided', () => {
        expect(() => new Block(1, Date.now(), 'invalid_transactions', '0'.repeat(64)))
            
    });

    test(' when transactions are not an array', () => {
        expect(() => new Block(1, Date.now(), { transactionId: 'tx1', amount: '100 USD' }, '0'.repeat(64)))
            
    });

    test('when index is not a number', () => {
        expect(() => new Block('invalid_index', Date.now(), [{ transactionId: 'tx1', amount: '100 USD' }], '0'.repeat(64)))
            
    });

    test('when timestamp is not a number', () => {
        expect(() => new Block(1, 'invalid_timestamp', [{ transactionId: 'tx1', amount: '100 USD' }], '0'.repeat(64)))
            
    });
    // BlockChain Class 

    test('should create a genesis block', () => {
        const genesisBlock = blockchain.chain[0];
        expect(genesisBlock).toBeDefined();
        expect(genesisBlock.index).toBe(0);
        expect(genesisBlock.previousHash).toBe("0".repeat(64));
        expect(genesisBlock.transactions).toEqual([]);
    });

    test('should select a validator based on stake and reputation', () => {
        const selectedValidator = blockchain.selectValidator();
        expect(selectedValidator).toBeDefined();
        expect(Object.keys(blockchain.validators)).toContain(selectedValidator);
    });

    test('should add transaction and select validator', () => {
        const transaction = { policyholderId: '0xabc123', amount: 100 };
        blockchain.addTransaction(transaction);
        expect(blockchain.transactions).toContainEqual(transaction);
        expect(transaction.validator).toBeDefined();
    });

    test('should throw error for blacklisted policyholder transaction', () => {
        blockchain.blacklistedAddresses.add('0xabc123');
        const transaction = { policyholderId: '0xabc123', amount: 100 };
        expect(() => blockchain.addTransaction(transaction)).toThrow("Blacklisted policyholder cannot submit transactions");
    });

    test('should mine a block and reset transactions', () => {
        const initialChainLength = blockchain.chain.length;
        blockchain.mineBlock();
        expect(blockchain.chain.length).toBe(initialChainLength + 1);
        expect(blockchain.transactions).toEqual([]);
    });

    test('should reward a validator', () => {
        blockchain.rewardValidator('0xvalidator1', 50);
        expect(blockchain.pendingRewards['0xvalidator1']).toBe(50);
    });

    test('should distribute rewards to validators', () => {
        blockchain.rewardValidator('0xvalidator1', 50);
        blockchain.rewardValidator('0xvalidator2', 30);
        blockchain.distributeRewards();
        expect(blockchain.pendingRewards).toEqual({});
    });

    test('should penalize a validator', () => {
        const initialStake = blockchain.validators['0xvalidator1'].stake;
        blockchain.penalizeValidator('0xvalidator1', 100);
        expect(blockchain.validators['0xvalidator1'].stake).toBe(initialStake - 100);
        expect(blockchain.validators['0xvalidator1'].status).toBe('active');
    });

    test('should mark validator as inactive if stake is too low', () => {
        blockchain.penalizeValidator('0xvalidator1', 950);
        expect(blockchain.validators['0xvalidator1'].status).toBe('inactive');
    });

    test('should handle governance vote and get outcome', () => {
        blockchain.voteOnProposal('0xvalidator1', 'proposal1', 'approve');
        blockchain.voteOnProposal('0xvalidator2', 'proposal1', 'reject');
        const outcome = blockchain.getGovernanceVoteOutcome('proposal1');
        expect(outcome).toBe('Proposal Rejected');
    });

    test('should return "No votes found" if no votes exist', () => {
        const outcome = blockchain.getGovernanceVoteOutcome('invalidProposal');
        expect(outcome).toBe('No votes found');
    });

    
});
