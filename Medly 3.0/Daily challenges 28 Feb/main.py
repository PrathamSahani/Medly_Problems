import hashlib

class Block:
    def __init__(self, index, previous_hash, sender, receiver, amount, charge_cycles, network="Ethereum", transaction_fee=1, approvals=None, metadata=None):
        self.index = index
        self.previous_hash = previous_hash
        self.sender = sender
        self.receiver = receiver
        self.amount = amount
        self.charge_cycles = charge_cycles
        self.network = network
        self.transaction_fee = transaction_fee
        self.approvals = approvals if approvals else []
        self.metadata = metadata if metadata else {}
        self.hash = self.calculate_hash()

    def calculate_hash(self):
        data = f"{self.index}{self.previous_hash}{self.sender}{self.receiver}{self.amount}{self.charge_cycles}{self.transaction_fee}{self.network}{''.join(self.approvals)}{str(self.metadata)}"
        return hashlib.sha256(data.encode()).hexdigest()
    
class SmartContract:
    NETWORK_CONVERSION = {"Ethereum": 1.0, "Solana": 0.9, "Polygon": 1.1, "Binance": 0.95, "Avalanche": 1.05}

    @staticmethod
    def validate_transaction(sender, receiver, amount, users):
        if sender not in users or receiver not in users:
            return False, "User not registered"
        if users[sender]["battery"] < amount:
            return False, "Insufficient battery power"
        if users[sender]["reputation"] < 40:
            return False, "Low reputation score"
        return True, "Transaction approved"

    @staticmethod
    def calculate_interest(borrower, amount):
        credit_score = borrower.get("credit", 50)
        interest_rate = 0.02 if credit_score > 80 else 0.05
        return round(amount * interest_rate, 2)

    @staticmethod
    def zk_rollup_proof(sender, battery_level):
        proof = hashlib.sha256(f"{sender}{battery_level}".encode()).hexdigest()
        return f"zk-Proof-{proof[:10]}"

    @staticmethod
    def calculate_network_fee(network, amount):
        fee_rates = {"Ethereum": 0.01, "Solana": 0.005, "Polygon": 0.007, "Binance": 0.006, "Avalanche": 0.008}
        return round(amount * fee_rates.get(network, 0.01), 2)

    @staticmethod
    def validate_metadata(metadata):
        if "battery_type" not in metadata or "manufacturer" not in metadata:
            return False, "Invalid metadata"
        return True, "Metadata validated"
    
class User:
    def __init__(self, name, battery, tokens=0, network="Ethereum", metadata=None):
        self.name = name
        self.battery = battery
        self.tokens = tokens
        self.charge_cycles = 0
        self.reputation = 50
        self.credit = 60
        self.network = network
        self.metadata = metadata if metadata else {}
        
class Loan:
    def __init__(self, borrower, amount, interest):
        self.borrower = borrower
        self.amount = amount
        self.interest = interest
        
        
class Transaction:
    def __init__(self, sender, receiver, amount, charge_cycles, network="Ethereum", metadata=None):
        self.sender = sender
        self.receiver = receiver
        self.amount = amount
        self.charge_cycles = charge_cycles
        self.network = network
        self.metadata = metadata if metadata else {}
        
class NetworkStats:
    def __init__(self):
        self.stats = {"Ethereum": 0, "Solana": 0, "Polygon": 0, "Binance": 0, "Avalanche": 0}

    def update(self, network):
        self.stats[network] += 1

    def display(self):
        print("\n Network Statistics:")
        for network, count in self.stats.items():
            print(f" {network}: {count} transactions")
            
            
class FraudDetection:
    def __init__(self, users):
        self.users = users
        self.suspicious_users = set()
        self.blacklist = set()

    def detect_fraud(self, user):
        if user in self.users:
            zk_proof = SmartContract.zk_rollup_proof(user, self.users[user]["battery"])
            print(f"Battery Proof for {user}: {zk_proof}")

            if self.users[user]["battery"] > 15000:
                self.suspicious_users.add(user)
                print(f"{user} flagged for fraud!")

    def vote_blacklist(self, suspect):
        if suspect in self.suspicious_users:
            votes = sum(1 for user in self.users if self.users[user]["reputation"] > 70)
            if votes >= 3:
                self.blacklist.add(suspect)
                print(f"{suspect} has been blacklisted.")
                
class Blockchain:
    def __init__(self):
        self.chain = [self.create_genesis_block()]
        self.users = {}
        self.leased_power = {}
        self.loan_requests = {}
        self.pending_transactions = []
        self.network_stats = NetworkStats()
        self.fraud_detection = FraudDetection(self.users)

    def create_genesis_block(self):
        return Block(0, "0", "Genesis", "Genesis", 0, 0)

    def get_latest_block(self):
        return self.chain[-1]

    def add_block(self, sender, receiver, amount, charge_cycles, network="Ethereum", approvals=None, metadata=None):
        if sender in self.fraud_detection.blacklist:
            print(f"Transaction denied! {sender} is blacklisted.")
            return
        
        previous_hash = self.get_latest_block().hash
        new_index = len(self.chain)

        valid, message = SmartContract.validate_transaction(sender, receiver, amount, self.users)
        if not valid:
            print(f"Transaction failed: {message}")
            return

        if metadata:
            valid_metadata, metadata_message = SmartContract.validate_metadata(metadata)
            if not valid_metadata:
                print(f"Metadata validation failed: {metadata_message}")
                return

        conversion_rate = SmartContract.NETWORK_CONVERSION.get(network, 1)
        converted_amount = round(amount * conversion_rate)

        network_fee = SmartContract.calculate_network_fee(network, converted_amount)
        total_amount = converted_amount - network_fee

        self.users[sender]["battery"] -= amount
        self.users[sender]["tokens"] += total_amount * 0.1
        self.users[receiver]["battery"] += total_amount
        self.users[sender]["charge_cycles"] += 1
        self.users[sender]["credit"] = max(30, self.users[sender].get("credit", 50) - 2)  

        self.network_stats.update(network)

        new_block = Block(new_index, previous_hash, sender, receiver, total_amount, charge_cycles, network, network_fee, approvals, metadata)
        self.chain.append(new_block)

        print(f"{sender} → {receiver}: {total_amount}mAh, Network: {network}, Fee: {network_fee} tokens")

    def register_user(self, name, battery, tokens=0, network="Ethereum", metadata=None):
        if name in self.users:
            print("User already exists")
            return

        self.users[name] = {
            "battery": battery,
            "tokens": tokens,
            "charge_cycles": 0,
            "reputation": 50,
            "credit": 60,
            "network": network,
            "metadata": metadata if metadata else {}
        }
        print(f"{name} registered with {battery}mAh, {tokens} tokens")

    def request_loan(self, borrower, amount):
        print(f"{borrower} is requesting a loan of {amount}mAh...")
        if borrower in self.fraud_detection.blacklist:
            print(f"{borrower} is blacklisted and cannot request loans.")
            return
        
        interest = SmartContract.calculate_interest(self.users[borrower], amount)
        self.loan_requests[borrower] = Loan(borrower, amount, interest)
        print(f"Loan request approved. Interest: {interest} tokens")

    def approve_loan(self, lender, borrower):
        if borrower not in self.loan_requests:
            print(f"No loan request found for {borrower}")
            return
        
        loan = self.loan_requests.pop(borrower)
        total_amount = loan.amount + loan.interest

        if self.users[lender]["battery"] < loan.amount:
            print(f"{lender} has insufficient battery to approve the loan.")
            return

        print(f"{lender} granted {loan.amount}mAh to {borrower}, Total Due: {total_amount}mAh")
        self.add_block(lender, borrower, loan.amount, charge_cycles=5)

    def add_pending_transaction(self, sender, receiver, amount, charge_cycles, network="Ethereum", metadata=None):
        self.pending_transactions.append(Transaction(sender, receiver, amount, charge_cycles, network, metadata))
        print(f"Added pending transaction: {sender} → {receiver}, {amount}mAh")

    def process_pending_transactions(self):
        print("\nProcessing pending transactions...")
        for transaction in self.pending_transactions:
            self.add_block(**transaction.__dict__)
        self.pending_transactions.clear()

    def display_users(self):
        print("\n Users:")
        for user, data in self.users.items():
            print(f"👤 {user}: Battery={data['battery']}mAh, Tokens={data['tokens']}, Reputation={data['reputation']}, Credit={data['credit']}, Network={data['network']}")

    def display_chain(self):
        print("\n Blockchain Ledger:")
        for block in self.chain:
            print(f"🔗 {block.index}: {block.sender} → {block.receiver}, {block.amount}mAh, Hash: {block.hash}, Network: {block.network}")
            
network = Blockchain()
network.register_user("Alice", 5000, metadata={"battery_type": "Li-ion", "manufacturer": "Tesla"})
network.register_user("Bob", 2000, metadata={"battery_type": "NiMH", "manufacturer": "Panasonic"})

network.request_loan("Bob", 1000)
network.approve_loan("Alice", "Bob")
network.fraud_detection.detect_fraud("Alice")
network.fraud_detection.vote_blacklist("Alice")
network.display_users()
network.display_chain()
network.network_stats.display()

network.add_pending_transaction("Alice", "Bob", 500, 3, network="Solana")
network.add_pending_transaction("Bob", "Alice", 300, 2, network="Polygon")
network.process_pending_transactions()

network.display_chain()
network.network_stats.display()