-- V2: Seed data — Indian cities (lat/lng accurate)

-- Sellers spread across India
INSERT INTO sellers (name, phone, lat, lng, gst_number, seller_rating, pickup_availability_window, is_active)
VALUES
    ('Agri Fresh Pvt Ltd',      '+91-9876543210', 12.9716, 77.5946, '29AABCU9603R1ZJ', 4.8, '09:00-18:00', TRUE),   -- Bengaluru
    ('Mumbai Grocers Ltd',      '+91-9876543211', 19.0760, 72.8777, '27AABCU9603R1ZK', 4.5, '08:00-20:00', TRUE),   -- Mumbai
    ('Delhi Wholesale Hub',     '+91-9876543212', 28.6139, 77.2090, '07AABCU9603R1ZL', 4.7, '06:00-22:00', TRUE),   -- Delhi
    ('Chennai Traders',         '+91-9876543213', 13.0827, 80.2707, '33AABCU9603R1ZM', 4.3, '09:00-17:00', TRUE),   -- Chennai
    ('Hyderabad Provisions',    '+91-9876543214', 17.3850, 78.4867, '36AABCU9603R1ZN', 4.6, '09:00-19:00', TRUE);   -- Hyderabad

-- Warehouses strategically located at major logistics hubs
INSERT INTO warehouses (name, lat, lng, pincode, capacity_kg, operating_hours, contact_number, is_active)
VALUES
    ('JT Warehouse — Bengaluru Central', 13.0358, 77.5970, '560023', 80000.0, '06:00-22:00', '080-12345678', TRUE),
    ('JT Warehouse — Mumbai JNPT',       19.1075, 72.9213, '400707', 120000.0,'00:00-24:00', '022-23456789', TRUE),
    ('JT Warehouse — Delhi NCR',         28.5355, 77.3910, '201301', 100000.0,'00:00-24:00', '011-34567890', TRUE),
    ('JT Warehouse — Pune Logistics',    18.5204, 73.8567, '411001', 60000.0, '07:00-21:00', '020-45678901', TRUE),
    ('JT Warehouse — Hyderabad',         17.4065, 78.4772, '500081', 70000.0, '06:00-22:00', '040-56789012', TRUE),
    ('JT Warehouse — Chennai Port',      13.0827, 80.2707, '600001', 90000.0, '00:00-24:00', '044-67890123', TRUE),
    ('JT Warehouse — Kolkata',           22.5726, 88.3639, '700001', 75000.0, '06:00-22:00', '033-78901234', TRUE),
    ('JT Warehouse — Ahmedabad',         23.0225, 72.5714, '380001', 65000.0, '07:00-21:00', '079-89012345', TRUE);

-- Customers across India
INSERT INTO customers (name, phone, lat, lng, gst_number, pincode, tier, credit_limit, preferred_delivery_slot, is_active)
VALUES
    ('Rajesh Kirana Store',       '+91-9000000001', 12.9352, 77.6245, '29AACCK9603R1ZA', '560034', 'GOLD',   500000.0, 'MORNING',   TRUE),  -- Bengaluru
    ('Suresh Supermarket',        '+91-9000000002', 19.0176, 72.8562, '27AACCK9603R1ZB', '400050', 'SILVER', 200000.0, 'AFTERNOON', TRUE),  -- Mumbai
    ('Priya General Store',       '+91-9000000003', 28.7041, 77.1025, '07AACCK9603R1ZC', '110086', 'BRONZE', 50000.0,  'EVENING',   TRUE),  -- Delhi
    ('Mohan Provisions',          '+91-9000000004', 13.0500, 80.2126, '33AACCK9603R1ZD', '600020', 'GOLD',   300000.0, 'MORNING',   TRUE),  -- Chennai
    ('Anita Mart',                '+91-9000000005', 17.4474, 78.3762, '36AACCK9603R1ZE', '500016', 'SILVER', 150000.0, 'MORNING',   TRUE),  -- Hyderabad
    ('Jaipur Kirana Hub',         '+91-9000000006', 26.9124, 75.7873, '08AACCK9603R1ZF', '302001', 'BRONZE', 75000.0,  'AFTERNOON', TRUE),  -- Jaipur
    ('Pune Retail Corner',        '+91-9000000007', 18.5314, 73.8446, '27AACCK9603R1ZG', '411004', 'SILVER', 180000.0, 'MORNING',   TRUE),  -- Pune
    ('Kolkata Bazaar',            '+91-9000000008', 22.5726, 88.3639, '19AACCK9603R1ZH', '700019', 'GOLD',   400000.0, 'AFTERNOON', TRUE);  -- Kolkata

-- Products linked to sellers
INSERT INTO products (name, price, weight_kg, length_cm, width_cm, height_cm, hsn_code, category, is_perishable, is_fragile, mrp, min_order_quantity, seller_id)
VALUES
    ('Tata Salt 1kg',            18.0,  1.0,  15.0, 10.0, 5.0,  '2501',   'FMCG',          FALSE, FALSE, 20.0,  12, 1),
    ('Amul Butter 500g',         280.0, 0.5,  12.0, 8.0,  5.0,  '0405',   'DAIRY',         TRUE,  FALSE, 290.0, 6,  2),
    ('Fortune Refined Oil 5L',   680.0, 5.2,  30.0, 15.0, 10.0, '1512',   'EDIBLE_OIL',    FALSE, FALSE, 720.0, 4,  3),
    ('Daawat Basmati Rice 5kg',  499.0, 5.0,  40.0, 20.0, 10.0, '1006',   'STAPLES',       FALSE, FALSE, 550.0, 2,  4),
    ('Bonn Bread 400g',          45.0,  0.4,  25.0, 12.0, 8.0,  '1905',   'BAKERY',        TRUE,  FALSE, 50.0,  24, 5),
    ('Colgate Toothpaste 200g',  110.0, 0.2,  16.0, 6.0,  4.0,  '3306',   'PERSONAL_CARE', FALSE, FALSE, 120.0, 12, 1),
    ('Bisleri Water 1L',         20.0,  1.0,  8.0,  8.0,  20.0, '2201',   'BEVERAGES',     FALSE, FALSE, 20.0,  48, 2),
    ('Lays Chips 26g',           10.0,  0.026,18.0, 12.0, 2.0,  '2106',   'SNACKS',        FALSE, FALSE, 10.0,  50, 3);
