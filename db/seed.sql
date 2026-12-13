-- Datos de prueba: una sección por integrante, comentada con su módulo.

-- ===== Integrante 1 — Auth =====
-- Cuentas de prueba y permisos: ADMIN, consultores y candidatos.
INSERT INTO consultor (nombre_usuario, contrasenia, rol)
VALUES
    ('ADMIN', '$2b$10$B7rUUmeFfxfMEnenxZ03SeRPDqNejXk3dDLmHNgGBeBoPV/cFNh5i', 'ADMIN'),
    ('CONSULTOR1', '$2b$10$PxPQY67uLLW4YlElkB1s8eG0UQPo6l9DDQ/MDVkVjRqxVXBtbOy5.', 'CONSULTOR'),
    ('CONSULTOR2', '$2b$10$/E2xqNtIPllALNC7PRXWnuaRy.7G6yP2mUZF2.2An9ZWwadBHxPhe', 'CONSULTOR'),
    ('CANDIDATO1', '$2b$10$4nepmW0kOpfoUowWy1FyL.0U85KvQIQB9gnMhgXIqx4mS5nTX/7mu', 'CANDIDATO'),
    ('CANDIDATO2', '$2b$10$eK4/YTJycm8k8YsmXgDoXuHE/JAH/6Yre6sxGXrFZMYSZs3CpNcI.', 'CANDIDATO')
ON CONFLICT (nombre_usuario) DO UPDATE
SET contrasenia = EXCLUDED.contrasenia,
    rol = EXCLUDED.rol;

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

-- CU 06 - Candidatos
-- Se usan números 99001/99002 para no colisionar con db/candidatos_ejemplo.csv.

-- CU 24/29 - Opciones de respuesta (fixtures idempotentes de demostración)
INSERT INTO competencia (codigo, nombre, descripcion, tipo)
VALUES ('DEMO-COMP-OPCIONES', 'Competencia de demostración', 'Datos de ejemplo para administrar opciones.', 'TECNICA')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO factor (id_competencia, codigo, nombre, descripcion, nro_orden)
SELECT c.id, 'DEMO-FACTOR-OPCIONES', 'Escala de respuesta', 'Factor de ejemplo para CU 24 y CU 29.', 1
FROM competencia c
WHERE c.codigo = 'DEMO-COMP-OPCIONES'
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO pregunta (id_factor, version, nombre, texto, descripcion, tipo)
SELECT f.id, 1, 'Satisfacción de ejemplo', '¿Cómo calificarías la experiencia de demostración?',
       'Pregunta de ejemplo para probar la administración de opciones.', 'OPCION_SIMPLE'
FROM factor f
WHERE f.codigo = 'DEMO-FACTOR-OPCIONES'
  AND NOT EXISTS (
      SELECT 1 FROM pregunta p
      WHERE p.id_factor = f.id AND p.nombre = 'Satisfacción de ejemplo' AND p.fecha_baja IS NULL
  );

INSERT INTO opcion (id_pregunta, orden_visualizacion, ponderacion, texto)
SELECT p.id, ejemplo.orden, ejemplo.ponderacion, ejemplo.texto
FROM pregunta p
CROSS JOIN (VALUES
    (1, 1, 'Insatisfecho'),
    (2, 3, 'Neutral'),
    (3, 6, 'Satisfecho')
) AS ejemplo(orden, ponderacion, texto)
WHERE p.nombre = 'Satisfacción de ejemplo'
  AND p.fecha_baja IS NULL
  AND EXISTS (
      SELECT 1 FROM factor f
      WHERE f.id = p.id_factor AND f.codigo = 'DEMO-FACTOR-OPCIONES'
  )
ON CONFLICT (id_pregunta, orden_visualizacion) DO NOTHING;

INSERT INTO candidato (nro_candidato, tipo_documento, nro_documento, nombre, apellido, genero, nacionalidad)
VALUES
    (99001, 'DNI', '33990001', 'Ada', 'Ejemplo', 'M', 'Argentina'),
    (99002, 'PP', 'P990002', 'Bruno', 'Demostración', 'H', 'Argentina')
ON CONFLICT DO NOTHING;

-- CU25/CU26 - Evaluación y cuestionario de demostración.
INSERT INTO evaluacion (id_puesto, id_consultor, codigo, fecha_creacion, duracion_en_minutos, cant_preguntas_por_bloque)
SELECT p.id, c.id, 'EVAL-DEMO-001', CURRENT_DATE, 60, 10
FROM puesto p
CROSS JOIN consultor c
WHERE p.codigo = 'DEV01'
  AND c.nombre_usuario = 'ADMIN'
  AND NOT EXISTS (SELECT 1 FROM evaluacion e WHERE e.codigo = 'EVAL-DEMO-001')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO cuestionario (id_evaluacion, id_candidato, clave_ingreso, cantidad_accesos, estado)
SELECT e.id, cand.id, 'EV-DEMO-001', 0, 'ACTIVO'
FROM evaluacion e
CROSS JOIN candidato cand
WHERE e.codigo = 'EVAL-DEMO-001'
  AND cand.nro_candidato = 99001
  AND NOT EXISTS (
      SELECT 1 FROM cuestionario q
      WHERE q.id_evaluacion = e.id AND q.id_candidato = cand.id
  )
ON CONFLICT (id_evaluacion, id_candidato) DO NOTHING;
