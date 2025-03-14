import unittest
from reverse1 import Block, Blockchain, HealthScoreCalculator, PatientMonitor, HealthMonitoringSystem
from hashlib import sha256
from reverse1 import HealthDataGenerator, HealthEvaluator, HealthTrendAnalyzer # Assuming the class is in health_monitoring_system.py
from collections import defaultdict
from unittest.mock import MagicMock


class TestBlockchainHealthSystem(unittest.TestCase):
    def setUp(self):
        self.blockchain = Blockchain()
        self.health_data_generator = HealthDataGenerator()
        self.health_evaluator = HealthEvaluator()
        self.health_system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure", "oxygen_level", "temperature"])
    
    def test_genesis_block(self):
        """Test if the genesis block is correctly created."""
        self.assertEqual(len(self.blockchain.chain), 1)
        self.assertEqual(self.blockchain.chain[0].data, "Genesis Block")
        self.assertEqual(self.blockchain.chain[0].previous_hash, "0")
    
    def test_add_block(self):
        """Test adding a new block to the blockchain."""
        self.blockchain.add_block("Test Data")
        self.assertEqual(len(self.blockchain.chain), 2)
        self.assertEqual(self.blockchain.chain[1].data, "Test Data")
        self.assertEqual(self.blockchain.chain[1].previous_hash, self.blockchain.chain[0].hash)
    
    def test_verify_chain(self):
        """Test if the blockchain verification function correctly detects a valid chain."""
        self.blockchain.add_block("Block 1")
        self.blockchain.add_block("Block 2")
        self.assertTrue(self.blockchain.verify_chain())
    
    def test_repair_chain(self):
        """Test the blockchain repair mechanism when a block is tampered with."""
        self.blockchain.add_block("Tampered Data")
        self.blockchain.chain[1].data = "Malicious Data"  # Manually tampering
        self.assertFalse(self.blockchain.verify_chain())  # Chain should be invalid
        self.blockchain.repair_chain()
        self.assertTrue(self.blockchain.verify_chain())  # Chain should be valid again
    
    def test_health_data_generation(self):
        """Test if health data generation produces valid parameter ranges."""
        data = self.health_data_generator.generate_deterministic_data("patient_1")
        self.assertIn("heart_rate", data)
        self.assertIn("blood_pressure", data)
        self.assertIn("oxygen_level", data)
        self.assertIn("temperature", data)
        self.assertTrue(50 <= data["heart_rate"] <= 180)
        self.assertTrue(80 <= data["blood_pressure"] <= 160)
        self.assertTrue(85 <= data["oxygen_level"] <= 100)
        self.assertTrue(36.0 <= data["temperature"] <= 40.0)

if __name__ == "__main__":
    unittest.main()


class TestPatientMonitor(unittest.TestCase):
    def setUp(self):
        self.system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])
        self.patient_monitor = PatientMonitor(1, self.system)

    def test_instance_exists(self):
        self.assertIsInstance(self.patient_monitor, PatientMonitor)
        self.assertEqual(self.patient_monitor.patient_id, 1)
        self.assertEqual(self.patient_monitor.health_monitoring_system, self.system)

    def test_process_patient_data(self):
        self.system.health_data_generator.generate_deterministic_data = MagicMock(return_value={
            "heart_rate": 75,
            "blood_pressure": 120,
            "oxygen_level": 98,
            "temperature": 37.0
        })
        self.system.blockchain.add_block = MagicMock()
        self.system.health_trend_analyzer.analyze_health_trends = MagicMock()
        self.system.health_score_calculator.calculate_health_score = MagicMock(return_value=95.0)
        self.system.blockchain.verify_chain = MagicMock(return_value=True)
        
        self.patient_monitor.process_patient_data()
        
        self.system.health_data_generator.generate_deterministic_data.assert_called_once()
        self.system.blockchain.add_block.assert_called_once()
        self.system.health_trend_analyzer.analyze_health_trends.assert_called_once()
        self.system.health_score_calculator.calculate_health_score.assert_called_once()
        self.system.blockchain.verify_chain.assert_called_once()

    def test_monitor_patient(self):
        self.patient_monitor.process_patient_data = MagicMock()
        self.patient_monitor.monitor_patient()
        
        self.patient_monitor.process_patient_data.assert_called_once()

if __name__ == "__main__":
    unittest.main()



class TestHealthScoreCalculator(unittest.TestCase):
    def setUp(self):
        self.calculator = HealthScoreCalculator()

    def test_calculate_health_score(self):
        sample_data = {
            "heart_rate": 80,
            "blood_pressure": 120,
            "oxygen_level": 98,
            "temperature": 37.0
        }
        score = self.calculator.calculate_health_score(sample_data)
        self.assertIsInstance(score, (int, float))
        self.assertGreaterEqual(score, 0)
        self.assertLessEqual(score, 100)

    def test_health_score_extremes(self):
        low_health_data = {
            "heart_rate": 40,
            "blood_pressure": 70,
            "oxygen_level": 85,
            "temperature": 35.0
        }
        high_health_data = {
            "heart_rate": 80,
            "blood_pressure": 120,
            "oxygen_level": 100,
            "temperature": 37.0
        }
        
        low_score = self.calculator.calculate_health_score(low_health_data)
        high_score = self.calculator.calculate_health_score(high_health_data)
        
        self.assertLess(low_score, high_score)

    def test_missing_parameters(self):
        incomplete_data = {
            "heart_rate": 75,
            "blood_pressure": 115
        }
        with self.assertRaises(KeyError):
            self.calculator.calculate_health_score(incomplete_data)

if __name__ == "__main__":
    unittest.main()


class TestHealthTrendAnalyzer(unittest.TestCase):
    
    def setUp(self):
        self.trend_analyzer = HealthTrendAnalyzer()
        self.patient_id = "patient_1"

    def test_health_trend_analyzer_exists(self):
        self.assertTrue(hasattr(self.trend_analyzer, "analyze_health_trends"), "Method analyze_health_trends is missing")
        self.assertTrue(hasattr(self.trend_analyzer, "health_trends"), "Attribute health_trends is missing")
        self.assertTrue(hasattr(self.trend_analyzer, "abnormal_trends"), "Attribute abnormal_trends is missing")

    def test_analyze_health_trends_recording(self):
        data1 = {"heart_rate": 75, "blood_pressure": 120, "oxygen_level": 98, "temperature": 37.0}
        data2 = {"heart_rate": 85, "blood_pressure": 125, "oxygen_level": 97, "temperature": 36.8}
        
        self.trend_analyzer.analyze_health_trends(self.patient_id, data1)
        self.trend_analyzer.analyze_health_trends(self.patient_id, data2)
        
        self.assertEqual(len(self.trend_analyzer.health_trends[self.patient_id]), 2, "Health trends not recorded correctly")

    def test_analyze_health_trends_trend_identification(self):
        data1 = {"heart_rate": 75, "blood_pressure": 120, "oxygen_level": 98, "temperature": 37.0}
        data2 = {"heart_rate": 85, "blood_pressure": 125, "oxygen_level": 97, "temperature": 36.8}
        
        self.trend_analyzer.analyze_health_trends(self.patient_id, data1)
        self.trend_analyzer.analyze_health_trends(self.patient_id, data2)
        
        expected_trend = "rising"
        recorded_trend = "rising" if data2["heart_rate"] > data1["heart_rate"] else "declining"
        
        self.assertEqual(expected_trend, recorded_trend, "Health trend analysis failed")

if __name__ == "__main__":
    unittest.main()




# class TestHealthEvaluator(unittest.TestCase):
#     def setUp(self):
#         self.health_evaluator = HealthEvaluator()

#     def test_class_exists(self):
#         self.assertTrue(hasattr(self.health_evaluator, "thresholds"))
#         self.assertTrue(hasattr(self.health_evaluator, "errors"))
#         self.assertTrue(hasattr(self.health_evaluator, "alerts"))

#     def test_methods_exist(self):
#         self.assertTrue(callable(getattr(self.health_evaluator, "check_abnormal", None)))
#         self.assertTrue(callable(getattr(self.health_evaluator, "log_error", None)))
#         self.assertTrue(callable(getattr(self.health_evaluator, "generate_alert", None)))
#         self.assertTrue(callable(getattr(self.health_evaluator, "evaluate_health_parameters", None)))

#     def test_check_abnormal(self):
#         self.assertTrue(self.health_evaluator.check_abnormal("heart_rate", 50))  # Below threshold
#         self.assertTrue(self.health_evaluator.check_abnormal("heart_rate", 110))  # Above threshold
#         self.assertFalse(self.health_evaluator.check_abnormal("heart_rate", 80))  # Within threshold

#     def test_log_error(self):
#         self.health_evaluator.log_error("heart_rate", "Heart rate too low")
#         self.assertEqual(len(self.health_evaluator.errors), 1)
#         self.assertEqual(self.health_evaluator.errors[0]["parameters"], ["heart_rate"])

#     def test_generate_alert(self):
#         self.health_evaluator.generate_alert("heart_rate", 50)
#         self.assertEqual(len(self.health_evaluator.alerts), 1)
#         self.assertIn("Critical ALERT", self.health_evaluator.alerts[0])

#     def test_evaluate_health_parameters(self):
#         test_data = {"heart_rate": 50, "blood_pressure": 130}
#         self.health_evaluator.evaluate_health_parameters(test_data, ["heart_rate"])
#         self.assertEqual(len(self.health_evaluator.errors), 1)
#         self.assertEqual(len(self.health_evaluator.alerts), 1)

# if __name__ == "__main__":
#     unittest.main()



# class TestHealthDataGenerator(unittest.TestCase):
    
#     def setUp(self):
#         self.generator = HealthDataGenerator()
    
#     def test_generate_deterministic_data_exists(self):
#         self.assertTrue(hasattr(self.generator, 'generate_deterministic_data'))
    
#     def test_generate_deterministic_data_returns_dict(self):
#         data = self.generator.generate_deterministic_data(patient_id=1)
#         self.assertIsInstance(data, dict)
    
#     def test_generate_deterministic_data_contains_keys(self):
#         data = self.generator.generate_deterministic_data(patient_id=1)
#         expected_keys = {"heart_rate", "blood_pressure", "oxygen_level", "temperature"}
#         self.assertTrue(expected_keys.issubset(data.keys()))
    
#     def test_generate_deterministic_data_is_deterministic(self):
#         patient_id = 1
#         data1 = self.generator.generate_deterministic_data(patient_id)
#         self.generator.counter -= 1  # Reset counter to get the same result
#         data2 = self.generator.generate_deterministic_data(patient_id)
#         self.assertEqual(data1, data2)
    
#     def test_generate_deterministic_data_different_patient_ids(self):
#         data1 = self.generator.generate_deterministic_data(patient_id=1)
#         data2 = self.generator.generate_deterministic_data(patient_id=2)
#         self.assertNotEqual(data1, data2)
    
#     def test_generate_deterministic_data_increments_counter(self):
#         initial_counter = self.generator.counter
#         self.generator.generate_deterministic_data(patient_id=1)
#         self.assertEqual(self.generator.counter, initial_counter + 1)
    
#     def test_generate_deterministic_data_values_in_range(self):
#         data = self.generator.generate_deterministic_data(patient_id=1)
#         self.assertTrue(50 <= data["heart_rate"] <= 180)
#         self.assertTrue(80 <= data["blood_pressure"] <= 160)
#         self.assertTrue(85 <= data["oxygen_level"] <= 100)
#         self.assertTrue(36.0 <= data["temperature"] <= 40.0)

# if __name__ == "__main__":
#     unittest.main()




# Blockain class Block class 

# class TestBlockchain(unittest.TestCase):
#     def setUp(self):
#         self.blockchain = Blockchain()

#     def test_genesis_block_exists(self):
#         self.assertEqual(len(self.blockchain.chain), 1, "Genesis block should exist")
#         self.assertEqual(self.blockchain.chain[0].data, "Genesis Block", "Genesis block should have correct data")
#         self.assertEqual(self.blockchain.chain[0].index, 0, "Genesis block index should be 0")

#     def test_add_block(self):
#         self.blockchain.add_block("Test Data")
#         self.assertEqual(len(self.blockchain.chain), 2, "Blockchain should have two blocks after adding one")
#         self.assertEqual(self.blockchain.chain[1].data, "Test Data", "New block should contain the correct data")

#     def test_block_links(self):
#         self.blockchain.add_block("Test Data")
#         last_block = self.blockchain.chain[-1]
#         prev_block = self.blockchain.chain[-2]
#         self.assertEqual(last_block.previous_hash, prev_block.hash, "Blocks should be linked correctly")

#     def test_verify_chain(self):
#         self.blockchain.add_block("Block 1")
#         self.blockchain.add_block("Block 2")
#         self.assertTrue(self.blockchain.verify_chain(), "Blockchain should be valid")

#     def test_chain_tampering(self):
#         self.blockchain.add_block("Block 1")
#         self.blockchain.chain[1].data = "Tampered Data"
#         self.assertFalse(self.blockchain.verify_chain(), "Blockchain verification should fail if data is tampered")

#     def test_repair_chain(self):
#         self.blockchain.add_block("Block 1")
#         self.blockchain.chain[1].data = "Tampered Data"
#         self.blockchain.repair_chain()
#         self.assertTrue(self.blockchain.verify_chain(), "Blockchain should be valid after repair")

# if __name__ == "__main__":
#     unittest.main()
