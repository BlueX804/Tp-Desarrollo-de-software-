-- Datos de prueba: una sección por integrante, comentada con su módulo.

-- ===== Integrante 1 — Auth =====
-- Consultor de prueba: ADMIN / admin123 (contraseña con hash BCrypt)
INSERT INTO consultor (nombre_usuario, contrasenia)
VALUES ('ADMIN', '$2a$10$skMeJCo/Sza/K2qflKc1BuIFpDRUJoxILz8L9pkn.3XPbPB00rKBi');

-- ===== Integrante 2 — Catálogo y puestos (competencias, factores, puestos) =====
-- Competencias (CU 13). Los literales van en mayúsculas, como los guarda el sistema.
INSERT INTO competencia (codigo, nombre, descripcion, tipo) VALUES
    ('LID', 'LIDERAZGO', 'CAPACIDAD DE GUIAR Y MOTIVAR A UN EQUIPO', 'ACTITUDINAL'),
    ('COM', 'COMUNICACION', 'CAPACIDAD DE TRANSMITIR IDEAS CON CLARIDAD', 'ACTITUDINAL'),
    ('TEQ', 'TRABAJO EN EQUIPO', 'CAPACIDAD DE COLABORAR PARA UN OBJETIVO COMUN', 'ACTITUDINAL'),
    ('PRG', 'PROGRAMACION', 'CONOCIMIENTOS DE DESARROLLO DE SOFTWARE', 'TECNICA'),
    ('BDD', 'BASES DE DATOS', 'DISEÑO Y CONSULTA DE BASES DE DATOS RELACIONALES', 'TECNICA');

-- Factores (CU 17). Se busca la competencia por código para no depender de ids fijos.
INSERT INTO factor (id_competencia, codigo, nombre, descripcion, nro_orden) VALUES
    ((SELECT id FROM competencia WHERE codigo = 'LID'), 'LID01', 'TOMA DE DECISIONES', 'ELEGIR ENTRE ALTERNATIVAS CON CRITERIO', 1),
    ((SELECT id FROM competencia WHERE codigo = 'LID'), 'LID02', 'DELEGACION', 'ASIGNAR TAREAS SEGUN CAPACIDADES', 2),
    ((SELECT id FROM competencia WHERE codigo = 'COM'), 'COM01', 'COMUNICACION ESCRITA', 'REDACTAR CON CLARIDAD Y PRECISION', 1),
    ((SELECT id FROM competencia WHERE codigo = 'COM'), 'COM02', 'COMUNICACION ORAL', 'EXPRESARSE CON CLARIDAD ANTE OTROS', 2),
    ((SELECT id FROM competencia WHERE codigo = 'PRG'), 'PRG01', 'LOGICA DE PROGRAMACION', 'RESOLVER PROBLEMAS CON ALGORITMOS', 1);

-- Empresas (no hay CU de alta de empresas: se cargan acá) y un puesto de ejemplo (CU 09).
INSERT INTO empresa (nombre) VALUES ('ACME SA'), ('GLOBANT'), ('MERCADO LIBRE');

INSERT INTO puesto (id_empresa, codigo, nombre, descripcion) VALUES
    ((SELECT id FROM empresa WHERE nombre = 'ACME SA'), 'DEV01', 'DESARROLLADOR JAVA', 'DESARROLLO DE SISTEMAS DE GESTION');

INSERT INTO competencia_puesto (id_puesto, id_competencia, ponderacion_requerida) VALUES
    ((SELECT id FROM puesto WHERE codigo = 'DEV01'), (SELECT id FROM competencia WHERE codigo = 'PRG'), 9),
    ((SELECT id FROM puesto WHERE codigo = 'DEV01'), (SELECT id FROM competencia WHERE codigo = 'TEQ'), 7),
    ((SELECT id FROM puesto WHERE codigo = 'DEV01'), (SELECT id FROM competencia WHERE codigo = 'COM'), 5);
