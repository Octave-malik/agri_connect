-- V5__seed_inventory_and_warehouses.sql (CORRECTED)
-- Purpose: Seed sample warehouses, inventory, and pending requests for officer testing

-- 1. Insert warehouses
INSERT INTO warehouse (id, name, location, latitude, longitude, created_by_id)
VALUES 
    (1, 'Nakuru Central Warehouse', 'Nakuru Town', -0.3031, 36.0800, 4),
    (2, 'Naivasha Sub-County Warehouse', 'Naivasha', -0.7167, 36.4310, 4);  -- Removed the extra 'a'

-- 2. Insert inventory (seed stock levels for both consumables and reusables)
INSERT INTO inventory (id, equipment_id, quantity_available, season_id, warehouse_id, last_updated)
VALUES
    (1, 1, 1000, 1, 1, NOW()),  -- Maize Seeds, Nakuru Central
    (2, 2, 500, 1, 1, NOW()),   -- Fertilizer, Nakuru Central
    (3, 3, 10, 1, 2, NOW());    -- Ploughs, Naivasha

-- 3. Insert pending equipment requests (waiting officer action)
INSERT INTO equipment_request (id, equipment_id, farmer_id, requested_at, purpose, village, approved, approved_by_id)
VALUES
    (11, 1, 2, NOW(), 'Requesting maize seeds for planting', 'Karai', 0, NULL),
    (12, 2, 6, NOW(), 'Fertilizer to boost yields', 'Nakuru West', 0, NULL),
    (13, 3, 9, NOW(), 'Plough required for land preparation', 'Naivasha East', 0, NULL);