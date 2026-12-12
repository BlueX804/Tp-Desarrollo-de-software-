-- =====================================================================
-- Integrante 1 — Datos de demo para Orden de mérito (CU 28)
-- Pegar al final de db/seed.sql (o ejecutar después de seed.sql). Requiere el consultor ADMIN del seed.
-- Es idempotente: se puede ejecutar más de una vez.
-- Todos los códigos de demo empiezan con "OM-" para no chocar con los
-- datos de los demás integrantes.
-- =====================================================================

-- ---------- CU 28: datos para probar el orden de mérito ----------
-- Puestos de demo:
--   OM-P1  2 evaluaciones con resultados (aprobados, desaprobados e incompletos)
--   OM-P2  sin evaluaciones            -> error "no tiene evaluaciones asignadas"
--   OM-P3  evaluación sin completar    -> error "no se ha completado ninguna evaluación"
--   OM-P4  2 evaluaciones grandes (25 y 12 candidatos) -> prueba la paginación
DO $$
DECLARE
    v_consultor BIGINT;
    v_empresa   BIGINT;
    v_c1        BIGINT;
    v_c2        BIGINT;
    v_puesto    BIGINT;
    v_eval      BIGINT;
    v_cand      BIGINT;
    v_cuest     BIGINT;
    spec        RECORD;
    k           INT;
    n           INT;
    v_estado    TEXT;
    v_s1        INT;
    v_s2        INT;
    v_ini       TIMESTAMP;
BEGIN
    IF EXISTS (SELECT 1 FROM puesto WHERE codigo = 'OM-P1') THEN
        RETURN;   -- ya cargado
    END IF;

    SELECT id INTO v_consultor FROM consultor WHERE nombre_usuario = 'ADMIN';

    INSERT INTO empresa (nombre) VALUES ('Empresa Demo OM') ON CONFLICT (nombre) DO NOTHING;
    SELECT id INTO v_empresa FROM empresa WHERE nombre = 'Empresa Demo OM';

    INSERT INTO competencia (codigo, nombre, descripcion, tipo) VALUES
        ('OM-C1', 'Trabajo en equipo', 'Competencia de demo (orden de mérito)', 'ACTITUDINAL'),
        ('OM-C2', 'Programación Java', 'Competencia de demo (orden de mérito)', 'TECNICA')
    ON CONFLICT (codigo) DO NOTHING;
    SELECT id INTO v_c1 FROM competencia WHERE codigo = 'OM-C1';
    SELECT id INTO v_c2 FROM competencia WHERE codigo = 'OM-C2';

    INSERT INTO puesto (id_empresa, codigo, nombre, descripcion) VALUES
        (v_empresa, 'OM-P1', 'Analista Funcional', 'Puesto de demo con resultados'),
        (v_empresa, 'OM-P2', 'Tester QA',          'Puesto de demo sin evaluaciones'),
        (v_empresa, 'OM-P3', 'Soporte Técnico',    'Puesto de demo con evaluación sin completar'),
        (v_empresa, 'OM-P4', 'Desarrollador Java', 'Puesto de demo con muchos candidatos');

    -- Mínimos exigidos: OM-C1 >= 5 y OM-C2 >= 6
    INSERT INTO competencia_puesto (id_puesto, id_competencia, ponderacion_requerida)
    SELECT p.id, c.id, CASE c.codigo WHEN 'OM-C1' THEN 5 ELSE 6 END
    FROM puesto p CROSS JOIN competencia c
    WHERE p.codigo IN ('OM-P1', 'OM-P3', 'OM-P4') AND c.codigo IN ('OM-C1', 'OM-C2');

    -- 30 candidatos de demo
    INSERT INTO candidato (nro_candidato, tipo_documento, nro_documento, nombre, apellido, genero, email)
    SELECT 9000000 + g, 'DNI', (40000000 + g)::text, 'Nombre' || g, 'Apellido' || g,
           CASE WHEN g % 2 = 0 THEN 'M' ELSE 'H' END, 'candidato' || g || '@demo.test'
    FROM generate_series(1, 30) g
    ON CONFLICT DO NOTHING;

    -- Evaluaciones y cuestionarios
    FOR spec IN
        SELECT * FROM (VALUES
            ('OM-E1', 'OM-P1', DATE '2026-10-01', 12, false),
            ('OM-E2', 'OM-P1', DATE '2026-10-10', 10, false),
            ('OM-E3', 'OM-P3', DATE '2026-10-05',  6, true),
            ('OM-E4', 'OM-P4', DATE '2026-10-01', 25, false),
            ('OM-E5', 'OM-P4', DATE '2026-10-20', 12, false)
        ) AS t(codigo, puesto, fecha, cantidad, sin_completar)
    LOOP
        SELECT id INTO v_puesto FROM puesto WHERE codigo = spec.puesto;
        INSERT INTO evaluacion (id_puesto, id_consultor, codigo, fecha_creacion, duracion_en_minutos, cant_preguntas_por_bloque)
        VALUES (v_puesto, v_consultor, spec.codigo, spec.fecha, 60, 2)
        RETURNING id INTO v_eval;

        FOR k IN 1..spec.cantidad LOOP
            SELECT id INTO v_cand FROM candidato WHERE nro_candidato = 9000000 + k;
            n := k % 10;
            v_estado := CASE
                WHEN spec.sin_completar THEN 'INCOMPLETO'
                WHEN n BETWEEN 1 AND 7 THEN 'COMPLETADO'
                WHEN n = 8 THEN 'INCOMPLETO'
                WHEN n = 9 THEN 'EN_PROCESO'
                WHEN (k / 10) % 2 = 0 THEN 'SIN_CONTESTAR' ELSE 'ACTIVO' END;
            v_ini := spec.fecha + TIME '09:00' + (k || ' hours')::interval;

            INSERT INTO cuestionario (id_evaluacion, id_candidato, clave_ingreso, fecha_hora_inicio,
                                      fecha_hora_fin, ultimo_ingreso, cantidad_accesos, puntaje_total, estado)
            VALUES (v_eval, v_cand, spec.codigo || '-' || lpad(k::text, 3, '0'),
                    CASE WHEN v_estado IN ('ACTIVO', 'SIN_CONTESTAR') THEN NULL ELSE v_ini END,
                    CASE WHEN v_estado = 'COMPLETADO' THEN v_ini + interval '40 minutes' END,
                    CASE WHEN v_estado IN ('ACTIVO', 'SIN_CONTESTAR') THEN NULL ELSE v_ini END,
                    CASE WHEN v_estado IN ('ACTIVO', 'SIN_CONTESTAR') THEN 0 ELSE 1 + k % 3 END,
                    NULL, v_estado)
            RETURNING id INTO v_cuest;

            IF v_estado = 'COMPLETADO' THEN
                -- 1..5 aprueban (mínimos 5 y 6); 6..7 quedan debajo del mínimo en OM-C1
                IF n <= 5 THEN v_s1 := 5 + k % 5; v_s2 := 6 + k % 4;
                ELSE           v_s1 := 3;         v_s2 := 7;
                END IF;
                INSERT INTO puntaje_competencia (id_cuestionario, id_competencia, puntaje)
                VALUES (v_cuest, v_c1, v_s1), (v_cuest, v_c2, v_s2);
                UPDATE cuestionario SET puntaje_total = round((v_s1 + v_s2) / 2.0, 1) WHERE id = v_cuest;
            END IF;
        END LOOP;
    END LOOP;
END $$;
