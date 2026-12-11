INSERT INTO restaurants (name, address, description) VALUES
    ('Beshbarmak House', 'Abay Ave 10, Almaty', 'Kazakh national cuisine'),
    ('Pizza Napoli', 'Dostyk Ave 25, Almaty', 'Wood-fired Italian pizza');

INSERT INTO menu_items (restaurant_id, name, description, price, available) VALUES
    (1, 'Beshbarmak', 'Boiled meat with noodles and onion broth', 3500.00, TRUE),
    (1, 'Manty', 'Steamed dumplings with lamb, 6 pcs', 2400.00, TRUE),
    (1, 'Baursak', 'Traditional fried dough, 10 pcs', 800.00, TRUE),
    (2, 'Margherita', 'Tomato sauce, mozzarella, basil', 3200.00, TRUE),
    (2, 'Pepperoni', 'Tomato sauce, mozzarella, pepperoni', 3900.00, TRUE),
    (2, 'Tiramisu', 'Classic Italian dessert', 1800.00, TRUE);
