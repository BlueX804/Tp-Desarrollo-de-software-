-- Datos de prueba: una sección por integrante, comentada con su módulo.

-- ===== Integrante 1 — Auth =====
-- Consultor de prueba: ADMIN / admin123 (contraseña con hash BCrypt)
INSERT INTO consultor (nombre_usuario, contrasenia)
VALUES ('ADMIN', '$2a$10$skMeJCo/Sza/K2qflKc1BuIFpDRUJoxILz8L9pkn.3XPbPB00rKBi');


-- ===== Integrante 5 — Evaluaciones y Cuestionarios (CU 25 y CU 26) =====
INSERT INTO empresa (id, nombre) VALUES (100, 'TechSantaFe S.A.');

INSERT INTO competencia (id, codigo, nombre, descripcion, tipo)
VALUES (100, 'COMP-LID', 'Liderazgo', 'Capacidad de guiar equipos', 'ACTITUDINAL');

INSERT INTO factor (id, id_competencia, codigo, nombre, descripcion, nro_orden)
VALUES (100, 100, 'FAC-COM', 'Comunicación efectiva', 'Claridad al transmitir objetivos', 1);

-- 2 preguntas activas en el factor (requisito mínimo para evaluar)
INSERT INTO pregunta (id, id_factor, version, nombre, texto, descripcion, tipo)
VALUES
    (100, 100, 1, 'Delegación de tareas', '¿Cómo asignás tareas críticas en un proyecto con plazos ajustados?', 'Evalúa criterio de delegación', 'OPCION_SIMPLE'),
    (101, 100, 1, 'Resolución de conflictos', '¿Qué acciones tomás ante un desacuerdo técnico en el equipo?', 'Evalúa gestión de equipo', 'OPCION_MULTIPLE');

-- Opciones cuya ponderación suma 10 por cada pregunta
INSERT INTO opcion (id, id_pregunta, orden_visualizacion, ponderacion, texto)
VALUES
    (100, 100, 1, 10, 'Evalúo fortalezas del equipo y delego con objetivos claros'),
    (101, 100, 2, 0,  'Hago todo yo mismo para evitar errores'),
    (102, 101, 1, 6,  'Escucho ambas posturas y busco consenso técnico'),
    (103, 101, 2, 4,  'Documento los acuerdos para evitar futuros bloqueos'),
    (104, 101, 3, 0,  'Ignoro el conflicto hasta que pase');

INSERT INTO puesto (id, id_empresa, codigo, nombre, descripcion)
VALUES (100, 100, 'PUE-DEV', 'Desarrollador Backend Java', 'Desarrollo de microservicios Spring Boot');

INSERT INTO competencia_puesto (id, id_puesto, id_competencia, ponderacion_requerida)
VALUES (100, 100, 100, 8);

INSERT INTO candidato (id, nro_candidato, tipo_documento, nro_documento, nombre, apellido, fecha_nacimiento, genero, email, escolaridad, nacionalidad)
VALUES
    (100, 1001, 'DNI', '38111222', 'Lucía', 'Gómez', '1995-04-12', 'M', 'lucia.gomez@mail.com', 'Universitario', 'Argentina'),
    (101, 1002, 'DNI', '39333444', 'Martín', 'Pérez', '1997-09-20', 'H', 'martin.perez@mail.com', 'Universitario', 'Argentina');