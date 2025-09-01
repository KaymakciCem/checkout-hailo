-- Create inventory table and insert initial data
CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    unit_price DECIMAL(10,2) NOT NULL,
    offer_quantity INTEGER,
    offer_price DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create orders table
CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    total_amount DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create order_items table
CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (item_id) REFERENCES products(id)
);

-- Insert initial inventory data
INSERT INTO products (name, unit_price, offer_quantity, offer_price) VALUES
('Apple', 0.50, 3, 1.30),
('Banana', 0.50, 3, 1.30),
('Peach', 0.60, NULL, NULL),
('Kiwi', 0.20, NULL, NULL)
ON CONFLICT (name) DO UPDATE SET
    unit_price = EXCLUDED.unit_price,
    offer_quantity = EXCLUDED.offer_quantity,
    offer_price = EXCLUDED.offer_price,
    updated_at = CURRENT_TIMESTAMP;
