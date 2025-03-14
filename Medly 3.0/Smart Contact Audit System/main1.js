const crypto = require("crypto");


class Blockchain {
    constructor() {
        this.transactions = [];
        this.contractState = {};
    }

    addTransaction(tx) {
        const txHash = crypto.randomBytes(16).toString("hex");
        tx.transactionHash = `0x${txHash}`;
        this.transactions.push(tx);

        if (!this.contractState[tx.from]) {
            this.contractState[tx.from] = { balance: 0 };
        }
        this.contractState[tx.from].balance -= parseFloat(tx.amount);
        return tx.transactionHash;
    }

    getBalance(contract) {
        return this.contractState[contract]?.balance || 0;
    }
}

class BountyProgram {
    constructor(name, contractAddress, rewardPoolETH, rewardPoolUSDT, rewardPoolDAI, severityTiers, minRewardPoolThreshold) {
        this.name = name;
        this.contractAddress = contractAddress;
        this.rewardPoolETH = rewardPoolETH;
        this.rewardPoolUSDT = rewardPoolUSDT;
        this.rewardPoolDAI = rewardPoolDAI;
        this.severityTiers = severityTiers;
        this.activeSubmissions = new Set();
        this.minRewardPoolThreshold = minRewardPoolThreshold;
    }

    refillRewardPool() {
        for (const token of ["eth", "usdt", "dai"]) {
            if (this[`rewardPool${token.toUpperCase()}`] < this.minRewardPoolThreshold[token]) {
                this[`rewardPool${token.toUpperCase()}`] += this.minRewardPoolThreshold[token] * 2;
                console.log(`🔋 Refilled ${token.toUpperCase()} reward pool for ${this.name}.`);
            }
        }
    }
}

class Auditor {
    constructor(address) {
        this.address = address;
        this.audits = 0;
        this.successfulAudits = 0;
        this.level = "Junior";
        this.averageAuditTime = 0;
        this.totalAuditTime = 0;
    }

    updateAudit(success, auditTime) {
        this.audits++;
        if (success) {
            this.successfulAudits++;
        }
        this.totalAuditTime += auditTime;
        this.averageAuditTime = this.totalAuditTime / this.audits;
        if (this.successfulAudits >= 5) {
            this.level = "Senior";
        }
    }
}

class Hacker {
    constructor(address) {
        this.address = address;
        this.reputation = 0;
        this.submissions = [];
        this.totalRewards = { eth: 0, usdt: 0, dai: 0 };
    }

    addSubmission(submissionID, status, severity) {
        this.submissions.push({ submissionID, status, severity });
    }

    updateReputation(points) {
        this.reputation += points;
    }

    updateRewards(reward, token) {
        this.totalRewards[token] += parseFloat(reward);
    }
}
class Blacklist {
    constructor() {
        this.addresses = new Set();
    }

    add(address) {
        this.addresses.add(address);
    }

    has(address) {
        return this.addresses.has(address);
    }
}

class VulnerabilityLog {
    constructor() {
        this.log = [];
    }

    add(submission) {
        this.log.push(submission);
    }

    getLog() {
        return this.log;
    }
}

class TokenConversion {
    ethToUsdt() {
        return 2500 + Math.random() * 200 - 100;
    }

    ethToDai() {
        return 1 + Math.random() * 0.1 - 0.05;
    }
}

class Notification {
    static sendEmailNotification(hacker, status, reason = "") {
        console.log(`📩 Email sent to ${hacker}:`);
        console.log(`Subject: Bug Bounty Submission ${status}`);
        console.log(`Message: Your submission has been ${status}. ${reason}`);
    }
}

class BugBountySystem {
    constructor() {
        this.blockchain = new Blockchain();
        this.bountyPrograms = {};
        this.auditors = {};
        this.hackers = {};
        this.blacklist = new Blacklist();
        this.vulnerabilityLog = new VulnerabilityLog();
        this.tokenConversion = new TokenConversion();
    }

    addBountyProgram(name, contractAddress, rewardPoolETH, rewardPoolUSDT, rewardPoolDAI, severityTiers, minRewardPoolThreshold) {
        this.bountyPrograms[name] = new BountyProgram(name, contractAddress, rewardPoolETH, rewardPoolUSDT, rewardPoolDAI, severityTiers, minRewardPoolThreshold);
    }

    addAuditor(address) {
        this.auditors[address] = new Auditor(address);
    }

    addHacker(address) {
        this.hackers[address] = new Hacker(address);
    }

    generateSubmissionID() {
        return `SUB-${crypto.randomBytes(4).toString("hex")}`;
    }

    verifySubmission(submission) {
        const bountyProgram = this.bountyPrograms[submission.company];
        if (!bountyProgram) {
            return { status: "Rejected", reason: "Invalid company" };
        }

        if (this.blacklist.has(submission.hacker)) {
            return { status: "Rejected", reason: "Blacklisted hacker" };
        }

        if (bountyProgram.activeSubmissions.has(submission.proofOfConcept)) {
            return { status: "Rejected", reason: "Duplicate submission detected" };
        }

        bountyProgram.activeSubmissions.add(submission.proofOfConcept);

        const severityTier = bountyProgram.severityTiers[submission.severity];
        if (!severityTier) {
            Notification.sendEmailNotification(submission.hacker, "Rejected", "Invalid severity level.");
            return { status: "Rejected", reason: "Invalid severity level" };
        }

        const assignedAuditors = Object.keys(this.auditors).sort(() => Math.random() - 0.5).slice(0, 2);
        const auditStartTime = Date.now();
        assignedAuditors.forEach(auditor => this.auditors[auditor].audits++);

        if (!this.hackers[submission.hacker]) {
            this.hackers[submission.hacker] = new Hacker(submission.hacker);
        }

        const hackerProfile = this.hackers[submission.hacker];
        let reward = severityTier;
        if (hackerProfile.reputation >= 5) {
            reward = { eth: reward.eth * 1.2, usdt: reward.usdt * 1.2, dai: reward.dai * 1.2 };
        }

        if (submission.rewardToken === "usdt") {
            reward.usdt = (reward.eth * this.tokenConversion.ethToUsdt()).toFixed(2);
        } else if (submission.rewardToken === "dai") {
            reward.dai = (reward.eth * this.tokenConversion.ethToDai()).toFixed(2);
        }

        if (bountyProgram[`rewardPool${submission.rewardToken.toUpperCase()}`] < reward[submission.rewardToken]) {
            bountyProgram.refillRewardPool();
            if (bountyProgram[`rewardPool${submission.rewardToken.toUpperCase()}`] < reward[submission.rewardToken]) {
                Notification.sendEmailNotification(submission.hacker, "Rejected", "Insufficient reward pool.");
                return { status: "Rejected", reason: "Insufficient reward pool" };
            }
        }

        bountyProgram[`rewardPool${submission.rewardToken.toUpperCase()}`] -= reward[submission.rewardToken];
        const submissionID = this.generateSubmissionID();
        const transactionHash = this.blockchain.addTransaction({
            from: bountyProgram.contractAddress,
            to: submission.hacker,
            amount: `${reward[submission.rewardToken]} ${submission.rewardToken.toUpperCase()}`,
            gasFee: 0.001
        });

        hackerProfile.addSubmission(submissionID, "Approved", submission.severity);
        hackerProfile.updateReputation(2);
        hackerProfile.updateRewards(reward[submission.rewardToken], submission.rewardToken);

        const auditEndTime = Date.now();
        const auditTime = (auditEndTime - auditStartTime) / 1000;
        assignedAuditors.forEach(auditor => {
            this.auditors[auditor].updateAudit(true, auditTime);
        });

        setTimeout(() => {
            Notification.sendEmailNotification(submission.hacker, "Approved", `You received ${reward[submission.rewardToken]} ${submission.rewardToken.toUpperCase()}.`);
        }, 5000);

        return {
            submissionID,
            verificationStatus: "Approved",
            assignedAuditors,
            rewardIssued: `${reward[submission.rewardToken]} ${submission.rewardToken.toUpperCase()}`,
            transactionHash,
            hackerReputation: hackerProfile.reputation,
            vulnerabilityLog: this.vulnerabilityLog.getLog()
        };
    }

    appealSubmission(hacker, submissionID) {
        if (!this.hackers[hacker]) {
            return { status: "Error", message: "No submissions found for this hacker." };
        }

        const submission = this.hackers[hacker].submissions.find(s => s.submissionID === submissionID);
        if (!submission || submission.status !== "Rejected") {
            return { status: "Error", message: "Submission not eligible for appeal." };
        }

        const seniorAuditor = Object.keys(this.auditors).find(auditor => this.auditors[auditor].level === "Senior");
        if (!seniorAuditor) {
            return { status: "Error", message: "No senior auditors available for appeal." };
        }

        submission.status = "Under Review";
        return { status: "Success", message: `Appeal submitted and assigned to Senior Auditor ${seniorAuditor}.` };
    }

    getHackerLeaderboard() {
        return Object.entries(this.hackers)
            .sort((a, b) => b[1].reputation - a[1].reputation || b[1].totalRewards.eth - a[1].totalRewards.eth)
            .slice(0, 10)
            .map(([hacker, data]) => ({ hacker, reputation: data.reputation, totalRewards: data.totalRewards }));
    }
}

module.exports = {
    Blockchain,BountyProgram, Hacker,Blacklist, Auditor, BugBountySystem, Notification, TokenConversion, VulnerabilityLog, Hacker
}
