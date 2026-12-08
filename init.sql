USE camping;

CREATE TABLE Campsite (
  campsite_id INT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  capacity INT DEFAULT 4
);

CREATE TABLE Tent (
  tent_id INT PRIMARY KEY AUTO_INCREMENT,
  campsite_id INT,
  tent_type VARCHAR(30),
  FOREIGN KEY (campsite_id) REFERENCES Campsite(campsite_id)
);

CREATE TABLE Camper (
  camper_id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  phone VARCHAR(20) UNIQUE
);

CREATE TABLE Booking (
  booking_id INT PRIMARY KEY AUTO_INCREMENT,
  camper_id INT NOT NULL,
  campsite_id INT NOT NULL,
  booking_date DATE NOT NULL,
  status VARCHAR(10) DEFAULT 'ACTIVE',
  UNIQUE (campsite_id, booking_date),
  FOREIGN KEY (camper_id) REFERENCES Camper(camper_id),
  FOREIGN KEY (campsite_id) REFERENCES Campsite(campsite_id)
);

INSERT INTO Campsite (campsite_id, name) VALUES
(1,'Site 1'),(2,'Site 2'),(3,'Site 3'),(4,'Site 4'),
(5,'Site 5'),(6,'Site 6'),(7,'Site 7'),(8,'Site 8');

INSERT INTO Tent (campsite_id, tent_type) VALUES
(1,'2-person'),(2,'2-person'),(3,'4-person'),(4,'4-person'),
(5,'4-person'),(6,'6-person'),(7,'6-person'),(8,'6-person');

INSERT INTO Camper (name, phone) VALUES
('Camper 1', '9000000001'),
('Camper 2', '9000000002');
