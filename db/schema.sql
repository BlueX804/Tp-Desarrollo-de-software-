CREATE TABLE consultor (
    id              BIGSERIAL PRIMARY KEY,
    nombre_usuario  VARCHAR(50)  NOT NULL UNIQUE,
    contrasenia     VARCHAR(255) NOT NULL,         -- hash (BCrypt)
    rol             VARCHAR(20)   NOT NULL DEFAULT 'CONSULTOR'
                    CHECK (rol IN ('ADMIN', 'CONSULTOR', 'CANDIDATO'))
);

CREATE TABLE mensaje_chat (
    id          BIGSERIAL PRIMARY KEY,
    id_emisor   BIGINT       NOT NULL REFERENCES consultor(id),
    id_receptor BIGINT       NOT NULL REFERENCES consultor(id),
    contenido   VARCHAR(2000) NOT NULL CHECK (length(trim(contenido)) > 0),
    fecha_hora  TIMESTAMP    NOT NULL DEFAULT now(),
    leido       BOOLEAN      NOT NULL DEFAULT FALSE,
    CHECK (id_emisor <> id_receptor)
);

CREATE INDEX ix_mensaje_chat_receptor_no_leido ON mensaje_chat (id_receptor, leido);
CREATE INDEX ix_mensaje_chat_conversacion ON mensaje_chat (id_emisor, id_receptor, fecha_hora, id);

CREATE TABLE registro_auditoria (
    id                    BIGSERIAL PRIMARY KEY,
    fecha_hora            TIMESTAMP    NOT NULL DEFAULT now(),
    tipo_entidad          VARCHAR(50)  NOT NULL,
    id_entidad_eliminada  BIGINT       NOT NULL,
    descripcion           VARCHAR(500),
    id_consultor          BIGINT       NOT NULL REFERENCES consultor(id)
);

CREATE TABLE competencia (
    id           BIGSERIAL PRIMARY KEY,
    codigo       VARCHAR(20)  NOT NULL UNIQUE,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(500),
    tipo         VARCHAR(20)  NOT NULL CHECK (tipo IN ('TECNICA', 'ACTITUDINAL')),
    fecha_baja   DATE
);

CREATE TABLE factor (
    id              BIGSERIAL PRIMARY KEY,
    id_competencia  BIGINT       NOT NULL REFERENCES competencia(id),
    codigo          VARCHAR(20)  NOT NULL UNIQUE,
    nombre          VARCHAR(100) NOT NULL,
    descripcion     VARCHAR(500),
    nro_orden       INTEGER      NOT NULL,
    fecha_baja      DATE,
    UNIQUE (id_competencia, nro_orden)
);

CREATE TABLE pregunta (
    id                  BIGSERIAL PRIMARY KEY,
    id_factor           BIGINT       NOT NULL REFERENCES factor(id),
    version             INTEGER      NOT NULL DEFAULT 1,
    nombre              VARCHAR(100) NOT NULL,
    texto               VARCHAR(1000) NOT NULL,
    descripcion         VARCHAR(500),
    tipo                VARCHAR(20)  NOT NULL CHECK (tipo IN ('OPCION_SIMPLE', 'OPCION_MULTIPLE')),
    fecha_modificacion  TIMESTAMP    NOT NULL DEFAULT now(),
    fecha_baja          DATE
);

CREATE UNIQUE INDEX uq_pregunta_nombre_factor ON pregunta (id_factor, nombre) WHERE fecha_baja IS NULL;
CREATE UNIQUE INDEX uq_pregunta_texto_factor  ON pregunta (id_factor, texto)  WHERE fecha_baja IS NULL;

CREATE TABLE opcion (
    id                   BIGSERIAL PRIMARY KEY,
    id_pregunta          BIGINT       NOT NULL REFERENCES pregunta(id) ON DELETE CASCADE,
    orden_visualizacion  INTEGER      NOT NULL,
    ponderacion          INTEGER      NOT NULL,
    texto                VARCHAR(500) NOT NULL,
    UNIQUE (id_pregunta, orden_visualizacion)
);

CREATE TABLE empresa (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    fecha_baja  DATE
);

CREATE TABLE puesto (
    id           BIGSERIAL PRIMARY KEY,
    id_empresa   BIGINT       NOT NULL REFERENCES empresa(id),
    codigo       VARCHAR(20)  NOT NULL,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(500),
    fecha_baja   DATE
);
CREATE UNIQUE INDEX uq_puesto_codigo ON puesto (codigo) WHERE fecha_baja IS NULL;
CREATE UNIQUE INDEX uq_puesto_nombre ON puesto (nombre) WHERE fecha_baja IS NULL;

CREATE TABLE competencia_puesto (
    id                     BIGSERIAL PRIMARY KEY,
    id_puesto              BIGINT  NOT NULL REFERENCES puesto(id) ON DELETE CASCADE,
    id_competencia         BIGINT  NOT NULL REFERENCES competencia(id),
    ponderacion_requerida  INTEGER NOT NULL,
    UNIQUE (id_puesto, id_competencia)
);

CREATE TABLE candidato (
    id                BIGSERIAL PRIMARY KEY,
    nro_candidato     BIGINT       NOT NULL UNIQUE,
    tipo_documento    VARCHAR(5)   NOT NULL CHECK (tipo_documento IN ('DNI', 'LE', 'LC', 'PP')),
    nro_documento     VARCHAR(20)  NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    apellido          VARCHAR(100) NOT NULL,
    fecha_nacimiento  DATE,
    genero            VARCHAR(1)   CHECK (genero IN ('H', 'M')),
    email             VARCHAR(150),
    escolaridad       VARCHAR(100),
    nacionalidad      VARCHAR(100),
    UNIQUE (tipo_documento, nro_documento)
);

CREATE TABLE evaluacion (
    id                         BIGSERIAL PRIMARY KEY,
    id_puesto                  BIGINT      NOT NULL REFERENCES puesto(id),
    id_consultor               BIGINT      NOT NULL REFERENCES consultor(id),
    codigo                     VARCHAR(20) NOT NULL UNIQUE,
    fecha_creacion             DATE        NOT NULL DEFAULT CURRENT_DATE,
    fecha_cierre               DATE,
    duracion_en_minutos        INTEGER     NOT NULL CHECK (duracion_en_minutos > 0),
    cant_preguntas_por_bloque  INTEGER     NOT NULL CHECK (cant_preguntas_por_bloque > 0)
);

CREATE TABLE cuestionario (
    id                 BIGSERIAL PRIMARY KEY,
    id_evaluacion      BIGINT      NOT NULL REFERENCES evaluacion(id),
    id_candidato       BIGINT      NOT NULL REFERENCES candidato(id),
    clave_ingreso      VARCHAR(50) NOT NULL UNIQUE,
    fecha_hora_inicio  TIMESTAMP,
    fecha_hora_fin     TIMESTAMP,
    ultimo_ingreso     TIMESTAMP,
    cantidad_accesos   INTEGER     NOT NULL DEFAULT 0,
    puntaje_total      DOUBLE PRECISION,
    estado             VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
        CHECK (estado IN ('ACTIVO', 'EN_PROCESO', 'COMPLETADO', 'INCOMPLETO', 'SIN_CONTESTAR')),
    UNIQUE (id_evaluacion, id_candidato)
);

CREATE TABLE bloque (
    id               BIGSERIAL PRIMARY KEY,
    id_cuestionario  BIGINT  NOT NULL REFERENCES cuestionario(id) ON DELETE CASCADE,
    nro_bloque       INTEGER NOT NULL,
    UNIQUE (id_cuestionario, nro_bloque)
);

CREATE TABLE item_pregunta (
    id                   BIGSERIAL PRIMARY KEY,
    id_bloque            BIGINT  NOT NULL REFERENCES bloque(id) ON DELETE CASCADE,
    id_pregunta          BIGINT  NOT NULL REFERENCES pregunta(id),
    orden_visualizacion  INTEGER NOT NULL,
    puntaje_obtenido     DOUBLE PRECISION,
    UNIQUE (id_bloque, orden_visualizacion)
);

CREATE TABLE item_opcion (
    id                BIGSERIAL PRIMARY KEY,
    id_item_pregunta  BIGINT  NOT NULL REFERENCES item_pregunta(id) ON DELETE CASCADE,
    id_opcion         BIGINT  NOT NULL REFERENCES opcion(id),
    respondido        BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (id_item_pregunta, id_opcion)
);

CREATE TABLE puntaje_competencia (
    id               BIGSERIAL PRIMARY KEY,
    id_cuestionario  BIGINT NOT NULL REFERENCES cuestionario(id) ON DELETE CASCADE,
    id_competencia   BIGINT NOT NULL REFERENCES competencia(id),
    puntaje          DOUBLE PRECISION NOT NULL,
    UNIQUE (id_cuestionario, id_competencia)
);

CREATE TABLE puntaje_factor (
    id                       BIGSERIAL PRIMARY KEY,
    id_puntaje_competencia   BIGINT NOT NULL REFERENCES puntaje_competencia(id) ON DELETE CASCADE,
    id_factor                BIGINT NOT NULL REFERENCES factor(id),
    puntaje                  DOUBLE PRECISION NOT NULL,
    UNIQUE (id_puntaje_competencia, id_factor)
);

CREATE INDEX ix_factor_competencia     ON factor (id_competencia);
CREATE INDEX ix_pregunta_factor        ON pregunta (id_factor);
CREATE INDEX ix_puesto_empresa         ON puesto (id_empresa);
CREATE INDEX ix_evaluacion_puesto      ON evaluacion (id_puesto);
CREATE INDEX ix_cuestionario_candidato ON cuestionario (id_candidato);
CREATE INDEX ix_cuestionario_estado    ON cuestionario (estado);
CREATE INDEX ix_candidato_apellido     ON candidato (apellido, nombre);
