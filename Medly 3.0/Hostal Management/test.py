import unittest
from datetime import datetime
from main import Blockchain, Block, Transaction, HostelBookingSystem, FeeCalculator, DateUtil, Booking
import unittest
from datetime import datetime

import unittest
from datetime import datetime

import unittest
from datetime import datetime

class TestFeeCalculator(unittest.TestCase):

    def test_calculate_total_fee_with_surge(self):
        fee_per_night = 50
        nights_stayed = 9
        surge = True
        discount = False
        start_date = datetime(2025, 3, 1)

        result = FeeCalculator.calculate_total_fee(fee_per_night, nights_stayed, surge, start_date, discount)
        self.assertEqual(result, 562.5)  # 450 * 1.25 = 562.5

    
    def test_calculate_total_fee_with_surge_and_discount(self):
        fee_per_night = 50
        nights_stayed = 9
        surge = True
        discount = True
        start_date = datetime(2025, 3, 1)

        result = FeeCalculator.calculate_total_fee(fee_per_night, nights_stayed, surge, start_date, discount)
        self.assertEqual(result, 506.25)  # 450 * 1.25 * 0.9 = 506.25

    def test_calculate_penalty_or_discount_early_booking(self):
        last_booking = Booking("student001", "single", "2025-02-01", "2025-02-05", 450, {}, {})
        total_fee = 450
        result = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
        self.assertEqual(result, 45.0)  

    def test_calculate_penalty_or_discount_late_booking(self):
        last_booking = Booking("student001", "single", "2025-01-01", "2025-01-05", 450, {}, {})
        total_fee = 450
        result = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
        self.assertEqual(result, 45)  # 450 * 0.10 = 45

    def test_calculate_penalty_or_discount_no_penalty(self):
        last_booking = Booking("student001", "single", "2025-03-01", "2025-03-05", 450, {}, {})
        total_fee = 450
        result = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
        self.assertEqual(result, -22.5)  # No penalty for current booking


class TestDateUtil(unittest.TestCase):

    def test_convert_to_date(self):
        date_str = "2025-03-01"
        result = DateUtil.convert_to_date(date_str)
        expected = datetime(2025, 3, 1)
        self.assertEqual(result, expected)

    def test_calculate_nights_stayed(self):
        start_date = datetime(2025, 3, 1)
        end_date = datetime(2025, 3, 10)
        result = DateUtil.calculate_nights_stayed(start_date, end_date)
        self.assertEqual(result, 9)  # 2025-03-10 - 2025-03-01 = 9 days

    def test_is_peak_season_weekend(self):
        date = datetime(2025, 3, 1)  # Saturday
        result = DateUtil.is_peak_season(date)
        self.assertTrue(result)

    def test_is_peak_season_weekday(self):
        date = datetime(2025, 3, 3)  # Monday
        result = DateUtil.is_peak_season(date)
        self.assertFalse(result)


    def test_is_early_booking(self):
        booking = Booking("student001", "single", "2025-03-15", "2025-03-20", 450, {}, {})
        result = DateUtil.is_early(booking)
        self.assertTrue(result)  # Booking start date is in the future


if __name__ == '__main__':
    unittest.main()


class TestHostelBookingSystem(unittest.TestCase):
    
    def setUp(self):
        # Initialize a new HostelBookingSystem instance with a fee structure
        self.fee_structure = {
            'single': 50,
            'double': 80,
            'suite': 120,
        }
        self.hostel_system = HostelBookingSystem(self.fee_structure)
    
    def test_booking_creation(self):
        # Test valid booking creation for a single room
        self.hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True)
        
        # Check if booking is successfully created
        booking = self.hostel_system.students_bookings["student001"]
        self.assertEqual(booking.student_id, "student001")
        self.assertEqual(booking.room_type, "single")
        self.assertEqual(booking.total_fee, 50 * 9 * 1.25)  # 9 nights with surge charge
        self.assertEqual(len(self.hostel_system.blockchain.chain), 2)  # 1 initial block + 1 for the new booking
    
   

    def test_booking_duplicate_error(self):
        # Test booking creation for the same student
        self.hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True)
        
        # Try to create a second booking for the same student
        with self.assertRaises(ValueError):
            self.hostel_system.make_booking("student001", "double", "2025-03-05", "2025-03-10", surge=False)

        
        # Handle failed transactions
        self.hostel_system.handle_failed_transactions()
        
        # Ensure no failed transactions remain
        self.assertEqual(len(self.hostel_system.failed_transactions), 0)

    def test_extra_services_in_booking(self):
        # Test extra services included in a booking
        extra_services = {"priority_check_in": 10, "meal_package": 15}
        self.hostel_system.make_booking("student003", "suite", "2025-03-01", "2025-03-10", surge=True, extra_services=extra_services)
        
        # Verify that the extra services are properly added
        booking = self.hostel_system.students_bookings["student003"]
        self.assertEqual(booking.extra_services, extra_services)
    
    def test_transaction_creation(self):
        # Test transaction creation and blockchain handling
        student_id = "student004"
        room_type = "single"
        start_date = "2025-03-01"
        end_date = "2025-03-10"
        total_fee = 50 * 9 * 1.25
        extra_services = {"meal_package": 15}
        contract_conditions = {"non_refundable": True}
        
        # Create the transaction
        transaction = self.hostel_system.create_transaction(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions)
        
        # Verify transaction details
        self.assertEqual(transaction.student_id, student_id)
        self.assertEqual(transaction.room_type, room_type)
        self.assertEqual(transaction.amount_paid, total_fee)
        self.assertEqual(transaction.extra_services, extra_services)
        self.assertEqual(transaction.contract_conditions, contract_conditions)

if __name__ == '__main__':
    unittest.main()



class TestHostelBookingSystem(unittest.TestCase):
    
    def setUp(self):
        # Fee structure for testing
        self.fee_structure = {
            'single': 50,
            'double': 80,
            'suite': 120,
        }
        # Initialize the system
        self.hostel_system = HostelBookingSystem(self.fee_structure)

    def test_initialize_system(self):
        self.assertEqual(len(self.hostel_system.blockchain.chain), 1)
        self.assertEqual(len(self.hostel_system.transaction_pool), 0)
        self.assertEqual(len(self.hostel_system.failed_transactions), 0)
        self.assertEqual(len(self.hostel_system.booking_waitlist), 0)

    def test_calculate_fee_valid(self):
        total_fee = self.hostel_system.calculate_fee('single', '2025-03-01', '2025-03-10')
        self.assertEqual(total_fee, 562.5)  # Updated expected value due to surge pricing

    def test_calculate_fee_invalid_room_type(self):
        with self.assertRaises(ValueError):
            self.hostel_system.calculate_fee('invalid_type', '2025-03-01', '2025-03-10')

    def test_make_booking_successful(self):
        self.hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True, extra_services={"priority_check_in": 10})
        self.assertIn("student001", self.hostel_system.students_bookings)
        self.assertEqual(len(self.hostel_system.blockchain.chain), 2)
    
    def test_make_booking_student_exists(self):
        self.hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True)
        with self.assertRaises(ValueError):
            self.hostel_system.make_booking("student001", "double", "2025-03-05", "2025-03-12", surge=False)
    
    def test_apply_discount_or_penalty_discount(self):
        self.hostel_system.make_booking("student002", "double", "2025-03-05", "2025-03-12", surge=False)
        total_fee = self.hostel_system.apply_discount_or_penalty(80, "student002")
        self.assertEqual(total_fee, 76.0)  # Updated expected value for discount

    def test_apply_discount_or_penalty_penalty(self):
        self.hostel_system.make_booking("student003", "single", "2025-02-01", "2025-02-10", surge=False)
        total_fee = self.hostel_system.apply_discount_or_penalty(50, "student003")
        self.assertGreater(total_fee, 50)

    def test_process_transaction_pool(self):
        self.hostel_system.make_booking("student004", "suite", "2025-03-10", "2025-03-15", surge=True)
        self.hostel_system.process_transaction_pool()
        self.assertEqual(len(self.hostel_system.transaction_pool), 0)

    def test_add_tokens(self):
        self.hostel_system.add_tokens("student001", 100)
        self.assertEqual(self.hostel_system.token_balance["student001"], 100)

    def test_redeem_tokens_successful(self):
        self.hostel_system.add_tokens("student001", 100)
        self.hostel_system.redeem_tokens("student001", 50)
        self.assertEqual(self.hostel_system.token_balance["student001"], 50)

    def test_redeem_tokens_insufficient_balance(self):
        with self.assertRaises(ValueError):
            self.hostel_system.redeem_tokens("student001", 100)

    def test_create_transaction(self):
        transaction = self.hostel_system.create_transaction("student006", "suite", "2025-03-10", "2025-03-15", 600, {}, {})
        self.assertEqual(transaction.student_id, "student006")
        self.assertEqual(transaction.room_type, "suite")

    def test_invalid_transaction(self):
        with self.assertRaises(ValueError):
            self.hostel_system.create_transaction("student007", "single", "2025-03-01", "2025-03-10", -50, {}, {})

    def test_new_block_added_on_successful_transaction(self):
        initial_block_count = len(self.hostel_system.blockchain.chain)
        self.hostel_system.make_booking("student008", "single", "2025-03-05", "2025-03-10", surge=False)
        new_block_count = len(self.hostel_system.blockchain.chain)
        self.assertGreater(new_block_count, initial_block_count)

    
if __name__ == '__main__':
    unittest.main()


class TestTransaction(unittest.TestCase):

    def test_transaction_initialization(self):
        transaction = Transaction(
            student_id="student001",
            room_type="single",
            start_date="2025-03-01",
            end_date="2025-03-10",
            amount_paid=500,
            extra_services={"priority_check_in": 10},
            contract_conditions={"cancellation_policy": "non-refundable"}
        )

        # Assert that the transaction was initialized correctly
        self.assertEqual(transaction.student_id, "student001")
        self.assertEqual(transaction.room_type, "single")
        self.assertEqual(transaction.start_date, "2025-03-01")
        self.assertEqual(transaction.end_date, "2025-03-10")
        self.assertEqual(transaction.amount_paid, 500)
        self.assertEqual(transaction.extra_services, {"priority_check_in": 10})
        self.assertEqual(transaction.contract_conditions, {"cancellation_policy": "non-refundable"})

    def test_transaction_with_default_extra_services_and_conditions(self):
        # Testing if extra_services and contract_conditions are set to empty dict by default
        transaction = Transaction(
            student_id="student002",
            room_type="double",
            start_date="2025-03-05",
            end_date="2025-03-12",
            amount_paid=800,
            extra_services=None,  # explicitly pass None
            contract_conditions=None  # explicitly pass None
        )

        # Assert that default values are empty dictionaries
        self.assertEqual(transaction.extra_services, {})
        self.assertEqual(transaction.contract_conditions, {})

    def test_transaction_invalid_amount_paid(self):
        # Testing for an invalid amount paid (negative value)
        with self.assertRaises(ValueError):
            Transaction(
                student_id="student003",
                room_type="suite",
                start_date="2025-04-01",
                end_date="2025-04-05",
                amount_paid=-200,
                extra_services={"meal_package": 15},
                contract_conditions={"cancellation_policy": "non-refundable"}
            )

if __name__ == "__main__":
    unittest.main()


class TestBlockClass(unittest.TestCase):
    
    def test_block_initialization(self):
        # Test initialization of the Block class
        block = Block(index=1, timestamp=str(datetime.utcnow()), transactions=[], proof=100, 
                      previous_hash='1', contract_status='active')

        self.assertEqual(block.index, 1)
        self.assertTrue(isinstance(block.timestamp, str))
        self.assertEqual(block.transactions, [])
        self.assertEqual(block.proof, 100)
        self.assertEqual(block.previous_hash, '1')
        self.assertEqual(block.nonce, 0)
        self.assertEqual(block.block_status, 'valid')
        self.assertEqual(block.contract_status, 'active')
        
    def test_block_with_empty_transactions(self):
        # Test the Block initialization when no transactions are passed
        block = Block(index=2, timestamp=str(datetime.utcnow()), transactions=[], proof=200, 
                      previous_hash='1', contract_status='active')

        self.assertEqual(block.transactions, [])
        self.assertEqual(block.contract_status, 'active')
        
    def test_block_contract_status(self):
        # Test the contract_status attribute
        block = Block(index=3, timestamp=str(datetime.utcnow()), transactions=[], proof=300, 
                      previous_hash='1', contract_status='expired')

        self.assertEqual(block.contract_status, 'expired')
        
    def test_block_default_values(self):
        # Test that default values are set correctly
        block = Block(index=4, timestamp=str(datetime.utcnow()), transactions=[], proof=400, 
                      previous_hash='2', contract_status='active')

        self.assertEqual(block.nonce, 0)
        self.assertEqual(block.block_status, 'valid')

    def test_block_with_non_default_values(self):
        # Test if custom values are properly initialized
        block = Block(index=5, timestamp=str(datetime.utcnow()), transactions=['transaction_1'], proof=500, 
                      previous_hash='3', contract_status='terminated')

        self.assertEqual(block.index, 5)
        self.assertEqual(block.transactions, ['transaction_1'])
        self.assertEqual(block.proof, 500)
        self.assertEqual(block.previous_hash, '3')
        self.assertEqual(block.contract_status, 'terminated')
    
    def test_block_timestamp_format(self):
        # Test if the timestamp format is correct (datetime object converted to string)
        block = Block(index=6, timestamp=str(datetime.utcnow()), transactions=[], proof=600, 
                      previous_hash='4', contract_status='active')

        try:
            datetime.strptime(block.timestamp, '%Y-%m-%d %H:%M:%S.%f')
        except ValueError:
            self.fail("Timestamp format is incorrect")

   
    def test_block_previous_hash_format(self):
        # Test if the previous_hash is a string
        block = Block(index=8, timestamp=str(datetime.utcnow()), transactions=[], proof=700, 
                      previous_hash='invalid_hash_format', contract_status='active')

        self.assertTrue(isinstance(block.previous_hash, str))
        self.assertEqual(block.previous_hash, 'invalid_hash_format')


if __name__ == '__main__':
    unittest.main()





class TestBlockchain(unittest.TestCase):

    def setUp(self):
        """Set up the blockchain and create an initial block"""
        self.blockchain = Blockchain()

    def test_initial_chain(self):
        """Test that the blockchain initializes with one block"""
        self.assertEqual(len(self.blockchain.chain), 1)
        self.assertEqual(self.blockchain.chain[0].index, 1)

    def test_new_block_creation(self):
        """Test if a new block is correctly created and added"""
        previous_chain_length = len(self.blockchain.chain)
        new_block = self.blockchain.new_block(proof=200)
        self.assertEqual(len(self.blockchain.chain), previous_chain_length + 1)
        self.assertEqual(new_block.index, previous_chain_length + 1)

    def test_new_transaction(self):
        """Test if a new transaction is correctly added"""
        student_id = "student003"
        room_type = "single"
        start_date = "2025-03-01"
        end_date = "2025-03-10"
        amount_paid = 500
        extra_services = {"priority_check_in": 10}
        contract_conditions = {"cancellation_policy": "strict"}
        
        transaction_index = self.blockchain.new_transaction(
            student_id, room_type, start_date, end_date, amount_paid, extra_services, contract_conditions
        )
        self.assertEqual(transaction_index, 2)
        self.assertEqual(len(self.blockchain.current_transactions), 1)

    def test_last_block(self):
        """Test if the last block can be accessed correctly"""
        last_block = self.blockchain.last_block()
        self.assertEqual(last_block.index, 1)

    def test_hashing(self):
        """Test the hashing of a block"""
        block = self.blockchain.chain[0]
        block_hash = self.blockchain.hash(block)
        self.assertIsInstance(block_hash, str)
        self.assertEqual(len(block_hash), 64)  # SHA-256 hash length

    def test_proof_of_work(self):
        """Test the proof of work functionality"""
        last_block = self.blockchain.last_block()
        last_proof = last_block.proof
        proof = self.blockchain.proof_of_work(last_proof)
        self.assertTrue(self.blockchain.valid_proof(last_proof, proof, difficulty=4))

    def test_valid_proof(self):
        """Test if the proof is valid"""
        last_block = self.blockchain.last_block()
        last_proof = last_block.proof
        valid_proof = self.blockchain.proof_of_work(last_proof)
        self.assertTrue(self.blockchain.valid_proof(last_proof, valid_proof, difficulty=4))

    def test_new_block_with_custom_previous_hash(self):
        """Test if a new block can be created with a custom previous hash"""
        previous_hash = "previous_block_hash_12345"
        new_block = self.blockchain.new_block(proof=300, previous_hash=previous_hash)
        self.assertEqual(new_block.previous_hash, previous_hash)

    def test_transaction_structure(self):
        """Test the structure of the transaction"""
        student_id = "student004"
        room_type = "suite"
        start_date = "2025-03-01"
        end_date = "2025-03-10"
        amount_paid = 1000
        transaction = self.blockchain.new_transaction(student_id, room_type, start_date, end_date, amount_paid)
        transaction_obj = self.blockchain.current_transactions[0]
        self.assertIsInstance(transaction_obj, Transaction)
        self.assertEqual(transaction_obj.student_id, student_id)
        self.assertEqual(transaction_obj.room_type, room_type)

if __name__ == '__main__':
    unittest.main()
