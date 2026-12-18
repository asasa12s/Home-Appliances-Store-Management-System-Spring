CREATE DATABASE IF NOT EXISTS home_appliances_store CHARACTER SET utf8mb4;
USE home_appliances_store;

-- Required Table 1: users - User account information
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    profile_picture VARCHAR(255),
    role VARCHAR(20) DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Required Table 2: products - Product catalog
CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    image_url VARCHAR(500),
    category VARCHAR(100) NOT NULL,
    stock_quantity INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Required Table 3: orders - Order headers
CREATE TABLE IF NOT EXISTS orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    total_amount DECIMAL(10,2),
    status VARCHAR(50) DEFAULT 'pending',
    shipping_name VARCHAR(200),
    shipping_address TEXT,
    shipping_city VARCHAR(100),
    shipping_zip VARCHAR(20),
    shipping_phone VARCHAR(20),
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Required Table 4: order_items - Items within each order
CREATE TABLE IF NOT EXISTS order_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT,
    product_id INT,
    quantity INT,
    price DECIMAL(10,2),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Supporting table for cart functionality
CREATE TABLE IF NOT EXISTS cart (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    product_id INT,
    quantity INT DEFAULT 1,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Sample Data: 15 Home Appliances Products across 5 Categories
INSERT IGNORE INTO products (id, name, description, price, image_url, category, stock_quantity) VALUES

-- Kitchen Category
(1, 'Samsung French Door Refrigerator', '28 cu ft French door refrigerator with ice maker and water dispenser', 89999.00, 'images/products/01_refrigerator.jpg', 'Kitchen', 8),
(2, 'LG Microwave Oven 32L', 'Convection microwave with grill function and auto cook menus', 15999.00, 'images/products/02_microwave.jpg', 'Kitchen', 15),
(3, 'Bosch Built-in Dishwasher', '12 place settings dishwasher with multiple wash programs', 45999.00, 'images/products/03_dishwasher.jpg', 'Kitchen', 6),

-- Laundry Category
(4, 'Whirlpool Front Load Washer', '8kg front loading washing machine with steam wash technology', 32999.00, 'images/products/04_washer_front.jpg', 'Laundry', 10),
(5, 'Samsung Top Load Washer', '7kg top loading fully automatic washing machine', 24999.00, 'images/products/05_washer_top.jpg', 'Laundry', 12),
(6, 'LG Dryer Machine', '8kg heat pump dryer with sensor dry technology', 38999.00, 'images/products/06_dryer.jpg', 'Laundry', 7),

-- Cooling Category
(7, 'Daikin Split AC 1.5 Ton', 'Inverter split AC with copper coil and 5 star rating', 42999.00, 'images/products/07_split_ac.jpg', 'Cooling', 9),
(8, 'Blue Star Window AC', '1 ton window AC with rotary compressor', 28999.00, 'images/products/08_window_ac.jpg', 'Cooling', 11),
(9, 'Voltas Tower Fan', '50 inch tower fan with remote control and timer', 8999.00, 'images/products/09_tower_fan.jpg', 'Cooling', 20),

-- Cleaning Category
(10, 'Dyson Vacuum Cleaner', 'Cordless stick vacuum with cyclone technology', 35999.00, 'images/products/10_vacuum.jpg', 'Cleaning', 8),
(11, 'Eureka Forbes Wet & Dry Vacuum', '20L wet and dry vacuum cleaner with blower function', 12999.00, 'images/products/11_wet_dry_vacuum.jpg', 'Cleaning', 14),
(12, 'Black+Decker Steam Mop', 'Steam mop with adjustable steam settings for floor cleaning', 6999.00, 'images/products/12_steam_mop.jpg', 'Cleaning', 18),

-- Entertainment Category
(13, 'Sony 55 inch Smart TV', '4K Ultra HD Smart LED TV with Android TV', 65999.00, 'images/products/13_smart_tv.jpg', 'Entertainment', 5),
(14, 'LG Sound Bar', '2.1 channel soundbar with wireless subwoofer', 18999.00, 'images/products/14_soundbar.jpg', 'Entertainment', 12),
(15, 'Samsung Home Theater', '5.1 channel home theater system with Bluetooth', 24999.00, 'images/products/15_home_theater.jpg', 'Entertainment', 8);


CREATE TABLE IF NOT EXISTS contact_messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    subject VARCHAR(200),
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN DEFAULT FALSE
);

-- Insert sample messages (optional)
INSERT IGNORE INTO contact_messages (id,name, email, phone, subject, message) VALUES
(1,'John Doe', 'john@email.com', '1234567890', 'Product Inquiry', 'Do you have this in stock?'),
(2,'Jane Smith', 'jane@email.com', NULL, 'Complaint', 'Delivery was late');


INSERT IGNORE INTO users (username,email,password,full_name,role) VALUES ('admin','admin@homeappliances.com','pbkdf2-sha256$600000$+Dg0S2oHzZtDZ3mU9+adEw==$1FyE+Zgw/ZOjiEy6wM8hx/0SJhnAi7k69uuROK31ylU=','System Administrator','admin');
INSERT IGNORE INTO users (username,email,password,full_name,role) VALUES ('abhee@example.com','customer@example.test','pbkdf2-sha256$600000$i7zlkG2DYraH6d1SiNWh7A==$lSK2vmrOoCuInNJl53rzVxti8XYoGjMaZjm7MMxn80I=','Sample Customer','user');