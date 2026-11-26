DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    city VARCHAR(50),
    gender TINYINT,
    bank_account VARCHAR(16),
    role TINYINT,
    status TINYINT,
    merchant_level INT,
    business_license_url VARCHAR(255),
    id_card_url VARCHAR(255),
    balance DECIMAL(10,2),
    points INT,
    created_at DATETIME,
    updated_at DATETIME
);
