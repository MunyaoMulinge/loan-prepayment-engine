USE presta_loan_engine;

-- Sample base loan: 1,000,000 at 12% per annum for 60 months starting 2024-01-01
-- The schedule will be generated programmatically; this seed only creates the loan header.
INSERT INTO loans (principal_amount, annual_interest_rate, tenor_months, monthly_emi, start_date, status, created_at)
SELECT 1000000.00, 12.0000, 60, 22244.45, '2024-01-01', 'ACTIVE', CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM loans WHERE principal_amount = 1000000.00 AND annual_interest_rate = 12.0000 AND tenor_months = 60
);
