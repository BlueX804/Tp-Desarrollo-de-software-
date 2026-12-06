-- Datos de prueba: una sección por integrante, comentada con su módulo.

-- ===== Integrante 1 — Auth =====
-- Consultor de prueba: ADMIN / admin123 (contraseña con hash BCrypt)
INSERT INTO consultor (nombre_usuario, contrasenia)
VALUES ('ADMIN', '$2a$10$skMeJCo/Sza/K2qflKc1BuIFpDRUJoxILz8L9pkn.3XPbPB00rKBi');

-- CU 06 - Candidatos
-- No se precargan registros; usar db/candidatos_ejemplo.csv para probar la importaci?n.
