CREATE TABLE Customers (
customer_id UUID PRIMARY KEY,
name VARCHAR (20) NOT NULL,
username VARCHAR (20) NOT NULL,
password VARCHAR (20) NOT NULL,
address VARCHAR (20) NOT NULL
);

CREATE TABLE Vehicles (
vehicle_id UUID PRIMARY KEY,
make VARCHAR (20) NOT NULL,
model VARCHAR (20) NOT NULL,
colour VARCHAR (20) NOT NULL
);


CREATE TABLE Bookings (
booking_id VARCHAR (50) PRIMARY KEY,
customer_id UUID,
vehicle_id UUID ,
start_time TIMESTAMP NOT NULL,
end_time TIMESTAMP NOT NULL,
booking_type VARCHAR(50) NOT NULL check (total_booking_cost >0),
total_booking_cost NUMERIC (5,2) NOT NULL,
suspended BOOLEAN DEFAULT FALSE NOT NULL,
cancelled BOOLEAN DEFAULT FALSE NOT NULL,
FOREIGN KEY customer_id REFERENCES Customers(customer_id),
FOREIGN KEY vehicle_id REFERENCES Vehicles(vehicle_id)
);







	
