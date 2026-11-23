-- =====================================================================
-- Datos de prueba - bd_creditos
-- Todos los usuarios tienen la contraseña: 123456 (cifrada con BCrypt)
-- Los clientes y DNI son ficticios.
-- =====================================================================
USE bd_creditos;

INSERT INTO rol (idRol, nombre) VALUES
 (1, 'ASESOR'), (2, 'ANALISTA'), (3, 'APROBADOR'), (4, 'ADMIN');

INSERT INTO usuario (idUsuario, idRol, nombreUsuario, contrasena, nombres, apellidos, estado) VALUES
 (1, 1, 'asesor',    '$2a$10$q3ru2Nh..XMH65QKw76HHeeIgrA0LpVMQqQ.EtgxQgDwXA.xiMc5q', 'Carla',  'Mendoza Ruiz',   'ACTIVO'),
 (2, 2, 'analista',  '$2a$10$q3ru2Nh..XMH65QKw76HHeeIgrA0LpVMQqQ.EtgxQgDwXA.xiMc5q', 'Jorge',  'Paredes Llanos', 'ACTIVO'),
 (3, 3, 'aprobador', '$2a$10$q3ru2Nh..XMH65QKw76HHeeIgrA0LpVMQqQ.EtgxQgDwXA.xiMc5q', 'Lucía',  'Vargas Soto',    'ACTIVO'),
 (4, 4, 'admin',     '$2a$10$q3ru2Nh..XMH65QKw76HHeeIgrA0LpVMQqQ.EtgxQgDwXA.xiMc5q', 'Miguel', 'Castro Díaz',    'ACTIVO');

INSERT INTO cliente (idCliente, tipoDocumento, numeroDocumento, nombres, apellidos, telefono, correo) VALUES
 (1, 'DNI', '70112233', 'Ana María',  'Gutiérrez León',   '944111222', 'ana.gutierrez@correo.pe'),
 (2, 'DNI', '70223344', 'Luis Alberto','Ramírez Chávez',  '944222333', 'luis.ramirez@correo.pe'),
 (3, 'DNI', '70334455', 'Rosa Elena', 'Quispe Huamán',    '944333444', 'rosa.quispe@correo.pe'),
 (4, 'DNI', '70445566', 'Pedro José', 'Sánchez Alvarado', '944444555', 'pedro.sanchez@correo.pe'),
 (5, 'DNI', '70556677', 'María Luz',  'Torres Valverde',  '944555666', 'maria.torres@correo.pe'),
 (6, 'CE',  '001122334', 'Carlos',    'Fernández Ortiz',  '944666777', 'carlos.fernandez@correo.pe'),
 (7, 'DNI', '70778899', 'Julia',      'Rojas Benites',    '944777888', 'julia.rojas@correo.pe'),
 (8, 'RUC', '10708899001', 'Diego Armando', 'Vega Cruz',  '944888999', 'diego.vega@correo.pe');

INSERT INTO solicitud_credito (idSolicitud, idCliente, idUsuario, fechaRegistro, tipoCredito, monto, plazoMeses, estado) VALUES
 (1,  1, 1, '2026-09-02', 'Crédito Personal',          5000.00, 12, 'Registrada'),
 (2,  2, 1, '2026-09-05', 'Crédito MYPE',             15000.00, 24, 'Registrada'),
 (3,  3, 1, '2026-09-10', 'Crédito Vehicular',        35000.00, 48, 'En evaluación'),
 (4,  4, 1, '2026-09-15', 'Crédito Hipotecario',     120000.00, 180,'En evaluación'),
 (5,  5, 1, '2026-09-20', 'Crédito Personal',          3000.00,  6, 'Observada'),
 (6,  6, 1, '2026-10-01', 'Crédito MYPE',             20000.00, 36, 'Aprobada'),
 (7,  7, 1, '2026-10-04', 'Crédito Agropecuario',     12000.00, 18, 'Rechazada'),
 (8,  8, 1, '2026-10-12', 'Crédito MYPE',             45000.00, 36, 'Aprobada'),
 (9,  1, 1, '2026-10-20', 'Crédito Vehicular',        28000.00, 48, 'Rechazada'),
 (10, 2, 1, '2026-11-02', 'Crédito Personal',          8000.00, 18, 'En evaluación'),
 (11, 3, 1, '2026-11-10', 'Crédito Agropecuario',      9500.00, 12, 'Observada'),
 (12, 5, 1, '2026-11-18', 'Crédito Personal',          4500.00, 12, 'Registrada');

INSERT INTO documento (idSolicitud, tipo, nombreArchivo, fechaCarga) VALUES
 (1, 'DNI',               'ejemplo_dni_1.pdf',      '2026-09-02'),
 (3, 'Boleta de pago',    'ejemplo_boleta_3.pdf',   '2026-09-10'),
 (6, 'Ficha RUC',         'ejemplo_ruc_6.pdf',      '2026-10-01');

INSERT INTO evaluacion (idSolicitud, idAnalista, idAprobador, fechaEvaluacion, capacidadPago, resultado, observaciones) VALUES
 (3,  2, NULL, '2026-09-12', 1800.00, NULL,        'Ingresos estables, en revisión de historial crediticio.'),
 (4,  2, NULL, '2026-09-18', 4200.00, NULL,        'Se verifica tasación del inmueble.'),
 (5,  2, NULL, '2026-09-22',  450.00, NULL,        'Falta constancia de domicilio actualizada.'),
 (6,  2, 3,    '2026-10-03', 2500.00, 'Aprobada',  'Negocio con flujo de caja positivo.'),
 (7,  2, 3,    '2026-10-06',  300.00, 'Rechazada', 'Capacidad de pago insuficiente para la cuota.'),
 (8,  2, 3,    '2026-10-14', 5200.00, 'Aprobada',  'Buen historial crediticio.'),
 (9,  2, 3,    '2026-10-22',  600.00, 'Rechazada', 'Reporta deudas vencidas en el sistema financiero.'),
 (10, 2, NULL, '2026-11-04', 1200.00, NULL,        'Evaluación en curso.'),
 (11, 2, NULL, '2026-11-12',  900.00, NULL,        'Debe sustentar ingresos de campaña agrícola.');

INSERT INTO historial_estado (idSolicitud, estado, fechaCambio, comentario) VALUES
 (1,  'Registrada',    '2026-09-02 09:15:00', 'Solicitud registrada por el asesor.'),
 (2,  'Registrada',    '2026-09-05 10:20:00', 'Solicitud registrada por el asesor.'),
 (3,  'Registrada',    '2026-09-10 11:00:00', 'Solicitud registrada por el asesor.'),
 (3,  'En evaluación', '2026-09-12 15:30:00', 'Evaluación registrada por el analista.'),
 (4,  'Registrada',    '2026-09-15 09:40:00', 'Solicitud registrada por el asesor.'),
 (4,  'En evaluación', '2026-09-18 16:10:00', 'Evaluación registrada por el analista.'),
 (5,  'Registrada',    '2026-09-20 08:50:00', 'Solicitud registrada por el asesor.'),
 (5,  'En evaluación', '2026-09-22 10:00:00', 'Evaluación registrada por el analista.'),
 (5,  'Observada',     '2026-09-22 10:05:00', 'Falta constancia de domicilio actualizada.'),
 (6,  'Registrada',    '2026-10-01 09:00:00', 'Solicitud registrada por el asesor.'),
 (6,  'En evaluación', '2026-10-03 11:30:00', 'Evaluación registrada por el analista.'),
 (6,  'Aprobada',      '2026-10-04 17:00:00', 'Crédito aprobado por el comité.'),
 (7,  'Registrada',    '2026-10-04 12:00:00', 'Solicitud registrada por el asesor.'),
 (7,  'En evaluación', '2026-10-06 09:30:00', 'Evaluación registrada por el analista.'),
 (7,  'Rechazada',     '2026-10-07 16:45:00', 'Capacidad de pago insuficiente.'),
 (8,  'Registrada',    '2026-10-12 10:10:00', 'Solicitud registrada por el asesor.'),
 (8,  'En evaluación', '2026-10-14 14:00:00', 'Evaluación registrada por el analista.'),
 (8,  'Aprobada',      '2026-10-15 18:20:00', 'Crédito aprobado.'),
 (9,  'Registrada',    '2026-10-20 09:05:00', 'Solicitud registrada por el asesor.'),
 (9,  'En evaluación', '2026-10-22 10:40:00', 'Evaluación registrada por el analista.'),
 (9,  'Rechazada',     '2026-10-23 12:15:00', 'Deudas vencidas en el sistema financiero.'),
 (10, 'Registrada',    '2026-11-02 11:25:00', 'Solicitud registrada por el asesor.'),
 (10, 'En evaluación', '2026-11-04 15:00:00', 'Evaluación registrada por el analista.'),
 (11, 'Registrada',    '2026-11-10 08:30:00', 'Solicitud registrada por el asesor.'),
 (11, 'En evaluación', '2026-11-12 09:45:00', 'Evaluación registrada por el analista.'),
 (11, 'Observada',     '2026-11-12 09:50:00', 'Debe sustentar ingresos de campaña agrícola.'),
 (12, 'Registrada',    '2026-11-18 16:00:00', 'Solicitud registrada por el asesor.');
