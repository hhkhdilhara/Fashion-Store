CREATE DATABASE IF NOT EXISTS fashion_store; 
USE fashion_store; 
CREATE TABLE users ( 
user_id INT AUTO_INCREMENT PRIMARY KEY, 
username VARCHAR(50) NOT NULL UNIQUE, 
password_hash CHAR(64) NOT NULL 
); 
 
CREATE TABLE products ( 
  product_id INT AUTO_INCREMENT PRIMARY KEY, 
  name VARCHAR(100) NOT NULL, 
  category VARCHAR(20) NOT NULL, 
  size VARCHAR(10) NOT NULL, 
  price DECIMAL(10,2) NOT NULL, 
  stock INT NOT NULL 
); 
 
CREATE TABLE sales ( 
  sale_id INT AUTO_INCREMENT PRIMARY KEY, 
  product_id INT NOT NULL, 
  customer_name VARCHAR(100) NOT NULL, 
  quantity INT NOT NULL, 
  total DECIMAL(10,2) NOT NULL, 
  sale_date DATETIME DEFAULT CURRENT_TIMESTAMP, 
  FOREIGN KEY (product_id) REFERENCES products(product_id) 
); 
 
INSERT INTO users (username, password_hash) VALUES ('admin', SHA2('admin123', 
256)); 
INSERT INTO products (name, category, size, price, stock) VALUES 
 ('Denim Jacket', 'Men', 'L', 59.90, 10), 
 ('Summer Dress', 'Women', 'M', 39.50, 4), 
 ('Hoodie', 'Kids', 'S', 24.00, 15); 