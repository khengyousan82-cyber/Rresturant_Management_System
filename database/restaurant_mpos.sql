-- -- ==========================================
-- -- Restaurant MPOS Management System Database
-- -- ==========================================

-- DROP DATABASE IF EXISTS restaurant_mpos;
-- CREATE DATABASE restaurant_mpos;
-- USE restaurant_mpos;

-- -- ==========================
-- -- USERS TABLE
-- -- ==========================
-- CREATE TABLE users (
--     user_id INT AUTO_INCREMENT PRIMARY KEY,
--     username VARCHAR(50) NOT NULL UNIQUE,
--     password VARCHAR(255) NOT NULL,
--     full_name VARCHAR(100) NOT NULL,
--     role ENUM('ADMIN','SELLER') NOT NULL,
--     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
-- );

-- -- ==========================
-- -- CUSTOMERS TABLE
-- -- ==========================
-- CREATE TABLE customers (
--     customer_id INT AUTO_INCREMENT PRIMARY KEY,
--     customer_name VARCHAR(100) NOT NULL,
--     phone VARCHAR(20),
--     email VARCHAR(100),
--     address TEXT,
--     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
-- );

-- -- ==========================
-- -- MENU TABLE
-- -- ==========================
-- CREATE TABLE menu (
--     menu_id INT AUTO_INCREMENT PRIMARY KEY,
--     menu_name VARCHAR(100) NOT NULL,
--     category ENUM('Food','Drink','Dessert') NOT NULL,
--     price DECIMAL(10,2) NOT NULL,
--     stock INT DEFAULT 0,
--     status ENUM('Available','Unavailable') DEFAULT 'Available'
-- );

-- -- ==========================
-- -- ORDERS TABLE
-- -- ==========================
-- CREATE TABLE orders (
--     order_id INT AUTO_INCREMENT PRIMARY KEY,
--     customer_id INT NOT NULL,
--     seller_id INT NOT NULL,
--     order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
--     total_amount DECIMAL(10,2) DEFAULT 0,
--     status ENUM('Pending','Preparing','Completed','Cancelled')
--            DEFAULT 'Pending',

--     CONSTRAINT fk_customer
--         FOREIGN KEY (customer_id)
--         REFERENCES customers(customer_id)
--         ON UPDATE CASCADE
--         ON DELETE RESTRICT,

--     CONSTRAINT fk_seller
--         FOREIGN KEY (seller_id)
--         REFERENCES users(user_id)
--         ON UPDATE CASCADE
--         ON DELETE RESTRICT
-- );

-- -- ==========================
-- -- ORDER DETAILS TABLE
-- -- ==========================
-- CREATE TABLE order_details (
--     detail_id INT AUTO_INCREMENT PRIMARY KEY,
--     order_id INT NOT NULL,
--     menu_id INT NOT NULL,
--     quantity INT NOT NULL,
--     price DECIMAL(10,2) NOT NULL,
--     subtotal DECIMAL(10,2) NOT NULL,

--     CONSTRAINT fk_order
--         FOREIGN KEY (order_id)
--         REFERENCES orders(order_id)
--         ON UPDATE CASCADE
--         ON DELETE CASCADE,

--     CONSTRAINT fk_menu
--         FOREIGN KEY (menu_id)
--         REFERENCES menu(menu_id)
--         ON UPDATE CASCADE
--         ON DELETE RESTRICT
-- );

-- -- ==========================
-- -- SAMPLE USERS
-- -- ==========================
-- INSERT INTO users(username,password,full_name,role) VALUES
-- ('admin','123456','System Administrator','ADMIN'),
-- ('seller1','123456','John Seller','SELLER'),
-- ('seller2','123456','David Seller','SELLER');

-- -- ==========================
-- -- SAMPLE CUSTOMERS
-- -- ==========================
-- INSERT INTO customers(customer_name,phone,email,address) VALUES
-- ('Walk In Customer','000000000','','Restaurant'),
-- ('Alice','012345678','alice@gmail.com','Phnom Penh'),
-- ('Bob','098765432','bob@gmail.com','Siem Reap');

-- -- ==========================
-- -- SAMPLE MENU
-- -- ==========================
-- INSERT INTO menu(menu_name,category,price,stock,status) VALUES
-- ('Fried Rice','Food',3.50,100,'Available'),
-- ('Burger','Food',4.50,50,'Available'),
-- ('Pizza','Food',8.00,30,'Available'),
-- ('Coffee','Drink',2.00,100,'Available'),
-- ('Milk Tea','Drink',2.50,80,'Available'),
-- ('Coca Cola','Drink',1.50,120,'Available'),
-- ('Ice Cream','Dessert',3.00,40,'Available');

-- -- ==========================
-- -- SAMPLE ORDER
-- -- ==========================
-- INSERT INTO orders(customer_id,seller_id,total_amount,status)
-- VALUES
-- (1,2,9.00,'Completed');

-- -- ==========================
-- -- SAMPLE ORDER DETAILS
-- -- ==========================
-- INSERT INTO order_details(order_id,menu_id,quantity,price,subtotal)
-- VALUES
-- (1,1,2,3.50,7.00),
-- (1,4,1,2.00,2.00);

-- -- ==========================
-- -- TEST QUERY
-- -- ==========================

-- SELECT
--     o.order_id,
--     c.customer_name,
--     u.full_name AS seller,
--     m.menu_name,
--     od.quantity,
--     od.subtotal
-- FROM orders o
-- JOIN customers c ON o.customer_id = c.customer_id
-- JOIN users u ON o.seller_id = u.user_id
-- JOIN order_details od ON o.order_id = od.order_id
-- JOIN menu m ON od.menu_id = m.menu_id;