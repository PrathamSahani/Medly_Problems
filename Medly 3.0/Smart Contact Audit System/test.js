
const { describe, test, expect } = require('@jest/globals');
const crypto = require("crypto");
const { Blockchain,BugBountySystem, Auditor, BountyProgram,TokenConversion, Notification, VulnerabilityLog, Hacker,Blacklist } = require("./main1");


describe('Blockchain', () => {
    let blockchain;
    let bountyProgram;
    let auditor;
    let hacker;
    let blacklist;
    let log;
    let converter;
    let bountySystem;



    beforeEach(() => {
        log = new VulnerabilityLog();
        blockchain = new Blockchain();
        auditor = new Auditor("0x1234");
        blacklist = new Blacklist();
        hacker = new Hacker('0x123');
        converter = new TokenConversion();
        bountySystem = new BugBountySystem();
        bountySystem.addBountyProgram("TestProgram", "0xContract123", 10, 10000, 1000, { low: { eth: 0.5, usdt: 500, dai: 5 } }, { eth: 1, usdt: 200, dai: 10 });
        bountySystem.addAuditor("0xAuditor123");
        bountySystem.addHacker("0xHacker123");
        bountyProgram = new BountyProgram(
            'Bug Bounty',
            '0x123456789',
            100,
            5000,
            2000,
            { low: { eth: 1, usdt: 100, dai: 50 }, high: { eth: 5, usdt: 500, dai: 250 } },
            { eth: 10, usdt: 1000, dai: 500 }
        );
    });

    test('should add a valid transaction and return a hash', () => {
        const tx = { from: "0x123", to: "0x456", amount: "100" };
        const hash = blockchain.addTransaction(tx);
        expect(hash).toMatch(/^0x[0-9a-f]{32}$/);
        expect(blockchain.transactions).toContainEqual(expect.objectContaining(tx));
    });

    test('should decrease sender balance when adding a transaction', () => {
        const tx = { from: "0x123", to: "0x456", amount: "50" };
        blockchain.addTransaction(tx);
        expect(blockchain.getBalance("0x123")).toBe(-50);
    });

    test('should return correct balance for an account', () => {
        blockchain.addTransaction({ from: "0x123", to: "0x456", amount: "200" });
        blockchain.addTransaction({ from: "0x123", to: "0x789", amount: "100" });
        expect(blockchain.getBalance("0x123")).toBe(-300);
    });

    test('should return 0 balance for a non-existing account', () => {
        expect(blockchain.getBalance("0x999"))
            .toBe(0);
    });

    test('should handle transactions with decimal amounts', () => {
        blockchain.addTransaction({ from: "0x123", to: "0x456", amount: "25.75" });
        expect(blockchain.getBalance("0x123")).toBeCloseTo(-25.75);
    });
    test('should initialize with correct values', () => {
        expect(bountyProgram.name).toBe('Bug Bounty');
        expect(bountyProgram.contractAddress).toBe('0x123456789');
        expect(bountyProgram.rewardPoolETH).toBe(100);
        expect(bountyProgram.rewardPoolUSDT).toBe(5000);
        expect(bountyProgram.rewardPoolDAI).toBe(2000);
        expect(bountyProgram.severityTiers).toHaveProperty('low');
        expect(bountyProgram.minRewardPoolThreshold).toHaveProperty('eth', 10);
    });

    test('should refill reward pool if below threshold', () => {
        bountyProgram.rewardPoolETH = 5;
        bountyProgram.rewardPoolUSDT = 500;
        bountyProgram.rewardPoolDAI = 100;
        
        bountyProgram.refillRewardPool();
        
        expect(bountyProgram.rewardPoolETH).toBe(25); // 5 + (10 * 2)
        expect(bountyProgram.rewardPoolUSDT).toBe(2500); // 500 + (1000 * 2)
        expect(bountyProgram.rewardPoolDAI).toBe(1100); // 100 + (500 * 2)
    });

    test('should not refill reward pool if above threshold', () => {
        bountyProgram.refillRewardPool();
        expect(bountyProgram.rewardPoolETH).toBe(100);
        expect(bountyProgram.rewardPoolUSDT).toBe(5000);
        expect(bountyProgram.rewardPoolDAI).toBe(2000);
    });

    test('should track active submissions', () => {
        expect(bountyProgram.activeSubmissions.size).toBe(0);
        bountyProgram.activeSubmissions.add('submission_1');
        expect(bountyProgram.activeSubmissions.has('submission_1')).toBe(true);
    });

    test('should not add duplicate active submissions', () => {
        bountyProgram.activeSubmissions.add('submission_1');
        bountyProgram.activeSubmissions.add('submission_1');
        expect(bountyProgram.activeSubmissions.size).toBe(1);
    });
    test('should initialize with default values', () => {
        expect(auditor.address).toBe("0x1234");
        expect(auditor.audits).toBe(0);
        expect(auditor.successfulAudits).toBe(0);
        expect(auditor.level).toBe("Junior");
        expect(auditor.averageAuditTime).toBe(0);
        expect(auditor.totalAuditTime).toBe(0);
    });

    test('should update audit count and successful audits', () => {
        auditor.updateAudit(true, 10);
        expect(auditor.audits).toBe(1);
        expect(auditor.successfulAudits).toBe(1);
        expect(auditor.totalAuditTime).toBe(10);
        expect(auditor.averageAuditTime).toBe(10);
    });

    test('should correctly compute average audit time', () => {
        auditor.updateAudit(true, 10);
        auditor.updateAudit(true, 20);
        expect(auditor.totalAuditTime).toBe(30);
        expect(auditor.averageAuditTime).toBe(15);
    });

    test('should promote auditor to Senior after 5 successful audits', () => {
        for (let i = 0; i < 5; i++) {
            auditor.updateAudit(true, 10);
        }
        expect(auditor.level).toBe("Senior");
    });

    test('should not promote to Senior if less than 5 successful audits', () => {
        for (let i = 0; i < 4; i++) {
            auditor.updateAudit(true, 10);
        }
        expect(auditor.level).toBe("Junior");
    });

    test('should handle failed audits correctly', () => {
        auditor.updateAudit(false, 10);
        expect(auditor.audits).toBe(1);
        expect(auditor.successfulAudits).toBe(0);
        expect(auditor.totalAuditTime).toBe(10);
        expect(auditor.averageAuditTime).toBe(10);
    });

    test('should not promote to Senior with unsuccessful audits', () => {
        for (let i = 0; i < 6; i++) {
            auditor.updateAudit(false, 10);
        }
        expect(auditor.level).toBe("Junior");
    });

    // Hacker Class

    test('should initialize with correct default values', () => {
        expect(hacker.address).toBe('0x123');
        expect(hacker.reputation).toBe(0);
        expect(hacker.submissions).toEqual([]);
        expect(hacker.totalRewards).toEqual({ eth: 0, usdt: 0, dai: 0 });
    });

    test('should add a valid submission', () => {
        hacker.addSubmission('SUB-001', 'Pending', 'High');
        expect(hacker.submissions.length).toBe(1);
        expect(hacker.submissions[0]).toEqual({ submissionID: 'SUB-001', status: 'Pending', severity: 'High' });
    });

    test('should update reputation correctly', () => {
        hacker.updateReputation(10);
        expect(hacker.reputation).toBe(10);

        hacker.updateReputation(-5);
        expect(hacker.reputation).toBe(5);
    });

    test('should update rewards correctly', () => {
        hacker.updateRewards(1.5, 'eth');
        hacker.updateRewards(500, 'usdt');
        hacker.updateRewards(1000, 'dai');

        expect(hacker.totalRewards).toEqual({ eth: 1.5, usdt: 500, dai: 1000 });
    });

    // BlackList Class 
    test('should add an address to the blacklist', () => {
        blacklist.add('0xABC');
        expect(blacklist.has('0xABC')).toBe(true);
    });

    test('should return false for non-blacklisted address', () => {
        expect(blacklist.has('0xXYZ')).toBe(false);
    });

    // VulnerabilityLog class 
    test('should add a vulnerability submission to the log', () => {
        const submission = { id: 1, severity: 'high', details: 'SQL Injection' };
        log.add(submission);
        expect(log.getLog()).toContain(submission);
    });

    test('should retrieve the correct log', () => {
        const submission1 = { id: 1, severity: 'high', details: 'SQL Injection' };
        const submission2 = { id: 2, severity: 'medium', details: 'XSS' };
        log.add(submission1);
        log.add(submission2);
        expect(log.getLog()).toEqual([submission1, submission2]);
    });

    // TokenConversion class 
    test('should return a valid ETH to USDT conversion rate', () => {
        const rate = converter.ethToUsdt();
        expect(rate).toBeGreaterThanOrEqual(2400);
        expect(rate).toBeLessThanOrEqual(2600);
    });

    test('should return a valid ETH to DAI conversion rate', () => {
        const rate = converter.ethToDai();
        expect(rate).toBeGreaterThanOrEqual(0.95);
        expect(rate).toBeLessThanOrEqual(1.05);
    });

    // Notification Class

    test('should send an email notification', () => {
        console.log = jest.fn();
        Notification.sendEmailNotification('hacker1', 'Approved', 'You received a reward.');
        expect(console.log).toHaveBeenCalledWith(expect.stringContaining('📩 Email sent to hacker1:'));
        expect(console.log).toHaveBeenCalledWith(expect.stringContaining('Subject: Bug Bounty Submission Approved'));
        expect(console.log).toHaveBeenCalledWith(expect.stringContaining('Message: Your submission has been Approved. You received a reward.'));
    });

    // Bugboutnyt Class 

    test("should add a bounty program successfully", () => {
        expect(bountySystem.bountyPrograms).toHaveProperty("TestProgram");
    });

    test("should add an auditor successfully", () => {
        expect(bountySystem.auditors).toHaveProperty("0xAuditor123");
    });

    test("should add a hacker successfully", () => {
        expect(bountySystem.hackers).toHaveProperty("0xHacker123");
    });

    test("should verify a valid submission successfully", () => {
        const submission = {
            hacker: "0xHacker123",
            company: "TestProgram",
            severity: "low",
            proofOfConcept: "PoC123",
            rewardToken: "eth"
        };
        const result = bountySystem.verifySubmission(submission);
        expect(result.verificationStatus).toBe("Approved");
    });

    test("should reject submission for invalid company", () => {
        const submission = {
            hacker: "0xHacker123",
            company: "InvalidProgram",
            severity: "low",
            proofOfConcept: "PoC123",
            rewardToken: "eth"
        };
        const result = bountySystem.verifySubmission(submission);
        expect(result.status).toBe("Rejected");
        expect(result.reason).toBe("Invalid company");
    });

    test("should reject submission from blacklisted hacker", () => {
        bountySystem.blacklist.add("0xHacker123");
        const submission = {
            hacker: "0xHacker123",
            company: "TestProgram",
            severity: "low",
            proofOfConcept: "PoC123",
            rewardToken: "eth"
        };
        const result = bountySystem.verifySubmission(submission);
        expect(result.status).toBe("Rejected");
        expect(result.reason).toBe("Blacklisted hacker");
    });

    test("should reject duplicate submission", () => {
        const submission = {
            hacker: "0xHacker123",
            company: "TestProgram",
            severity: "low",
            proofOfConcept: "PoC123",
            rewardToken: "eth"
        };
        bountySystem.verifySubmission(submission);
        const result = bountySystem.verifySubmission(submission);
        expect(result.status).toBe("Rejected");
        expect(result.reason).toBe("Duplicate submission detected");
    });

    test("should reject submission with invalid severity level", () => {
        const submission = {
            hacker: "0xHacker123",
            company: "TestProgram",
            severity: "invalid",
            proofOfConcept: "PoC123",
            rewardToken: "eth"
        };
        const result = bountySystem.verifySubmission(submission);
        expect(result.status).toBe("Rejected");
        expect(result.reason).toBe("Invalid severity level");
    });

    test("should return hacker leaderboard", () => {
        const leaderboard = bountySystem.getHackerLeaderboard();
        expect(Array.isArray(leaderboard)).toBe(true);
    });

    test('should approve valid submission and issue reward from reward pool', () => {
        bountySystem.addBountyProgram("TestBounty", "0x123", 1000, 5000, 2000, { high: { eth: 10, usdt: 2500, dai: 2200 } }, { eth: 100, usdt: 500, dai: 300 });
        bountySystem.addHacker("0xHacker1");

        const submission = {
            hacker: "0xHacker1",
            company: "TestBounty",
            proofOfConcept: "POC-12345",
            severity: "high",
            rewardToken: "eth"
        };

        const result = bountySystem.verifySubmission(submission);

        expect(result.verificationStatus).toBe("Approved");
        expect(result.rewardIssued).toMatch('10 ETH');
        expect(result.submissionID).toBeDefined();
        expect(result.transactionHash).toBeDefined();
    });

    test('should reject submission if hacker is blacklisted', () => {
        bountySystem.addBountyProgram("TestBounty", "0x123", 1000, 5000, 2000, { high: { eth: 10, usdt: 2500, dai: 2200 } }, { eth: 100, usdt: 500, dai: 300 });
        bountySystem.addHacker("0xHacker1");
        bountySystem.blacklist.add("0xHacker1");

        const submission = {
            hacker: "0xHacker1",
            company: "TestBounty",
            proofOfConcept: "POC-12345",
            severity: "high",
            rewardToken: "eth"
        };

        const result = bountySystem.verifySubmission(submission);

        expect(result.status).toBe("Rejected");
        expect(result.reason).toBe("Blacklisted hacker");
    });

    test('should reject invalid severity in submission', () => {
        bountySystem.addBountyProgram("TestBounty", "0x123", 1000, 5000, 2000, { high: { eth: 10, usdt: 2500, dai: 2200 } }, { eth: 100, usdt: 500, dai: 300 });
        bountySystem.addHacker("0xHacker1");

        const submission = {
            hacker: "0xHacker1",
            company: "TestBounty",
            proofOfConcept: "POC-12345",
            severity: "critical", // Invalid severity
            rewardToken: "eth"
        };

        const result = bountySystem.verifySubmission(submission);

        expect(result.status).toBe("Rejected");
        expect(result.reason).toBe("Invalid severity level");
    });
});


