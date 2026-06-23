CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    rol VARCHAR(50) NOT NULL,
    credenciales VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS cliente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    dni VARCHAR(15) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    correo VARCHAR(100),
    direccion VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    categoria VARCHAR(100) NOT NULL,
    talla VARCHAR(10) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL
);

CREATE TABLE IF NOT EXISTS venta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha TIMESTAMP NOT NULL,
    comprobante VARCHAR(50) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    cliente_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    venta_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (venta_id) REFERENCES venta(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES producto(id)
);

MERGE INTO usuario (id, nombre, rol, credenciales)
KEY(id) VALUES (1, 'admin', 'ADMINISTRADOR', 'admin');

MERGE INTO usuario (id, nombre, rol, credenciales)
KEY(id) VALUES (2, 'vendedor', 'VENDEDOR', 'vendedor');

MERGE INTO cliente (id, nombre, dni, telefono, correo, direccion)
KEY(id) VALUES 
(1, 'Juan Pérez', '12345678', '987654321', 'juan.perez@gmail.com', 'Av. Arequipa 1230'),
(2, 'Maria Gomez', '87654321', '912345678', 'maria.gomez@hotmail.com', 'Jr. Junin 456');

MERGE INTO producto (id, nombre, descripcion, categoria, talla, precio, stock)
KEY(id) VALUES 
(1, 'Polo Oversize Negro', 'Algodón peruano de alta calidad', 'Polos', 'L', 49.90, 50),
(2, 'Polo Oversize Blanco', 'Algodón peruano de alta calidad', 'Polos', 'M', 49.90, 40),
(3, 'Jean Slim Fit Azul', 'Denim stretch premium', 'Pantalones', '32', 89.90, 30),
(4, 'Casaca Bomber Impermeable', 'Casaca térmica de nylon', 'Casacas', 'XL', 129.90, 15),
(5, 'Vestido Floral de Verano', 'Vestido fresco de gasa', 'Vestidos', 'S', 79.90, 8);
