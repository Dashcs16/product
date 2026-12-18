CREATE DATABASE IF NOT EXISTS product_management;
USE product_management;

CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(80) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL
);

INSERT INTO products (name, category, price, quantity) VALUES
('Wireless Mouse', 'Electronics', 599.00, 25),
('Notebook', 'Stationery', 50.00, 100),
('Water Bottle', 'Accessories', 249.00, 40);
