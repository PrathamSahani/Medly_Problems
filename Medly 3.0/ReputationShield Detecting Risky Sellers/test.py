import json
from collections import defaultdict, Counter

class SmartContract:
    def __init__(self, listings):
        self.listings = listings
        self.graph = defaultdict(list)
        self.blacklist = set()
        self.transaction_count = Counter()
        self.seller_reputation = defaultdict(lambda: 100)  # Default reputation score
        self.reports = defaultdict(int)
        self.logs = []
        self.verified_sellers = set()  # Stores verified sellers
        self.seller_risk_scores = defaultdict(int)  # Stores risk scores
        self.seller_history = defaultdict(list)  # Stores past reputation changes
        self.buyer_seller_interactions = defaultdict(set)  # Tracks buyer-seller pairs

        self.build_graph()
    
    def build_graph(self):
        """Builds a directed graph from the listings and tracks transaction counts."""
        for item, sellers in self.listings.items():
            for seller in sellers:
                self.graph[seller].append(item)
                self.graph[item].append(seller)
                self.transaction_count[seller] += 1

    def detect_fraud(self):
        """Detects fraudulent transactions using cycle detection in a directed graph."""
        visited = set()
        stack = set()
        fraud_cycles = []

        def dfs(node, path):
            if node in stack:  # Cycle detected
                cycle = path[path.index(node):]
                fraud_cycles.append(cycle)
                return
            if node in visited:
                return
            visited.add(node)
            stack.add(node)
            for neighbor in self.graph.get(node, []):
                dfs(neighbor, path + [neighbor])
            stack.remove(node)

        for node in self.graph:
            if node not in visited:
                dfs(node, [node])
        
        return fraud_cycles

    def verify_seller(self, seller):
        """Marks a seller as verified."""
        self.verified_sellers.add(seller)

    def check_blacklist(self, entity):
        """Checks if an entity is blacklisted."""
        return entity in self.blacklist

    def flag_suspicious_transactions(self):
        """Flags entities involved in excessive transactions in a short period."""
        flagged = {seller for seller, count in self.transaction_count.items() if count > 10}  # Threshold: 10
        self.blacklist.update(flagged)
        return flagged

    def check_reputation(self, seller):
        """Checks if a seller has a low reputation score (below 50)."""
        return self.seller_reputation[seller] < 50

    def detect_duplicate_listings(self):
        """Detects sellers listing the same item multiple times."""
        item_counts = Counter()
        duplicate_sellers = set()

        for item, sellers in self.listings.items():
            item_counts[item] += len(sellers)
            if item_counts[item] > 1:
                duplicate_sellers.update(sellers)

        return duplicate_sellers

    def report_seller(self, seller):
        """Allows users to report a suspicious seller."""
        self.reports[seller] += 1
        if self.reports[seller] >= 3:  # Threshold: 3 reports
            self.blacklist.add(seller)

    def track_reputation_changes(self, seller):
        """Tracks historical changes in reputation."""
        self.seller_history[seller].append(self.seller_reputation[seller])

    def assign_risk_score(self, seller):
        """Assigns a risk score to a seller based on various factors."""
        risk_score = 0

        if seller in self.blacklist:
            risk_score += 50
        if self.check_reputation(seller):
            risk_score += 30
        if seller in self.detect_duplicate_listings():
            risk_score += 20
        if self.transaction_count[seller] > 10:
            risk_score += 10

        self.seller_risk_scores[seller] = risk_score
        return risk_score

    def track_buyer_seller_interactions(self):
        """Tracks interactions between buyers and sellers to detect suspicious patterns."""
        for item, sellers in self.listings.items():
            for seller in sellers:
                for buyer in self.graph[seller]:
                    self.buyer_seller_interactions[seller].add(buyer)

    def export_blacklist(self):
        """Exports the blacklist for further analysis."""
        return list(self.blacklist)

    def process_listings(self, verify_items):
        """Processes listings, detects fraud, and checks seller credibility."""
        fraud_cycles = self.detect_fraud()
        fraudulent_entities = set(entity for cycle in fraud_cycles for entity in cycle)
        
        flagged_transactions = self.flag_suspicious_transactions()
        low_reputation_sellers = {seller for seller in self.listings if self.check_reputation(seller)}
        duplicate_sellers = self.detect_duplicate_listings()

        fraudulent_entities.update(flagged_transactions)
        fraudulent_entities.update(low_reputation_sellers)
        fraudulent_entities.update(duplicate_sellers)

        verified_listings = [item for item in verify_items if item not in fraudulent_entities]

        errors = []
        for cycle in fraud_cycles:
            errors.append({
                "type": "cycle_detected",
                "entities": cycle,
                "message": "Transaction cycle detected, indicating possible scam activity."
            })

        for seller in flagged_transactions:
            errors.append({
                "type": "transaction_spam",
                "seller": seller,
                "message": "Seller flagged for excessive transactions in a short time."
            })

        for seller in low_reputation_sellers:
            errors.append({
                "type": "low_reputation",
                "seller": seller,
                "message": "Seller has a low reputation score."
            })

        for seller in duplicate_sellers:
            errors.append({
                "type": "duplicate_listings",
                "seller": seller,
                "message": "Seller is posting the same item multiple times."
            })

        for seller in self.listings:
            risk_score = self.assign_risk_score(seller)
            if risk_score > 50:
                errors.append({
                    "type": "high_risk_seller",
                    "seller": seller,
                    "risk_score": risk_score,
                    "message": "Seller has a high fraud risk score."
                })

        for seller in self.buyer_seller_interactions:
            if len(self.buyer_seller_interactions[seller]) < 2:  # Seller only interacts with 1 buyer
                errors.append({
                    "type": "restricted_buyer_interactions",
                    "seller": seller,
                    "message": "Seller only transacts with a limited number of buyers, possible fraud."
                })

        self.logs.append({
            "verified_listings": verified_listings,
            "errors": errors
        })

        return {
            "verified_listings": verified_listings,
            "errors": errors,
            "blacklist": self.export_blacklist()
        }

# Example Input
input_data = {
    "listings": {
        "Sneaker1": ["SellerA"],
        "SellerA": ["FakeBuyerB"],
        "FakeBuyerB": ["Sneaker1"],  # Fake transaction loop detected
        "TShirtZ": ["SellerC", "SellerD"],  # Duplicate listings
        "LuxuryWatch": ["ScamSeller"],
        "ScamSeller": ["BuyerX"],
        "BuyerX": ["LuxuryWatch"]
    },
    "verify": ["Sneaker1", "TShirtZ", "LuxuryWatch"]
}

contract = SmartContract(input_data["listings"])
output = contract.process_listings(input_data["verify"])

# Print Output
print(json.dumps(output, indent=4))
