from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor
import threading
import hashlib
import logging

logging.basicConfig(level=logging.INFO, format="%(message)s")


class Block:
    def __init__(self, index, block_number, data, previous_hash, nonce, hash):
        self.index = index
        self.block_number = block_number
        self.data = data
        self.previous_hash = previous_hash
        self.nonce = nonce
        self.hash = hash


class Blockchain:
    def __init__(self):
        self.chain = []
        self.block_counter = 0
        self.difficulty = 3  # Proof-of-work difficulty
        self.create_genesis_block()

    def create_genesis_block(self):
        genesis_block = Block(
            index=0,
            block_number=self.block_counter,
            data="Genesis Block",
            previous_hash="0",
            nonce=0,
            hash=self.proof_of_work("0", "Genesis Block", 0),
        )
        self.chain.append(genesis_block)
        self.block_counter += 1

    def proof_of_work(self, previous_hash, data, nonce):
        while True:
            block_string = f"{previous_hash}{data}{nonce}".encode("utf-8")
            block_hash = hashlib.sha256(block_string).hexdigest()
            if block_hash.startswith("0" * self.difficulty):
                return block_hash
            nonce += 1

    def add_block(self, data):
        last_block = self.chain[-1]
        nonce = 0
        new_hash = self.proof_of_work(last_block.hash, data, nonce)

        new_block = Block(
            index=len(self.chain),
            block_number=self.block_counter,
            data=data,
            previous_hash=last_block.hash,
            nonce=nonce,
            hash=new_hash,
        )

        self.chain.append(new_block)
        self.block_counter += 1

    def get_chain(self):
        return self.chain

    def verify_chain(self):
        for i in range(1, len(self.chain)):
            current_block = self.chain[i]
            previous_block = self.chain[i - 1]

            if current_block.previous_hash != previous_block.hash:
                return False

            calculated_hash = self.proof_of_work(
                previous_block.hash, current_block.data, current_block.nonce
            )
            if current_block.hash != calculated_hash:
                return False

        return True

    def repair_chain(self):
        """Automatically repairs the blockchain if compromised"""
        for i in range(1, len(self.chain)):
            current_block = self.chain[i]
            previous_block = self.chain[i - 1]

            if current_block.previous_hash != previous_block.hash:
                logging.error(f"Block {i} compromised! Repairing...")
                current_block.previous_hash = previous_block.hash

            new_hash = self.proof_of_work(
                previous_block.hash, current_block.data, current_block.nonce
            )
            current_block.hash = new_hash
        logging.info("Blockchain successfully repaired!")


class HealthDataGenerator:
    def __init__(self):
        self.counter = 1

    def generate_deterministic_data(self, patient_id):
        """Generates health data deterministically using SHA256 hashing"""
        hash_input = f"{patient_id}{self.counter}".encode()
        hashed_value = hashlib.sha256(hash_input).hexdigest()

        def scale_value(start, end, hash_sub):
            return start + (int(hash_sub, 16) % (end - start + 1))

        data = {
            "heart_rate": scale_value(50, 180, hashed_value[:6]),
            "blood_pressure": scale_value(80, 160, hashed_value[6:12]),
            "oxygen_level": scale_value(85, 100, hashed_value[12:18]),
            "temperature": 36.0 + ((int(hashed_value[18:20], 16) % 40) / 10),
        }
        self.counter += 1
        return data


class HealthEvaluator:
    def __init__(self):
        self.thresholds = {
            "heart_rate": {"min": 60, "max": 100},
            "blood_pressure": {"min": 90, "max": 140},
            "oxygen_level": {"min": 90, "max": 100},
            "temperature": {"min": 36.5, "max": 37.5},
        }
        self.errors = []
        self.alerts = []

    def check_abnormal(self, param, value):
        return param in self.thresholds and not (self.thresholds[param]["min"] <= value <= self.thresholds[param]["max"])

    def log_error(self, param, message):
        self.errors.append({"type": "parameter_abnormality", "parameters": [param], "message": message})

    def generate_alert(self, param, value):
        alert_level = "Critical" if value < self.thresholds[param]["min"] or value > self.thresholds[param]["max"] * 1.1 else "Warning"
        alert_message = f"{alert_level} ALERT: {param} abnormal! Value: {value}"
        self.alerts.append(alert_message)
        logging.warning(alert_message)

    def evaluate_health_parameters(self, data, execute_params):
        for param in execute_params:
            if param in data and self.check_abnormal(param, data[param]):
                self.log_error(param, f"Abnormal {param} detected. Value: {data[param]}. Immediate intervention required.")
                self.generate_alert(param, data[param])


class HealthTrendAnalyzer:
    def __init__(self):
        self.health_trends = defaultdict(list)
        self.abnormal_trends = defaultdict(list)

    def analyze_health_trends(self, patient_id, data):
        self.health_trends[patient_id].append(data)
        if len(self.health_trends[patient_id]) > 1:
            prev_data = self.health_trends[patient_id][-2]
            trend = "rising" if data["heart_rate"] > prev_data["heart_rate"] else "declining"
            logging.info(f"Patient {patient_id} heart rate is {trend}!")


class HealthScoreCalculator:
    def calculate_health_score(self, data):
        scores = {
            "heart_rate": max(0, 100 - abs(data["heart_rate"] - 80)),
            "blood_pressure": max(0, 100 - abs(data["blood_pressure"] - 120)),
            "oxygen_level": max(0, 100 if data["oxygen_level"] >= 95 else data["oxygen_level"]),
            "temperature": max(0, 100 - abs(data["temperature"] - 37)),
        }
        return sum(scores.values()) / len(scores)


class PatientMonitor:
    def __init__(self, patient_id, health_monitoring_system):
        self.patient_id = patient_id
        self.health_monitoring_system = health_monitoring_system

    def process_patient_data(self):
        data = self.health_monitoring_system.health_data_generator.generate_deterministic_data(self.patient_id)
        logging.info(f"\nReal-time Data for Patient {self.patient_id}: {data}")

        self.health_monitoring_system.health_evaluator.evaluate_health_parameters(data, self.health_monitoring_system.execute_params)

        with self.health_monitoring_system.lock:
            self.health_monitoring_system.blockchain.add_block(data)

        self.health_monitoring_system.health_trend_analyzer.analyze_health_trends(self.patient_id, data)

        health_score = self.health_monitoring_system.health_score_calculator.calculate_health_score(data)
        logging.info(f"Patient {self.patient_id} Health Score: {health_score}")

        if not self.health_monitoring_system.blockchain.verify_chain():
            logging.error("\nWARNING: Blockchain integrity compromised! Repairing...")
            self.health_monitoring_system.blockchain.repair_chain()

    def monitor_patient(self):
        logging.info(f"\nMonitoring Patient {self.patient_id}...")
        self.health_monitoring_system.errors.clear()
        self.health_monitoring_system.alerts.clear()

        self.process_patient_data()

        logging.info(f"\nMonitoring Stopped for Patient {self.patient_id} after 1 Data Point.")


class HealthMonitoringSystem:
    def __init__(self, health_params, execute_params):
        self.health_params = health_params
        self.execute_params = execute_params
        self.execution_plan = []
        self.errors = []
        self.lock = threading.Lock()
        self.blockchain = Blockchain()
        self.alerts = []
        self.patient_history = defaultdict(list)
        self.health_data_generator = HealthDataGenerator()
        self.health_evaluator = HealthEvaluator()
        self.health_trend_analyzer = HealthTrendAnalyzer()
        self.health_score_calculator = HealthScoreCalculator()


def monitor_multiple_patients(num_patients):
    system = HealthMonitoringSystem({}, ["heart_rate", "blood_pressure"])

    with ThreadPoolExecutor(max_workers=num_patients) as executor:
        executor.map(lambda patient_id: PatientMonitor(patient_id, system).monitor_patient(), range(1, num_patients + 1))


if __name__ == "__main__":
    monitor_multiple_patients(5)