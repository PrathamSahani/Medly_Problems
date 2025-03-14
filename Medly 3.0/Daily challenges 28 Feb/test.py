import unittest
import hashlib
from main import Block  # Replace 'your_module' with the actual module name
import unittest
from main import SmartContract, User  # Replace 'your_module' with the actual module name
import unittest
from main import Loan, Transaction, NetworkStats  # Replace 'your_module' with the actual module name


import unittest
from main import Blockchain

import unittest


# Blockchain class
class TestBlockchain(unittest.TestCase):

    def setUp(self):
        self.network = Blockchain()
        self.network.register_user("Alice", 5000, metadata={"battery_type": "Li-ion", "manufacturer": "Tesla"})
        self.network.register_user("Bob", 2000, metadata={"battery_type": "NiMH", "manufacturer": "Panasonic"})

    def test_create_genesis_block(self):
        self.assertEqual(self.network.chain[0].index, 0)
        self.assertEqual(self.network.chain[0].sender, "Genesis")
        self.assertEqual(self.network.chain[0].receiver, "Genesis")

    def test_register_user(self):
        self.assertIn("Alice", self.network.users)
        self.assertEqual(self.network.users["Alice"]["battery"], 5000)
        self.assertEqual(self.network.users["Alice"]["metadata"]["battery_type"], "Li-ion")

    def test_add_block(self):
        self.network.add_block("Alice", "Bob", 500, 3)
        self.assertEqual(len(self.network.chain), 2)
        self.assertEqual(self.network.chain[-1].sender, "Alice")
        self.assertEqual(self.network.chain[-1].receiver, "Bob")

    def test_validate_transaction(self):
        valid, message = SmartContract.validate_transaction("Alice", "Bob", 100, self.network.users)
        self.assertTrue(valid)
        self.assertEqual(message, "Transaction approved")

        invalid, message = SmartContract.validate_transaction("Charlie", "Bob", 100, self.network.users)
        self.assertFalse(invalid)
        self.assertEqual(message, "User not registered")

    def test_request_loan(self):
        self.network.request_loan("Bob", 1000)
        self.assertIn("Bob", self.network.loan_requests)

    def test_approve_loan(self):
        self.network.request_loan("Bob", 1000)
        self.network.approve_loan("Alice", "Bob")
        self.assertNotIn("Bob", self.network.loan_requests)

    def test_detect_fraud(self):
        self.network.users["Alice"]["battery"] = 16000  # Exceeds fraud threshold
        self.network.fraud_detection.detect_fraud("Alice")
        self.assertIn("Alice", self.network.fraud_detection.suspicious_users)


    def test_add_pending_transaction(self):
        self.network.add_pending_transaction("Alice", "Bob", 500, 3, network="Solana")
        self.assertEqual(len(self.network.pending_transactions), 1)

    def test_process_pending_transactions(self):
        self.network.add_pending_transaction("Alice", "Bob", 500, 3)
        self.network.process_pending_transactions()
        self.assertEqual(len(self.network.pending_transactions), 0)
        self.assertEqual(len(self.network.chain), 2)

if __name__ == '__main__':
    unittest.main()




class TestLoan(unittest.TestCase):
    def test_loan_initialization(self):
        borrower = "Alice"
        amount = 1000
        interest = 50
        loan = Loan(borrower, amount, interest)
        
        self.assertEqual(loan.borrower, "Alice")
        self.assertEqual(loan.amount, 1000)
        self.assertEqual(loan.interest, 50)

class TestTransaction(unittest.TestCase):
    def test_transaction_initialization(self):
        sender = "Alice"
        receiver = "Bob"
        amount = 500
        charge_cycles = 3
        network = "Ethereum"
        metadata = {"battery_type": "Li-ion"}
        
        transaction = Transaction(sender, receiver, amount, charge_cycles, network, metadata)
        
        self.assertEqual(transaction.sender, "Alice")
        self.assertEqual(transaction.receiver, "Bob")
        self.assertEqual(transaction.amount, 500)
        self.assertEqual(transaction.charge_cycles, 3)
        self.assertEqual(transaction.network, "Ethereum")
        self.assertEqual(transaction.metadata, {"battery_type": "Li-ion"})

class TestNetworkStats(unittest.TestCase):
    def test_network_stats_initialization(self):
        stats = NetworkStats()
        expected_stats = {"Ethereum": 0, "Solana": 0, "Polygon": 0, "Binance": 0, "Avalanche": 0}
        self.assertEqual(stats.stats, expected_stats)
    
    def test_update_network_stats(self):
        stats = NetworkStats()
        stats.update("Ethereum")
        stats.update("Solana")
        stats.update("Ethereum")
        
        self.assertEqual(stats.stats["Ethereum"], 2)
        self.assertEqual(stats.stats["Solana"], 1)
        self.assertEqual(stats.stats["Polygon"], 0)  # Should remain unchanged

if __name__ == "__main__":
    unittest.main()


class TestSmartContract(unittest.TestCase):
    
    def setUp(self):
        self.users = {
            "Alice": {"battery": 5000, "tokens": 100, "charge_cycles": 5, "reputation": 60, "credit": 80},
            "Bob": {"battery": 2000, "tokens": 50, "charge_cycles": 2, "reputation": 30, "credit": 50}
        }
    
    def test_validate_transaction_success(self):
        result, message = SmartContract.validate_transaction("Alice", "Bob", 1000, self.users)
        self.assertTrue(result)
        self.assertEqual(message, "Transaction approved")
    
    def test_validate_transaction_user_not_registered(self):
        result, message = SmartContract.validate_transaction("Charlie", "Bob", 1000, self.users)
        self.assertFalse(result)
        self.assertEqual(message, "User not registered")
    
    def test_validate_transaction_insufficient_battery(self):
        result, message = SmartContract.validate_transaction("Bob", "Alice", 3000, self.users)
        self.assertFalse(result)
        self.assertEqual(message, "Insufficient battery power")
    
    def test_validate_transaction_low_reputation(self):
        result, message = SmartContract.validate_transaction("Bob", "Alice", 100, self.users)
        self.assertFalse(result)
        self.assertEqual(message, "Low reputation score")
    
    def test_calculate_interest_high_credit(self):
        interest = SmartContract.calculate_interest(self.users["Alice"], 1000)
        self.assertEqual(interest, 50.0)
    
    def test_calculate_interest_low_credit(self):
        interest = SmartContract.calculate_interest(self.users["Bob"], 1000)
        self.assertEqual(interest, 50.0)
    
    def test_zk_rollup_proof(self):
        proof = SmartContract.zk_rollup_proof("Alice", 5000)
        self.assertTrue(proof.startswith("zk-Proof-"))
    
    def test_calculate_network_fee(self):
        fee = SmartContract.calculate_network_fee("Ethereum", 1000)
        self.assertEqual(fee, 10.0)
    
    def test_validate_metadata_success(self):
        metadata = {"battery_type": "Li-ion", "manufacturer": "Tesla"}
        result, message = SmartContract.validate_metadata(metadata)
        self.assertTrue(result)
        self.assertEqual(message, "Metadata validated")
    
    def test_validate_metadata_failure(self):
        metadata = {"battery_type": "Li-ion"}
        result, message = SmartContract.validate_metadata(metadata)
        self.assertFalse(result)
        self.assertEqual(message, "Invalid metadata")
    
class TestUser(unittest.TestCase):
    
    def test_user_initialization(self):
        user = User("Alice", 5000, 100, "Ethereum", {"battery_type": "Li-ion"})
        self.assertEqual(user.name, "Alice")
        self.assertEqual(user.battery, 5000)
        self.assertEqual(user.tokens, 100)
        self.assertEqual(user.network, "Ethereum")
        self.assertEqual(user.metadata["battery_type"], "Li-ion")
        self.assertEqual(user.reputation, 50)
        self.assertEqual(user.credit, 60)
        self.assertEqual(user.charge_cycles, 0)
    
if __name__ == '__main__':
    unittest.main()


# Block Class
# class TestBlock(unittest.TestCase):
#     def setUp(self):
#         """Set up common test data for all test cases."""
#         self.block = Block(
#             index=1,
#             previous_hash="abc123",
#             sender="Alice",
#             receiver="Bob",
#             amount=100,
#             charge_cycles=5,
#             network="Ethereum",
#             transaction_fee=2,
#             approvals=["Charlie", "Dave"],
#             metadata={"purpose": "battery transfer"}
#         )

#     def test_block_initialization(self):
#         """Test whether the block initializes correctly with all attributes."""
#         self.assertEqual(self.block.index, 1)
#         self.assertEqual(self.block.previous_hash, "abc123")
#         self.assertEqual(self.block.sender, "Alice")
#         self.assertEqual(self.block.receiver, "Bob")
#         self.assertEqual(self.block.amount, 100)
#         self.assertEqual(self.block.charge_cycles, 5)
#         self.assertEqual(self.block.network, "Ethereum")
#         self.assertEqual(self.block.transaction_fee, 2)
#         self.assertEqual(self.block.approvals, ["Charlie", "Dave"])
#         self.assertEqual(self.block.metadata, {"purpose": "battery transfer"})

#     def test_block_default_values(self):
#         """Test default values when optional parameters are not provided."""
#         block = Block(2, "xyz456", "Eve", "Mallory", 50, 2)
#         self.assertEqual(block.network, "Ethereum")  # Default network
#         self.assertEqual(block.transaction_fee, 1)  # Default fee
#         self.assertEqual(block.approvals, [])  # Default empty list
#         self.assertEqual(block.metadata, {})  # Default empty dictionary

#     def test_block_hash_generation(self):
#         """Test whether the block hash is generated correctly."""
#         expected_data = f"1abc123AliceBob1005{self.block.transaction_fee}EthereumCharlieDave{str(self.block.metadata)}"
#         expected_hash = hashlib.sha256(expected_data.encode()).hexdigest()
#         self.assertEqual(self.block.hash, expected_hash)

#     def test_block_hash_uniqueness(self):
#         """Ensure that different blocks have unique hashes."""
#         block1 = Block(3, "hash1", "Alice", "Bob", 100, 2)
#         block2 = Block(4, "hash2", "Alice", "Bob", 100, 2)
#         self.assertNotEqual(block1.hash, block2.hash)

# if __name__ == '__main__':
#     unittest.main()


import unittest
from main import Block, SmartContract, User, Loan, Transaction, NetworkStats, FraudDetection, Blockchain

class TestBlockchainFeatures(unittest.TestCase):
    def setUp(self):
        self.blockchain = Blockchain()
        self.blockchain.register_user("Alice", 5000, metadata={"battery_type": "Li-ion", "manufacturer": "Tesla"})
        self.blockchain.register_user("Bob", 2000, metadata={"battery_type": "NiMH", "manufacturer": "Panasonic"})
    
    def test_block_creation(self):
        block = Block(1, "prev_hash", "Alice", "Bob", 100, 3)
        self.assertIsInstance(block, Block)
        self.assertEqual(block.sender, "Alice")
        self.assertEqual(block.receiver, "Bob")
        self.assertGreater(len(block.hash), 0)
    
    def test_smart_contract_transaction_validation(self):
        users = {"Alice": {"battery": 5000, "reputation": 50}, "Bob": {"battery": 2000, "reputation": 50}}
        result, message = SmartContract.validate_transaction("Alice", "Bob", 100, users)
        self.assertTrue(result)
        
        result, message = SmartContract.validate_transaction("Alice", "Bob", 6000, users)
        self.assertFalse(result)
        self.assertEqual(message, "Insufficient battery power")
    
    def test_smart_contract_interest_calculation(self):
        borrower = {"credit": 90}
        interest = SmartContract.calculate_interest(borrower, 1000)
        self.assertEqual(interest, 20)
    
    def test_network_fee_calculation(self):
        fee = SmartContract.calculate_network_fee("Ethereum", 1000)
        self.assertEqual(fee, 10)
    
    def test_blockchain_add_block(self):
        self.blockchain.add_block("Alice", "Bob", 100, 3)
        latest_block = self.blockchain.get_latest_block()
        self.assertEqual(latest_block.sender, "Alice")
        self.assertEqual(latest_block.receiver, "Bob")
    
    
    
    def test_loan_request(self):
        self.blockchain.request_loan("Bob", 1000)
        self.assertIn("Bob", self.blockchain.loan_requests)
    
    def test_pending_transactions(self):
        self.blockchain.add_pending_transaction("Alice", "Bob", 500, 3, "Solana")
        self.assertEqual(len(self.blockchain.pending_transactions), 1)
    
    def test_network_stats(self):
        self.blockchain.network_stats.update("Ethereum")
        self.assertEqual(self.blockchain.network_stats.stats["Ethereum"], 1)

if __name__ == '__main__':
    unittest.main()
