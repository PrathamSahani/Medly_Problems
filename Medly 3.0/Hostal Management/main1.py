import hashlib
import json
import time
from datetime import datetime, timedelta
from collections import deque
import random

class Blockchain:
    def __init__(self):
        self.chain = []
        self.current_transactions = []
        self.new_block(previous_hash='1', proof=100)

    def new_block(self, proof, previous_hash=None, contract_status='active'):
        block = {
            'index': len(self.chain) + 1,
            'timestamp': str(datetime.utcnow()),
            'transactions': self.current_transactions,
            'proof': proof,
            'previous_hash': previous_hash or self.hash(self.chain[-1]) if self.chain else None,
            'nonce': 0,
            'block_status': 'valid',
            'contract_status': contract_status,  # Contract status for smart contracts
        }
        self.current_transactions = []
        self.chain.append(block)
        return block

    def new_transaction(self, student_id, room_type, start_date, end_date, amount_paid, extra_services=None, contract_conditions=None):
        self.current_transactions.append({
            'student_id': student_id,
            'room_type': room_type,
            'start_date': start_date,
            'end_date': end_date,
            'amount_paid': amount_paid,
            'extra_services': extra_services or {},
            'contract_conditions': contract_conditions or {}
        })
        return self.last_block()['index'] + 1

    def last_block(self):
        return self.chain[-1]

    @staticmethod
    def hash(block):
        block_string = json.dumps(block, sort_keys=True).encode()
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

class HostelBookingSystem:
    def __init__(self, fee_structure, max_blockchain_length=10):
        self.blockchain = Blockchain()
        self.students_bookings = {}
        self.fee_structure = fee_structure
        self.transaction_pool = deque()
        self.max_blockchain_length = max_blockchain_length
        self.failed_transactions = []
        self.booking_waitlist = deque()  # Adding waitlist for pending high-demand bookings
        self.token_balance = {}  # New feature for user token balance

    def calculate_fee(self, room_type, start_date, end_date, surge=False, discount=False):
        start_date = datetime.strptime(start_date, "%Y-%m-%d")
        end_date = datetime.strptime(end_date, "%Y-%m-%d")
        nights_stayed = (end_date - start_date).days

        if room_type in self.fee_structure:
            fee_per_night = self.fee_structure[room_type]
            total_fee = nights_stayed * fee_per_night

            # Dynamic surge pricing based on demand (example for weekends)
            if surge or self.is_peak_season(start_date):
                total_fee *= 1.25  # 25% extra for peak season or high-demand

            if discount:
                total_fee *= 0.90  # Apply a 10% discount for certain conditions
            return total_fee
        else:
            raise ValueError("Invalid room type")

    def is_peak_season(self, date):
        return date.weekday() in [5, 6]  # Weekends (Saturday, Sunday)

    def apply_discount_or_penalty(self, total_fee, student_id):
        if student_id in self.students_bookings:
            last_booking = self.students_bookings[student_id]
            penalty_fee = 0

            if datetime.strptime(last_booking['end_date'], "%Y-%m-%d") < datetime.utcnow():
                penalty_fee = total_fee * 0.10  # Late penalty
            elif datetime.strptime(last_booking['start_date'], "%Y-%m-%d") > datetime.utcnow():
                penalty_fee = -total_fee * 0.05  # Early booking discount

            return total_fee + penalty_fee
        else:
            return total_fee

    def make_booking(self, student_id, room_type, start_date, end_date, surge=False, extra_services=None, contract_conditions=None):
        if student_id in self.students_bookings:
            raise ValueError(f"Student {student_id} already has a booking.")

        total_fee = self.calculate_fee(room_type, start_date, end_date, surge)
        total_fee = self.apply_discount_or_penalty(total_fee, student_id)

        self.students_bookings[student_id] = {
            'room_type': room_type,
            'start_date': start_date,
            'end_date': end_date,
            'total_fee': total_fee,
            'extra_services': extra_services or {},
            'contract_conditions': contract_conditions or {}
        }

        self.transaction_pool.append({
            'student_id': student_id,
            'room_type': room_type,
            'start_date': start_date,
            'end_date': end_date,
            'amount_paid': total_fee,
            'extra_services': extra_services or {},
            'contract_conditions': contract_conditions or {}
        })

        self.blockchain.new_transaction(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions)
        self.process_transaction_pool()

    def process_transaction_pool(self):
        while len(self.transaction_pool) > 0:
            transaction = self.transaction_pool.popleft()
            try:
                last_block = self.blockchain.last_block()
                proof = self.blockchain.proof_of_work(last_block['proof'])
                self.blockchain.new_block(proof)
                print(f"Booking confirmed for student {transaction['student_id']}. Fee: {transaction['amount_paid']}")
            except Exception as e:
                print(f"Failed transaction for {transaction['student_id']}: {e}")
                self.failed_transactions.append(transaction)

    def get_booking_history(self):
        return self.blockchain.chain

    def cancel_booking(self, student_id):
        if student_id in self.students_bookings:
            booking = self.students_bookings.pop(student_id)
            cancellation_fee = booking['total_fee'] * 0.20  # 20% cancellation fee if canceled after a certain time
            print(f"Booking canceled. Cancellation fee: {cancellation_fee}")
        else:
            raise ValueError(f"No booking found for student {student_id}")

    def handle_failed_transactions(self):
        """ Reprocess all failed transactions """
        for transaction in self.failed_transactions:
            try:
                self.make_booking(
                    transaction['student_id'],
                    transaction['room_type'],
                    transaction['start_date'],
                    transaction['end_date'],
                    surge=False,  # Specify if surge pricing is required
                    extra_services=transaction['extra_services'],
                    contract_conditions=transaction['contract_conditions']
                )
                self.failed_transactions.remove(transaction)
            except Exception as e:
                print(f"Reprocessing failed for {transaction['student_id']}: {e}")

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
for block in hostel_system.get_booking_history():
    print(block)
