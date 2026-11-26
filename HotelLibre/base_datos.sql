CREATE DATABASE IF NOT EXISTS hotellibre CHARACTER SET utf8mb4;
USE hotellibre;
CREATE TABLE IF NOT EXISTS habitaciones (
 numero INT PRIMARY KEY, piso INT NOT NULL,
 tipo ENUM('SENCILLA','DOBLE','SUITE') NOT NULL, capacidad INT NOT NULL,
 CHECK (numero BETWEEN 100 AND 999), CHECK (piso = numero DIV 100),
 CHECK ((tipo='SENCILLA' AND capacidad=1) OR (tipo='DOBLE' AND capacidad=3) OR (tipo='SUITE' AND capacidad=4))
);
CREATE TABLE IF NOT EXISTS reservas (
 id INT AUTO_INCREMENT PRIMARY KEY, huesped VARCHAR(100) NOT NULL,
 numero_habitacion INT NOT NULL, fecha_entrada DATE NOT NULL, fecha_salida DATE NOT NULL,
 personas INT NOT NULL, desayuno BOOLEAN DEFAULT FALSE, parqueadero BOOLEAN DEFAULT FALSE,
 salida_tardia BOOLEAN DEFAULT FALSE, minibar DECIMAL(12,2) DEFAULT 0,
 FOREIGN KEY (numero_habitacion) REFERENCES habitaciones(numero),
 CHECK (fecha_salida > fecha_entrada), CHECK (personas BETWEEN 1 AND 4), CHECK (minibar >= 0)
);
INSERT IGNORE INTO habitaciones (numero,piso,tipo,capacidad) VALUES
 (204,2,'SENCILLA',1),(310,3,'DOBLE',3),(501,5,'SUITE',4),(502,5,'SUITE',4);
