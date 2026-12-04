-- Day 6 mini project: only creates objects in bankdb; does not delete existing data.
CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_holder VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(20) NOT NULL,
    created_date DATE NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS transactions (
    txn_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    txn_type VARCHAR(10) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    txn_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(200),
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
) ENGINE=InnoDB;
