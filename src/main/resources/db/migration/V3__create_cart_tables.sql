CREATE TABLE cart
(
    id         BINARY(16) NOT NULL,
    created_at date DEFAULT (curdate()) NOT NULL,
    CONSTRAINT pk_cart PRIMARY KEY (id)
);

CREATE TABLE cart_item
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id    BINARY(16)            NOT NULL,
    product_id BIGINT                NOT NULL,
    quantity   INT DEFAULT 1         NOT NULL,
    CONSTRAINT cart_id_product_id_unique UNIQUE (cart_id, product_id)
);

ALTER TABLE cart_item
    ADD CONSTRAINT FK_CARTITEM_ON_CART FOREIGN KEY (cart_id) REFERENCES cart (id)
        ON DELETE CASCADE;

ALTER TABLE cart_item
    ADD CONSTRAINT FK_CARTITEM_ON_PRODUCT FOREIGN KEY (product_id) REFERENCES products (id)
        ON DELETE CASCADE;