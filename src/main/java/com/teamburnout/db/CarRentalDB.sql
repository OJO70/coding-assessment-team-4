CREATE TABLE Users (
user_id UUID PRIMARY KEY,
name VARCHAR (50) NOT NULL,
username VARCHAR (50) NOT NULL UNIQUE,
password VARCHAR (50) NOT NULL,
address VARCHAR (200) NOT NULL,
is_admin BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE Vehicles (
vehicle_id UUID PRIMARY KEY,
make VARCHAR (50) NOT NULL,
model VARCHAR (50) NOT NULL,
colour VARCHAR (50) NOT NULL,
current_location VARCHAR (50) NOT NULL
);

CREATE TABLE Bookings (
booking_id UUID PRIMARY KEY,
user_id UUID NOT NULL,
vehicle_id UUID NOT NULL,
start_time TIMESTAMP NOT NULL,
end_time TIMESTAMP NOT NULL,
booking_type VARCHAR(50) NOT NULL,
total_booking_cost NUMERIC(10,2) NOT NULL CHECK (total_booking_cost > 0),
suspended BOOLEAN DEFAULT FALSE NOT NULL,
cancelled BOOLEAN DEFAULT FALSE NOT NULL,
CHECK (end_time > start_time),
FOREIGN KEY (user_id) REFERENCES Users(user_id),
FOREIGN KEY (vehicle_id) REFERENCES Vehicles(vehicle_id)
);

CREATE TABLE repair_bookings (
booking_id UUID PRIMARY KEY,
maintenance_type VARCHAR(50) NOT NULL,
FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id),
CHECK (maintenance_type IN ('REPAIR' , 'MAINTENANCE'))
);

CREATE TABLE pick_up_bookings (
booking_id UUID PRIMARY KEY,
pick_up_location VARCHAR(50) NOT NULL,
drop_off_location VARCHAR(50) NOT NULL,
FOREIGN KEY (booking_id) REFERENCES Bookings(booking_id)
);