CREATE DATABASE IF NOT EXISTS tienda_soluciones_tecnologicas;
USE tienda_soluciones_tecnologicas;

CREATE USER 'soluciones_app'@'localhost'
IDENTIFIED BY '12345678';

ALTER USER 'soluciones_app'@'localhost'
IDENTIFIED BY '12345678';

GRANT ALL PRIVILEGES ON tienda_soluciones_tecnologicas.*
TO 'soluciones_app'@'localhost';

SHOW GRANTS FOR 'soluciones_app'@'localhost';

CREATE TABLE rol (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    contrasena VARCHAR(255) NOT NULL,
    rol_id INT NOT NULL,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol(id)
);

ALTER TABLE usuario
ADD COLUMN ruta_imagen VARCHAR(255);

CREATE TABLE categoria (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT
);

CREATE TABLE producto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    existencia INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    imagen VARCHAR(255),
    categoria_id INT NOT NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    CONSTRAINT chk_producto_precio CHECK (precio >= 0),
    CONSTRAINT chk_producto_existencia CHECK (existencia >= 0)
);

CREATE TABLE pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    fecha_pedido DATETIME DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(50) NOT NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES usuario(id),
    CONSTRAINT chk_pedido_total CHECK (total >= 0)
);

CREATE TABLE detalle_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (pedido_id) REFERENCES pedido(id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto(id),
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario >= 0)
);

CREATE TABLE dispositivo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo_dispositivo VARCHAR(50) NOT NULL,
    marca_modelo VARCHAR(100) NOT NULL,
    cliente_id INT NOT NULL,
    CONSTRAINT fk_dispositivo_cliente FOREIGN KEY (cliente_id) REFERENCES usuario(id)
);

CREATE TABLE reparacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dispositivo_id INT NOT NULL,
    cliente_id INT NOT NULL,
    tecnico_id INT NULL,
    problema_reportado TEXT NOT NULL,
    diagnostico TEXT NULL,
    resultado_tecnico TEXT NULL,
    costo DECIMAL(10,2) NULL,
    estado VARCHAR(50) NOT NULL,
    fecha_solicitud DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reparacion_dispositivo FOREIGN KEY (dispositivo_id) REFERENCES dispositivo(id),
    CONSTRAINT fk_reparacion_cliente FOREIGN KEY (cliente_id) REFERENCES usuario(id),
    CONSTRAINT fk_reparacion_tecnico FOREIGN KEY (tecnico_id) REFERENCES usuario(id),
    CONSTRAINT chk_reparacion_costo CHECK (costo IS NULL OR costo >= 0)
);

INSERT INTO rol (nombre) VALUES ('Administrador'), ('Cliente'), ('Moderador');

INSERT INTO categoria (nombre, descripcion)
SELECT 'Accesorios', 'Accesorios para computadoras y dispositivos'
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE nombre = 'Accesorios'
);

SET @categoria_id = (
    SELECT id
    FROM categoria
    WHERE nombre = 'Accesorios'
    LIMIT 1
);

INSERT INTO producto (
    nombre,
    descripcion,
    precio,
    existencia,
    activo,
    imagen,
    categoria_id
)
VALUES (
    'Logitech G PRO',
    'Mouse inalámbrico con conexión USB y diseño ergonómico.',
    51000.00,
    15,
    TRUE,
    'https://www.intelec.co.cr/wp-content/uploads/2023/06/910-005271.jpg.webp',
    @categoria_id
);

INSERT INTO rol (nombre)
SELECT 'Administrador'
WHERE NOT EXISTS (
    SELECT 1 FROM rol WHERE nombre = 'Administrador'
);

INSERT INTO rol (nombre)
SELECT 'Moderador'
WHERE NOT EXISTS (
    SELECT 1 FROM rol WHERE nombre = 'Moderador'
);

INSERT INTO usuario
    (nombre_completo, correo, telefono, contrasena, rol_id)
SELECT
    'Administrador del sistema',
    'admin@solucionestecnologicas.com',
    '00000000',
    'Admin2026!',
    r.id
FROM rol r
WHERE r.nombre = 'Administrador'
AND NOT EXISTS (
    SELECT 1
    FROM usuario
    WHERE correo = 'admin@solucionestecnologicas.com'
);

INSERT INTO usuario
    (nombre_completo, correo, telefono, contrasena, rol_id)
SELECT
    'Moderador del sistema',
    'moderador@solucionestecnologicas.com',
    '00000000',
    'Moderador2026!',
    r.id
FROM rol r
WHERE r.nombre = 'Moderador'
AND NOT EXISTS (
    SELECT 1
    FROM usuario
    WHERE correo = 'moderador@solucionestecnologicas.com'
);

SELECT
    nombre_completo,
    correo,
    contrasena
FROM usuario u;
