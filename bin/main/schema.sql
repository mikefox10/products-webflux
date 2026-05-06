DROP TABLE IF EXISTS products;

CREATE TABLE products (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)   NOT NULL,
    description VARCHAR(255),
    price      DECIMAL(10, 2) NOT NULL,
    stock      INTEGER        NOT NULL DEFAULT 0,
    category   VARCHAR(50)    NOT NULL,
    active     BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);
