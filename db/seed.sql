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
