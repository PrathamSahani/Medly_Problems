// Design and Implement a Distributed Consensus Algorithm with Fault Tolerance for Blockchain Networks

#include <iostream>
#include <vector>
#include <string>
#include <map>
#include <cstdlib>
#include <ctime>
#include <algorithm>
#include <numeric>
#include <set>
#include <iterator>
#include <queue>

struct Node {
    std::string node_id;
    std::string status;
    int reputation_score;
    bool is_malicious;
    int successful_blocks;
    int failed_blocks;
    int total_transactions;
    double energy_efficiency;
    int network_partition;
    double transaction_fee; // New: Dynamic transaction fee
    bool is_blacklisted = false; // New: Auto-blacklisting feature
    int votes = 0; // New: Voting system
};

struct Error {
    std::string type;
    std::string node;
    std::string message;
};

class BlockchainConsensus {
private:
    std::vector<Node> nodes;
    std::string current_leader;
    std::map<std::string, bool> node_status;
    std::vector<Error> error_log;
    std::set<std::string> pending_transactions;
    std::queue<std::string> message_queue;
    std::map<std::string, int> voting_results; // New: Voting results

    int proof_of_work_difficulty = 4;
    const int blacklist_threshold = 30; // New: Reputation threshold for blacklisting

    std::string electNewLeader() {
        std::vector<Node> active_nodes;
        for (auto& node : nodes) {
            if (node.status == "active" && node.network_partition == 0 && !node.is_blacklisted) {
                active_nodes.push_back(node);
            }
        }

        if (active_nodes.empty()) {
            error_log.push_back({"leader_election", "N/A", "No active nodes available for leader election."});
            return "";
        }

        std::sort(active_nodes.begin(), active_nodes.end(), [](const Node& a, const Node& b) {
            return (a.reputation_score + a.successful_blocks * 10 - a.failed_blocks * 5 + a.energy_efficiency * 2) >
                   (b.reputation_score + b.successful_blocks * 10 - b.failed_blocks * 5 + b.energy_efficiency * 2);
        });

        return active_nodes[0].node_id;
    }

    void detectNetworkPartition() {
        for (auto& node : nodes) {
            if (rand() % 10 < 2) {
                node.network_partition = 1;
                error_log.push_back({"network_partition", node.node_id, "Node " + node.node_id + " is isolated."});
            } else {
                node.network_partition = 0;
            }
        }
    }

    void handleMaliciousBehavior() {
        for (auto& node : nodes) {
            if (node.is_malicious) {
                node.reputation_score -= 10;
                node.failed_blocks += 1;
                error_log.push_back({"malicious_behavior", node.node_id, "Node " + node.node_id + " detected as malicious."});
                if (node.reputation_score < blacklist_threshold) {
                    node.is_blacklisted = true;
                    error_log.push_back({"blacklist", node.node_id, "Node " + node.node_id + " is blacklisted."});
                }
            }
        }
    }

    void executeSmartContracts() {
        std::cout << "Executing smart contracts...\n";
        for (auto& node : nodes) {
            if (node.status == "active" && !node.is_blacklisted) {
                std::cout << "Smart contract executed on Node: " << node.node_id << std::endl;
            }
        }
    }

    void adjustDifficulty() {
        int successful_nodes = std::count_if(nodes.begin(), nodes.end(), [](const Node& n) { return n.successful_blocks > 2; });
        if (successful_nodes > nodes.size() / 2) {
            proof_of_work_difficulty++;
        } else if (proof_of_work_difficulty > 2) {
            proof_of_work_difficulty--;
        }
    }

    void applyIncentives() {
        for (auto& node : nodes) {
            if (node.successful_blocks > 3) {
                node.reputation_score += 5;
                node.energy_efficiency += 0.1;
                node.transaction_fee = 1.0 / node.energy_efficiency; // Lower fee for efficient nodes
                error_log.push_back({"reward", node.node_id, "Node " + node.node_id + " rewarded."});
            }
        }
    }

    void recoverInactiveNodes() {
        for (auto& node : nodes) {
            if (node.status == "inactive" && node.reputation_score >= 50 && !node.is_blacklisted) {
                node.status = "active";
                error_log.push_back({"node_recovery", node.node_id, "Node " + node.node_id + " has been reactivated."});
            }
        }
    }

    void conductVoting(const std::string& proposal) {
        std::cout << "Conducting vote on proposal: " << proposal << std::endl;
        for (auto& node : nodes) {
            if (node.status == "active" && !node.is_blacklisted) {
                node.votes = rand() % 2; 
                voting_results[proposal] += node.votes;
            }
        }

        std::cout << "Voting Results: " << voting_results[proposal] << " votes in favor.\n";
        if (voting_results[proposal] > nodes.size() / 2) {
            std::cout << "Proposal Approved!\n";
        } else {
            std::cout << "Proposal Rejected.\n";
        }
    }

public:
    BlockchainConsensus(const std::vector<Node>& input_nodes, const std::string& leader)
        : nodes(input_nodes), current_leader(leader) {
        for (auto& node : nodes) {
            node_status[node.node_id] = (node.status == "active");
            node.transaction_fee = 1.0 / (node.energy_efficiency + 0.1); 
        }
    }

    void addNode(const std::string& node_id, const std::string& status, int reputation_score) {
        nodes.push_back({node_id, status, reputation_score, false, 0, 0, 0, 1.0, 0, 1.0, false});
        node_status[node_id] = (status == "active");
    }

    void removeNode(const std::string& node_id) {
        nodes.erase(std::remove_if(nodes.begin(), nodes.end(), [&](const Node& n) { return n.node_id == node_id; }), nodes.end());
        node_status.erase(node_id);
    }

    void sendMessage(const std::string& message) {
        message_queue.push(message);
    }

    void processMessages() {
        while (!message_queue.empty()) {
            std::cout << "Processing Message: " << message_queue.front() << std::endl;
            message_queue.pop();
        }
    }

    void startConsensus() {
        detectNetworkPartition();
        recoverInactiveNodes();
        applyIncentives();
        adjustDifficulty();
        executeSmartContracts();

        if (node_status[current_leader] == false) {
            current_leader = electNewLeader();
            error_log.push_back({"leader_election", "N/A", "Elected new leader: " + current_leader});
        }

        handleMaliciousBehavior();

        std::string block_proposal = std::string(proof_of_work_difficulty, '0') + "-Block-" + std::to_string(rand() % 10000);

        processMessages();
        conductVoting("Increase Block Size");

        std::cout << "{\n  \"new_leader\": \"" << current_leader << "\",\n  \"block_proposal\": \"" << block_proposal << "\",\n  \"errors\": [\n";
        for (size_t i = 0; i < error_log.size(); ++i) {
            std::cout << "    { \"type\": \"" << error_log[i].type << "\", \"node\": \"" << error_log[i].node << "\", \"message\": \"" << error_log[i].message << "\" }";
            if (i < error_log.size() - 1) std::cout << ",";
            std::cout << "\n";
        }
        std::cout << "  ]\n}\n";
    }
};

int startApp() {
    std::vector<Node> nodes = {
        {"A", "active", 90, false, 5, 1, 15, 1.5, 0},
        {"B", "active", 80, false, 2, 3, 10, 1.2, 0},
        {"C", "inactive", 70, false, 1, 0, 5, 0.9, 0},
        {"D", "active", 60, true, 0, 4, 3, 0.7, 0}
    };

    BlockchainConsensus consensus(nodes, "A");
    consensus.startConsensus();
    return 0;
}
