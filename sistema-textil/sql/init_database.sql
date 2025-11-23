-- Script de inicialización de la base de datos
-- Sistema de Automatización de Avances de Producción Textil

-- Crear la base de datos si no existe
CREATE DATABASE IF NOT EXISTS sistema_textil CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE sistema_textil;

CREATE TABLE IF NOT EXISTS personas (
    cedula BIGINT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    estado BOOLEAN DEFAULT true
);

CREATE TABLE IF NOT EXISTS administradores (
    cedula BIGINT PRIMARY KEY,
    usuario VARCHAR(100) NOT NULL,
    clave VARCHAR(100) NOT NULL,
    FOREIGN KEY (cedula) REFERENCES personas(cedula)
);

CREATE TABLE IF NOT EXISTS operarios (
    cedula BIGINT PRIMARY KEY,
    cargo VARCHAR(100),
    id_operario INT,
    nombre_modulo VARCHAR(100),
    FOREIGN KEY (cedula) REFERENCES personas(cedula)
);

CREATE TABLE IF NOT EXISTS producciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_empresa VARCHAR(255) NOT NULL,
    meta INT,
    avance_actual INT,
    estado BOOLEAN DEFAULT true,
    administrador_cedula BIGINT,
    FOREIGN KEY (administrador_cedula) REFERENCES administradores(cedula)
);

CREATE TABLE IF NOT EXISTS lotes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cantidad INT,
    fecha DATE,
    estado VARCHAR(50),
    cantidad_terminada INT,
    produccion_id INT,
    FOREIGN KEY (produccion_id) REFERENCES producciones(id)
);

CREATE TABLE IF NOT EXISTS avances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME,
    cantidad INT,
    produccion_id INT,
    operario_cedula BIGINT,
    lote_id INT,
    FOREIGN KEY (produccion_id) REFERENCES producciones(id),
    FOREIGN KEY (operario_cedula) REFERENCES operarios(cedula),
    FOREIGN KEY (lote_id) REFERENCES lotes(id)
);

CREATE TABLE IF NOT EXISTS reportes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha_generacion DATETIME,
    tipo VARCHAR(20),
    produccion_id INT,
    administrador_cedula BIGINT,
    ruta_archivo VARCHAR(255),
    FOREIGN KEY (produccion_id) REFERENCES producciones(id),
    FOREIGN KEY (administrador_cedula) REFERENCES administradores(cedula)
);


-- Insertar Administradores de prueba
INSERT INTO personas (cedula, nombre, estado) VALUES 
(1001234567, 'Carlos Andrés Rodríguez', true),
(1002345678, 'María Fernanda López', true);

INSERT INTO administradores (cedula, usuario, clave) VALUES 
(1001234567, 'carlos.rodriguez', 'admin123'),
(1002345678, 'maria.lopez', 'admin456');

-- Insertar Operarios de prueba
INSERT INTO personas (cedula, nombre, estado) VALUES 
(1003456789, 'Juan Pablo Martínez', true),
(1004567890, 'Ana María Gómez', true),
(1005678901, 'Pedro Luis Sánchez', true),
(1006789012, 'Laura Cristina Torres', true),
(1007890123, 'Diego Fernando Ramírez', true),
(1008901234, 'Sandra Milena Castro', true),
(1009012345, 'Andrés Felipe Vargas', true),
(1010123456, 'Carolina Jiménez', true);

INSERT INTO operarios (cedula, cargo, id_operario, nombre_modulo) VALUES 
(1003456789, 'Cortador', 1, 'Corte'),
(1004567890, 'Costurera', 2, 'Ensamble'),
(1005678901, 'Costurero', 3, 'Ensamble'),
(1006789012, 'Planchador', 4, 'Acabados'),
(1007890123, 'Empacador', 5, 'Empaque'),
(1008901234, 'Costurera', 6, 'Ensamble'),
(1009012345, 'Cortador', 7, 'Corte'),
(1010123456, 'Planchadora', 8, 'Acabados');

-- Insertar Producciones de prueba
INSERT INTO producciones (nombre_empresa, meta, avance_actual, estado, administrador_cedula) VALUES 
('Confecciones El Sol S.A.S.', 5000, 2350, true, 1001234567),
('Textiles La Luna Ltda.', 3000, 1890, true, 1001234567),
('Modas Caribe', 4500, 3200, true, 1002345678);

-- Insertar Lotes de prueba
INSERT INTO lotes (cantidad, fecha, estado, cantidad_terminada, produccion_id) VALUES 
(1000, '2025-11-01', 'COMPLETADO', 1000, 1),
(1500, '2025-11-10', 'ACTIVO', 850, 1),
(1000, '2025-11-15', 'ACTIVO', 500, 1),
(1500, '2025-11-05', 'COMPLETADO', 1500, 2),
(1500, '2025-11-18', 'ACTIVO', 390, 2),
(2000, '2025-11-08', 'COMPLETADO', 2000, 3),
(2500, '2025-11-20', 'ACTIVO', 1200, 3);

-- Insertar Avances de prueba (últimos 7 días)
-- Lote 2 (Activo - Confecciones El Sol)
INSERT INTO avances (fecha, cantidad, produccion_id, operario_cedula, lote_id) VALUES 
('2025-11-17 08:30:00', 120, 1, 1003456789, 2),
('2025-11-17 14:15:00', 85, 1, 1004567890, 2),
('2025-11-18 09:00:00', 110, 1, 1003456789, 2),
('2025-11-18 15:30:00', 95, 1, 1005678901, 2),
('2025-11-19 08:45:00', 105, 1, 1004567890, 2),
('2025-11-19 14:00:00', 88, 1, 1006789012, 2),
('2025-11-20 10:00:00', 92, 1, 1003456789, 2),
('2025-11-20 16:00:00', 75, 1, 1005678901, 2),
('2025-11-21 09:30:00', 80, 1, 1004567890, 2);

-- Lote 3 (Activo - Confecciones El Sol)
INSERT INTO avances (fecha, cantidad, produccion_id, operario_cedula, lote_id) VALUES 
('2025-11-16 08:00:00', 95, 1, 1007890123, 3),
('2025-11-16 14:30:00', 110, 1, 1008901234, 3),
('2025-11-17 09:15:00', 88, 1, 1007890123, 3),
('2025-11-18 10:00:00', 102, 1, 1008901234, 3),
('2025-11-19 08:30:00', 105, 1, 1007890123, 3);

-- Lote 5 (Activo - Textiles La Luna)
INSERT INTO avances (fecha, cantidad, produccion_id, operario_cedula, lote_id) VALUES 
('2025-11-19 08:00:00', 78, 2, 1009012345, 5),
('2025-11-19 15:00:00', 92, 2, 1010123456, 5),
('2025-11-20 09:30:00', 85, 2, 1009012345, 5),
('2025-11-21 10:00:00', 70, 2, 1010123456, 5),
('2025-11-22 08:45:00', 65, 2, 1009012345, 5);

-- Lote 7 (Activo - Modas Caribe)
INSERT INTO avances (fecha, cantidad, produccion_id, operario_cedula, lote_id) VALUES 
('2025-11-21 08:00:00', 150, 3, 1003456789, 7),
('2025-11-21 14:00:00', 135, 3, 1004567890, 7),
('2025-11-22 09:00:00', 145, 3, 1005678901, 7),
('2025-11-22 15:30:00', 128, 3, 1006789012, 7),
('2025-11-23 08:30:00', 142, 3, 1003456789, 7);

-- Generar algunos reportes de ejemplo
INSERT INTO reportes (fecha_generacion, tipo, produccion_id, administrador_cedula, ruta_archivo) VALUES 
('2025-11-15 10:00:00', 'PDF', 1, 1001234567, 'reportes/reporte_lote_1_1731672000000.pdf'),
('2025-11-18 16:30:00', 'EXCEL', 2, 1001234567, 'reportes/reporte_lote_4_1731945000000.xlsx'),
('2025-11-20 11:00:00', 'PDF', 3, 1002345678, 'reportes/reporte_lote_6_1732104000000.pdf');

-- Verificar los datos insertados
SELECT 'Personas registradas:' AS Info, COUNT(*) AS Total FROM personas;
SELECT 'Administradores:' AS Info, COUNT(*) AS Total FROM administradores;
SELECT 'Operarios:' AS Info, COUNT(*) AS Total FROM operarios;
SELECT 'Producciones activas:' AS Info, COUNT(*) AS Total FROM producciones WHERE estado = true;
SELECT 'Lotes totales:' AS Info, COUNT(*) AS Total FROM lotes;
SELECT 'Avances registrados:' AS Info, COUNT(*) AS Total FROM avances;
SELECT 'Reportes generados:' AS Info, COUNT(*) AS Total FROM reportes;