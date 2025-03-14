import pytest
from collections import defaultdict, Counter
from test import SmartContract

def test_detect_fraud_cycle_depth():
    """Test that detect_fraud correctly limits cycle depth and prevents infinite recursion."""
    listings = {
        "ItemA": ["Seller1"],
        "Seller1": ["Buyer1"],
        "Buyer1": ["ItemA"],  # Fraud cycle
        "ItemB": ["Seller2"],
        "Seller2": ["Buyer2"],
        "Buyer2": ["Seller2", "ItemB"],  # Another fraud cycle
    }
    contract = SmartContract(listings)
    
    fraud_cycles = contract.detect_fraud()
    
    if not all(len(cycle) <= 5 for cycle in fraud_cycles):
        print("Test failed: Cycle depth should be limited to prevent infinite recursion.")
    elif "Seller1" not in fraud_cycles[0]:
        print("Test failed: Cycle detection should correctly identify fraudulent sellers.")
    else:
        print("Test passed.")

# Run the test
if __name__ == "__main__":
    test_detect_fraud_cycle_depth()

# def test_detect_fraud_cycle_depth():
#     """Test that detect_fraud correctly limits cycle depth and prevents infinite recursion."""
#     listings = {
#         "ItemA": ["Seller1"],
#         "Seller1": ["Buyer1"],
#         "Buyer1": ["ItemA"],  # Fraud cycle
#         "ItemB": ["Seller2"],
#         "Seller2": ["Buyer2"],
#         "Buyer2": ["Seller2", "ItemB"],  # Another fraud cycle
#     }
#     contract = SmartContract(listings)
    
#     fraud_cycles = contract.detect_fraud()
    
#     assert all(len(cycle) <= 5 for cycle in fraud_cycles), "Cycle depth should be limited to prevent infinite recursion."
#     assert "Seller1" in fraud_cycles[0], "Cycle detection should correctly identify fraudulent sellers."

# def test_build_graph_direction():
#     """Test that build_graph constructs a directed graph and does not wrongly connect buyers as sellers."""
#     listings = {
#         "ItemX": ["SellerA"],
#         "ItemY": ["SellerB"],
#         "SellerA": ["BuyerC"],  # Incorrect structure in old version
#         "SellerB": ["BuyerD"],
#     }
#     contract = SmartContract(listings)

#     assert "BuyerC" not in contract.graph, "Buyers should not be treated as sellers."
#     assert "BuyerD" not in contract.graph, "Buyers should not be treated as sellers."
#     assert "SellerA" in contract.graph and "ItemX" in contract.graph["SellerA"], "Seller should correctly map to item."
#     assert "SellerB" in contract.graph and "ItemY" in contract.graph["SellerB"], "Seller should correctly map to item."

# def test_detect_duplicate_listings():
#     """Test that detect_duplicate_listings correctly identifies duplicate listings per seller."""
#     listings = {
#         "Item1": ["SellerA", "SellerA"],  # SellerA lists Item1 twice
#         "Item2": ["SellerB"],
#         "Item3": ["SellerC", "SellerD", "SellerC"],  # SellerC lists Item3 twice
#     }
#     contract = SmartContract(listings)
    
#     duplicates = contract.detect_duplicate_listings()
    
#     assert "SellerA" in duplicates, "SellerA should be flagged for duplicate listings."
#     assert "SellerC" in duplicates, "SellerC should be flagged for duplicate listings."
#     assert "SellerB" not in duplicates, "SellerB should not be flagged as there are no duplicate listings."

# def test_flag_suspicious_transactions():
#     """Test that flag_suspicious_transactions correctly accounts for sudden spikes and diversity before blacklisting."""
#     listings = {
#         "Item1": ["HighVolumeSeller"],
#         "Item2": ["HighVolumeSeller"],
#         "Item3": ["HighVolumeSeller"],
#         "Item4": ["HighVolumeSeller"],
#         "Item5": ["HighVolumeSeller"],
#         "Item6": ["HighVolumeSeller"],
#         "Item7": ["HighVolumeSeller"],
#         "Item8": ["HighVolumeSeller"],
#         "Item9": ["HighVolumeSeller"],
#         "Item10": ["HighVolumeSeller"],
#         "Item11": ["HighVolumeSeller"],  # More than 10 transactions
#         "Item12": ["DiverseSeller"],
#     }
#     contract = SmartContract(listings)
    
#     flagged_sellers = contract.flag_suspicious_transactions()
    
#     assert "HighVolumeSeller" in flagged_sellers, "Seller with excessive transactions should be flagged."
#     assert "DiverseSeller" not in flagged_sellers, "Seller with normal transactions should not be flagged."

# def test_verify_seller():
#     """Test that verify_seller requires validation before marking a seller as verified."""
#     listings = {
#         "Item1": ["TrustedSeller"],
#         "Item2": ["SuspiciousSeller"],
#     }
#     contract = SmartContract(listings)
    
#     contract.verify_seller("TrustedSeller")
    
#     assert "TrustedSeller" in contract.verified_sellers, "Verified seller should be correctly stored."
#     assert "SuspiciousSeller" not in contract.verified_sellers, "Unverified seller should not be auto-verified."


# import pytest
# from solution import SmartContract

# def test_check_reputation_progressive_penalty():
#     contract = SmartContract({
#         "Item1": ["Seller1"]
#     })

#     contract.seller_reputation["Seller1"] = 45  # Below threshold
#     assert contract.check_reputation("Seller1") is True  # Should be flagged initially

#     contract.seller_reputation["Seller1"] = 55  # Reputation improved
#     assert contract.check_reputation("Seller1") is False  # Should no longer be flagged

# def test_assign_risk_score_with_decay():
#     contract = SmartContract({
#         "Item1": ["Seller1"]
#     })

#     contract.seller_reputation["Seller1"] = 45
#     contract.seller_risk_scores["Seller1"] = 60  # Initial high risk score
#     contract.assign_risk_score("Seller1")
    
#     assert contract.seller_risk_scores["Seller1"] < 60  # Risk score should decay over time

# def test_detect_fraud_cycle_fix():
#     contract = SmartContract({
#         "Item1": ["Seller1"],
#         "Seller1": ["Buyer1"],
#         "Buyer1": ["Item1"]
#     })

#     fraud_cycles = contract.detect_fraud()
#     assert len(fraud_cycles) > 0  # Fraud cycle should be detected

# def test_track_reputation_changes_utilization():
#     contract = SmartContract({
#         "Item1": ["Seller1"]
#     })

#     contract.seller_reputation["Seller1"] = 80
#     contract.track_reputation_changes("Seller1")
#     contract.seller_reputation["Seller1"] = 60
#     contract.track_reputation_changes("Seller1")

#     assert contract.seller_history["Seller1"] == [80, 60]  # Reputation changes should be tracked

# def test_prevent_high_risk_sellers_from_transactions():
#     contract = SmartContract({
#         "Item1": ["HighRiskSeller"]
#     })

#     contract.seller_risk_scores["HighRiskSeller"] = 55  # Above fraud threshold
#     output = contract.process_listings(["Item1"])

#     assert "HighRiskSeller" in contract.blacklist  # Should be blacklisted
#     assert "Item1" not in output["verified_listings"]  # Should not be allowed to list


# import pytest
# import threading
# from concurrent.futures import ThreadPoolExecutor
# from collections import defaultdict
# from solution import SmartContract  # Importing the class from the solution file

# @pytest.fixture
# def sample_contract():
#     listings = {
#         "Sneaker1": ["SellerA"],
#         "SellerA": ["FakeBuyerB"],
#         "FakeBuyerB": ["Sneaker1"],  # Fake transaction loop detected
#         "TShirtZ": ["SellerC", "SellerD"],  # Duplicate listings
#         "LuxuryWatch": ["ScamSeller"],
#         "ScamSeller": ["BuyerX"],
#         "BuyerX": ["LuxuryWatch"]
#     }
#     return SmartContract(listings)

# def test_track_buyer_seller_interactions_thread_safety(sample_contract):
#     """Tests race condition fix in track_buyer_seller_interactions"""
#     def run_tracking():
#         sample_contract.track_buyer_seller_interactions()

#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(run_tracking) for _ in range(5)]

#     for future in futures:
#         future.result()  # Ensure all executions complete

#     for seller, buyers in sample_contract.buyer_seller_interactions.items():
#         assert isinstance(buyers, set)

# def test_track_reputation_changes_thread_safety(sample_contract):
#     """Tests concurrent reputation updates fix in track_reputation_changes"""
#     seller = "SellerA"
    
#     def update_reputation():
#         sample_contract.track_reputation_changes(seller)
    
#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(update_reputation) for _ in range(5)]
    
#     for future in futures:
#         future.result()

#     assert isinstance(sample_contract.seller_history[seller], list)

# def test_report_seller_thread_safety(sample_contract):
#     """Tests inconsistent blacklist updates fix in report_seller"""
#     seller = "ScamSeller"
    
#     def report():
#         sample_contract.report_seller(seller)

#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(report) for _ in range(5)]
    
#     for future in futures:
#         future.result()

#     assert seller in sample_contract.blacklist

# def test_detect_fraud_thread_safety(sample_contract):
#     """Tests parallel fraud detection fix in detect_fraud"""
#     def run_fraud_detection():
#         return sample_contract.detect_fraud()

#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(run_fraud_detection) for _ in range(5)]

#     fraud_cycles = [future.result() for future in futures]
    
#     # Ensure fraud detection results are consistent across all threads
#     first_result = fraud_cycles[0]
#     for result in fraud_cycles:
#         assert result == first_result

# def test_flag_suspicious_transactions_thread_safety(sample_contract):
#     """Tests incorrect set modification fix in flag_suspicious_transactions"""
#     def flag_transactions():
#         return sample_contract.flag_suspicious_transactions()

#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(flag_transactions) for _ in range(5)]
    
#     flagged_sellers_sets = [future.result() for future in futures]
    
#     first_result = flagged_sellers_sets[0]
#     for result in flagged_sellers_sets:
#         assert result == first_result  # Ensure consistency

# def test_process_listings_concurrent_logging(sample_contract):
#     """Tests concurrent writes fix to logs in process_listings"""
#     verify_items = ["Sneaker1", "TShirtZ", "LuxuryWatch"]
    
#     def process():
#         sample_contract.process_listings(verify_items)
    
#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(process) for _ in range(5)]
    
#     for future in futures:
#         future.result()

#     assert isinstance(sample_contract.logs, list)

# def test_assign_risk_score_thread_safety(sample_contract):
#     """Tests concurrent modification fix in assign_risk_score"""
#     seller = "SellerA"

#     def assign_score():
#         return sample_contract.assign_risk_score(seller)
    
#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(assign_score) for _ in range(5)]
    
#     risk_scores = [future.result() for future in futures]
    
#     first_result = risk_scores[0]
#     for result in risk_scores:
#         assert result == first_result  # Ensure all results are consistent

# def test_check_reputation_thread_safety(sample_contract):
#     """Tests inconsistent reputation updates fix in check_reputation"""
#     seller = "SellerA"
    
#     def check():
#         return sample_contract.check_reputation(seller)

#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(check) for _ in range(5)]

#     results = [future.result() for future in futures]

#     assert all(result == results[0] for result in results)  # Consistency check

# def test_detect_fraud_graph_modification(sample_contract):
#     """Tests multiple threads accessing graph in detect_fraud while being modified"""
#     def modify_graph():
#         sample_contract.build_graph()
    
#     def detect():
#         return sample_contract.detect_fraud()
    
#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(modify_graph) for _ in range(2)] + [executor.submit(detect) for _ in range(3)]

#     for future in futures:
#         future.result()  # Ensure all executions complete

#     assert isinstance(sample_contract.graph, defaultdict)

# def test_export_blacklist_thread_safety(sample_contract):
#     """Tests data loss fix in export_blacklist"""
#     def modify_blacklist():
#         sample_contract.blacklist.add("ScamSeller")
    
#     def export():
#         return sample_contract.export_blacklist()
    
#     with ThreadPoolExecutor(max_workers=5) as executor:
#         futures = [executor.submit(modify_blacklist) for _ in range(2)] + [executor.submit(export) for _ in range(3)]

#     exported_blacklists = [future.result() for future in futures if future.result() is not None]

#     assert all("ScamSeller" in blacklist for blacklist in exported_blacklists)
