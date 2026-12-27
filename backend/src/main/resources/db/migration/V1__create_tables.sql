CREATE TABLE store (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    address    VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- The pincode is the primary key, so a pincode belongs to exactly one store.
CREATE TABLE store_pincode (
    pincode  VARCHAR(6) PRIMARY KEY CHECK (pincode ~ '^[1-9][0-9]{5}$'),
    store_id BIGINT NOT NULL REFERENCES store (id)
);
CREATE INDEX idx_store_pincode_store ON store_pincode (store_id);

CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'STORE_STAFF', 'RIDER', 'ADMIN')),
    store_id      BIGINT REFERENCES store (id),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- Staff must have a store; nobody else may have one.
    CONSTRAINT users_store_matches_role CHECK ((role = 'STORE_STAFF') = (store_id IS NOT NULL))
);

CREATE TABLE product (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500) NOT NULL,
    category    VARCHAR(50)  NOT NULL,
    price_paise BIGINT       NOT NULL CHECK (price_paise > 0),
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE inventory (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    store_id   BIGINT  NOT NULL REFERENCES store (id),
    product_id BIGINT  NOT NULL REFERENCES product (id),
    -- Last line of defence against overselling, behind the conditional UPDATE.
    quantity   INTEGER NOT NULL CHECK (quantity >= 0),
    CONSTRAINT inventory_store_product_unique UNIQUE (store_id, product_id)
);

CREATE TABLE orders (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id      BIGINT       NOT NULL REFERENCES users (id),
    store_id         BIGINT       NOT NULL REFERENCES store (id),
    rider_id         BIGINT REFERENCES users (id),
    status           VARCHAR(20)  NOT NULL
        CHECK (status IN ('PLACED', 'PACKED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED')),
    total_paise      BIGINT       NOT NULL CHECK (total_paise > 0),
    pincode          VARCHAR(6)   NOT NULL,
    delivery_address VARCHAR(255) NOT NULL,
    idempotency_key  VARCHAR(100) NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT orders_customer_idempotency_key_unique UNIQUE (customer_id, idempotency_key),
    CONSTRAINT orders_delivery_needs_rider
        CHECK (status NOT IN ('OUT_FOR_DELIVERY', 'DELIVERED') OR rider_id IS NOT NULL)
);
CREATE INDEX idx_orders_store ON orders (store_id, created_at);
CREATE INDEX idx_orders_rider ON orders (rider_id);
CREATE INDEX idx_orders_status ON orders (status);

-- Name and price are copied from the product, so later product edits don't change old orders.
CREATE TABLE order_item (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id         BIGINT       NOT NULL REFERENCES orders (id),
    product_id       BIGINT       NOT NULL REFERENCES product (id),
    product_name     VARCHAR(100) NOT NULL,
    unit_price_paise BIGINT       NOT NULL CHECK (unit_price_paise > 0),
    quantity         INTEGER      NOT NULL CHECK (quantity > 0),
    CONSTRAINT order_item_order_product_unique UNIQUE (order_id, product_id)
);
