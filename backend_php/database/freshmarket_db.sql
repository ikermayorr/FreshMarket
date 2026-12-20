CREATE DATABASE IF NOT EXISTS freshmarket_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE freshmarket_db;

CREATE TABLE IF NOT EXISTS productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(100) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    imagen_url VARCHAR(500),
    activo BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_nombre VARCHAR(150) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    notas TEXT,
    base_imponible DECIMAL(10,2) NOT NULL,
    iva DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lineas_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    nombre_producto VARCHAR(150) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    cantidad INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_linea_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedidos(id) ON DELETE CASCADE,
    CONSTRAINT fk_linea_producto FOREIGN KEY (producto_id)
        REFERENCES productos(id)
) ENGINE=InnoDB;

INSERT INTO productos
(nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT 'Manzanas', 'Manzanas frescas', 'Fruta', 2.49, 30, ''
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Manzanas');

INSERT INTO productos
(nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT 'Plátanos', 'Plátanos naturales', 'Fruta', 1.89, 25, ''
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Plátanos');

INSERT INTO productos
(nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT 'Leche entera', 'Leche de vaca', 'Lácteos', 1.15, 40, ''
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Leche entera');

INSERT INTO productos
(nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT 'Huevos', 'Docena de huevos', 'Huevos', 2.75, 20, ''
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Huevos');

INSERT INTO productos
(nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT 'Pan integral', 'Pan recién hecho', 'Panadería', 1.60, 15, ''
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Pan integral');

INSERT INTO productos
(nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT 'Aguacates', 'Aguacates frescos', 'Fruta', 3.20, 12, ''
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Aguacates');