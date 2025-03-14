import pytest
from datetime import datetime
from solution import FeeCalculator, DateUtil, Booking, HostelBookingSystem, Booking, Transaction, Block, Blockchain


# Test FeeCalculator class
def test_calculate_total_fee_with_surge():
    fee_per_night = 50
    nights_stayed = 9
    surge = True
    discount = False
    start_date = datetime(2025, 3, 1)

    result = FeeCalculator.calculate_total_fee(fee_per_night, nights_stayed, surge, start_date, discount)
    assert result == 562.5  

def test_calculate_total_fee_with_surge_and_discount():
    fee_per_night = 50
    nights_stayed = 9
    surge = True
    discount = True
    start_date = datetime(2025, 3, 1)

    result = FeeCalculator.calculate_total_fee(fee_per_night, nights_stayed, surge, start_date, discount)
    assert result == 506.25  

def test_calculate_penalty_or_discount_early_booking():
    last_booking = Booking("student001", "single", "2025-02-01", "2025-02-05", 450, {}, {})
    total_fee = 450
    result = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
    assert result == 45.0

def test_calculate_penalty_or_discount_late_booking():
    last_booking = Booking("student001", "single", "2025-01-01", "2025-01-05", 450, {}, {})
    total_fee = 450
    result = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
    assert result == 45  

def test_calculate_penalty_or_discount_no_penalty():
    last_booking = Booking("student001", "single", "2025-03-01", "2025-03-05", 450, {}, {})
    total_fee = 450
    result = FeeCalculator.calculate_penalty_or_discount(last_booking, total_fee)
    assert result == -22.5  

# Test DateUtil class
def test_convert_to_date():
    date_str = "2025-03-01"
    result = DateUtil.convert_to_date(date_str)
    expected = datetime(2025, 3, 1)
    assert result == expected

def test_calculate_nights_stayed():
    start_date = datetime(2025, 3, 1)
    end_date = datetime(2025, 3, 10)
    result = DateUtil.calculate_nights_stayed(start_date, end_date)
    assert result == 9  

def test_is_peak_season_weekend():
    date = datetime(2025, 3, 1)  
    result = DateUtil.is_peak_season(date)
    assert result is True

def test_is_peak_season_weekday():
    date = datetime(2025, 3, 3)  
    result = DateUtil.is_peak_season(date)
    assert result is False

def test_is_early_booking():
    booking = Booking("student001", "single", "2025-03-15", "2025-03-20", 450, {}, {})
    result = DateUtil.is_early(booking)
    assert result is True  

# Test HostelBookingSystem class
@pytest.fixture
def setup_hostel_system():
    fee_structure = {
        'single': 50,
        'double': 80,
        'suite': 120,
    }
    hostel_system = HostelBookingSystem(fee_structure)
    return hostel_system

def test_booking_creation(setup_hostel_system):
    hostel_system = setup_hostel_system
    hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True)
    
    booking = hostel_system.students_bookings["student001"]
    assert booking.student_id == "student001"
    assert booking.room_type == "single"
    assert booking.total_fee == 50 * 9 * 1.25  
    assert len(hostel_system.blockchain.chain) == 2  

def test_booking_duplicate_error(setup_hostel_system):
    hostel_system = setup_hostel_system
    hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True)

    with pytest.raises(ValueError):
        hostel_system.make_booking("student001", "double", "2025-03-05", "2025-03-10", surge=False)

    hostel_system.handle_failed_transactions()
    assert len(hostel_system.failed_transactions) == 0

def test_extra_services_in_booking(setup_hostel_system):
    hostel_system = setup_hostel_system
    extra_services = {"priority_check_in": 10, "meal_package": 15}
    hostel_system.make_booking("student003", "suite", "2025-03-01", "2025-03-10", surge=True, extra_services=extra_services)
    
    booking = hostel_system.students_bookings["student003"]
    assert booking.extra_services == extra_services

def test_transaction_creation(setup_hostel_system):
    hostel_system = setup_hostel_system
    student_id = "student004"
    room_type = "single"
    start_date = "2025-03-01"
    end_date = "2025-03-10"
    total_fee = 50 * 9 * 1.25
    extra_services = {"meal_package": 15}
    contract_conditions = {"non_refundable": True}
    
    transaction = hostel_system.create_transaction(student_id, room_type, start_date, end_date, total_fee, extra_services, contract_conditions)
    assert transaction.student_id == student_id
    assert transaction.room_type == room_type
    assert transaction.amount_paid == total_fee
    assert transaction.extra_services == extra_services
    assert transaction.contract_conditions == contract_conditions

# Test HostelBookingSystem class
@pytest.fixture
def hostel_system():

    fee_structure = {
        'single': 50,
        'double': 80,
        'suite': 120,
    }
    return HostelBookingSystem(fee_structure)

def test_initialize_system(hostel_system):
    assert len(hostel_system.blockchain.chain) == 1
    assert len(hostel_system.transaction_pool) == 0
    assert len(hostel_system.failed_transactions) == 0
    assert len(hostel_system.booking_waitlist) == 0

def test_calculate_fee_valid(hostel_system):
    total_fee = hostel_system.calculate_fee('single', '2025-03-01', '2025-03-10')
    assert total_fee == 562.5  

def test_calculate_fee_invalid_room_type(hostel_system):
    with pytest.raises(ValueError):
        hostel_system.calculate_fee('invalid_type', '2025-03-01', '2025-03-10')

def test_make_booking_successful(hostel_system):
    hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True, extra_services={"priority_check_in": 10})
    assert "student001" in hostel_system.students_bookings
    assert len(hostel_system.blockchain.chain) == 2

def test_make_booking_student_exists(hostel_system):
    hostel_system.make_booking("student001", "single", "2025-03-01", "2025-03-10", surge=True)
    with pytest.raises(ValueError):
        hostel_system.make_booking("student001", "double", "2025-03-05", "2025-03-12", surge=False)

def test_apply_discount_or_penalty_discount(hostel_system):
    hostel_system.make_booking("student002", "double", "2025-03-05", "2025-03-12", surge=False)
    total_fee = hostel_system.apply_discount_or_penalty(80, "student002")
    assert total_fee == 76.0  

def test_apply_discount_or_penalty_penalty(hostel_system):
    hostel_system.make_booking("student003", "single", "2025-02-01", "2025-02-10", surge=False)
    total_fee = hostel_system.apply_discount_or_penalty(50, "student003")
    assert total_fee > 50

def test_process_transaction_pool(hostel_system):
    hostel_system.make_booking("student004", "suite", "2025-03-10", "2025-03-15", surge=True)
    hostel_system.process_transaction_pool()
    assert len(hostel_system.transaction_pool) == 0

def test_add_tokens(hostel_system):
    hostel_system.add_tokens("student001", 100)
    assert hostel_system.token_balance["student001"] == 100

def test_redeem_tokens_successful(hostel_system):
    hostel_system.add_tokens("student001", 100)
    hostel_system.redeem_tokens("student001", 50)
    assert hostel_system.token_balance["student001"] == 50

def test_redeem_tokens_insufficient_balance(hostel_system):
    with pytest.raises(ValueError):
        hostel_system.redeem_tokens("student001", 100)

def test_create_transaction(hostel_system):
    transaction = hostel_system.create_transaction("student006", "suite", "2025-03-10", "2025-03-15", 600, {}, {})
    assert transaction.student_id == "student006"
    assert transaction.room_type == "suite"

def test_invalid_transaction(hostel_system):
    with pytest.raises(ValueError):
        hostel_system.create_transaction("student007", "single", "2025-03-01", "2025-03-10", -50, {}, {})

def test_new_block_added_on_successful_transaction(hostel_system):
    initial_block_count = len(hostel_system.blockchain.chain)
    hostel_system.make_booking("student008", "single", "2025-03-05", "2025-03-10", surge=False)
    new_block_count = len(hostel_system.blockchain.chain)
    assert new_block_count > initial_block_count

# Test Transaction class
def test_transaction_initialization():
    transaction = Transaction(
        student_id="student001",
        room_type="single",
        start_date="2025-03-01",
        end_date="2025-03-10",
        amount_paid=500,
        extra_services={"priority_check_in": 10},
        contract_conditions={"cancellation_policy": "non-refundable"}
    )
    
    assert transaction.student_id == "student001"
    assert transaction.room_type == "single"
    assert transaction.start_date == "2025-03-01"
    assert transaction.end_date == "2025-03-10"
    assert transaction.amount_paid == 500
    assert transaction.extra_services == {"priority_check_in": 10}
    assert transaction.contract_conditions == {"cancellation_policy": "non-refundable"}

def test_transaction_with_default_extra_services_and_conditions():
    transaction = Transaction(
        student_id="student002",
        room_type="double",
        start_date="2025-03-05",
        end_date="2025-03-12",
        amount_paid=800,
        extra_services=None,
        contract_conditions=None
    )
    
    assert transaction.extra_services == {}
    assert transaction.contract_conditions == {}

def test_transaction_invalid_amount_paid():
    with pytest.raises(ValueError):
        Transaction(
            student_id="student003",
            room_type="suite",
            start_date="2025-04-01",
            end_date="2025-04-05",
            amount_paid=-200,
            extra_services={"meal_package": 15},
            contract_conditions={"cancellation_policy": "non-refundable"}
        )

# Test Block class
def test_block_initialization():
    block = Block(index=1, timestamp=str(datetime.utcnow()), transactions=[], proof=100, 
                  previous_hash='1', contract_status='active')
    
    assert block.index == 1
    assert isinstance(block.timestamp, str)
    assert block.transactions == []
    assert block.proof == 100
    assert block.previous_hash == '1'
    assert block.nonce == 0
    assert block.block_status == 'valid'
    assert block.contract_status == 'active'

def test_block_with_empty_transactions():
    block = Block(index=2, timestamp=str(datetime.utcnow()), transactions=[], proof=200, 
                  previous_hash='1', contract_status='active')
    
    assert block.transactions == []
    assert block.contract_status == 'active'

def test_block_contract_status():
    block = Block(index=3, timestamp=str(datetime.utcnow()), transactions=[], proof=300, 
                  previous_hash='1', contract_status='expired')
    
    assert block.contract_status == 'expired'

def test_block_default_values():
    block = Block(index=4, timestamp=str(datetime.utcnow()), transactions=[], proof=400, 
                  previous_hash='2', contract_status='active')
    
    assert block.nonce == 0
    assert block.block_status == 'valid'

def test_block_with_non_default_values():
    block = Block(index=5, timestamp=str(datetime.utcnow()), transactions=['transaction_1'], proof=500, 
                  previous_hash='3', contract_status='terminated')
    
    assert block.index == 5
    assert block.transactions == ['transaction_1']
    assert block.proof == 500
    assert block.previous_hash == '3'
    assert block.contract_status == 'terminated'

def test_block_timestamp_format():
    block = Block(index=6, timestamp=str(datetime.utcnow()), transactions=[], proof=600, 
                  previous_hash='4', contract_status='active')
    
    try:
        datetime.strptime(block.timestamp, '%Y-%m-%d %H:%M:%S.%f')
    except ValueError:
        pytest.fail("Timestamp format is incorrect")

def test_block_previous_hash_format():
    block = Block(index=8, timestamp=str(datetime.utcnow()), transactions=[], proof=700, 
                  previous_hash='invalid_hash_format', contract_status='active')
    
    assert isinstance(block.previous_hash, str)
    assert block.previous_hash == 'invalid_hash_format'

# Test Blockchain class
def test_initial_chain():
    blockchain = Blockchain()
    assert len(blockchain.chain) == 1
    assert blockchain.chain[0].index == 1

def test_new_block_creation():
    blockchain = Blockchain()
    previous_chain_length = len(blockchain.chain)
    new_block = blockchain.new_block(proof=200)
    assert len(blockchain.chain) == previous_chain_length + 1
    assert new_block.index == previous_chain_length + 1

def test_new_transaction():
    blockchain = Blockchain()
    student_id = "student003"
    room_type = "single"
    start_date = "2025-03-01"
    end_date = "2025-03-10"
    amount_paid = 500
    extra_services = {"priority_check_in": 10}
    contract_conditions = {"cancellation_policy": "strict"}
    
    transaction_index = blockchain.new_transaction(
        student_id, room_type, start_date, end_date, amount_paid, extra_services, contract_conditions
    )
    assert transaction_index == 2
    assert len(blockchain.current_transactions) == 1

def test_last_block():
    blockchain = Blockchain()
    last_block = blockchain.last_block()
    assert last_block.index == 1

def test_hashing():
    blockchain = Blockchain()
    block = blockchain.chain[0]
    block_hash = blockchain.hash(block)
    assert isinstance(block_hash, str)
    assert len(block_hash) == 64  

def test_proof_of_work():
    blockchain = Blockchain()
    last_block = blockchain.last_block()
    last_proof = last_block.proof
    proof = blockchain.proof_of_work(last_proof)
    assert blockchain.valid_proof(last_proof, proof, difficulty=4)

def test_valid_proof():
    blockchain = Blockchain()
    last_block = blockchain.last_block()
    last_proof = last_block.proof
    valid_proof = blockchain.proof_of_work(last_proof)
    assert blockchain.valid_proof(last_proof, valid_proof, difficulty=4)

def test_new_block_with_custom_previous_hash():
    blockchain = Blockchain()
    previous_hash = "previous_block_hash_12345"
    new_block = blockchain.new_block(proof=300, previous_hash=previous_hash)
    assert new_block.previous_hash == previous_hash

def test_transaction_structure():
    blockchain = Blockchain()
    student_id = "student004"
    room_type = "suite"
    start_date = "2025-03-01"
    end_date = "2025-03-10"
    amount_paid = 1000
    transaction = blockchain.new_transaction(student_id, room_type, start_date, end_date, amount_paid)
    transaction_obj = blockchain.current_transactions[0]
    assert isinstance(transaction_obj, Transaction)
    assert transaction_obj.student_id == student_id
    assert transaction_obj.room_type == room_type


