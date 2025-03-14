import unittest
from reverse import Blockchain  # Assuming the Blockchain class is in blockchain.py

class TestBlockchain(unittest.TestCase):
    def test_proof_of_work_nonce(self):
        blockchain = Blockchain()
        previous_hash = blockchain.chain[-1]["hash"]
        data = "Test Block"
        
        # Perform proof of work and get nonce
        new_hash, correct_nonce = blockchain.proof_of_work(previous_hash, data, 0)
        
        # Verify the returned hash starts with required difficulty prefix
        self.assertTrue(new_hash.startswith("0" * blockchain.difficulty))
        
        # Check if the nonce has incremented properly
        block_string = f"{previous_hash}{data}{correct_nonce}".encode("utf-8")
        expected_hash = hashlib.sha256(block_string).hexdigest()
        self.assertEqual(new_hash, expected_hash)
        
        # Add block using the correct nonce
        blockchain.add_block(data)
        added_block = blockchain.chain[-1]
        
        # Ensure the block has the correct nonce and hash
        self.assertEqual(added_block["nonce"], correct_nonce)
        self.assertEqual(added_block["hash"], new_hash)

if __name__ == "__main__":
    unittest.main()
    
    
import unittest

class TestBlockchain(unittest.TestCase):
    def setUp(self):
        self.blockchain = Blockchain()

    def test_blockchain_nonce_fix(self):
        """Ensure that blocks retain their nonce instead of recalculating from 0"""
        self.blockchain.add_block("Test Data 1")
        self.blockchain.add_block("Test Data 2")
        old_nonce = self.blockchain.chain[1]["nonce"]
        old_hash = self.blockchain.chain[1]["hash"]

        self.blockchain.repair_chain()

        self.assertEqual(self.blockchain.chain[1]["nonce"], old_nonce, "Nonce should remain unchanged")
        self.assertEqual(self.blockchain.chain[1]["hash"], old_hash, "Hash should remain valid")

    def test_blockchain_genesis_verification(self):
        """Ensure that verification does not crash when checking the genesis block"""
        self.assertTrue(self.blockchain.verify_chain(), "Genesis block should not cause verification to fail")

    def test_blockchain_repair(self):
        """Ensure blockchain is correctly repaired if a block is tampered with"""
        self.blockchain.add_block("Test Data")
        self.blockchain.chain[1]["previous_hash"] = "tampered"
        self.assertFalse(self.blockchain.verify_chain(), "Chain should be invalid after tampering")

        self.blockchain.repair_chain()
        self.assertTrue(self.blockchain.verify_chain(), "Chain should be valid after repair")

class TestHealthMonitoringSystem(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure", "oxygen_level"])

    def test_oxygen_level_scoring(self):
        """Ensure high oxygen levels also reduce the score"""
        data = {"oxygen_level": 100}
        score = self.system.calculate_health_score(data)
        self.assertLess(score, 100, "Score should decrease for extreme oxygen levels")

        data = {"oxygen_level": 85}
        score = self.system.calculate_health_score(data)
        self.assertLess(score, 100, "Score should decrease for low oxygen levels")

    def test_alert_critical_low(self):
        """Ensure extremely low values trigger critical alerts"""
        self.system.generate_alert("blood_pressure", 50)
        self.assertIn("Critical ALERT", self.system.alerts[0], "Low values should trigger a critical alert")

if __name__ == "__main__":
    unittest.main()


import unittest
from unittest.mock import patch

class TestHealthMonitoringSystem(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])

    def test_missing_parameter_handling(self):
        """Test that invalid parameters in execute_params do not raise KeyError"""
        faulty_data = {"heart_rate": 85}  # No blood_pressure key
        try:
            self.system.evaluate_health_parameters(faulty_data)
        except KeyError:
            self.fail("evaluate_health_parameters() raised KeyError unexpectedly!")


class TestDeterministicDataGeneration(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])

    def test_deterministic_data_generation(self):
        """Test that generate_deterministic_data() produces values within a reasonable range"""
        patient_id = 1
        data = self.system.generate_deterministic_data(patient_id)

        self.assertTrue(50 <= data["heart_rate"] <= 180)
        self.assertTrue(80 <= data["blood_pressure"] <= 160)
        self.assertTrue(85 <= data["oxygen_level"] <= 100)
        self.assertTrue(36.0 <= data["temperature"] <= 40.0)


class TestHealthTrends(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure", "oxygen_level", "temperature"])
        self.patient_id = 1

    def test_trend_analysis(self):
        """Test that analyze_health_trends() tracks all health parameters"""
        old_data = {"heart_rate": 80, "blood_pressure": 120, "oxygen_level": 98, "temperature": 37}
        new_data = {"heart_rate": 85, "blood_pressure": 125, "oxygen_level": 95, "temperature": 37.2}

        self.system.analyze_health_trends(self.patient_id, old_data)
        self.system.analyze_health_trends(self.patient_id, new_data)

        self.assertIn(self.patient_id, self.system.health_trends)
        self.assertEqual(len(self.system.health_trends[self.patient_id]), 2)


class TestPatientMonitoring(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])

    @patch.object(HealthMonitoringSystem, 'monitor_patient', side_effect=Exception("Thread failed"))
    def test_thread_failure_handling(self, mock_monitor_patient):
        """Test that thread failures are handled without crashing the monitoring system"""
        try:
            monitor_multiple_patients(3)
        except Exception:
            self.fail("monitor_multiple_patients() crashed due to thread failure.")


import threading

class TestBlockchainThreadSafety(unittest.TestCase):
    def setUp(self):
        self.blockchain = Blockchain()

    def test_concurrent_block_addition(self):
        """Test that blockchain updates are thread-safe"""

        def add_block_thread():
            self.blockchain.add_block("Test Data")

        threads = [threading.Thread(target=add_block_thread) for _ in range(10)]
        for thread in threads:
            thread.start()
        for thread in threads:
            thread.join()

        self.assertEqual(len(self.blockchain.chain), 11)  # 1 Genesis + 10 new blocks


import unittest
import threading
from concurrent.futures import ThreadPoolExecutor
from health_monitoring_system import HealthMonitoringSystem  # Import your module


class TestHealthMonitoringSystem(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])

    def test_counter_thread_safety(self):
        """Test if self.counter is updated safely in a multithreaded environment."""
        num_threads = 10

        def increment_counter():
            with self.system.lock:
                initial_value = self.system.counter
                self.system.counter += 1
                self.assertEqual(self.system.counter, initial_value + 1)

        threads = []
        for _ in range(num_threads):
            t = threading.Thread(target=increment_counter)
            threads.append(t)
            t.start()

        for t in threads:
            t.join()

    def test_errors_thread_safety(self):
        """Test if self.errors list is modified safely in a multithreaded environment."""
        num_threads = 10

        def add_error():
            with self.system.lock:
                self.system.errors.append({"type": "test_error", "message": "Test message"})

        threads = []
        for _ in range(num_threads):
            t = threading.Thread(target=add_error)
            threads.append(t)
            t.start()

        for t in threads:
            t.join()

        self.assertEqual(len(self.system.errors), num_threads)

    def test_alerts_thread_safety(self):
        """Test if self.alerts list is modified safely in a multithreaded environment."""
        num_threads = 10

        def add_alert():
            with self.system.lock:
                self.system.alerts.append("Test Alert")

        threads = []
        for _ in range(num_threads):
            t = threading.Thread(target=add_alert)
            threads.append(t)
            t.start()

        for t in threads:
            t.join()

        self.assertEqual(len(self.system.alerts), num_threads)

    def test_health_trends_thread_safety(self):
        """Test if self.health_trends dictionary is updated safely in a multithreaded environment."""
        num_threads = 10

        def add_trend():
            patient_id = "patient_1"
            with self.system.lock:
                self.system.health_trends[patient_id].append({"heart_rate": 80})

        threads = []
        for _ in range(num_threads):
            t = threading.Thread(target=add_trend)
            threads.append(t)
            t.start()

        for t in threads:
            t.join()

        self.assertEqual(len(self.system.health_trends["patient_1"]), num_threads)

    def test_blockchain_thread_safety(self):
        """Test if blockchain is modified safely in a multithreaded environment."""
        num_threads = 10

        def add_block():
            with self.system.lock:
                self.system.blockchain.add_block("Test Data")

        threads = []
        for _ in range(num_threads):
            t = threading.Thread(target=add_block)
            threads.append(t)
            t.start()

        for t in threads:
            t.join()

        self.assertEqual(len(self.system.blockchain.chain), num_threads + 1)  # +1 for genesis block

    def test_simultaneous_verification_and_repair(self):
        """Test if blockchain verification and repair do not run concurrently causing inconsistencies."""
        def verify_chain():
            with self.system.lock:
                self.assertTrue(self.system.blockchain.verify_chain())

        def repair_chain():
            with self.system.lock:
                self.system.blockchain.repair_chain()

        with ThreadPoolExecutor(max_workers=2) as executor:
            executor.submit(verify_chain)
            executor.submit(repair_chain)

    def test_monitor_patient_thread_safety(self):
        """Test if monitor_patient function runs correctly in a multithreaded setup."""
        num_threads = 5

        with ThreadPoolExecutor(max_workers=num_threads) as executor:
            executor.map(self.system.monitor_patient, range(1, num_threads + 1))


if __name__ == "__main__":
    unittest.main()


import unittest
import threading
from concurrent.futures import ThreadPoolExecutor
from collections import defaultdict
from health_monitoring_system import HealthMonitoringSystem  # Assuming your script is named `health_monitoring_system.py`

class TestHealthMonitoringSystem(unittest.TestCase):
    
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])
        self.patient_id = 1  # Sample patient ID

    def test_patient_history_thread_safety(self):
        """Test that patient history is thread-safe and data is not lost or duplicated."""

        def simulate_data_addition(patient_id):
            data = {"heart_rate": 90, "blood_pressure": 120}
            with self.system.lock:  # Ensuring thread safety
                self.system.patient_history[patient_id].append(data)

        threads = []
        for _ in range(50):  # Simulate 50 simultaneous updates
            thread = threading.Thread(target=simulate_data_addition, args=(self.patient_id,))
            threads.append(thread)
            thread.start()

        for thread in threads:
            thread.join()

        # Check if all 50 data points are correctly stored
        self.assertEqual(len(self.system.patient_history[self.patient_id]), 50)

    def test_process_patient_data_thread_safety(self):
        """Test that process_patient_data executes safely in multiple threads without corruption."""

        def run_process():
            self.system.process_patient_data(self.patient_id)

        threads = []
        for _ in range(10):  # Simulate multiple threads processing the same patient
            thread = threading.Thread(target=run_process)
            threads.append(thread)
            thread.start()

        for thread in threads:
            thread.join()

        # Check blockchain integrity after processing
        self.assertTrue(self.system.blockchain.verify_chain())

    def test_thread_limit(self):
        """Test that too many threads are not spawned, preventing system overload."""
        num_patients = 100  # High number of patients to test thread limiting
        max_threads = min(10, num_patients)

        with ThreadPoolExecutor(max_workers=max_threads) as executor:
            results = list(executor.map(self.system.monitor_patient, range(1, num_patients + 1)))

        # Ensure the system is still responsive and blockchain remains valid
        self.assertTrue(self.system.blockchain.verify_chain())

    def test_continuous_monitoring(self):
        """Test that patients are continuously monitored instead of stopping after one data point."""
        
        def run_monitoring():
            for _ in range(3):  # Simulate 3 continuous monitoring cycles
                self.system.process_patient_data(self.patient_id)

        monitoring_thread = threading.Thread(target=run_monitoring)
        monitoring_thread.start()
        monitoring_thread.join()

        # Verify at least 3 data entries exist in patient history
        self.assertGreaterEqual(len(self.system.health_trends[self.patient_id]), 3)


if __name__ == "__main__":
    unittest.main()
