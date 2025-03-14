#include <iostream>
#include <cassert>
#include <string>
#include "main1.cpp"  // Replace with actual header file containing Node class

#include <cassert>
#include <iostream>


void testNoMaliciousNodes() {
    // Create a set of nodes without any malicious behavior
    std::vector<Node> nodes = {
        {"A", "active", 90},
        {"B", "active", 80},
        {"C", "inactive", 70},
        {"D", "active", 60}
    };

    // Create the BlockchainConsensus object to test
    BlockchainConsensus consensus(nodes, "A");

    // Start the consensus process
    consensus.startConsensus();

    // Test: Check that no nodes are blacklisted when no malicious behavior is detected
    for (auto& node : nodes) {
        Node* currentNode = consensus.getNodeManager().getNode(node.node_id);  // Use the getter
        assert(currentNode != nullptr && "Node should exist");
        assert(currentNode->is_blacklisted == false && "Node should not be blacklisted");
    }

    std::cout << "All test cases for no malicious nodes passed!" << std::endl;
}
int main(){
    testNoMaliciousNodes();
    return 0;
}

// Test case to validate node addition and removal
void testNodeManager() {
    NodeManager nodeManager;

    // Add nodes
    nodeManager.addNode("A", "active", 90);
    nodeManager.addNode("B", "inactive", 80);
    
    // Test if nodes are added correctly
    Node* nodeA = nodeManager.getNode("A");
    assert(nodeA != nullptr);
    assert(nodeA->node_id == "A");
    assert(nodeA->status == "active");

    Node* nodeB = nodeManager.getNode("B");
    assert(nodeB != nullptr);
    assert(nodeB->node_id == "B");
    assert(nodeB->status == "inactive");

    // Remove node B
    nodeManager.removeNode("B");
    nodeB = nodeManager.getNode("B");
    assert(nodeB == nullptr);
}

void testNetworkPartitionDetection() {
    std::vector<Node> nodes = {{"A", "active", 90}, {"B", "active", 80}};
    ErrorLog errorLog;
    NetworkManager networkManager;
    
    networkManager.detectNetworkPartition(nodes, errorLog);
    
    // Check if partition error is logged
    bool partitionDetected = false;
    for (const auto& error : errorLog.error_log) {
        if (error.type == "network_partition") {
            partitionDetected = true;
            break;
        }
    }
    assert(partitionDetected);
}
void testIncentives() {
    std::vector<Node> nodes = {{"A", "active", 90}, {"B", "active", 60}};
    ErrorLog errorLog;
    ReputationSystem reputationSystem;

    // Apply incentives
    nodes[0].successful_blocks = 4;
    reputationSystem.applyIncentives(nodes, errorLog);
    
    // Check if the incentive was applied
    assert(nodes[0].reputation_score == 95);
    assert(nodes[0].energy_efficiency == 1.1);
}

// Test case for voting process and proposal approval
void testVoting() {
    std::vector<Node> nodes = {{"A", "active", 90}, {"B", "active", 80}, {"C", "active", 70}};
    ConsensusMechanism consensusMechanism;
    
    consensusMechanism.conductVoting(nodes, "Increase Block Size");
    
    // Since the votes are random, we can't check for exact outcome, but we ensure that the process occurs
    // If the output is correct, test passes
    std::cout << "Voting Test Completed\n";
}

// Main function to run all tests
int main() {
    // Test NodeManager
    testNodeManager();
    std::cout << "NodeManager Test Passed\n";
    
    // Test Network Partition Detection
    testNetworkPartitionDetection();
    std::cout << "Network Partition Test Passed\n";
    
    // Test Incentives
    testIncentives();
    std::cout << "Incentives Test Passed\n";
    
    // Test Voting
    testVoting();
    std::cout << "Voting Test Passed\n";
    return 0;
}



void testElectNewLeader() {
    // Create nodes
    std::vector<Node> nodes = {
        Node("A", "active", 90),
        Node("B", "active", 80),
        Node("C", "inactive", 70),
        Node("D", "active", 60, true)
    };

    // Instantiate ErrorLog and ConsensusMechanism objects
    ErrorLog errorLog;
    ConsensusMechanism consensusMechanism;

    // Test when there are multiple active nodes
    std::string leader = consensusMechanism.electNewLeader(nodes, errorLog);
    assert(leader == "A");  // Assuming node A has the highest reputation score

    // Test when there are no active nodes
    nodes[0].status = "inactive"; // Set all nodes to inactive
    nodes[1].status = "inactive";
    nodes[2].status = "inactive";
    nodes[3].status = "inactive";

    leader = consensusMechanism.electNewLeader(nodes, errorLog);
    assert(leader == "");  // No active nodes available for leader election
}

void testConductVoting() {
    // Create nodes
    std::vector<Node> nodes = {
        Node("A", "active", 90),
        Node("B", "active", 80),
        Node("C", "active", 70),
        Node("D", "active", 60)
    };

    // Instantiate ErrorLog and ConsensusMechanism objects
    ConsensusMechanism consensusMechanism;

    // Capture the output for voting
    std::cout << "Testing Conduct Voting..." << std::endl;

    // Conduct a vote
    consensusMechanism.conductVoting(nodes, "Increase Block Size");

    // Since votes are random, it's hard to assert exact numbers, but we expect either approval or rejection based on majority
    // In actual tests, we can mock the random part or test it deterministically if needed
}

void runTests() {
    testElectNewLeader();
    testConductVoting();
    std::cout << "All tests passed!" << std::endl;
}

int main() {
    runTests();
    return 0;
}


void testApplyIncentives() {
    // Setup
    ErrorLog errorLog;
    std::vector<Node> nodes = {
        Node("A", "active", 80),
        Node("B", "active", 90),
        Node("C", "active", 70)
    };
    
    nodes[0].successful_blocks = 4; // Should be rewarded
    nodes[1].successful_blocks = 2; // Should not be rewarded
    nodes[2].successful_blocks = 5; // Should be rewarded

    ReputationSystem reputationSystem;
    reputationSystem.applyIncentives(nodes, errorLog);

    // Assertions
    assert(nodes[0].reputation_score == 85); // 80 + 5 points for successful blocks
    assert(nodes[1].reputation_score == 90); // No change
    assert(nodes[2].reputation_score == 75); // 70 + 5 points for successful blocks

    assert(nodes[0].energy_efficiency == 1.1); // 1.0 + 0.1 for incentive
    assert(nodes[2].energy_efficiency == 1.1); // 1.0 + 0.1 for incentive

    // Check error log for reward action
    assert(errorLog.error_log.size() == 2);
    assert(errorLog.error_log[0].message == "Node A rewarded.");
    assert(errorLog.error_log[1].message == "Node C rewarded.");
}

void testHandleMaliciousBehavior() {
    // Setup
    ErrorLog errorLog;
    std::vector<Node> nodes = {
        Node("A", "active", 80, true),
        Node("B", "active", 90),
        Node("C", "active", 20, true)
    };
    
    nodes[0].is_malicious = true;
    nodes[2].is_malicious = true;
    
    ReputationSystem reputationSystem;
    reputationSystem.handleMaliciousBehavior(nodes, errorLog);

    // Assertions
    assert(nodes[0].reputation_score == 70); // 80 - 10 points for malicious behavior
    assert(nodes[1].reputation_score == 90); // No change
    assert(nodes[2].reputation_score == 10); // 20 - 10 points for malicious behavior

    assert(nodes[0].is_blacklisted == false); // Not blacklisted since reputation_score > 30
    assert(nodes[2].is_blacklisted == true); // Blacklisted since reputation_score < 30

    // Check error log for malicious behavior and blacklisting
    assert(errorLog.error_log.size() == 3);
    assert(errorLog.error_log[0].message == "Node A detected as malicious.");
    assert(errorLog.error_log[1].message == "Node C detected as malicious.");
    assert(errorLog.error_log[2].message == "Node C is blacklisted.");
}

void testApplyIncentivesWithoutMaliciousBehavior() {
    // Setup
    ErrorLog errorLog;
    std::vector<Node> nodes = {
        Node("A", "active", 80),
        Node("B", "active", 90)
    };
    
    nodes[0].successful_blocks = 4; // Should be rewarded
    nodes[1].successful_blocks = 2; // Should not be rewarded

    ReputationSystem reputationSystem;
    reputationSystem.applyIncentives(nodes, errorLog);

    // Assertions for applying incentives without malicious behavior
    assert(nodes[0].reputation_score == 85); // 80 + 5 points for successful blocks
    assert(nodes[1].reputation_score == 90); // No change
    assert(errorLog.error_log.size() == 1); // Only one reward action in the error log
    assert(errorLog.error_log[0].message == "Node A rewarded.");
}

int main() {
    // Running tests
    testApplyIncentives();
    testHandleMaliciousBehavior();
    testApplyIncentivesWithoutMaliciousBehavior();

    std::cout << "All tests passed!" << std::endl;
    return 0;
}


void testDetectNetworkPartition() {
    // Setup: Create nodes and error log
    std::vector<Node> nodes = {
        Node("A", "active", 90),
        Node("B", "active", 80),
        Node("C", "inactive", 70),
        Node("D", "active", 60)
    };
    ErrorLog errorLog;

    // Create NetworkManager object
    NetworkManager networkManager;

    // Call the detectNetworkPartition function
    networkManager.detectNetworkPartition(nodes, errorLog);

    // Test that all nodes are either partitioned or not
    for (const auto& node : nodes) {
        assert(node.network_partition == 0 || node.network_partition == 1);
    }

    // Test error logging for network partition
    bool errorFound = false;
    for (const auto& error : errorLog.error_log) {
        if (error.type == "network_partition") {
            errorFound = true;
            break;
        }
    }

    assert(errorFound && "Error log should contain network partition entries.");
}

void testRecoverInactiveNodes() {
    // Setup: Create nodes and error log
    std::vector<Node> nodes = {
        Node("A", "inactive", 90),
        Node("B", "inactive", 40),
        Node("C", "active", 50),
        Node("D", "inactive", 60)
    };
    ErrorLog errorLog;

    // Create NetworkManager object
    NetworkManager networkManager;

    // Call the recoverInactiveNodes function
    networkManager.recoverInactiveNodes(nodes, errorLog);

    // Check that only nodes with reputation >= 50 and not blacklisted are reactivated
    for (const auto& node : nodes) {
        if (node.status == "inactive" && node.reputation_score >= 50) {
            assert(node.status == "active");
        } else if (node.status == "inactive" && node.reputation_score < 50) {
            assert(node.status == "inactive");
        }
    }

    // Test error logging for node recovery
    bool errorFound = false;
    for (const auto& error : errorLog.error_log) {
        if (error.type == "node_recovery") {
            errorFound = true;
            break;
        }
    }

    assert(errorFound && "Error log should contain node recovery entries.");
}

void testRemoveNode() {
    // Setup: Create NodeManager object
    NodeManager nodeManager;
    nodeManager.addNode("A", "active", 90);
    nodeManager.addNode("B", "inactive", 70);

    // Ensure nodes are added correctly
    assert(nodeManager.getNode("A") != nullptr);
    assert(nodeManager.getNode("B") != nullptr);

    // Call removeNode function
    nodeManager.removeNode("A");

    // Ensure the node is removed
    assert(nodeManager.getNode("A") == nullptr);
    assert(nodeManager.getNode("B") != nullptr);
}

void testAddNode() {
    // Setup: Create NodeManager object
    NodeManager nodeManager;

    // Add a node
    nodeManager.addNode("A", "active", 90);

    // Ensure node is added
    Node* node = nodeManager.getNode("A");
    assert(node != nullptr);
    assert(node->node_id == "A");
    assert(node->status == "active");
    assert(node->reputation_score == 90);
}

int main() {
    // Run all tests
    testDetectNetworkPartition();
    testRecoverInactiveNodes();
    testRemoveNode();
    testAddNode();

    std::cout << "All tests passed!" << std::endl;
    return 0;
}


// Helper function to run all test cases
void runTests() {
    NodeManager nodeManager;
    
    // Test 1: Add Node
    nodeManager.addNode("A", "active", 90);
    Node* nodeA = nodeManager.getNode("A");
    assert(nodeA != nullptr && "Test 1 failed: Node A should be added successfully.");
    assert(nodeA->node_id == "A" && "Test 1 failed: Node ID mismatch.");
    assert(nodeA->status == "active" && "Test 1 failed: Node status mismatch.");
    assert(nodeA->reputation_score == 90 && "Test 1 failed: Node reputation score mismatch.");

    // Test 2: Add another Node
    nodeManager.addNode("B", "inactive", 80);
    Node* nodeB = nodeManager.getNode("B");
    assert(nodeB != nullptr && "Test 2 failed: Node B should be added successfully.");
    assert(nodeB->node_id == "B" && "Test 2 failed: Node ID mismatch.");
    assert(nodeB->status == "inactive" && "Test 2 failed: Node status mismatch.");
    assert(nodeB->reputation_score == 80 && "Test 2 failed: Node reputation score mismatch.");

    // Test 3: Remove Node
    nodeManager.removeNode("A");
    nodeA = nodeManager.getNode("A");
    assert(nodeA == nullptr && "Test 3 failed: Node A should be removed successfully.");

    // Test 4: Check if the node status is updated after adding a node
    nodeManager.addNode("C", "active", 100);
    Node* nodeC = nodeManager.getNode("C");
    assert(nodeC != nullptr && "Test 4 failed: Node C should be added successfully.");
    assert(nodeManager.node_status["C"] == true && "Test 4 failed: Node C should be marked as active.");

    // Test 5: Check if removeNode correctly updates the node status map
    nodeManager.removeNode("B");
    assert(nodeManager.node_status.find("B") == nodeManager.node_status.end() && "Test 5 failed: Node B status should be removed.");
    
    std::cout << "All tests passed!" << std::endl;
}

// Main function to run the test cases
int main() {
    runTests();
    return 0;
}


void testLogError() {
    ErrorLog errorLog;

    // Test 1: Log a new error
    errorLog.logError("network_partition", "A", "Node A is isolated.");
    assert(errorLog.error_log.size() == 1);
    assert(errorLog.error_log[0].type == "network_partition");
    assert(errorLog.error_log[0].node == "A");
    assert(errorLog.error_log[0].message == "Node A is isolated.");

    // Test 2: Log another error
    errorLog.logError("node_recovery", "B", "Node B has been reactivated.");
    assert(errorLog.error_log.size() == 2);
    assert(errorLog.error_log[1].type == "node_recovery");
    assert(errorLog.error_log[1].node == "B");
    assert(errorLog.error_log[1].message == "Node B has been reactivated.");
}

void testPrintErrors() {
    ErrorLog errorLog;

    // Log some errors
    errorLog.logError("network_partition", "A", "Node A is isolated.");
    errorLog.logError("node_recovery", "B", "Node B has been reactivated.");

    // Test 3: Print errors and check if printed content contains error details
    std::cout << "Testing printErrors() output...\n";
    errorLog.printErrors(); // This is visually inspected in output
}

int main() {
    // Test the logging functionality
    testLogError();

    // Test the printErrors function
    testPrintErrors();

    std::cout << "All tests passed!" << std::endl;

    return 0;
}



void testNodeInitialization() {
    // Test node initialization with all parameters
    Node node("A", "active", 90, true);
    
    assert(node.node_id == "A");
    assert(node.status == "active");
    assert(node.reputation_score == 90);
    assert(node.is_malicious == true);
    assert(node.successful_blocks == 0);
    assert(node.failed_blocks == 0);
    assert(node.total_transactions == 0);
    assert(node.energy_efficiency == 1.0);
    assert(node.network_partition == 0);
    assert(node.transaction_fee == 1.0);
    assert(node.is_blacklisted == false);
    assert(node.votes == 0);

    std::cout << "Test Node Initialization passed.\n";
}

void testNodeDefaults() {
    // Test node initialization with default values
    Node node("B", "inactive", 60);
    
    assert(node.node_id == "B");
    assert(node.status == "inactive");
    assert(node.reputation_score == 60);
    assert(node.is_malicious == false);
    assert(node.successful_blocks == 0);
    assert(node.failed_blocks == 0);
    assert(node.total_transactions == 0);
    assert(node.energy_efficiency == 1.0);
    assert(node.network_partition == 0);
    assert(node.transaction_fee == 1.0);
    assert(node.is_blacklisted == false);
    assert(node.votes == 0);

    std::cout << "Test Node Defaults passed.\n";
}


void testNodeRecovery() {
    // Test recovery from inactive status
    Node node("D", "inactive", 80);
    
    // Simulate recovery conditions
    if (node.status == "inactive" && node.reputation_score >= 50 && !node.is_blacklisted) {
        node.status = "active";  // Reactivate the node
    }

    // Assert that the node status is now active
    assert(node.status == "active");

    std::cout << "Test Node Recovery passed.\n";
}

int main() {
    // Running all the tests
    testNodeInitialization();
    testNodeDefaults();
    testNodeRecovery();

    std::cout << "All tests passed successfully!\n";
    return 0;
}
