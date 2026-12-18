-- =========================================================
-- Пользователи
-- =========================================================
INSERT INTO users (full_name, company, username, password, is_admin)
SELECT 'Иванов Иван Иванович', 'Overflow Inc.', 'admin', 'admin1234', TRUE
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (full_name, company, username, password, is_admin)
SELECT 'Петров Петр Петрович', 'Ромашка ООО', 'seller1', 'seller1234', FALSE
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'seller1');

INSERT INTO users (full_name, company, username, password, is_admin)
SELECT 'Сидорова Анна Сергеевна', 'Лютик ИП', 'seller2', 'seller1234', FALSE
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'seller2');

-- =========================================================
-- Товары seller1
-- =========================================================
INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Ноутбук Lenovo IdeaPad', '15.6", 16GB RAM', 59990.00, 10, u.id
FROM users u
WHERE u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Ноутбук Lenovo IdeaPad');

INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Мышь Logitech MX Master 3', 'Беспроводная', 7990.00, 25, u.id
FROM users u
WHERE u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Мышь Logitech MX Master 3');

INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Клавиатура Keychron K2', 'Механическая', 10500.00, 8, u.id
FROM users u
WHERE u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Клавиатура Keychron K2');

-- =========================================================
-- Товары seller2
-- =========================================================
INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Монитор Dell U2723QE', '27" 4K IPS', 45990.00, 5, u.id
FROM users u
WHERE u.username = 'seller2'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Монитор Dell U2723QE');

INSERT INTO products (name, description, list_price, quantity, seller_id)
SELECT 'Наушники Sony WH-1000XM5', 'ANC', 29990.00, 12, u.id
FROM users u
WHERE u.username = 'seller2'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Наушники Sony WH-1000XM5');

-- =========================================================
-- Продажи
-- =========================================================
INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 58990.00, (CURRENT_TIMESTAMP - INTERVAL '9' DAY), 'Скидка 1000'
FROM products p, users u
WHERE p.name = 'Ноутбук Lenovo IdeaPad' AND u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Скидка 1000');

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 2, 7990.00, (CURRENT_TIMESTAMP - INTERVAL '7' DAY), 'Опт мышь'
FROM products p, users u
WHERE p.name = 'Мышь Logitech MX Master 3' AND u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Опт мышь');

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 10500.00, (CURRENT_TIMESTAMP - INTERVAL '5' DAY), 'Подарок'
FROM products p, users u
WHERE p.name = 'Клавиатура Keychron K2' AND u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Подарок');

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 3, 7500.00, (CURRENT_TIMESTAMP - INTERVAL '3' DAY), 'Опт клава'
FROM products p, users u
WHERE p.name = 'Мышь Logitech MX Master 3' AND u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Опт клава');

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 57000.00, (CURRENT_TIMESTAMP - INTERVAL '1' DAY), 'Срочная'
FROM products p, users u
WHERE p.name = 'Ноутбук Lenovo IdeaPad' AND u.username = 'seller1'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Срочная');

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 1, 44990.00, (CURRENT_TIMESTAMP - INTERVAL '4' DAY), 'Монитор скидка'
FROM products p, users u
WHERE p.name = 'Монитор Dell U2723QE' AND u.username = 'seller2'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Монитор скидка');

INSERT INTO sales (product_id, seller_id, quantity, sold_price, sold_at, comment)
SELECT p.id, u.id, 2, 28990.00, (CURRENT_TIMESTAMP - INTERVAL '2' DAY), 'Акция'
FROM products p, users u
WHERE p.name = 'Наушники Sony WH-1000XM5' AND u.username = 'seller2'
  AND NOT EXISTS (SELECT 1 FROM sales WHERE comment = 'Акция');