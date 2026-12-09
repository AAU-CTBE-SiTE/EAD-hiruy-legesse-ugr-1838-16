CREATE DATABASE IF NOT EXISTS enterprise_lab_db;
USE enterprise_lab_db;

CREATE TABLE IF NOT EXISTS customers (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    category VARCHAR(100) NOT NULL,
    price DOUBLE NOT NULL,
    stock INT NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    price DOUBLE NOT NULL,
    customer_id VARCHAR(50) NOT NULL
);

INSERT IGNORE INTO customers (id, name, email) VALUES
('101', 'Abebe Kebede', 'abebe.101@example.com'),
('102', 'Sara Tesfaye', 'sara.102@example.com'),
('103', 'Dawit Bekele', 'dawit.103@example.com');

INSERT IGNORE INTO products (id, name, category, price, stock) VALUES
(1, 'Samsung 29', 'Electronics', 1299.99, 15),
(2, 'MacBook Pro 14', 'Computers', 1999.00, 10),
(3, 'Logitech MX Master 3S', 'Accessories', 99.99, 40),
(4, 'Sony WH-1000XM5', 'Audio', 349.99, 25);

INSERT IGNORE INTO orders (id, product_name, quantity, price, customer_id) VALUES
(1, 'MacBook Pro 14', 1, 1999.00, '101'),
(2, 'Logitech MX Master 3S', 2, 99.99, '101'),
(3, 'Sony WH-1000XM5', 1, 349.99, '101'),
(4, 'Samsung 29', 1, 1299.99, '102'),
(5, 'Logitech MX Master 3S', 1, 99.99, '102'),
(6, 'Samsung 29', 2, 1299.99, '103');
