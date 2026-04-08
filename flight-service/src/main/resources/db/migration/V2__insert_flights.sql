CREATE TABLE flights (
    id               BIGSERIAL PRIMARY KEY,
    flight_number    VARCHAR(10)    NOT NULL UNIQUE,
    origin           VARCHAR(3)     NOT NULL,
    destination      VARCHAR(3)     NOT NULL,
    departure_date   DATE           NOT NULL,
    departure_time   TIME           NOT NULL,
    available_seats  INT            NOT NULL DEFAULT 0 CHECK (available_seats >= 0),
    price            NUMERIC(10,2)  NOT NULL
);

INSERT INTO flights (flight_number, origin, destination, departure_date, departure_time, available_seats, price) VALUES
('AI101',  'DEL', 'BOM', '2025-07-01', '06:00', 120, 4500.00),
('AI102',  'BOM', 'DEL', '2025-07-01', '09:00', 100, 4500.00),
('AI201',  'DEL', 'BLR', '2025-07-01', '07:30', 90,  5200.00),
('AI202',  'BLR', 'DEL', '2025-07-01', '11:00', 85,  5200.00),
('AI301',  'BOM', 'BLR', '2025-07-01', '08:00', 110, 3800.00),
('AI302',  'BLR', 'BOM', '2025-07-01', '12:00', 95,  3800.00),
('AI401',  'DEL', 'MAA', '2025-07-02', '06:30', 130, 5800.00),
('AI402',  'MAA', 'DEL', '2025-07-02', '10:30', 120, 5800.00),
('AI501',  'BOM', 'MAA', '2025-07-02', '07:00', 100, 4200.00),
('AI502',  'MAA', 'BOM', '2025-07-02', '11:30', 90,  4200.00),
('AI602',  'MAA', 'BLR', '2025-07-03', '13:00', 75,  2500.00);