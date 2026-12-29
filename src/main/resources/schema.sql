CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL CHECK (btrim(nombre) <> ''),
    email VARCHAR(150) NOT NULL UNIQUE CHECK (email <> '' AND email = lower(btrim(email))),
    password_hash VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP
);

CREATE TABLE IF NOT EXISTS negocios (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE REFERENCES usuarios(id),
    nombre VARCHAR(120) NOT NULL CHECK (btrim(nombre) <> ''),
    descripcion VARCHAR(250),
    moneda CHAR(3) NOT NULL DEFAULT 'ARS' CHECK (moneda ~ '^[A-Z]{3}$'),
    saldo_inicial NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (saldo_inicial >= 0 AND saldo_inicial <> 'NaN'),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categorias (
    id BIGSERIAL PRIMARY KEY,
    negocio_id BIGINT NOT NULL REFERENCES negocios(id),
    nombre VARCHAR(80) NOT NULL CHECK (btrim(nombre) <> ''),
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('INGRESO', 'EGRESO')),
    predeterminada BOOLEAN NOT NULL DEFAULT FALSE,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (negocio_id, nombre, tipo),
    UNIQUE (negocio_id, id, tipo)
);

CREATE TABLE IF NOT EXISTS medios_pago (
    id BIGSERIAL PRIMARY KEY,
    negocio_id BIGINT NOT NULL REFERENCES negocios(id),
    nombre VARCHAR(60) NOT NULL CHECK (btrim(nombre) <> ''),
    predeterminado BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (negocio_id, nombre),
    UNIQUE (negocio_id, id)
);

-- Las claves compuestas impiden cruzar negocios o usar una categoria de otro tipo.
CREATE TABLE IF NOT EXISTS movimientos (
    id BIGSERIAL PRIMARY KEY,
    negocio_id BIGINT NOT NULL REFERENCES negocios(id),
    categoria_id BIGINT NOT NULL,
    medio_pago_id BIGINT NOT NULL,
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('INGRESO', 'EGRESO')),
    importe NUMERIC(14,2) NOT NULL CHECK (importe > 0 AND importe <> 'NaN'),
    fecha DATE NOT NULL CHECK (fecha BETWEEN DATE '0001-01-01' AND DATE '9999-12-31'),
    descripcion VARCHAR(300),
    anulado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    FOREIGN KEY (negocio_id, categoria_id, tipo) REFERENCES categorias(negocio_id, id, tipo),
    FOREIGN KEY (negocio_id, medio_pago_id) REFERENCES medios_pago(negocio_id, id)
);

CREATE INDEX IF NOT EXISTS movimientos_negocio_fecha_idx ON movimientos(negocio_id, fecha DESC, id DESC) WHERE NOT anulado;
CREATE INDEX IF NOT EXISTS movimientos_negocio_tipo_fecha_idx ON movimientos(negocio_id, tipo, fecha) WHERE NOT anulado;
CREATE INDEX IF NOT EXISTS movimientos_categoria_idx ON movimientos(categoria_id);
CREATE INDEX IF NOT EXISTS movimientos_medio_pago_idx ON movimientos(medio_pago_id);
