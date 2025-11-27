-- ===============================
-- USERS
-- ===============================
INSERT INTO users (id, name, role, profile_image_url, email, password_hash)
VALUES
    (1, 'Alice', 'REGULAR', 'https://example.com/images/alice.jpg', 'alice@example.com', '$2a$10$zwXuHuhWZ/ifwidQWqdRL.kFsIpehSowcKa68PPSs8F5xDCGKc9sK'),
    (2, 'Bob', 'REGULAR', 'https://example.com/images/bob.jpg', 'bob@example.com', '$2a$10$zwXuHuhWZ/ifwidQWqdRL.kFsIpehSowcKa68PPSs8F5xDCGKc9sK'),
    (3, 'Charlie', 'REGULAR', 'https://example.com/images/charlie.jpg', 'charlie@example.com', '$2a$10$zwXuHuhWZ/ifwidQWqdRL.kFsIpehSowcKa68PPSs8F5xDCGKc9sK');

-- ===============================
-- PRODUCTS
-- ===============================
INSERT INTO product (id, name, description, price, seller_id, quality, sale_status)
VALUES
    (101, 'Apple iPhone 14', 'Brand new iPhone 14, 128GB, Midnight', 799.99, 1, 'NEW', 'ON_SALE'),
    (102, 'Used Laptop Dell XPS 13', 'Lightly used Dell XPS 13 with 16GB RAM and 512GB SSD', 450.00, 1, 'NEW', 'ON_SALE'),
    (103, 'Wireless Headphones', 'Noise cancelling over-ear headphones', 120.00, 1, 'NEW', 'ON_SALE');

-- ===============================
-- IMAGE_URLS
-- ===============================
INSERT INTO image_urls (image_id, image_url) VALUES
    (101, 'https://example.com/images/iphone14-front.jpg'),
    (101, 'https://example.com/images/iphone14-back.jpg'),
    (102, 'https://example.com/images/dellxps.jpg'),
    (103, 'https://example.com/images/headphones.jpg');

-- ===============================
-- CART_PRODUCTS (Many-to-Many)
-- ===============================
INSERT INTO cart_products (user_id, product_id)
VALUES
    (2, 101),
    (2, 102),
    (3, 103);

-- ===============================
-- REFRESH TOKENS
-- ===============================
INSERT INTO refresh_token_entity (id, token, user_id, expires_at)
VALUES
    (1, 'token-alice-123', 1, EXTRACT(EPOCH FROM NOW()) + 30 * 24 * 60 * 60),
    (2, 'token-bob-456', 2, EXTRACT(EPOCH FROM NOW()) + 30 * 24 * 60 * 60),
    (3, 'token-charlie-789', 3, EXTRACT(EPOCH FROM NOW()) + 30 * 24 * 60 * 60);


-- ===============================
-- WALLETS
-- ===============================
INSERT INTO wallet (id, user_id, free_balance)
VALUES
    (1, 1, 1500.00),   -- Alice
    (2, 2, 250.50),    -- Bob
    (3, 3, 0.00);      -- Charlie

