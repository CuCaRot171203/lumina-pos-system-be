-- ========================
-- CREATE DATABASE
-- ========================
CREATE DATABASE IF NOT EXISTS pos_system;
USE pos_system;

-- ========================
-- USERS
-- ========================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255),

    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    address VARCHAR(255),
    social_link VARCHAR(255),

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ========================
-- ROLES
-- ========================
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(20)
);

-- ========================
-- USER ROLES
-- ========================
CREATE TABLE user_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    role_id BIGINT,

    UNIQUE(user_id, role_id),

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- ========================
-- CATEGORIES
-- ========================
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100)
);

-- ========================
-- PRODUCTS
-- ========================
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150),

    price DECIMAL(10,2),
    quantity INT,
    product_url VARCHAR(500),

    category_id BIGINT,
    status TINYINT DEFAULT 1,

    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- ========================
-- CUSTOMERS
-- ========================
CREATE TABLE customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    phone VARCHAR(20)
);

-- ========================
-- TABLES (bàn)
-- ========================
CREATE TABLE tables (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    status TINYINT
);

-- ========================
-- ORDERS
-- ========================
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT,
    table_id BIGINT,
    customer_id BIGINT,

    total_price DECIMAL(10,2),
    status TINYINT,

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (table_id) REFERENCES tables(id),
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- ========================
-- ORDER ITEMS
-- ========================
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    order_id BIGINT,
    product_id BIGINT,

    quantity INT,
    price DECIMAL(10,2),

    product_name VARCHAR(150),

    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- ========================
-- PROMOTIONS
-- ========================
CREATE TABLE promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    discount_percent DECIMAL(5,2)
);

-- ========================
-- ORDER PROMOTIONS
-- ========================
CREATE TABLE order_promotions (
    order_id BIGINT,
    promotion_id BIGINT,

    PRIMARY KEY(order_id, promotion_id),

    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE CASCADE
);

-- ========================
-- PAYMENTS
-- ========================
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    order_id BIGINT,
    amount DECIMAL(10,2),

    method VARCHAR(50),
    status TINYINT,

    transaction_id VARCHAR(100),

    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- ========================
-- INVENTORY LOGS
-- ========================
CREATE TABLE inventory_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    product_id BIGINT,
    change_quantity INT,
    type VARCHAR(20),

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- ========================
-- NOTIFICATIONS
-- ========================
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    message TEXT,
    user_id BIGINT,

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ========================
-- REFRESH TOKENS
-- ========================
CREATE TABLE refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT,
    token VARCHAR(255),
    expired_at DATETIME,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ========================
-- DATA TEST FOR CATEGORIES / PRODUCTS
-- ========================
INSERT INTO categories (name) VALUES
('Đồ uống'),
('Món chính'),
('Ăn vặt');

INSERT INTO products (name, price, quantity, product_url, category_id, status) VALUES
('Cà phê sữa', 29000.00, 120, 'https://res.cloudinary.com/demo/image/upload/v1710000001/pos/cafe-sua.jpg', 1, 1),
('Trà đào cam sả', 35000.00, 90, 'https://res.cloudinary.com/demo/image/upload/v1710000002/pos/tra-dao-cam-sa.jpg', 1, 1),
('Cơm gà sốt teriyaki', 55000.00, 60, 'https://res.cloudinary.com/demo/image/upload/v1710000003/pos/com-ga-teriyaki.jpg', 2, 1),
('Mì xào bò', 50000.00, 70, 'https://res.cloudinary.com/demo/image/upload/v1710000004/pos/mi-xao-bo.jpg', 2, 1),
('Khoai tây chiên', 32000.00, 80, 'https://res.cloudinary.com/demo/image/upload/v1710000005/pos/khoai-tay-chien.jpg', 3, 1);

-- ========================
-- MIGRATION FOR EXISTING DATABASE
-- ========================
ALTER TABLE products ADD COLUMN IF NOT EXISTS product_url VARCHAR(500) NULL;