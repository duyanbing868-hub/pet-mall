-- pet-mall database script
-- generated from backend/src/main/resources/schema.sql and data.sql

drop table if exists product_orders;
drop table if exists cart_items;
drop table if exists behavior_events;
drop table if exists user_profiles;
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

create table behavior_events (
    id bigint primary key auto_increment,
    customer_id bigint,
    event_type enum('PAGE_VIEW','VIEW_PRODUCT','ADD_CART','PURCHASE','SEARCH') not null,
    product_id bigint,
    category varchar(40),
    source varchar(40),
    quantity int not null default 1,
    created_at timestamp not null default current_timestamp,
    index idx_behavior_customer(customer_id),
    index idx_behavior_product(product_id),
    index idx_behavior_type(event_type),
    constraint fk_behavior_customer foreign key (customer_id) references customer_accounts(id) on delete set null,
    constraint fk_behavior_product foreign key (product_id) references products(id) on delete set null
) engine=InnoDB default charset=utf8mb4;

create table user_profiles (
    customer_id bigint primary key,
    favorite_category varchar(40),
    browse_count int not null default 0,
    cart_count int not null default 0,
    order_count int not null default 0,
    activity_score int not null default 0,
    last_active_at timestamp null,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_profile_customer foreign key (customer_id) references customer_accounts(id) on delete cascade
) engine=InnoDB default charset=utf8mb4;

create table if not exists ai_configs (
    id bigint primary key auto_increment,
    config_key varchar(64) not null unique,
    config_value text,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table if not exists chat_knowledge (
    id bigint primary key auto_increment,
    title varchar(120) not null,
    category varchar(40) not null,
    content text not null,
    enabled tinyint not null default 1,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    unique key uk_chat_knowledge_title(title)
) engine=InnoDB default charset=utf8mb4;

create table if not exists chat_sessions (
    id bigint primary key auto_increment,
    user_role enum('CUSTOMER','MERCHANT') not null,
    user_id bigint not null,
    title varchar(120) not null default '新对话',
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    index idx_chat_session_user(user_role, user_id)
) engine=InnoDB default charset=utf8mb4;

create table if not exists chat_messages (
    id bigint primary key auto_increment,
    session_id bigint not null,
    role enum('user','assistant','system') not null,
    content text not null,
    meta text,
    created_at timestamp not null default current_timestamp,
    index idx_chat_message_session(session_id),
    constraint fk_chat_message_session foreign key (session_id) references chat_sessions(id) on delete cascade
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

-- seed data

insert into admin_accounts(id, username, password_hash, password_salt, display_name, phone, status)
values (1, 'admin1', sha2(concat('a4d9f31b2c8076e5a93f55c019d8be62','admin1'), 256), 'a4d9f31b2c8076e5a93f55c019d8be62', '系统管理员', null, 'ACTIVE');

insert into customer_accounts(id, username, password_hash, password_salt, display_name, phone, status)
values (1, 'user1', sha2(concat('f11c9b74a73e0ad5db47dcf0d4c81e2a','user1'), 256), 'f11c9b74a73e0ad5db47dcf0d4c81e2a', '普通用户user1', '13800000001', 'ACTIVE');

insert into merchant_accounts(id, username, password_hash, password_salt, display_name, phone, status, merchant_review_status)
values
(1, 'seller1', sha2(concat('58d369d961709c594cc9e8bfa4d59723','seller1'), 256), '58d369d961709c594cc9e8bfa4d59723', '宠乐商家', '13800000002', 'ACTIVE', 'APPROVED'),
(2, 'seller2', sha2(concat('c7f64b2a991133e09817b50d62a70a4e','seller2'), 256), 'c7f64b2a991133e09817b50d62a70a4e', '待审核商家', '13800000003', 'ACTIVE', 'PENDING');

insert into merchant_applications(id, merchant_id, shop_name, reason, status, admin_comment, reviewed_at)
values
(1, 1, '宠乐用品旗舰店', '经营宠物食品、清洁、外出用品，具备稳定供货能力。', 'APPROVED', '资料完整，准许入驻。', current_timestamp),
(2, 2, '萌宠试运营店', '申请入驻平台销售宠物玩具和生活用品。', 'PENDING', null, null);

insert into products(merchant_id, name, category, price, stock, image_url, description, status)
values
(1, '幼猫全价猫粮 2kg', '宠物食品', 88.00, 60, '/images/pet-default.svg', '高蛋白配方，适合幼猫日常喂养。', 'ON_SALE'),
(1, '宠物外出便携水杯', '户外用品', 39.90, 80, '/images/pet-default.svg', '一键出水，适合遛狗和短途出行。', 'ON_SALE'),
(1, '猫砂除臭清洁套装', '清洁用品', 56.00, 45, '/images/pet-default.svg', '包含铲子、除味珠和清洁湿巾。', 'ON_SALE'),
(1, '小型犬保暖背心', '衣饰用品', 49.00, 30, '/images/pet-default.svg', '柔软亲肤，适合秋冬外出穿着。', 'ON_SALE');

insert into customer_accounts(id, username, password_hash, password_salt, display_name, phone, status)
values
(2, 'user2', sha2(concat('0b8f8c1a7d1e49e2b4f7f8e7a9c0d112','user2'), 256), '0b8f8c1a7d1e49e2b4f7f8e7a9c0d112', '运营演示用户A', '13800000004', 'ACTIVE'),
(3, 'user3', sha2(concat('b5a2f4c1d0e84a8ca3f90d26a8b6711d','user3'), 256), 'b5a2f4c1d0e84a8ca3f90d26a8b6711d', '运营演示用户B', '13800000005', 'ACTIVE');

insert into products(merchant_id, name, category, price, stock, image_url, description, status)
values
(1, '成犬低敏鸡肉粮 5kg', '宠物食品', 168.00, 42, '/images/pet-default.svg', '低敏配方，适合肠胃敏感犬只长期喂养。', 'ON_SALE'),
(1, '猫咪冻干零食礼盒', '宠物食品', 79.00, 75, '/images/pet-default.svg', '鸡肉、鸭肉和蛋黄多口味组合。', 'ON_SALE'),
(1, '自动循环饮水机', '智能用品', 129.00, 33, '/images/pet-default.svg', '静音循环过滤，提醒宠物多喝水。', 'ON_SALE'),
(1, '宠物智能喂食器', '智能用品', 269.00, 20, '/images/pet-default.svg', '支持定时定量投喂，适合上班族家庭。', 'ON_SALE'),
(1, '豆腐猫砂 6L', '清洁用品', 38.00, 120, '/images/pet-default.svg', '快速结团，低粉尘，可冲厕所。', 'ON_SALE'),
(1, '牵引胸背套装', '户外用品', 59.00, 54, '/images/pet-default.svg', '胸背、牵引绳一体搭配，日常遛宠更稳。', 'ON_SALE');

insert into product_orders(customer_id, product_id, merchant_id, unit_price, quantity, total_amount, delivery_address, status, created_at, shipped_at)
values
(1, 1, 1, 88.00, 2, 176.00, '上海市 浦东新区 世纪大道 1 号', 'SHIPPED', date_sub(current_timestamp, interval 8 day), date_sub(current_timestamp, interval 7 day)),
(1, 7, 1, 129.00, 1, 129.00, '上海市 浦东新区 世纪大道 1 号', 'CREATED', date_sub(current_timestamp, interval 2 day), null),
(2, 5, 1, 168.00, 1, 168.00, '北京市 朝阳区 宠物路 18 号', 'SHIPPED', date_sub(current_timestamp, interval 6 day), date_sub(current_timestamp, interval 5 day)),
(2, 9, 1, 38.00, 3, 114.00, '北京市 朝阳区 宠物路 18 号', 'CREATED', date_sub(current_timestamp, interval 1 day), null),
(3, 8, 1, 269.00, 1, 269.00, '杭州市 西湖区 云栖街 66 号', 'SHIPPED', date_sub(current_timestamp, interval 4 day), date_sub(current_timestamp, interval 3 day));

insert into behavior_events(customer_id, event_type, product_id, category, source, quantity, created_at)
values
(1, 'VIEW_PRODUCT', 1, '宠物食品', 'home', 1, date_sub(current_timestamp, interval 10 day)),
(1, 'VIEW_PRODUCT', 6, '宠物食品', 'detail', 1, date_sub(current_timestamp, interval 9 day)),
(1, 'ADD_CART', 1, '宠物食品', 'cart', 2, date_sub(current_timestamp, interval 8 day)),
(1, 'PURCHASE', 1, '宠物食品', 'checkout', 2, date_sub(current_timestamp, interval 8 day)),
(1, 'VIEW_PRODUCT', 7, '智能用品', 'recommend', 1, date_sub(current_timestamp, interval 2 day)),
(1, 'ADD_CART', 7, '智能用品', 'cart', 1, date_sub(current_timestamp, interval 2 day)),
(1, 'PURCHASE', 7, '智能用品', 'checkout', 1, date_sub(current_timestamp, interval 2 day)),
(2, 'VIEW_PRODUCT', 5, '宠物食品', 'home', 1, date_sub(current_timestamp, interval 7 day)),
(2, 'VIEW_PRODUCT', 9, '清洁用品', 'category', 1, date_sub(current_timestamp, interval 6 day)),
(2, 'ADD_CART', 5, '宠物食品', 'cart', 1, date_sub(current_timestamp, interval 6 day)),
(2, 'PURCHASE', 5, '宠物食品', 'checkout', 1, date_sub(current_timestamp, interval 6 day)),
(2, 'ADD_CART', 9, '清洁用品', 'cart', 3, date_sub(current_timestamp, interval 1 day)),
(2, 'PURCHASE', 9, '清洁用品', 'checkout', 3, date_sub(current_timestamp, interval 1 day)),
(3, 'VIEW_PRODUCT', 8, '智能用品', 'home', 1, date_sub(current_timestamp, interval 5 day)),
(3, 'VIEW_PRODUCT', 7, '智能用品', 'detail', 1, date_sub(current_timestamp, interval 5 day)),
(3, 'ADD_CART', 8, '智能用品', 'cart', 1, date_sub(current_timestamp, interval 4 day)),
(3, 'PURCHASE', 8, '智能用品', 'checkout', 1, date_sub(current_timestamp, interval 4 day)),
(3, 'VIEW_PRODUCT', 10, '户外用品', 'category', 1, date_sub(current_timestamp, interval 1 day));

insert into user_profiles(customer_id, favorite_category, browse_count, cart_count, order_count, activity_score, last_active_at)
values
(1, '宠物食品', 3, 2, 2, 20, date_sub(current_timestamp, interval 2 day)),
(2, '宠物食品', 2, 2, 2, 20, date_sub(current_timestamp, interval 1 day)),
(3, '智能用品', 3, 1, 1, 12, date_sub(current_timestamp, interval 1 day));

insert into ai_configs(config_key, config_value)
values
('api_key', ''),
('base_url', ''),
('chat_model', ''),
('system_prompt', '你是宠物商城的智能客服，请使用简体中文回答。你需要围绕宠物食品、清洁用品、户外用品、智能用品、订单、发货、售后和商家经营问题提供帮助。遇到不确定信息时，说明不确定并引导用户联系人工客服或管理员。'),
('temperature', '0.7'),
('max_tokens', '800')
on duplicate key update config_value = config_value;

insert into chat_knowledge(title, category, content, enabled)
select '宠物商城客服职责', 'general', '宠物商城智能客服可以帮助普通用户查询商品选择、加购下单、订单取消、发货进度和售后规则，也可以帮助商家了解入驻审核、商品上架、商品被打回、订单发货等后台操作。', 1
where not exists (select 1 from chat_knowledge where title = '宠物商城客服职责');
insert into chat_knowledge(title, category, content, enabled)
select '宠物食品选购建议', 'product', '幼猫、幼犬建议选择高蛋白、易消化的宠物食品；肠胃敏感的成犬可以选择低敏粮。更换宠粮建议采用7天换粮法，逐步提高新粮比例，避免宠物肠胃不适。', 1
where not exists (select 1 from chat_knowledge where title = '宠物食品选购建议');
insert into chat_knowledge(title, category, content, enabled)
select '清洁用品与猫砂说明', 'product', '清洁用品包括猫砂、除臭清洁套装、湿巾等。豆腐猫砂通常低粉尘、结团快，适合家庭养猫场景；除臭清洁套装适合猫砂盆日常维护。', 1
where not exists (select 1 from chat_knowledge where title = '清洁用品与猫砂说明');
insert into chat_knowledge(title, category, content, enabled)
select '智能用品说明', 'product', '自动循环饮水机可以提高宠物饮水意愿，智能喂食器适合上班族定时定量投喂。购买前请确认库存、价格和商品详情说明。', 1
where not exists (select 1 from chat_knowledge where title = '智能用品说明');
insert into chat_knowledge(title, category, content, enabled)
select '订单与取消规则', 'order', '普通用户可在购物车选择商品后结算。订单状态为 CREATED 时可以取消；商家发货后订单变为 SHIPPED，通常不能直接取消，需要联系商家或管理员处理售后。', 1
where not exists (select 1 from chat_knowledge where title = '订单与取消规则');
insert into chat_knowledge(title, category, content, enabled)
select '商家入驻与商品管理', 'merchant', '商家注册后会生成入驻申请，管理员审核通过后才能上架商品。商家可以编辑自己的商品、上下架商品，并处理自己商品产生的订单发货。被管理员打回的商品需要根据原因修改后再处理。', 1
where not exists (select 1 from chat_knowledge where title = '商家入驻与商品管理');
insert into chat_knowledge(title, category, content, enabled)
select '管理员后台说明', 'admin', '管理员可以审核商家申请、管理普通用户和商家账号、查看所有商品并打回违规内容，还可以查看运营数据看板、用户画像、推荐算法结果和智能客服配置。', 1
where not exists (select 1 from chat_knowledge where title = '管理员后台说明');
insert into chat_knowledge(title, category, content, enabled)
select '售后服务建议', 'service', '如商品存在质量问题，请保留订单信息、商品照片和问题说明。平台演示系统目前未实现完整退款流程，可通过客服记录问题并引导管理员或商家线下处理。', 1
where not exists (select 1 from chat_knowledge where title = '售后服务建议');
