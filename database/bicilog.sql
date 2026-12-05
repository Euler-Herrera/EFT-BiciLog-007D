DROP DATABASE IF EXISTS bicilog_db;
CREATE DATABASE bicilog_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bicilog_db;

-- Usuario dedicado con privilegios mínimos

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'BiciLog2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON bicilog_db.* TO 'alumno_java'@'localhost';
FLUSH PRIVILEGES;

-- ============================================================================
-- 1. Tabla remitente (Entidad relacionada - C4)
-- ============================================================================
CREATE TABLE remitente
(
    codigo VARCHAR(10)  NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT pk_remitente PRIMARY KEY (codigo),
    CONSTRAINT chk_remitente_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$') ,
    CONSTRAINT chk_remitente_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_remitente_correo CHECK (correo LIKE '%_@__%.__%')) ENGINE=InnoDB;

-- ============================================================================
-- 2. Tabla orden_envio (Clase base abstracta OrdenEnvio - C1, C5, C6, C7)
-- ============================================================================
CREATE TABLE orden_envio
(
    codigo           VARCHAR(10)  NOT NULL,
    tipo             VARCHAR(20)  NOT NULL,
    descripcion      VARCHAR(250) NOT NULL,
    cantidad_envios  INT          NOT NULL,
    estado           VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',
    remitente_codigo VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_orden_envio PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_remitente FOREIGN KEY (remitente_codigo)
        REFERENCES remitente (codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_orden_codigo CHECK (codigo REGEXP '^ENV-[0-9]{4}$') ,
    CONSTRAINT chk_orden_tipo CHECK (tipo IN ('EnvioDocumentos', 'EnvioPaquete')),
    CONSTRAINT chk_orden_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT chk_orden_cantidad CHECK (cantidad_envios BETWEEN 1 AND 100),
    CONSTRAINT chk_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))) ENGINE=InnoDB;

-- ============================================================================
-- 3. Tabla envio_documentos (Subtipo EnvioDocumentos - C1)
-- ============================================================================
CREATE TABLE envio_documentos
(
    orden_codigo VARCHAR(10) NOT NULL,
    kilometros   INT         NOT NULL,
    prioridad    VARCHAR(15) NOT NULL,
    CONSTRAINT pk_envio_documentos PRIMARY KEY (orden_codigo),
    CONSTRAINT fk_doc_orden FOREIGN KEY (orden_codigo)
        REFERENCES orden_envio (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_doc_kilometros CHECK (kilometros BETWEEN 1 AND 500),
    CONSTRAINT chk_doc_prioridad CHECK (prioridad IN ('normal', 'urgente'))) ENGINE=InnoDB;

-- ============================================================================
-- 4. Tabla envio_paquete (Subtipo EnvioPaquete - C1)
-- ============================================================================
CREATE TABLE envio_paquete
(
    orden_codigo VARCHAR(10) NOT NULL,
    tamano       VARCHAR(15) NOT NULL,
    proteccion   VARCHAR(15) NOT NULL,
    CONSTRAINT pk_envio_paquete PRIMARY KEY (orden_codigo),
    CONSTRAINT fk_paq_orden FOREIGN KEY (orden_codigo)
        REFERENCES orden_envio (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_paq_tamano CHECK (tamano IN ('pequeño', 'mediano')),
    CONSTRAINT chk_paq_proteccion CHECK (proteccion IN ('simple', 'reforzada'))) ENGINE=InnoDB;

-- ============================================================================
-- 5. Datos ficticios de prueba
-- ============================================================================

-- Remitentes (ENT-0001 tendrá 5 solicitudes para probar rechazo de 6ta en R2;
-- ENT-0004 queda con 0 solicitudes para probar relación 0..N)

INSERT INTO remitente (codigo, nombre, correo)
VALUES ('ENT-0001', 'Editorial Andina Ltda.', 'despachos@editorialandina.cl'),
       ('ENT-0002', 'Estudio Jurídico Valparaíso', 'tramites@ejvalparaiso.cl'),
       ('ENT-0003', 'Laboratorio Clínico Sur', 'muestras@labsur.cl'),
       ('ENT-0004', 'Librería El Faro', 'contacto@elfaro.cl');

-- Órdenes de envío (9 órdenes cubriendo los 3 estados para probar I2)
-- ENV-0001: EnvioDocumentos, 2 envíos, 10 km, urgente -> 2 * 10 * 150 = $3.000
-- ENV-0002: EnvioPaquete, 3 envíos, mediano, reforzada -> 3 * (3500 + 500) = $12.000

INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, remitente_codigo)
VALUES ('ENV-0001', 'EnvioDocumentos', 'Contratos notariales firmados para gerencia', 2, 'Pendiente', 'ENT-0001'),
       ('ENV-0002', 'EnvioPaquete', 'Cajas con material editorial de muestra', 3, 'En proceso', 'ENT-0001'),
       ('ENV-0003', 'EnvioDocumentos', 'Escrituras de propiedad urgentes', 1, 'Finalizada', 'ENT-0001'),
       ('ENV-0004', 'EnvioPaquete', 'Libros técnicos embalados para sucursal', 4, 'Pendiente', 'ENT-0001'),
       ('ENV-0005', 'EnvioDocumentos', 'Facturas y guías de despacho mensuales', 5, 'En proceso', 'ENT-0001'),
       ('ENV-0006', 'EnvioDocumentos', 'Expediente judicial tribunal civil', 1, 'Pendiente', 'ENT-0002'),
       ('ENV-0007', 'EnvioPaquete', 'Carpetas archivadoras reforzadas', 2, 'Finalizada', 'ENT-0002'),
       ('ENV-0008', 'EnvioPaquete', 'Insumos de papelería clínica', 6, 'En proceso', 'ENT-0003'),
       ('ENV-0009', 'EnvioDocumentos', 'Informes de resultados confidenciales', 3, 'Finalizada', 'ENT-0003');

-- Detalle EnvioDocumentos
INSERT INTO envio_documentos (orden_codigo, kilometros, prioridad)
VALUES ('ENV-0001', 10, 'urgente'),
       ('ENV-0003', 15, 'urgente'),
       ('ENV-0005', 8, 'normal'),
       ('ENV-0006', 12, 'urgente'),
       ('ENV-0009', 6, 'normal');

-- Detalle EnvioPaquete
INSERT INTO envio_paquete (orden_codigo, tamano, proteccion)
VALUES ('ENV-0002', 'mediano', 'reforzada'),
       ('ENV-0004', 'pequeño', 'simple'),
       ('ENV-0007', 'mediano', 'simple'),
       ('ENV-0008', 'pequeño', 'reforzada');