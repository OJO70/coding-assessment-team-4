--user
INSERT INTO Users (user_id, name, username, password, address, is_admin) VALUES
  ('00000000-0000-0000-0000-000000000001', 'Admin Staff', 'Admin',     'admin123', '1 Office Road, Cardiff', TRUE),
  ('00000000-0000-0000-0000-000000000002', 'Roy',         'Keane',     'Roy123',   '2 Grit Street, Cardiff', FALSE),
  ('00000000-0000-0000-0000-000000000003', 'Anthony',     'Joshau',    'Aj123',    '3 London Road, Cardiff', FALSE),
  ('00000000-0000-0000-0000-000000000004', 'Shakur',      'Stevenson', 'Shak123',  '4 Blue Avenue, Cardiff', FALSE);

--vehicles
INSERT INTO Vehicles (vehicle_id, make, model, colour) VALUES
  ('10000000-0000-0000-0000-000000000001', 'Ford',       'Fiesta',   'Blue'),
  ('10000000-0000-0000-0000-000000000002', 'Vauxhall',   'Corsa',    'Red'),
  ('10000000-0000-0000-0000-000000000003', 'Toyota',     'Yaris',    'White'),
  ('10000000-0000-0000-0000-000000000004', 'Volkswagen', 'Golf',     'Black'),
  ('10000000-0000-0000-0000-000000000005', 'BMW',        '3 Series', 'Grey');

--bookings
INSERT INTO Bookings (booking_id, user_id, vehicle_id, start_time, end_time, booking_type, total_booking_cost) VALUES
  ('BK01',
   (SELECT user_id FROM Users WHERE username = 'Admin'),
   (SELECT vehicle_id FROM Vehicles WHERE model = 'Fiesta'),
   '2026-12-20 09:00', '2026-12-23 09:00', 'rental', 105.00);