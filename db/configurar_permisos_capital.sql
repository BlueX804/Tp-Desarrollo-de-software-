-- Ejecutar conectado a capital_humano con el administrador de PostgreSQL.
-- Habilita a la aplicación (rol capital) sobre el esquema existente.
GRANT CONNECT ON DATABASE capital_humano TO capital;
GRANT USAGE ON SCHEMA public TO capital;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO capital;
GRANT USAGE, SELECT, UPDATE ON ALL SEQUENCES IN SCHEMA public TO capital;

-- Permisos para objetos que cree en adelante el usuario administrador que
-- ejecuta este archivo. Para cambios futuros del esquema, se recomienda
-- ejecutar schema.sql conectado como capital.
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO capital;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT USAGE, SELECT, UPDATE ON SEQUENCES TO capital;
