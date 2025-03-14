import hashlib
import json
from datetime import datetime
from collections import deque


class Blockchain:
    def __init__(self):
        self.chain = []
        self.current_transactions = []
        self.new_block(previous_hash='1', proof=100)

    def new_block(self, proof, previous_hash=None, contract_status='active'):
        block = Block(len(self.chain) + 1, str(datetime.utcnow()), self.current_transactions, proof,
                      previous_hash or self.hash(self.chain[-1]) if self.chain else None, contract_status)
        self.current_transactions = []
        self.chain.append(block)
        return block

    def new_transaction(self, student_id, room_type, start_date, end_date, amount_paid, extra_services=None, contract_conditions=None):
        self.current_transactions.append(Transaction(student_id, room_type, start_date, end_date, amount_paid, extra_services, contract_conditions))
        return self.last_block().index + 1

    def last_block(self):
        return self.chain[-1]

    @staticmethod
    def hash(block):
        block_string = json.dumps(block.__dict__, sort_keys=True).encode()
        return hashlib.sha256(block_string).hexdigest()

    @staticmethod
    def proof_of_work(last_proof, difficulty=4):
        proof = 0
        while not Blockchain.valid_proof(last_proof, proof, difficulty):
            proof += 1
        return proof

    @staticmethod
    def valid_proof(last_proof, proof, difficulty):
        guess = f'{last_proof}{proof}'.encode()
        guess_hash = hashlib.sha256(guess).hexdigest()
        return guess_hash[:difficulty] == "0" * difficulty


class Block:
    def __init__(self, index, timestamp, transactions, proof, previous_hash, contract_status):
        self.index = index
        self.timestamp = timestamp
        self.transactions = transactions
        self.proof = proof
        self.previous_hash = previous_hash
        self.nonce = 0
        self.block_status = 'valid'
        self.contract_status = contract_status


class Transaction:
    def __init__(self, student_id, room_type, start_date, end_date, amount_paid, extra_services, contract_conditions):
        if amount_paid is None or amount_paid < 0:
            raise ValueError("Amount paid cannot be negative or None")
        self.student_id = student_id
        self.room_type = room_type
        self.start_date = start_date
        self.end_date = end_date
        self.amount_paid = amount_paid
        self.extra_services = extra_services or {}
        self.contract_conditions = contract_conditions or {}

class HostelBookingSystem:
    def __init__(self, fee_structure, max_blockchain_length=10):
        self.blockchain = Blockchain()
        self.students_bookings = {}
        self.fee_structure = fee_structure
        self.transaction_pool = deque()
        self.max_blockchain_length = max_blockchain_length
        self.failed_transactions = []
        self.booking_waitlist = deque()
        self.token_balance = {}

    def calculate_fee(self, room_type, start_date, end_date, surge=False, discount=False):
        start_date = DateUtil.convert_to_date(start_date)
        end_date = DateUtil.convert_to_date(end_date)
        nights_stayed = DateUtil.calculate_nights_stayed(start_date, end_date)

        if room_type in self.fee_structure:
            fee_per_night = self.fee_structure[room_type]
            total_fee = FeeCalculator.calculate_total_fee(fee_per_night, nights_stayed, surge, start_date, discount)
            return total_fee
        else:
            raise ValueError("Invalid room type")

    def make_booking(self, student_id, room_type, start_date, end_date, surge=False, extra_services=None, contract_conditions=None):
        if student_id in self.students_bookings:
            raise ValueError(f"Student {student_id} already has a booking.")

        total_fee = self.calculate_fee(room_type, start_date, end_date, surge)
        total_fee = self.apply_discount_or_penalty(total_fee, student_id)

        self.students_bookings[student_id] = Booking(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions)
        self.transaction_pool.append(self.create_transaction(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions))

        self.blockchain.new_transaction(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions)
        self.process_transaction_pool()

    def apply_discount_or_penalty(self, total_fee, student_id):
        if student_id in self.students_bookings:
            last_booking = self.students_bookings[student_id]
            penalty_fee = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
            return total_fee + penalty_fee
        else:
            return total_fee

    def process_transaction_pool(self):
        while len(self.transaction_pool) > 0:
            transaction = self.transaction_pool.popleft()
            try:
                last_block = self.blockchain.last_block()
                proof = self.blockchain.proof_of_work(last_block.proof)
                self.blockchain.new_block(proof)
                print(f"Booking confirmed for student {transaction.student_id}. Fee: {transaction.amount_paid}")
            except Exception as e:
                print(f"Failed transaction for {transaction.student_id}: {e}")
                self.failed_transactions.append(transaction)

    def handle_failed_transactions(self):
        for transaction in self.failed_transactions:
            try:
                self.make_booking(transaction.student_id, transaction.room_type, transaction.start_date, transaction.end_date)
                self.failed_transactions.remove(transaction)
            except Exception as e:
                print(f"Reprocessing failed for {transaction.student_id}: {e}")

    def create_transaction(self, student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions):
        return Transaction(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions)

    def add_tokens(self, student_id, amount):
        if student_id not in self.token_balance:
            self.token_balance[student_id] = 0
        self.token_balance[student_id] += amount
        print(f"Added {amount} tokens to {student_id}'s account.")

    def redeem_tokens(self, student_id, amount):
        if student_id not in self.token_balance or self.token_balance[student_id] < amount:
            raise ValueError("Not enough tokens")
        self.token_balance[student_id] -= amount
        print(f"Redeemed {amount} tokens from {student_id}'s account.")


class Booking:
    def __init__(self, student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions):
        self.student_id = student_id
        self.room_type = room_type
        self.start_date = start_date
        self.end_date = end_date
        self.total_fee = total_fee
        self.extra_services = extra_services or {}
        self.contract_conditions = contract_conditions or {}


class FeeCalculator:
    @staticmethod
    def calculate_total_fee(fee_per_night, nights_stayed, surge, start_date, discount):
        total_fee = nights_stayed * fee_per_night
        if surge or DateUtil.is_peak_season(start_date):
            total_fee *= 1.25
        if discount:
            total_fee *= 0.90
        return total_fee

    @staticmethod
    def calculate_penalty_or_discount(last_booking, total_fee):
        penalty_fee = 0
        if DateUtil.is_late(last_booking):
            penalty_fee = total_fee * 0.10
        elif DateUtil.is_early(last_booking):
            penalty_fee = -total_fee * 0.05
        return penalty_fee


class DateUtil:
    @staticmethod
    def convert_to_date(date_str):
        return datetime.strptime(date_str, "%Y-%m-%d")

    @staticmethod
    def calculate_nights_stayed(start_date, end_date):
        return (end_date - start_date).days

    @staticmethod
    def is_peak_season(date):
        return date.weekday() in [5, 6]

    @staticmethod
    def is_late(booking):
        return datetime.strptime(booking.end_date, "%Y-%m-%d") < datetime.utcnow()

    @staticmethod
    def is_early(booking):
        return datetime.strptime(booking.start_date, "%Y-%m-%d") > datetime.utcnow()


# Fee Structure (per night cost for each room type)
fee_structure = {
    'single': 50,
    'double': 80,
    'suite': 120,
}

# Initialize the Hostel Booking System with fee structure
hostel_system = HostelBookingSystem(fee_structure)

# Simulate Booking Process with Dynamic Pricing and Extra Services
try:
    hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True, extra_services={"priority_check_in": 10})
    hostel_system.make_booking("student002", "double", "2025-03-05", "2025-03-12", surge=False, extra_services={"meal_package": 15})
except ValueError as e:
    print(e)

# Handle any failed transactions
hostel_system.handle_failed_transactions()

# View blockchain ledger (Booking History)
print("Booking History (Blockchain):")
for block in hostel_system.blockchain.chain:
    print(block.__dict__)
