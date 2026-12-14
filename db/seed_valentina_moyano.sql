-- Datos propios de Valentina Moyano (CU 06, CU 24 y CU 29).

INSERT INTO consultor (nombre_usuario, contrasenia, rol)
VALUES ('VALENTINA_MOYANO', '$2b$10$JEp22HGNPg8Ay5JqUjOdbedTeem1SxSB1YGQMF8kswXUJgEQw/mXa', 'CONSULTOR')
ON CONFLICT (nombre_usuario) DO UPDATE
SET contrasenia = EXCLUDED.contrasenia,
    rol = EXCLUDED.rol;

INSERT INTO competencia (codigo, nombre, descripcion, tipo)
VALUES ('VM-COMP-01', 'ANALISIS DE SISTEMAS', 'COMPETENCIA TECNICA DE VALENTINA MOYANO', 'TECNICA')
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO factor (id_competencia, codigo, nombre, descripcion, nro_orden)
SELECT c.id, 'VM-FAC-01', 'COMPRENSION', 'FACTOR PARA OPCIONES DE VALENTINA MOYANO', 1
FROM competencia c
WHERE c.codigo = 'VM-COMP-01'
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO pregunta (id_factor, version, nombre, texto, descripcion, tipo)
SELECT f.id, 1, 'PREGUNTA VM', '¿CON QUE FRECUENCIA SE CUMPLE EL CRITERIO?',
       'PREGUNTA PROPIA PARA CU 24 Y CU 29', 'OPCION_SIMPLE'
FROM factor f
WHERE f.codigo = 'VM-FAC-01'
  AND NOT EXISTS (
      SELECT 1 FROM pregunta p
      WHERE p.id_factor = f.id AND p.nombre = 'PREGUNTA VM' AND p.fecha_baja IS NULL
  );

INSERT INTO opcion (id_pregunta, orden_visualizacion, ponderacion, texto)
SELECT p.id, datos.orden, datos.ponderacion, datos.texto
FROM pregunta p
CROSS JOIN (VALUES
    (1, 3, 'NUNCA'),
    (2, 3, 'ALGUNAS VECES'),
    (3, 4, 'SIEMPRE')
) AS datos(orden, ponderacion, texto)
WHERE p.nombre = 'PREGUNTA VM' AND p.fecha_baja IS NULL
ON CONFLICT (id_pregunta, orden_visualizacion) DO NOTHING;

INSERT INTO candidato (
    nro_candidato, tipo_documento, nro_documento, nombre, apellido,
    fecha_nacimiento, genero, email, escolaridad, nacionalidad
)
VALUES (
    99501, 'DNI', '36995001', 'Valentina', 'Moyano',
    '2000-01-15', 'M', 'valentina.moyano@example.com',
    'Universitario', 'Argentina'
)
ON CONFLICT (nro_candidato) DO NOTHING;
