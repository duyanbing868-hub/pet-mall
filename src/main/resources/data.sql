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
