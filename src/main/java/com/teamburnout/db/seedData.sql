--user
INSERT INTO Users (user_id, name, username, password, address, is_admin) VALUES
  ('00000000-0000-0000-0000-000000000001', 'Admin Staff', 'Admin',     'admin123', '1 Office Road, Cardiff', TRUE),
  ('00000000-0000-0000-0000-000000000002', 'Roy',         'Keane',     'Roy123',   '2 Grit Street, Cardiff', FALSE),
  ('00000000-0000-0000-0000-000000000003', 'Anthony',     'Joshau',    'Aj123',    '3 London Road, Cardiff', FALSE),
  ('00000000-0000-0000-0000-000000000004', 'Shakur',      'Stevenson', 'Shak123',  '4 Blue Avenue, Cardiff', FALSE);

--vehicles
INSERT INTO Vehicles (vehicle_id, make, model, colour, current_location) VALUES
  ('10000000-0000-0000-0000-000000000001', 'Ford',       'Fiesta',   'Blue', 'London' ),
  ('10000000-0000-0000-0000-000000000002', 'Vauxhall',   'Corsa',    'Red', 'Manchester'),
  ('10000000-0000-0000-0000-000000000003', 'Toyota',     'Yaris',    'White', 'Swansea'),
  ('10000000-0000-0000-0000-000000000004', 'Volkswagen', 'Golf',     'Black', 'Cardiff'),
  ('10000000-0000-0000-0000-000000000005', 'BMW',        '3 Series', 'Grey', 'Glasgow'),
  ('10000000-0000-0000-0000-000000000006', 'Rolls Royce',   'Cullinan', 'Grey', 'Edinburgh');

--bookings
INSERT INTO Bookings (booking_id, user_id, vehicle_id, start_time, end_time, booking_type, total_booking_cost, suspended, cancelled) VALUES
  ('00000000-0000-0000-0000-000000000001',
   (SELECT user_id FROM Users WHERE username = 'Admin'),
   (SELECT vehicle_id FROM Vehicles WHERE model = 'Fiesta'),
   '2026-12-20 09:00',
   '2026-12-21 09:00',
   'rental',
   55.00,
   true,
   false),

  ('00000000-0000-0000-0000-000000000002',
   (SELECT user_id FROM Users WHERE username = 'Admin'),
   (SELECT vehicle_id FROM Vehicles WHERE model = 'Fiesta'),
   '2026-12-20 09:00',
   '2026-12-23 09:00',
   'rental',
   105.00,
   false,
   false),

  ('00000000-0000-0000-0000-000000000003',
   (SELECT user_id FROM Users WHERE username = 'Keane'),
   (SELECT vehicle_id FROM Vehicles WHERE model = 'Golf'),
   '2026-12-20 09:00',
   '2026-12-23 09:00',
   'rental',
   105.00,
   false,
   false),

  ('00000000-0000-0000-0000-000000000004',
   (SELECT user_id FROM Users WHERE username = 'Joshau'),
   (SELECT vehicle_id FROM Vehicles WHERE model = '3 Series'),
   '2026-12-20 09:00',
   '2026-12-23 09:00',
   'rental',
   105.00,
   false,
   false),

  ('00000000-0000-0000-0000-000000000005',
   (SELECT user_id FROM Users WHERE username = 'Joshau'),
   (SELECT vehicle_id FROM Vehicles WHERE model = '3 Series'),
   '2026-12-24 09:00',
   '2026-12-24 11:00',
   'rental',
   105.00,
   false,
   false),

  ('00000000-0000-0000-0000-000000000006',
   (SELECT user_id FROM Users WHERE username = 'Stevenson'),
   (SELECT vehicle_id FROM Vehicles WHERE model = 'Golf'),
   '2026-12-20 09:00',
   '2026-12-23 09:00',
   'rental',
   105.00,
   false,
   true);