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