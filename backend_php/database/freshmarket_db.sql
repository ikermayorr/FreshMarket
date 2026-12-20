
CREATE DATABASE IF NOT EXISTS freshmarket_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE freshmarket_db;

-- =========================================
-- TABLA: PRODUCTOS
-- =========================================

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

-- =========================================
-- TABLA: PEDIDOS
-- =========================================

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

-- =========================================
-- TABLA: LINEAS_PEDIDO
-- =========================================

CREATE TABLE IF NOT EXISTS lineas_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    nombre_producto VARCHAR(150) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    cantidad INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_linea_pedido
        FOREIGN KEY (pedido_id)
        REFERENCES pedidos(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_linea_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos(id)
) ENGINE=InnoDB;

-- =========================================
-- PRODUCTOS INICIALES
-- 15 PRODUCTOS
-- =========================================

INSERT INTO productos
(id, nombre, descripcion, categoria, precio, stock, imagen_url, activo)
VALUES
(1, 'Manzanas', 'Manzanas frescas', 'Fruta', 2.49, 30,
'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=400', 1),

(2, 'Plátanos', 'Plátanos naturales', 'Fruta', 1.89, 20,
'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=400', 1),

(3, 'Leche entera', 'Leche de vaca', 'Lácteos', 1.15, 40,
'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=400', 1),

(4, 'Huevos', 'Docena de huevos', 'Huevos', 2.75, 18,
'https://images.unsplash.com/photo-1518569656558-1f25e69d93d7?w=400', 1),

(5, 'Pan integral', 'Pan recién hecho', 'Panadería', 1.60, 15,
'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400', 1),

(6, 'Aguacates', 'Aguacates frescos', 'Fruta', 3.20, 8,
'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=400', 1),

(7, 'Naranjas', 'Naranjas frescas de temporada', 'Fruta', 2.10, 30,
'https://images.unsplash.com/photo-1547514701-42782101795e?w=600', 1),

(8, 'Tomates', 'Tomates frescos para ensaladas', 'Verduras', 2.30, 25,
'https://images.unsplash.com/photo-1546094096-0df4bcaaa337?w=600', 1),

(9, 'Zanahorias', 'Zanahorias frescas naturales', 'Verduras', 1.20, 35,
'https://images.unsplash.com/photo-1445282768818-728615cc910a?w=600', 1),

(10, 'Cebollas', 'Cebollas frescas', 'Verduras', 1.50, 30,
'https://images.unsplash.com/photo-1508747703725-719777637510?w=600', 1),

(11, 'Yogur natural', 'Pack de yogures naturales', 'Lácteos', 1.80, 20,
'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=600', 1),

(12, 'Queso manchego', 'Queso curado estilo manchego', 'Lácteos', 4.50, 15,
'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=600', 1),

(13, 'Agua mineral', 'Botella de agua mineral de 1,5 litros', 'Bebidas', 0.75, 48,
'https://images.unsplash.com/photo-1523362628745-0c100150b504?w=600', 1),

(14, 'Zumo de naranja', 'Zumo de naranja', 'Bebidas', 1.90, 20,
'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=600', 1),

(15, 'Arroz', 'Arroz blanco de grano largo', 'Despensa', 1.65, 33,
'https://images.unsplash.com/photo-1586201375761-83865001e31c?w=600', 1);

-- Actualizar el siguiente ID automático
ALTER TABLE productos AUTO_INCREMENT = 16;
