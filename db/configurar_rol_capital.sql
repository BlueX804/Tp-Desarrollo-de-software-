-- Ejecutar una vez en la base "postgres" con un usuario administrador.
-- Credenciales de desarrollo local; no reutilizar en produccion.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_catalog.pg_roles WHERE rolname = 'capital') THEN
        EXECUTE 'ALTER ROLE capital WITH LOGIN PASSWORD ''capital''';
    ELSE
        EXECUTE 'CREATE ROLE capital WITH LOGIN PASSWORD ''capital''';
    END IF;
END
$$;
