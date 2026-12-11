-- =========================================================
-- Тестовые пользователи
-- =========================================================
-- 1. Администратор (логин: admin, пароль: admin1234)
INSERT INTO users (full_name, company, username, password, is_admin)
VALUES ('Иванов Иван Иванович', 'Overflow Inc.', 'admin', 'admin1234', TRUE)
    ON CONFLICT (username) DO NOTHING;

-- 2. Продавец 1 (логин: seller1, пароль: seller1234)
INSERT INTO users (full_name, company, username, password, is_admin)
VALUES ('Петров Петр Петрович', 'Ромашка ООО', 'seller1', 'seller1234', FALSE)
    ON CONFLICT (username) DO NOTHING;

-- 3. Продавец 2 (логин: seller2, пароль: seller1234)
INSERT INTO users (full_name, company, username, password, is_admin)
VALUES ('Сидорова Анна Сергеевна', 'Лютик ИП', 'seller2', 'seller1234', FALSE)
    ON CONFLICT (username) DO NOTHING;


-- =========================================================
-- Тестовые товары (продавец seller1)
-- =========================================================
INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Ноутбук Lenovo IdeaPad', '15.6", 16GB RAM, 512GB SSD', 59990.00, 10, u.id
FROM users u WHERE u.username = 'seller1';

INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Мышь Logitech MX Master 3', 'Беспроводная, эргономичная', 7990.00, 25, u.id
FROM users u WHERE u.username = 'seller1';

INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Клавиатура Keychron K2', 'Механическая, 75%', 10500.00, 8, u.id
FROM users u WHERE u.username = 'seller1';

-- Продавец seller2
INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Монитор Dell U2723QE', '27" 4K IPS', 45990.00, 5, u.id
FROM users u WHERE u.username = 'seller2';

INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Наушники Sony WH-1000XM5', 'Беспроводные, ANC', 29990.00, 12, u.id
FROM users u WHERE u.username = 'seller2';


-- =========================================================
-- Тестовые продажи (для аналитики)
-- =========================================================
-- Продажи за последние 10 дней продавцом seller1
INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 58990.00, CURRENT_TIMESTAMP - INTERVAL '9 days', 'Скидка 1000'
FROM products p, users u
WHERE p.name = 'Ноутбук Lenovo IdeaPad' AND u.username = 'seller1';

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 2, 7990.00, CURRENT_TIMESTAMP - INTERVAL '7 days', NULL
FROM products p, users u
WHERE p.name = 'Мышь Logitech MX Master 3' AND u.username = 'seller1';

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 10500.00, CURRENT_TIMESTAMP - INTERVAL '5 days', 'Подарок'
FROM products p, users u
WHERE p.name = 'Клавиатура Keychron K2' AND u.username = 'seller1';

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 3, 7500.00, CURRENT_TIMESTAMP - INTERVAL '3 days', 'Опт'
FROM products p, users u
WHERE p.name = 'Мышь Logitech MX Master 3' AND u.username = 'seller1';

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 57000.00, CURRENT_TIMESTAMP - INTERVAL '1 day', NULL
FROM products p, users u
WHERE p.name = 'Ноутбук Lenovo IdeaPad' AND u.username = 'seller1';

-- Продажи seller2
INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 44990.00, CURRENT_TIMESTAMP - INTERVAL '4 days', NULL
FROM products p, users u
WHERE p.name = 'Монитор Dell U2723QE' AND u.username = 'seller2';

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 2, 28990.00, CURRENT_TIMESTAMP - INTERVAL '2 days', 'Акция'
FROM products p, users u
WHERE p.name = 'Наушники Sony WH-1000XM5' AND u.username = 'seller2';