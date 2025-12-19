create table orders
(
    id              bigint auto_increment primary key,
    customer_id     bigint not null,
    status          varchar(20) not null,
    created_at      datetime default current_timestamp not null,
    total_price     decimal(10, 2) not null,
    constraint orders_users_id_fk
        foreign key (customer_id) references users(id)
);

create table order_items
(
    id              bigint auto_increment primary key,
    order_id        bigint not null,
    product_id      bigint not null,
    unit_price      decimal(10, 2) not null,
    quantity        int not null,
    total_price     decimal(10, 2) not null,
    constraint order_items_orders_id_fk
        foreign key (order_id) references orders(id),
    constraint order_items_products_id_fk
        foreign key (product_id) references products(id)
)

/*
Key Design Decisions
We store the total price in both the order_items and the orders tables because orders
represent a historical record of what the user purchased at a specific time. Prices of
products can change later—you don’t want to re-calculate totals based on the current
product prices. That would mess up reports, audits, and customer service interactions.
Also, storing the totals improves performance: it avoids having to join tables and recompute
totals every time we need to show order history or generate invoices—
something that becomes expensive at scale.

We store the order status as a VARCHAR(20) instead of creating a separate statuses
table because the set of possible statuses (like PENDING, PAID, FAILED,
CANCELLED) is small, fixed, and unlikely to change often. Creating a separate table
adds unnecessary complexity without much benefit. Storing the status as a string
directly makes the schema simpler and easier to work with, while still allowing you to
map it to an enum in your code.
Code
*/