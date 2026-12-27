INSERT INTO store (name, address) VALUES
    ('QuickDrop Sector 14', 'Shop 12, Main Market, Sector 14, Gurgaon'),
    ('QuickDrop Cyber City', 'Unit 4, DLF Cyber City, Phase 2, Gurgaon');

INSERT INTO store_pincode (pincode, store_id)
SELECT p.pincode, s.id
FROM (VALUES
    ('122001', 'QuickDrop Sector 14'),
    ('122003', 'QuickDrop Sector 14'),
    ('122002', 'QuickDrop Cyber City'),
    ('122008', 'QuickDrop Cyber City'),
    ('122010', 'QuickDrop Cyber City')
) AS p (pincode, store_name)
JOIN store s ON s.name = p.store_name;

-- Prices are in paise: 19900 = Rs 199.
INSERT INTO product (name, description, category, price_paise) VALUES
    ('Silver Star Clips', 'Set of 6 metallic star hair clips', 'Star clips', 14900),
    ('Holographic Star Clips', 'Set of 4 colour-shifting star clips', 'Star clips', 19900),
    ('Mini Star Snap Clips', 'Set of 10 tiny pastel star snaps', 'Star clips', 12900),
    ('Chain Ear Cuff', 'Silver-tone cuff with a draped chain, no piercing needed', 'Ear cuffs', 24900),
    ('Dragon Ear Cuff', 'Wrap-around dragon cuff, no piercing needed', 'Ear cuffs', 34900),
    ('Pearl Ear Cuff Set', 'Set of 3 pearl-studded cuffs', 'Ear cuffs', 29900),
    ('Festival Face Gems', 'Stick-on face jewels, one sheet', 'Face gems', 17900),
    ('Under-Eye Crystal Gems', 'Self-adhesive crystals for under the eyes', 'Face gems', 19900),
    ('Pearl Face Stickers', 'Mixed-size stick-on pearls', 'Face gems', 14900),
    ('Chunky Glitter Gel', 'Silver face and body glitter gel, 30 ml', 'Glitter', 22900),
    ('Rose Gold Glitter Pot', 'Fine cosmetic glitter, 10 g', 'Glitter', 15900),
    ('Glitter Hair Spray', 'Wash-out sparkle spray, 100 ml', 'Glitter', 27900),
    ('LED Star Headband', 'Light-up star headband, batteries included', 'Light-up', 39900),
    ('Glow Stick Pack', 'Pack of 20 glow sticks with connectors', 'Light-up', 19900),
    ('LED Finger Lights', 'Set of 8 multi-colour finger lights', 'Light-up', 24900);

-- Give the stores different stock, including low and sold-out items, to make testing interesting.
INSERT INTO inventory (store_id, product_id, quantity)
SELECT s.id, p.id,
       CASE
           WHEN s.name = 'QuickDrop Sector 14' AND p.name = 'Dragon Ear Cuff' THEN 1
           WHEN s.name = 'QuickDrop Cyber City' AND p.name = 'LED Star Headband' THEN 0
           WHEN s.name = 'QuickDrop Sector 14' THEN 25
           ELSE 15
       END
FROM store s CROSS JOIN product p;
