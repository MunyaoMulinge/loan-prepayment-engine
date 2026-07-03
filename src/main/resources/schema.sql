CREATE DATABASE IF NOT EXISTS presta_loan_engine CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE presta_loan_engine;

CREATE TABLE IF NOT EXISTS loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    principal_amount DECIMAL(19, 2) NOT NULL,
    annual_interest_rate DECIMAL(19, 4) NOT NULL,
    tenor_months INT NOT NULL,
    monthly_emi DECIMAL(19, 2) NOT NULL,
    start_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS loan_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    installment_number INT NOT NULL,
    due_date DATE NOT NULL,
    opening_balance DECIMAL(19, 2) NOT NULL,
    emi_amount DECIMAL(19, 2) NOT NULL,
    principal_component DECIMAL(19, 2) NOT NULL,
    interest_component DECIMAL(19, 2) NOT NULL,
    closing_balance DECIMAL(19, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    partially_paid_amount DECIMAL(19, 2) DEFAULT 0.00,
    FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE,
    UNIQUE KEY uk_loan_installment (loan_id, installment_number)
);

CREATE TABLE IF NOT EXISTS loan_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    transaction_date DATE NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    prepayment_strategy VARCHAR(30),
    installment_number INT,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE
);
