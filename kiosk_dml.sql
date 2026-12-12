-- ===========================================================================
-- LOCATIONS
-- ===========================================================================

INSERT INTO Location (id, name)
VALUES ('1de484ac-b630-36fa-abe6-15303219a075',
       'University Hall');
INSERT INTO Location (id, name)
VALUES ('7ff31d49-c527-3333-89e0-586bd491df9c',
       'DLSU Laguna');

-- ===========================================================================
-- EATERIES
-- ===========================================================================

INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('d54e9215-3f19-3284-96c1-1219ecc28136',
       'Belgian Waffles',
       'belgian_waffles@gmail.com',
       '+639170000001',
       'OPEN');
INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Cordog Corner',
       'cordog_corner@gmail.com',
       '+639170000002',
       'OPEN');
INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Kitchen City',
       'kitchen_city@gmail.com',
       '+639170000003',
       'OPEN');
INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'Dorm''s Cafe',
       'dorms_cafe@gmail.com',
       '+639170000004',
       'OPEN');
INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'SHS Canteen',
       'shs_canteen@gmail.com',
       '+639170000005',
       'OPEN');
INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Big Boyz',
       'big_boyz@gmail.com',
       '+639170000006',
       'OPEN');
INSERT INTO Eatery (id, name, email, contact_number, status)
VALUES ('4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'Ate Rica''s Bacsilog',
       'ate_ricas_bacsilog@gmail.com',
       '+639170000007',
       'OPEN');

-- ===========================================================================
-- EATERY LOCATIONS
-- ===========================================================================

INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('d54e9215-3f19-3284-96c1-1219ecc28136',
       '1de484ac-b630-36fa-abe6-15303219a075');
INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('8eb66417-95ec-38c0-b34a-ca75faa99397',
       '7ff31d49-c527-3333-89e0-586bd491df9c');
INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '7ff31d49-c527-3333-89e0-586bd491df9c');
INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '7ff31d49-c527-3333-89e0-586bd491df9c');
INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '7ff31d49-c527-3333-89e0-586bd491df9c');
INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '7ff31d49-c527-3333-89e0-586bd491df9c');
INSERT INTO EateryLocation (eatery_id, location_id)
VALUES ('4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '7ff31d49-c527-3333-89e0-586bd491df9c');

-- ===========================================================================
-- ADMIN ACCOUNTS
-- ===========================================================================

INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('ec63bcf5-8be8-3218-9920-321f893a71c4',
       NULL,
       'Andrei John',
       'Paleracio',
       'Sumilang',
       'andrei_sumilang@dlsu.edu.ph',
       '45c07b57752d0060756199eff1144dd9b4271e687dafbde535e25f0885654e14',
       0);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('202686fd-3589-326a-b601-6b7469fd0da6',
       NULL,
       'Gyan Andrei',
       'Navea',
       'Catabay',
       'gyan_andrei@dlsu.edu.ph',
       'c4b3854c98c9cb0bc39670c9771e18d6414218eda861edbb4d5d4d28a7c365e5',
       0);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('ea45cd9a-bba3-3ca8-b2bc-36ee1f1848d5',
       NULL,
       'Fatima',
       NULL,
       'Orolfo',
       'fatima_orolfo@dlsu.edu.ph',
       '9a3fffef7145731058b2ba1dd03c7099553cd7195692f3ba1863e48ba8876aff',
       0);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('89032610-6768-3764-875f-e7389dea4555',
       NULL,
       'Ayesa',
       NULL,
       'Tesorero',
       'ayesa_tesorero@dlsu.edu.ph',
       'b458b2ba90956dbdd8453cdad0a5a833c300cb344a41edad77a4f2c07553c9fc',
       0);

-- ===========================================================================
-- STAFF ACCOUNTS
-- ===========================================================================

INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('e6020278-a1d2-303f-bc17-29020480ce81',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'Carlos',
       NULL,
       'Mendoza',
       'belgian_waffles_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('cb229538-4fa8-3263-acb4-9147f2a110ea',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'Isabella',
       NULL,
       'Dela Cruz',
       'belgian_waffles_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('81645143-deb2-330e-9218-f86bbb22974e',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'Julia',
       NULL,
       'Dela Cruz',
       'belgian_waffles_worker_3@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('b8a4f18c-de66-36de-ae86-b0ceac151396',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'Hannah',
       NULL,
       'Cruz',
       'belgian_waffles_worker_4@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('b4ea3e93-3fac-3219-8103-0857d9bcdbc5',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Adrian',
       NULL,
       'Lim',
       'cordog_corner_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('d21b8b4c-0905-3976-ad63-e75a26f74c38',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'David',
       NULL,
       'Garcia',
       'cordog_corner_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('6d1113a1-4d93-3456-8bad-096b1cf4cb51',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Elaine',
       NULL,
       'Santos',
       'cordog_corner_worker_3@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('173ec257-20e9-3c54-8860-633b76757612',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Jacob',
       NULL,
       'Bautista',
       'cordog_corner_worker_4@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('3fcfd118-f2bf-3583-bcfe-a63cb42050dc',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Daniel',
       NULL,
       'Rivera',
       'cordog_corner_worker_5@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('da5eea48-802b-3083-aeb3-f92cbbdd28fc',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Hannah',
       NULL,
       'Garcia',
       'kitchen_city_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('a601c1e9-b74b-3add-938f-c9be8ce93b55',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Mark',
       NULL,
       'Navarro',
       'kitchen_city_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('13af9f09-9076-344d-a2c1-7db7043835bd',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Beatrice',
       NULL,
       'Cruz',
       'kitchen_city_worker_3@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('b3b02934-7772-35c7-aac9-9a78790e3783',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'Hannah',
       NULL,
       'Castillo',
       'dorms_cafe_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('89933226-a6dc-3b65-8a0e-47e792add5c6',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'Julia',
       NULL,
       'Rivera',
       'dorms_cafe_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('5cfda45e-2bc1-3597-98f1-bb2952396258',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Bianca',
       NULL,
       'Bautista',
       'shs_canteen_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('165952d7-4e09-334d-a28a-3aedb66d2c49',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Carlos',
       NULL,
       'Bautista',
       'shs_canteen_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('f0ad3070-c0ce-3df0-bc5b-4b917e9e6885',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Sean',
       NULL,
       'Castillo',
       'shs_canteen_worker_3@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('52b8fc2e-7e0c-344a-9889-4f319fe38367',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Christian',
       NULL,
       'Aquino',
       'shs_canteen_worker_4@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('1bc93fc5-50a2-351d-82e7-027cda1ebaae',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Therese',
       NULL,
       'Villanueva',
       'big_boyz_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('64748c9e-bb8d-306e-83d7-22707b902d2b',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Elaine',
       NULL,
       'Reyes',
       'big_boyz_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('cb3f6b01-92aa-35bc-b848-50e4fe6ef965',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Hannah',
       NULL,
       'Lopez',
       'big_boyz_worker_3@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('1bb2ff98-5f10-3001-ac7b-b94603ba814a',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'Lucas',
       NULL,
       'Rivera',
       'ate_ricas_bacsilog_worker_1@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       3);
INSERT INTO Account (id, eatery_id, first_name, middle_name, last_name, email, password, permission)
VALUES ('a5e2aaf8-2170-3f11-90e7-7770adc0327e',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'Isabella',
       NULL,
       'Aquino',
       'ate_ricas_bacsilog_worker_2@gmail.com',
       '27cc6994fc1c01ce6659c6bddca9b69c4c6a9418065e612c69d110b3f7b11f8a',
       1);

-- ===========================================================================
-- CATEGORIES
-- ===========================================================================

INSERT INTO Category (id, eatery_id, name)
VALUES ('da71c014-45b9-391f-a33b-6afebade8abb',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'Sweet Waffles');
INSERT INTO Category (id, eatery_id, name)
VALUES ('bfb2c488-f458-3263-b0b0-fe5f42f0c65b',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'Savory Waffles');
INSERT INTO Category (id, eatery_id, name)
VALUES ('5b42754a-deda-3b40-9772-d030db4774a5',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'Silog Meals');
INSERT INTO Category (id, eatery_id, name)
VALUES ('848acf72-1ffc-38fb-b90a-9293ed598ccb',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'Sisig');
INSERT INTO Category (id, eatery_id, name)
VALUES ('de811a7b-0c1d-348c-99ae-2e83054c3734',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Corndogs');
INSERT INTO Category (id, eatery_id, name)
VALUES ('33e178b6-36dd-3e13-8bd5-48d8654a66a6',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Fries & Sides');
INSERT INTO Category (id, eatery_id, name)
VALUES ('ecef3cd9-1769-3b41-84de-938309c40b86',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'Drinks');
INSERT INTO Category (id, eatery_id, name)
VALUES ('34cc3ff8-3b9c-3956-9540-725daf940300',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Rice Meals');
INSERT INTO Category (id, eatery_id, name)
VALUES ('0dc44296-0824-35e6-9a57-11d7cd0baec6',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Noodles');
INSERT INTO Category (id, eatery_id, name)
VALUES ('72dca711-da21-3dfa-8f65-75716ed63d53',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'Snacks');
INSERT INTO Category (id, eatery_id, name)
VALUES ('c9503dc5-f141-3819-8098-2973ccee1c33',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'Coffee');
INSERT INTO Category (id, eatery_id, name)
VALUES ('28cf7150-3dff-32c9-96b6-21e05b93ffed',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'Non-Coffee');
INSERT INTO Category (id, eatery_id, name)
VALUES ('a3751473-ea47-319b-b5a6-6f3739314d9d',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'Pastries');
INSERT INTO Category (id, eatery_id, name)
VALUES ('f5e68285-f812-3cda-9bc8-ca35fe6c35aa',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Rice Meals');
INSERT INTO Category (id, eatery_id, name)
VALUES ('1e0121f2-bf24-3d31-8c4e-617126fb9681',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Snacks');
INSERT INTO Category (id, eatery_id, name)
VALUES ('fd9eedf2-d6e7-3c7a-bc50-88d9695d0b93',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'Drinks');
INSERT INTO Category (id, eatery_id, name)
VALUES ('8afa01d4-d4b2-3269-8714-197bf3ae64a2',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Burgers');
INSERT INTO Category (id, eatery_id, name)
VALUES ('f348ea97-abd5-3985-bd71-56c5bfc3264b',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Sides');
INSERT INTO Category (id, eatery_id, name)
VALUES ('4b1f9676-832e-3029-8812-343946e51f2e',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'Drinks');

-- ===========================================================================
-- MENU ITEMS
-- ===========================================================================

INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('41dc1240-2e5a-3731-b6ee-1204c938b904',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Plain Waffle',
       4600,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('1d08f623-1008-3dd1-b97e-2a9d8a7fcd39',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Chocolate Waffle',
       6300,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('31e0eca8-89c2-3a2c-a14e-1bfd41d80edd',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Caramel Waffle',
       6300,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('e3778167-de17-3ec1-ba83-d268a6cfea3d',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Peanut Butter Waffle',
       6300,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('c575bc55-1a20-3a87-917f-128b7ce93f24',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Strawberry Waffle',
       6800,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('78fc1506-ac81-345d-8640-29aa2801eb84',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Blueberry Waffle',
       6800,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('0304604b-1c5a-3f99-bd57-35003eab86c9',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Custard Waffle',
       6800,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('02b30d43-f244-3a84-9bda-05a702759269',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Hazelnut Waffle',
       7400,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('4e8c63b3-ece5-3562-bb5b-06302078fd15',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Cream Cheese Waffle',
       7400,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('b772362d-9013-3c23-8685-fe3d297c2afa',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Banana Chocolate Waffle',
       7400,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('89b5490e-a040-377d-a9f2-c67d52df5be8',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Banana Caramel Waffle',
       7400,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('41a99f80-bcf1-300d-951a-3643375e621e',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'da71c014-45b9-391f-a33b-6afebade8abb',
       'Cookies & Cream Waffle',
       8000,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('cf87062c-8c21-3aed-b256-9fb2ea25baf4',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'bfb2c488-f458-3263-b0b0-fe5f42f0c65b',
       'Scrambled Egg Cheddar Waffle',
       8000,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('7ebf33aa-a7d0-3ea9-a1cd-7d77ae243b1b',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'bfb2c488-f458-3263-b0b0-fe5f42f0c65b',
       'Tuna Garlic Cream Cheese Waffle',
       8600,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('b8dc792c-dedd-3918-a415-3634fbb38208',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '5b42754a-deda-3b40-9772-d030db4774a5',
       'Bacsilog',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('a84df709-7d6a-3470-ab16-7bb9792bea9d',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '5b42754a-deda-3b40-9772-d030db4774a5',
       'Hotsilog',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('512da6f0-0d4b-3957-b7f5-096837daaedd',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '5b42754a-deda-3b40-9772-d030db4774a5',
       'Footsilog',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('eb23a29f-da79-3209-ab55-b9b14b1abb81',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '5b42754a-deda-3b40-9772-d030db4774a5',
       'Tapsilog',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('e1dc3780-90aa-32d3-9b6c-bc21b26f7d0c',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '5b42754a-deda-3b40-9772-d030db4774a5',
       'Tocilog',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('a55022f4-433f-3404-b818-a4811a12f9d1',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '5b42754a-deda-3b40-9772-d030db4774a5',
       'Nuggetsilog',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('f6437367-34bf-3f4b-91c0-73b2ded7e908',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '848acf72-1ffc-38fb-b90a-9293ed598ccb',
       'Bagnet Sisig',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('061068b3-aa88-3b0e-b0c6-94acd6e0eb1a',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'de811a7b-0c1d-348c-99ae-2e83054c3734',
       'Classic Corndog',
       5900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('f6026b3c-e1b9-3ef0-884e-2bc6e2e2c785',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'de811a7b-0c1d-348c-99ae-2e83054c3734',
       'Cheese Corndog',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('06e2beef-499a-3b59-9a52-93e47cc5f7a4',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'de811a7b-0c1d-348c-99ae-2e83054c3734',
       'Spicy Corndog',
       7900,
       'UNAVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('4fac3de9-fbf3-34a2-9fc4-45ca8c5493c1',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'de811a7b-0c1d-348c-99ae-2e83054c3734',
       'Mozzarella Corndog',
       8900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('8feace38-0e81-3050-93d7-98157e94dc1b',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '33e178b6-36dd-3e13-8bd5-48d8654a66a6',
       'Crinkle Fries',
       6900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('21218cd2-1913-3a60-abc7-4453677671da',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '33e178b6-36dd-3e13-8bd5-48d8654a66a6',
       'Cheese Fries',
       8900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('8191c34f-cce9-3d1e-a1f2-8087ac75a8f3',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '33e178b6-36dd-3e13-8bd5-48d8654a66a6',
       'Nachos',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('681e664c-2a61-3394-9aea-7ca3c2b4eb43',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'ecef3cd9-1769-3b41-84de-938309c40b86',
       'Iced Tea',
       4900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('97c4e599-d327-3403-9da2-c0aa46304711',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'ecef3cd9-1769-3b41-84de-938309c40b86',
       'Lemonade',
       5900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('b3736177-b48d-35bc-a9ae-3df89576e8a3',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'ecef3cd9-1769-3b41-84de-938309c40b86',
       'Bottled Water',
       2900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('1900c56c-5c5e-30a7-9c14-8fe8cfc2260a',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '34cc3ff8-3b9c-3956-9540-725daf940300',
       'Chicken Adobo Rice',
       11900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('5ae40195-f088-323a-bb6f-0cc1aa0c4250',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '34cc3ff8-3b9c-3956-9540-725daf940300',
       'Beef Caldereta Rice',
       13900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('00956a06-bb54-34eb-9898-4f8585ea0eb5',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '34cc3ff8-3b9c-3956-9540-725daf940300',
       'Pork Sinigang Rice',
       12900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('4e12f0b2-38a9-32f6-b655-1dcdfbdc3449',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '34cc3ff8-3b9c-3956-9540-725daf940300',
       'Bangus Sisig Rice',
       11900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('8f3b66b0-284a-37a4-bf98-a133fdb6aa4d',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '0dc44296-0824-35e6-9a57-11d7cd0baec6',
       'Pancit Bihon',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('214a4df9-11e2-30d4-991f-97bd0cf46f7c',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '0dc44296-0824-35e6-9a57-11d7cd0baec6',
       'Lomi',
       10900,
       'UNAVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('ef07267e-7297-3eef-bc3b-0551414fda69',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '0dc44296-0824-35e6-9a57-11d7cd0baec6',
       'Palabok',
       11900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('a348a80b-7c1a-30e1-a742-195b6ccbfb2a',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '72dca711-da21-3dfa-8f65-75716ed63d53',
       'Lumpiang Shanghai',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('ae1ca934-3c35-3e08-bd27-5b8bc1debf7e',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '72dca711-da21-3dfa-8f65-75716ed63d53',
       'Turon',
       4900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('c0b17165-b028-3132-98ca-f9c9d29238f4',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '72dca711-da21-3dfa-8f65-75716ed63d53',
       'Siomai',
       5900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('e58a0439-1f3f-35e9-871c-a8c17e80197e',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'c9503dc5-f141-3819-8098-2973ccee1c33',
       'Americano',
       8900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('44fb919b-2fd7-313e-80a2-6fb13d245331',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'c9503dc5-f141-3819-8098-2973ccee1c33',
       'Latte',
       10900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('cb979407-c49f-3dae-8302-76fc54fbd117',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'c9503dc5-f141-3819-8098-2973ccee1c33',
       'Cappuccino',
       10900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('8c0f4719-d77e-3df6-b826-5951b465377b',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'c9503dc5-f141-3819-8098-2973ccee1c33',
       'Mocha',
       11900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('23cf6f1e-a0b7-3f15-8384-5c31e15f3308',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '28cf7150-3dff-32c9-96b6-21e05b93ffed',
       'Matcha Latte',
       11900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('a55a6a5a-dbf5-322b-96cb-bb8406b9ceb9',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '28cf7150-3dff-32c9-96b6-21e05b93ffed',
       'Hot Chocolate',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('16e9a09a-ac08-39ce-b3ac-33272faed28c',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '28cf7150-3dff-32c9-96b6-21e05b93ffed',
       'Strawberry Milk',
       10900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('24f83165-d43e-3d9e-81a8-4d66317ec840',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'a3751473-ea47-319b-b5a6-6f3739314d9d',
       'Croissant',
       8900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('4c4fd5ba-59ed-3ac6-b3d9-f634ae32a2f4',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'a3751473-ea47-319b-b5a6-6f3739314d9d',
       'Ensaymada',
       6900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('501f8a93-b03d-3f80-9082-cfedcc49df46',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'a3751473-ea47-319b-b5a6-6f3739314d9d',
       'Cheesecake',
       12900,
       'UNAVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('688484cf-8dfc-3750-aa3d-fbf42c4ca2ba',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'a3751473-ea47-319b-b5a6-6f3739314d9d',
       'Chocolate Chip Cookie',
       4900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('fc4911db-c0a2-3016-ad64-1427efb10618',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'f5e68285-f812-3cda-9bc8-ca35fe6c35aa',
       'Siomai Rice',
       5900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('e091e08d-3801-31eb-903d-d7be175796d2',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'f5e68285-f812-3cda-9bc8-ca35fe6c35aa',
       'Fried Chicken Rice',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('821d6993-8bbf-3bc7-ad64-0394e9e09730',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'f5e68285-f812-3cda-9bc8-ca35fe6c35aa',
       'Pork BBQ Rice',
       6900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('c7117708-fdc5-3eef-8702-b925acc6bf72',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '1e0121f2-bf24-3d31-8c4e-617126fb9681',
       'Spaghetti',
       5900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('bc83ba7f-8bbe-3033-ad11-9cfd43617cc3',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '1e0121f2-bf24-3d31-8c4e-617126fb9681',
       'Palabok',
       5900,
       'UNAVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('44528490-7e3d-39e4-b0c0-f527ec549235',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '1e0121f2-bf24-3d31-8c4e-617126fb9681',
       'Sandwich',
       4900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('f5934715-ff1d-3c06-b7aa-81ff13005be4',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'fd9eedf2-d6e7-3c7a-bc50-88d9695d0b93',
       'Juice',
       2900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('25310095-bf04-3053-8d92-473f217d07bb',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'fd9eedf2-d6e7-3c7a-bc50-88d9695d0b93',
       'Bottled Water',
       2000,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('0543215b-56fc-380c-8691-80e54c8dad0c',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'fd9eedf2-d6e7-3c7a-bc50-88d9695d0b93',
       'Milk Tea',
       4900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('0c319211-c6bb-3305-acbc-fec07058a002',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '8afa01d4-d4b2-3269-8714-197bf3ae64a2',
       'Classic Burger',
       9900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('44ab14cc-8624-3a29-8b41-ab7ca76596ad',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '8afa01d4-d4b2-3269-8714-197bf3ae64a2',
       'Double Cheeseburger',
       14900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('83148d29-0b0f-3f75-b681-cae5d33d3b07',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '8afa01d4-d4b2-3269-8714-197bf3ae64a2',
       'Bacon Burger',
       13900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('a9ba19a7-9117-34c8-bfe3-c1fe28a244a2',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '8afa01d4-d4b2-3269-8714-197bf3ae64a2',
       'Chicken Sandwich',
       11900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('686a43fc-5ac3-39a2-b494-e9180199c3ab',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'f348ea97-abd5-3985-bd71-56c5bfc3264b',
       'Fries',
       4900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('6d49cc32-1c1a-3091-b75c-917d30d3fe7e',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'f348ea97-abd5-3985-bd71-56c5bfc3264b',
       'Onion Rings',
       5900,
       'UNAVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('fd6c971d-a1f8-3a6a-a4ac-21216fe79250',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'f348ea97-abd5-3985-bd71-56c5bfc3264b',
       'Nachos',
       7900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('2b7cbd82-d898-3705-8bf0-ee27892d7ed4',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '4b1f9676-832e-3029-8812-343946e51f2e',
       'Coke',
       3900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('4f10ef21-60f9-34c8-93be-01b9a2c409ae',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '4b1f9676-832e-3029-8812-343946e51f2e',
       'Iced Tea',
       3900,
       'AVAILABLE',
       FALSE);
INSERT INTO MenuItem (id, eatery_id, category_id, name, price, status, is_deleted)
VALUES ('4f6e0a18-fe94-379d-98aa-524c8e996465',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '4b1f9676-832e-3029-8812-343946e51f2e',
       'Milkshake',
       6900,
       'AVAILABLE',
       FALSE);

-- ===========================================================================
-- ORDERS
-- ===========================================================================

INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1795 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1740 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1685 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1630 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1575 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1520 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '1de484ac-b630-36fa-abe6-15303219a075',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1465 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'DELIVERY',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 294 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 285 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 276 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'DELIVERY',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 267 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 258 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 249 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '1de484ac-b630-36fa-abe6-15303219a075',
       'DELIVERY',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 240 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('a08e3113-85b6-30d2-ac9d-29d01d7b78d5',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 100 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('f4b5fa80-41d2-3418-b7d1-985ea55e9698',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'CANCELLED',
       DATE_SUB(NOW(), INTERVAL 95 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('ff91d362-71d3-37b1-b9a8-dcbd9a8c6b97',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 90 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('b9fa3a30-07ba-3b01-9d2f-a2e24f4a1a83',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'CANCELLED',
       DATE_SUB(NOW(), INTERVAL 85 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('88208726-5a20-3c0d-8dcf-8c4383f2637c',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 80 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('4ac154e4-ccdf-3745-830d-b007efa85b91',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'CANCELLED',
       DATE_SUB(NOW(), INTERVAL 75 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('80058cca-6568-34e7-9148-dbcc1369e33e',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '1de484ac-b630-36fa-abe6-15303219a075',
       'PICKUP',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 70 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('d1606101-78e5-3460-85b7-ec562b4d0e86',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'READY',
       DATE_SUB(NOW(), INTERVAL 60 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 52 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 44 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('d4ecffb3-dacd-3c3a-847b-72f74bcaec72',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 36 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('f350ba34-0947-3642-9732-cd56f2f47b8b',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 28 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('26a453ba-19bc-3c77-8f0a-273e65aefc71',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '7ff31d49-c527-3333-89e0-586bd491df9c',
       'PICKUP',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 20 MINUTE));
INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status, created_at)
VALUES ('930345ea-5310-3001-9197-1244a13e3fc3',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '1de484ac-b630-36fa-abe6-15303219a075',
       'PICKUP',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 12 MINUTE));

-- ===========================================================================
-- ORDER LINES
-- ===========================================================================

INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'f6437367-34bf-3f4b-91c0-73b2ded7e908',
       1,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'b8dc792c-dedd-3918-a415-3634fbb38208',
       3,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '4f10ef21-60f9-34c8-93be-01b9a2c409ae',
       1,
       3900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       'fd6c971d-a1f8-3a6a-a4ac-21216fe79250',
       1,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'e091e08d-3801-31eb-903d-d7be175796d2',
       2,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '0543215b-56fc-380c-8691-80e54c8dad0c',
       2,
       4900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '16e9a09a-ac08-39ce-b3ac-33272faed28c',
       2,
       10900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       'e58a0439-1f3f-35e9-871c-a8c17e80197e',
       3,
       8900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '501f8a93-b03d-3f80-9082-cfedcc49df46',
       3,
       12900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '00956a06-bb54-34eb-9898-4f8585ea0eb5',
       2,
       12900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '4fac3de9-fbf3-34a2-9fc4-45ca8c5493c1',
       2,
       8900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '31e0eca8-89c2-3a2c-a14e-1bfd41d80edd',
       3,
       6300);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '4e8c63b3-ece5-3562-bb5b-06302078fd15',
       1,
       7400);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'b8dc792c-dedd-3918-a415-3634fbb38208',
       3,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'a55022f4-433f-3404-b818-a4811a12f9d1',
       2,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'eb23a29f-da79-3209-ab55-b9b14b1abb81',
       3,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '44ab14cc-8624-3a29-8b41-ab7ca76596ad',
       1,
       14900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '2b7cbd82-d898-3705-8bf0-ee27892d7ed4',
       3,
       3900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '25310095-bf04-3053-8d92-473f217d07bb',
       2,
       2000);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'e091e08d-3801-31eb-903d-d7be175796d2',
       2,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '24f83165-d43e-3d9e-81a8-4d66317ec840',
       3,
       8900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '8f3b66b0-284a-37a4-bf98-a133fdb6aa4d',
       2,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '5ae40195-f088-323a-bb6f-0cc1aa0c4250',
       3,
       13900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '1900c56c-5c5e-30a7-9c14-8fe8cfc2260a',
       1,
       11900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'b3736177-b48d-35bc-a9ae-3df89576e8a3',
       1,
       2900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '8191c34f-cce9-3d1e-a1f2-8087ac75a8f3',
       3,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '06e2beef-499a-3b59-9a52-93e47cc5f7a4',
       3,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '78fc1506-ac81-345d-8640-29aa2801eb84',
       3,
       6800);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       'c575bc55-1a20-3a87-917f-128b7ce93f24',
       3,
       6800);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '7ebf33aa-a7d0-3ea9-a1cd-7d77ae243b1b',
       2,
       8600);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('a08e3113-85b6-30d2-ac9d-29d01d7b78d5',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'f6437367-34bf-3f4b-91c0-73b2ded7e908',
       3,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('a08e3113-85b6-30d2-ac9d-29d01d7b78d5',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '512da6f0-0d4b-3957-b7f5-096837daaedd',
       1,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('a08e3113-85b6-30d2-ac9d-29d01d7b78d5',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'eb23a29f-da79-3209-ab55-b9b14b1abb81',
       3,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('f4b5fa80-41d2-3418-b7d1-985ea55e9698',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '83148d29-0b0f-3f75-b681-cae5d33d3b07',
       2,
       13900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ff91d362-71d3-37b1-b9a8-dcbd9a8c6b97',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '821d6993-8bbf-3bc7-ad64-0394e9e09730',
       2,
       6900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ff91d362-71d3-37b1-b9a8-dcbd9a8c6b97',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       '0543215b-56fc-380c-8691-80e54c8dad0c',
       3,
       4900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('ff91d362-71d3-37b1-b9a8-dcbd9a8c6b97',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'bc83ba7f-8bbe-3033-ad11-9cfd43617cc3',
       3,
       5900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('b9fa3a30-07ba-3b01-9d2f-a2e24f4a1a83',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '688484cf-8dfc-3750-aa3d-fbf42c4ca2ba',
       2,
       4900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('88208726-5a20-3c0d-8dcf-8c4383f2637c',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '00956a06-bb54-34eb-9898-4f8585ea0eb5',
       1,
       12900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('88208726-5a20-3c0d-8dcf-8c4383f2637c',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       '8f3b66b0-284a-37a4-bf98-a133fdb6aa4d',
       1,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('4ac154e4-ccdf-3745-830d-b007efa85b91',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '4fac3de9-fbf3-34a2-9fc4-45ca8c5493c1',
       3,
       8900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80058cca-6568-34e7-9148-dbcc1369e33e',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '0304604b-1c5a-3f99-bd57-35003eab86c9',
       3,
       6800);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('80058cca-6568-34e7-9148-dbcc1369e33e',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '41dc1240-2e5a-3731-b6ee-1204c938b904',
       3,
       4600);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('d1606101-78e5-3460-85b7-ec562b4d0e86',
       'dbfa1c49-1944-3f76-b0a6-9a3fa3b76a20',
       '501f8a93-b03d-3f80-9082-cfedcc49df46',
       2,
       12900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'a84df709-7d6a-3470-ab16-7bb9792bea9d',
       1,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       'a55022f4-433f-3404-b818-a4811a12f9d1',
       1,
       9900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       '4c86c73d-2066-3df7-acf8-06e0ca6ad22c',
       '512da6f0-0d4b-3957-b7f5-096837daaedd',
       2,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'ae1ca934-3c35-3e08-bd27-5b8bc1debf7e',
       1,
       4900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'c0b17165-b028-3132-98ca-f9c9d29238f4',
       3,
       5900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'abffedd3-9554-3be9-9c60-c1b5e3b5969d',
       'ef07267e-7297-3eef-bc3b-0551414fda69',
       3,
       11900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('d4ecffb3-dacd-3c3a-847b-72f74bcaec72',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '686a43fc-5ac3-39a2-b494-e9180199c3ab',
       2,
       4900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('d4ecffb3-dacd-3c3a-847b-72f74bcaec72',
       'b7ad7adb-919f-39ee-bd85-304979dd14b1',
       '4f10ef21-60f9-34c8-93be-01b9a2c409ae',
       2,
       3900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('f350ba34-0947-3642-9732-cd56f2f47b8b',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       '4fac3de9-fbf3-34a2-9fc4-45ca8c5493c1',
       1,
       8900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('f350ba34-0947-3642-9732-cd56f2f47b8b',
       '8eb66417-95ec-38c0-b34a-ca75faa99397',
       'f6026b3c-e1b9-3ef0-884e-2bc6e2e2c785',
       2,
       7900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('26a453ba-19bc-3c77-8f0a-273e65aefc71',
       'a8d8e1d5-3f8f-373c-b59e-3037b539410a',
       'f5934715-ff1d-3c06-b7aa-81ff13005be4',
       2,
       2900);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('930345ea-5310-3001-9197-1244a13e3fc3',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '41a99f80-bcf1-300d-951a-3643375e621e',
       2,
       8000);
INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
VALUES ('930345ea-5310-3001-9197-1244a13e3fc3',
       'd54e9215-3f19-3284-96c1-1219ecc28136',
       '31e0eca8-89c2-3a2c-a14e-1bfd41d80edd',
       2,
       6300);

-- ===========================================================================
-- ORDER EVENTS
-- ===========================================================================

INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1795 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1791 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1783 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1775 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4f183bf8-4aff-3f50-9a75-63312dcafd94',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1763 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1740 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1736 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1728 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1720 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80d3fd79-c2cf-3ae5-a569-0b31f7efc6f4',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1708 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1685 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1681 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1673 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1665 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('3a694f61-5118-39a3-b4d6-ff28221ed6ed',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1653 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1630 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1626 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1618 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1610 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ed42f937-70a4-39bf-8c09-67a1f0eaf813',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1598 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1575 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1571 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1563 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1555 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('c366dba0-5490-3ae8-97b8-663bd47b5144',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1543 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1520 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1516 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1508 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1500 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6c496fdb-f4c2-35b1-b2e7-ff3ae5130ce9',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1488 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 1465 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 1461 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 1453 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'READY',
       DATE_SUB(NOW(), INTERVAL 1445 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('712dd212-e9a4-3f2a-8c4b-c2e736eaabf8',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 1433 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 294 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 290 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 282 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       'READY',
       DATE_SUB(NOW(), INTERVAL 274 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('8a4aac0a-f01b-3bc6-9c51-faeb02c4217e',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 262 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 285 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 281 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 273 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'READY',
       DATE_SUB(NOW(), INTERVAL 265 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ad1d9b1d-6b63-3646-ab08-f67a789e814f',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 253 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 276 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 272 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 264 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'READY',
       DATE_SUB(NOW(), INTERVAL 256 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('2193a0a3-a910-3e43-bc1f-7d104d1cc90f',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 244 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 267 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 263 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 255 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'READY',
       DATE_SUB(NOW(), INTERVAL 247 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d021ce1e-4700-3fb5-921b-db11ae76cb04',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 235 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 258 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 254 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 246 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'READY',
       DATE_SUB(NOW(), INTERVAL 238 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('17bc16e9-8750-3d4b-8ce7-80b0727eee94',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 226 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 249 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 245 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 237 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       'READY',
       DATE_SUB(NOW(), INTERVAL 229 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80ce25a6-b43c-38aa-b5f2-d594a421c441',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 217 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 240 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 236 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 228 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'READY',
       DATE_SUB(NOW(), INTERVAL 220 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('9d0dc4ed-89e6-3199-8d9f-2b8c07f1dc3f',
       'COMPLETED',
       DATE_SUB(NOW(), INTERVAL 208 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('a08e3113-85b6-30d2-ac9d-29d01d7b78d5',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 100 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('a08e3113-85b6-30d2-ac9d-29d01d7b78d5',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 96 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('f4b5fa80-41d2-3418-b7d1-985ea55e9698',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 95 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('f4b5fa80-41d2-3418-b7d1-985ea55e9698',
       'CANCELLED',
       DATE_SUB(NOW(), INTERVAL 91 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ff91d362-71d3-37b1-b9a8-dcbd9a8c6b97',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 90 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('ff91d362-71d3-37b1-b9a8-dcbd9a8c6b97',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 86 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('b9fa3a30-07ba-3b01-9d2f-a2e24f4a1a83',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 85 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('b9fa3a30-07ba-3b01-9d2f-a2e24f4a1a83',
       'CANCELLED',
       DATE_SUB(NOW(), INTERVAL 81 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('88208726-5a20-3c0d-8dcf-8c4383f2637c',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 80 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('88208726-5a20-3c0d-8dcf-8c4383f2637c',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 76 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4ac154e4-ccdf-3745-830d-b007efa85b91',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 75 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('4ac154e4-ccdf-3745-830d-b007efa85b91',
       'CANCELLED',
       DATE_SUB(NOW(), INTERVAL 71 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80058cca-6568-34e7-9148-dbcc1369e33e',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 70 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('80058cca-6568-34e7-9148-dbcc1369e33e',
       'REJECTED',
       DATE_SUB(NOW(), INTERVAL 66 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d1606101-78e5-3460-85b7-ec562b4d0e86',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 60 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d1606101-78e5-3460-85b7-ec562b4d0e86',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 56 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d1606101-78e5-3460-85b7-ec562b4d0e86',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 48 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d1606101-78e5-3460-85b7-ec562b4d0e86',
       'READY',
       DATE_SUB(NOW(), INTERVAL 40 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 52 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 48 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6db5f99d-ad32-3984-ae4d-f9906426e311',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 40 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 44 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 40 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('6bcadf9c-0971-3eb9-8653-ed93a5ec9156',
       'PREPARING',
       DATE_SUB(NOW(), INTERVAL 32 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d4ecffb3-dacd-3c3a-847b-72f74bcaec72',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 36 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('d4ecffb3-dacd-3c3a-847b-72f74bcaec72',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 32 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('f350ba34-0947-3642-9732-cd56f2f47b8b',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 28 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('f350ba34-0947-3642-9732-cd56f2f47b8b',
       'CONFIRMED',
       DATE_SUB(NOW(), INTERVAL 24 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('26a453ba-19bc-3c77-8f0a-273e65aefc71',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 20 MINUTE));
INSERT INTO OrderEvent (order_id, stage, occurred_at)
VALUES ('930345ea-5310-3001-9197-1244a13e3fc3',
       'PENDING',
       DATE_SUB(NOW(), INTERVAL 12 MINUTE));