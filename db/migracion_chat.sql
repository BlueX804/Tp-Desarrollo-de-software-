CREATE TABLE IF NOT EXISTS mensaje_chat (
    id          BIGSERIAL PRIMARY KEY,
    id_emisor   BIGINT       NOT NULL REFERENCES consultor(id),
    id_receptor BIGINT       NOT NULL REFERENCES consultor(id),
    contenido   VARCHAR(2000) NOT NULL CHECK (length(trim(contenido)) > 0),
    fecha_hora  TIMESTAMP    NOT NULL DEFAULT now(),
    leido       BOOLEAN      NOT NULL DEFAULT FALSE,
    CHECK (id_emisor <> id_receptor)
);

CREATE INDEX IF NOT EXISTS ix_mensaje_chat_receptor_no_leido
    ON mensaje_chat (id_receptor, leido);
CREATE INDEX IF NOT EXISTS ix_mensaje_chat_conversacion
    ON mensaje_chat (id_emisor, id_receptor, fecha_hora, id);
