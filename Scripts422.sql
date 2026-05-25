-- Таблица для машин
CREATE TABLE Car (
    id SERIAL PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    cost DECIMAL(10, 2) NOT NULL
);

-- Таблица для людей
CREATE TABLE Person (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    has_driver_license BOOLEAN NOT NULL,
    car_id INT,
    FOREIGN KEY (car_id) REFERENCES Car(id)
);