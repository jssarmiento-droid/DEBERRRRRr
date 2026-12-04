CREATE TABLE pedido (
    id BIGSERIAL PRIMARY KEY,
    nombre_cliente VARCHAR(120) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    codigo_verificacion VARCHAR(6) NOT NULL,
    productos JSONB NOT NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pedido_estado_check
        CHECK (estado IN ('PENDIENTE', 'ENVIADO', 'RECIBIDO'))
);

CREATE INDEX ix_pedido_cliente ON pedido (LOWER(nombre_cliente));

CREATE UNIQUE INDEX ux_pedido_cliente_pendiente
    ON pedido (LOWER(nombre_cliente))
    WHERE estado = 'PENDIENTE';
