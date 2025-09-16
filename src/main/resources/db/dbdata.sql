DB data:
SELECT * FROM agri_db.announcement;
# created_at, created_by_id, id, message, title, visible_to
'2025-07-25 13:11:24.713408', '4', '2', 'See you at noon exactly', 'Noon Meeting', 'ALL'
'2025-07-25 13:40:06.931587', '4', '3', 'We have new season upon us. We need our registers updated. Need your thoughts on this', 'New Season', 'ALL'

SELECT * FROM agri_db.audit_log;
# id, performed_by_id, timestamp, action, target_entity

SELECT * FROM agri_db.distribution;
# date_distributed, expected_return_date, quantity_given, returned, equipment_id, farmer_id, id, season_id, warehouse_id
'2025-07-01', NULL, '50', NULL, '1', '1', '1', '1', '1'
'2025-07-03', NULL, '30', NULL, '2', '1', '2', '1', '1'
'2025-07-05', '2025-07-20', '1', '1', '3', '1', '3', '1', '2'
'2025-07-10', '2025-07-25', '1', '0', '3', '1', '4', '1', '2'
'2025-09-05', '2025-09-25', '1', '1', '3', '1', '5', '2', '1'
'2025-07-02', NULL, '40', NULL, '1', '2', '6', '1', '1'
'2025-07-04', NULL, '25', NULL, '2', '2', '7', '1', '1'
'2025-07-06', '2025-07-18', '1', '1', '3', '2', '8', '1', '2'
'2025-07-12', '2025-07-22', '1', '0', '3', '2', '9', '1', '2'
'2025-07-15', NULL, '10', NULL, '1', '2', '10', '1', '1'

SELECT * FROM agri_db.equipment;
# is_reusable, id, category, description, name, unit
'0', '1', 'SEED', 'Certified hybrid maize seeds', 'Maize Seeds', 'kg'
'0', '2', 'FERTILIZER', 'Top dressing fertilizer', 'DAP Fertilizer', 'kg'
'1', '3', 'PLOUGH', 'Re-usable manual plough', 'Plough', 'unit'
'0', '4', 'SEED', 'Certified bean seeds, drought resistant variety', 'Bean Seeds', 'kg'
'0', '5', 'SEED', 'Hybrid sorghum seeds suitable for semi-arid areas', 'Sorghum Seeds', 'kg'
'0', '6', 'FERTILIZER', 'Nitrogen-based fertilizer for crop growth', 'Urea Fertilizer', 'kg'
'0', '7', 'FERTILIZER', 'Organic compost manure for soil health', 'Organic Manure', 'kg'
'1', '8', 'MACHINERY', 'Reusable motorized water pump', 'Water Pump', 'unit'
'1', '9', 'MACHINERY', 'Tractor for ploughing and harrowing', 'Tractor', 'unit'
'0', '10', 'PESTICIDE', 'Herbicide for weed control in maize farms', 'Maize Herbicide', 'litre'
'0', '11', 'PESTICIDE', 'Insecticide to control locusts and aphids', 'General Insecticide', 'litre'
'1', '12', 'TOOL', 'Handheld hoe for land preparation', 'Hoe', 'unit'
'1', '13', 'TOOL', 'Knapsack sprayer for pesticides and herbicides', 'Sprayer', 'unit'


SELECT * FROM agri_db.equipment_request;
# requested_at, approved_by_id, equipment_id, farmer_id, id, purpose, ward, approved
'2025-06-10', NULL, '1', '2', '4', 'For maize planting season', 'Lake View', '1'
'2025-06-12', '4', '2', '2', '5', 'For fertilizer application', 'Lake View', '1'
'2025-06-13', '4', '3', '2', '6', 'Ploughing land before rains', 'Lake View', '0'
'2025-07-28', NULL, '1', '2', '7', 'Planting maize for season', 'Lake View', '1'
'2025-01-15', NULL, '1', '2', '8', 'Planting maize for long rains season', 'Lake View', '0'
'2025-01-10', '4', '2', '2', '9', 'Fertilizer for maize crop', 'Lake View', '1'
'2025-01-05', '4', '3', '2', '10', 'Land preparation for planting', 'Lake View', '0'
'2025-08-21', NULL, '1', '2', '11', 'Requesting maize seeds for planting', 'Lake View', '0'
'2025-08-21', NULL, '2', '6', '12', 'Fertilizer to boost yields', 'Viwandani', '0'
'2025-08-21', NULL, '3', '9', '13', 'Plough required for land preparation', 'Naivasha East', '0'
'2025-08-28', '3', '2', '1', '14', 'I need this for my potatoes ', 'Mai Mahiu', '1'
'2025-08-28', '3', '3', '1', '15', 'I need to use it to weed off last seasons maize stalk', 'Mai Mahiu', '1'
'2025-08-28', '5', '1', '1', '16', 'I need maize seeds for planting', 'Mai Mahiu', '1'




SELECT * FROM agri_db.feedback;
# approved, created_at, farmer_id, id, season_id, content
'1', '2025-07-25 19:29:13.606084', '2', '4', '1', 'Received fertilizer on time. Yield improved.'
'1', '2025-07-25 19:29:13.606084', '2', '5', '2', 'Equipment arrived late. Please improve timing.'
'0', '2025-07-25 19:29:13.606084', '2', '6', '3', 'Appreciate the new plough. It was efficient.'

SELECT * FROM agri_db.inventory;
# quantity_available, equipment_id, id, last_updated, season_id, warehouse_id
'1000', '1', '1', '2025-08-21 02:26:20.000000', '1', '1'
'500', '2', '2', '2025-08-21 02:26:20.000000', '1', '1'
'10', '3', '3', '2025-08-21 02:26:20.000000', '1', '2'

SELECT * FROM agri_db.season;
# end_date, start_date, id, name
'5', '3', '1', 'LONG_RAINS'
'12', '9', '2', 'SHORT_RAINS'
'8', '6', '3', 'DRY_SEASON'
'2', '1', '4', 'OFF_SEASON'


SELECT * FROM agri_db.users;
# id, email, password, phone, role, username, first_name, last_name, ward
'1', 'mbueno@gmail.com', '$2a$10$EbzWz5vJVcSn3VvcTBmUUOOtcPfAbQxbOEC4EF//rMTTvEA/YZeyq', '+254706624095', 'FARMER', 'mbueno', 'Michael', 'mbueno', 'Mai Mahiu'
'2', 'ndenoh@example.com', '$2a$10$wiiWH17PECTDQEXOuiIYKO6Rq7lioZ0JlIuaaB/3/L953oB9iv9ri', '+254704995000', 'FARMER', 'ndenoh', 'Nicholas', 'ndenoh', 'Lake View'
'3', 'kavuti@gmail.com', '$2a$10$WQmjFaJmF8pvOkJzZbGuget5s9dWpbcmxE74J56u6VpMnX8BkNjt6', '+254759982240', 'OFFICER', 'kavuti', 'Kevin', 'kavuti', NULL
'4', 'admin@agri.com', '$2a$12$Lr9VlpaPxxwMhuKijKqZzOdL8lfk9UrvUJByCX2eFwzF07V1KCCdC', '+245745454545', 'ADMIN', 'SysAdmin', 'System', 'SysAdmin', NULL
'5', 'mwaniki@gmail.com', '$2a$10$vw.32hHsUxKyieQGQC.jS.Pank7R/EOia0Ea42/bqEYLok/icQAJO', '+254704995540', 'OFFICER', 'mwaniki', 'Martin', 'mwaniki', NULL
'6', 'edward@gmail.com', '$2a$10$ujStgp5ejKTmovay5XDoTeDtULtSlGQzinZuvhk1mRRWcV2sLX40C', '+254700082240', 'FARMER', 'edward', 'Job', 'Edward', 'Viwandani'
'7', 'johnstone@gmail.com', '$2a$10$X1U9ois7PMrZL.7glce1euogC0KY378SlJU8I82ITMcyZUiun7Szi', '+254706000100', 'OFFICER', 'johnstone', 'Mutuku', 'Johnstone', NULL
'8', 'malik@gmail.com', '$2a$10$2g.muZ.e1KZkVHYszUuZMeUdFvmz5DfFcmfDyJRNHcZEKKhn0CBmK', '+254798765432', 'OFFICER', 'musau', 'Malik', 'Musau', NULL
'9', 'maya@gmail.com', '$2a$10$mC2UN5iWpQoVYO0yVKSKRO1/qGAE7/5QGBUUp//wUdJzDreDLcoZO', '+254704990000', 'FARMER', 'maya', 'Maya', 'Angelou', 'Naivasha East'
'10', 'kasee@gmail.com', '$2a$10$lq/pT9Dno75fxmLl9IaK2uMdyk8NXM9IXdYwm0M4z0ntjypkK4Ln.', '+254712312312', 'FARMER', 'kasee', 'Patrick', 'Kasee', 'Mai Mahiu'


SELECT * FROM agri_db.warehouse;
# latitude, longitude, created_by_id, id, location, name
'-0.3031', '36.08', '4', '1', 'Nakuru Town', 'Nakuru Central Warehouse'
'-0.7167', '36.431', '4', '2', 'Naivasha', 'Naivasha Sub-County Warehouse'
