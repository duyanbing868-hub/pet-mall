drop table if exists product_orders;
drop table if exists cart_items;
drop table if exists products;
drop table if exists merchant_applications;
drop table if exists admin_accounts;
drop table if exists customer_accounts;
drop table if exists merchant_accounts;

create table admin_accounts (
    id bigint primary key auto_increment,
    username varchar(40) not null unique,
    password_hash char(64) not null,
    password_salt varchar(64) not null,
    display_name varchar(60) not null,
    phone varchar(30),
    status enum('ACTIVE','DISABLED') not null default 'ACTIVE',
    created_at timestamp not null default current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table customer_accounts (
    id bigint primary key auto_increment,
    username varchar(40) not null unique,
    password_hash char(64) not null,
    password_salt varchar(64) not null,
    display_name varchar(60) not null,
    phone varchar(30),
    status enum('ACTIVE','DISABLED') not null default 'ACTIVE',
    created_at timestamp not null default current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table merchant_accounts (
    id bigint primary key auto_increment,
    username varchar(40) not null unique,
    password_hash char(64) not null,
    password_salt varchar(64) not null,
    display_name varchar(60) not null,
    phone varchar(30),
    status enum('ACTIVE','DISABLED') not null default 'ACTIVE',
    merchant_review_status enum('PENDING','APPROVED','REJECTED') not null default 'PENDING',
    created_at timestamp not null default current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table merchant_applications (
    id bigint primary key auto_increment,
    merchant_id bigint not null,
    shop_name varchar(100) not null,
    reason varchar(500) not null,
    status enum('PENDING','APPROVED','REJECTED') not null default 'PENDING',
    admin_comment varchar(500),
    created_at timestamp not null default current_timestamp,
    reviewed_at timestamp null,
    constraint fk_application_merchant foreign key (merchant_id) references merchant_accounts(id)
) engine=InnoDB default charset=utf8mb4;

create table products (
    id bigint primary key auto_increment,
    merchant_id bigint not null,
    name varchar(100) not null,
    category varchar(40) not null,
    price decimal(10,2) not null,
    stock int not null,
    image_url varchar(255),
    description varchar(1000),
    status enum('ON_SALE','OFF_SALE','RETURNED') not null default 'ON_SALE',
    return_reason varchar(500),
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_product_merchant foreign key (merchant_id) references merchant_accounts(id)
) engine=InnoDB default charset=utf8mb4;

create table cart_items (
    id bigint primary key auto_increment,
    customer_id bigint not null,
    product_id bigint not null,
    quantity int not null,
    created_at timestamp not null default current_timestamp,
    unique key uk_cart_customer_product(customer_id, product_id),
    constraint fk_cart_customer foreign key (customer_id) references customer_accounts(id) on delete cascade,
    constraint fk_cart_product foreign key (product_id) references products(id) on delete cascade
) engine=InnoDB default charset=utf8mb4;

create table product_orders (
    id bigint primary key auto_increment,
    customer_id bigint not null,
    product_id bigint not null,
    merchant_id bigint not null,
    unit_price decimal(10,2) not null,
    quantity int not null,
    total_amount decimal(10,2) not null,
    delivery_address varchar(255) not null,
    status enum('CREATED','SHIPPED','CANCELLED') not null default 'CREATED',
    created_at timestamp not null default current_timestamp,
    shipped_at timestamp null,
    constraint fk_order_customer foreign key (customer_id) references customer_accounts(id),
    constraint fk_order_product foreign key (product_id) references products(id),
    constraint fk_order_merchant foreign key (merchant_id) references merchant_accounts(id)
) engine=InnoDB default charset=utf8mb4;
