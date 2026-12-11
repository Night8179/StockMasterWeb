-- =========================================================
-- 1. ПОЛЬЗОВАТЕЛИ
-- =========================================================
CREATE TABLE IF NOT EXISTS users (
                                     id          BIGSERIAL PRIMARY KEY,
                                     full_name   VARCHAR(255) NOT NULL,
    company     VARCHAR(255) NOT NULL,
    username    VARCHAR(255) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    is_admin    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_username UNIQUE (username)
    );

COMMENT ON TABLE  users IS 'Пользователи системы (продавцы и администраторы)';
COMMENT ON COLUMN users.full_name  IS 'ФИО пользователя';
COMMENT ON COLUMN users.company    IS 'Название организации';
COMMENT ON COLUMN users.username   IS 'Логин (уникальный)';
COMMENT ON COLUMN users.password   IS 'Пароль (в открытом виде, учебный проект)';
COMMENT ON COLUMN users.is_admin   IS 'TRUE — администратор, FALSE — продавец';
COMMENT ON COLUMN users.created_at IS 'Дата регистрации';


-- =========================================================
-- 2. ТОВАРЫ
-- =========================================================
CREATE TABLE IF NOT EXISTS products (
                                        id          BIGSERIAL PRIMARY KEY,
                                        name        VARCHAR(255)   NOT NULL,
    description VARCHAR(2000),
    list_price  NUMERIC(12, 2),
    quantity    INTEGER        NOT NULL DEFAULT 0,
    seller_id   BIGINT         NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_products_seller
    FOREIGN KEY (seller_id) REFERENCES users (id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,

    CONSTRAINT chk_products_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_products_price    CHECK (list_price IS NULL OR list_price > 0)
    );

COMMENT ON TABLE  products IS 'Товары на складе продавца';
COMMENT ON COLUMN products.list_price IS 'Цена по прайсу (может быть NULL)';
COMMENT ON COLUMN products.quantity   IS 'Остаток на складе';
COMMENT ON COLUMN products.seller_id  IS 'Владелец товара (продавец)';

CREATE INDEX IF NOT EXISTS idx_products_seller     ON products (seller_id);
CREATE INDEX IF NOT EXISTS idx_products_created_at ON products (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_products_name       ON products (name);


-- =========================================================
-- 3. ПРОДАЖИ
-- =========================================================
CREATE TABLE IF NOT EXISTS sales (
                                     id          BIGSERIAL PRIMARY KEY,
                                     product_id  BIGINT         NOT NULL,
                                     seller_id   BIGINT         NOT NULL,
                                     quantity    INTEGER        NOT NULL DEFAULT 1,
                                     sold_price  NUMERIC(12, 2) NOT NULL,
    sold_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    comment     VARCHAR(255),

    CONSTRAINT fk_sales_product
    FOREIGN KEY (product_id) REFERENCES products (id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,

    CONSTRAINT fk_sales_seller
    FOREIGN KEY (seller_id) REFERENCES users (id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,

    CONSTRAINT chk_sales_quantity CHECK (quantity > 0),
    CONSTRAINT chk_sales_price    CHECK (sold_price > 0)
    );

COMMENT ON TABLE  sales IS 'Факты продаж товаров';
COMMENT ON COLUMN sales.quantity   IS 'Сколько единиц продано';
COMMENT ON COLUMN sales.sold_price IS 'Цена продажи за единицу';
COMMENT ON COLUMN sales.sold_at    IS 'Дата и время продажи';

CREATE INDEX IF NOT EXISTS idx_sales_seller  ON sales (seller_id);
CREATE INDEX IF NOT EXISTS idx_sales_product ON sales (product_id);
CREATE INDEX IF NOT EXISTS idx_sales_sold_at ON sales (sold_at DESC);