PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS componente_pc;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre     TEXT NOT NULL,
    correo     TEXT NOT NULL UNIQUE,
    telefono   TEXT NOT NULL
);

CREATE TABLE componente_pc (
    id             TEXT PRIMARY KEY,
    tipo           TEXT NOT NULL CHECK (tipo IN ('PROCESADOR', 'TARJETA_GRAFICA')),
    marca          TEXT NOT NULL,
    modelo         TEXT NOT NULL,
    precio_base    REAL NOT NULL CHECK (precio_base > 0),
    estado         TEXT NOT NULL CHECK (estado IN ('INGRESADO', 'EN_REVISION', 'DISPONIBLE', 'VENDIDO')),
    id_cliente     INTEGER NOT NULL,
    nucleos        INTEGER,
    frecuencia_ghz REAL,
    memoria_vram   INTEGER,
    tipo_memoria   TEXT,
    imagen         BLOB,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);

INSERT INTO cliente (nombre, correo, telefono) VALUES
('Camila Soto', 'camila.soto@correo.cl', '911112222'),
('Matías Rojas', 'matias.rojas@correo.cl', '933334444'),
('Valentina Díaz', 'valentina.diaz@correo.cl', '955556666'),
('Diego Fuentes', 'diego.fuentes@correo.cl', '977778888');

INSERT INTO componente_pc (id, tipo, marca, modelo, precio_base, estado, id_cliente, nucleos, frecuencia_ghz, memoria_vram, tipo_memoria) VALUES
('CPU-001', 'PROCESADOR', 'AMD', 'Ryzen 5 5600X', 159990, 'DISPONIBLE', 1, 6, 3.7, NULL, NULL),
('GPU-001', 'TARJETA_GRAFICA', 'NVIDIA', 'GeForce RTX 4060', 329990, 'DISPONIBLE', 1, NULL, NULL, 8, 'GDDR6'),
('CPU-002', 'PROCESADOR', 'Intel', 'Core i7-13700K', 389990, 'DISPONIBLE', 2, 16, 5.4, NULL, NULL),
('GPU-002', 'TARJETA_GRAFICA', 'AMD', 'Radeon RX 7800 XT', 519990, 'DISPONIBLE', 3, NULL, NULL, 16, 'GDDR6'),
('CPU-003', 'PROCESADOR', 'AMD', 'Ryzen 7 7800X3D', 419990, 'EN_REVISION', 4, 8, 4.2, NULL, NULL),
('GPU-003', 'TARJETA_GRAFICA', 'NVIDIA', 'GeForce RTX 4070 Super', 649990, 'INGRESADO', 2, NULL, NULL, 12, 'GDDR6X'),
('CPU-004', 'PROCESADOR', 'Intel', 'Core i5-12400F', 129990, 'VENDIDO', 3, 6, 2.5, NULL, NULL);
