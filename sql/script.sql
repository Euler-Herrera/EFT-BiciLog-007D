CREATE DATABASE IF NOT EXISTS bicilog_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bicilog_db;

DROP TABLE IF EXISTS orden_envio;
DROP TABLE IF EXISTS remitente;

CREATE TABLE remitente (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           codigo VARCHAR(15) NOT NULL UNIQUE,
                           nombre VARCHAR(100) NOT NULL,
                           correo VARCHAR(120) NOT NULL
);

CREATE TABLE orden_envio (
                             id INT AUTO_INCREMENT PRIMARY KEY,
                             codigo VARCHAR(15) NOT NULL UNIQUE,
                             tipo_envio VARCHAR(20) NOT NULL,
                             descripcion VARCHAR(255) NOT NULL,
                             cantidad_envios INT NOT NULL,
                             estado VARCHAR(20) NOT NULL,
                             remitente_id INT NOT NULL,
                             kilometros INT NULL,
                             prioridad VARCHAR(20) NULL,
                             tamano VARCHAR(20) NULL,
                             proteccion VARCHAR(20) NULL,
                             CONSTRAINT fk_orden_remitente
                                 FOREIGN KEY (remitente_id) REFERENCES remitente(id)
                                     ON UPDATE CASCADE
                                     ON DELETE RESTRICT
);

INSERT INTO remitente (codigo, nombre, correo) VALUES
                                                   ('ENT-0001', 'Editorial Norte', 'logistica@editorialnorte.cl'),
                                                   ('ENT-0002', 'Tienda Pedal Urbano', 'despachos@pedalurbano.cl');

INSERT INTO orden_envio (codigo, tipo_envio, descripcion, cantidad_envios, estado, remitente_id, kilometros, prioridad, tamano, proteccion) VALUES
                                                                                                                                                ('ENV-0001', 'EnvioDocumentos', 'Contratos firmados a notaría', 2, 'Pendiente', 1, 10, 'urgente', NULL, NULL),
                                                                                                                                                ('ENV-0002', 'EnvioPaquete', 'Repuestos de freno en caja', 3, 'En proceso', 2, NULL, NULL, 'mediano', 'reforzada');                                                                                                                            ('ENV-0002', 'EnvioPaquete', 'Repuestos de freno en caja', 3, 'En proceso', 2, NULL, NULL, 'Mediano', 'Reforzada');