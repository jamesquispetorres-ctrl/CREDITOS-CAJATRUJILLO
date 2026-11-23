-- =====================================================================
-- Sistema de Gestión y Seguimiento de Solicitudes de Crédito
-- Modelo físico - Base de datos MySQL 8 (bd_creditos)
-- =====================================================================
DROP DATABASE IF EXISTS bd_creditos;
CREATE DATABASE bd_creditos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bd_creditos;

CREATE TABLE rol (
    idRol  INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL
);

CREATE TABLE usuario (
    idUsuario     INT AUTO_INCREMENT PRIMARY KEY,
    idRol         INT NOT NULL,
    nombreUsuario VARCHAR(30) NOT NULL UNIQUE,
    contrasena    VARCHAR(100) NOT NULL,
    nombres       VARCHAR(60) NOT NULL,
    apellidos     VARCHAR(60) NOT NULL,
    estado        VARCHAR(15) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT fk_usuario_rol FOREIGN KEY (idRol) REFERENCES rol (idRol)
);

CREATE TABLE cliente (
    idCliente       INT AUTO_INCREMENT PRIMARY KEY,
    tipoDocumento   VARCHAR(15) NOT NULL,
    numeroDocumento VARCHAR(15) NOT NULL UNIQUE,
    nombres         VARCHAR(60) NOT NULL,
    apellidos       VARCHAR(60) NOT NULL,
    telefono        VARCHAR(15),
    correo          VARCHAR(80)
);

CREATE TABLE solicitud_credito (
    idSolicitud   INT AUTO_INCREMENT PRIMARY KEY,
    idCliente     INT NOT NULL,
    idUsuario     INT NOT NULL,
    fechaRegistro DATE NOT NULL,
    tipoCredito   VARCHAR(40) NOT NULL,
    monto         DECIMAL(10,2) NOT NULL,
    plazoMeses    INT NOT NULL,
    estado        VARCHAR(20) NOT NULL,
    CONSTRAINT fk_solicitud_cliente FOREIGN KEY (idCliente) REFERENCES cliente (idCliente),
    CONSTRAINT fk_solicitud_usuario FOREIGN KEY (idUsuario) REFERENCES usuario (idUsuario)
);

CREATE TABLE documento (
    idDocumento   INT AUTO_INCREMENT PRIMARY KEY,
    idSolicitud   INT NOT NULL,
    tipo          VARCHAR(40) NOT NULL,
    nombreArchivo VARCHAR(120) NOT NULL,
    fechaCarga    DATE NOT NULL,
    CONSTRAINT fk_documento_solicitud FOREIGN KEY (idSolicitud) REFERENCES solicitud_credito (idSolicitud)
);

CREATE TABLE evaluacion (
    idEvaluacion    INT AUTO_INCREMENT PRIMARY KEY,
    idSolicitud     INT NOT NULL,
    idAnalista      INT NOT NULL,
    idAprobador     INT NULL,
    fechaEvaluacion DATE NOT NULL,
    capacidadPago   DECIMAL(10,2) NOT NULL,
    resultado       VARCHAR(15) NULL,
    observaciones   VARCHAR(250),
    CONSTRAINT fk_evaluacion_solicitud FOREIGN KEY (idSolicitud) REFERENCES solicitud_credito (idSolicitud),
    CONSTRAINT fk_evaluacion_analista  FOREIGN KEY (idAnalista)  REFERENCES usuario (idUsuario),
    CONSTRAINT fk_evaluacion_aprobador FOREIGN KEY (idAprobador) REFERENCES usuario (idUsuario)
);

CREATE TABLE historial_estado (
    idHistorial INT AUTO_INCREMENT PRIMARY KEY,
    idSolicitud INT NOT NULL,
    estado      VARCHAR(20) NOT NULL,
    fechaCambio DATETIME NOT NULL,
    comentario  VARCHAR(250),
    CONSTRAINT fk_historial_solicitud FOREIGN KEY (idSolicitud) REFERENCES solicitud_credito (idSolicitud)
);
