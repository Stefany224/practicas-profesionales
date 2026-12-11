CREATE TABLE usuario (
    id              BIGSERIAL PRIMARY KEY,
    tipo            VARCHAR(20)  NOT NULL CHECK (tipo IN ('ESTUDIANTE', 'PROFESOR')),
    rut             VARCHAR(12)  NOT NULL UNIQUE,
    nombres         VARCHAR(30)  NOT NULL,
    apellidos       VARCHAR(30)  NOT NULL,
    email           VARCHAR(120) NOT NULL UNIQUE,
    telefono        VARCHAR(11)  NOT NULL CHECK (telefono ~ '^[0-9] [0-9]{4} [0-9]{4}$'),
    password        VARCHAR(100) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en       TIMESTAMP    NOT NULL,
    creado_por      VARCHAR(80)  NOT NULL,
    modificado_en   TIMESTAMP    NOT NULL,
    modificado_por  VARCHAR(80)  NOT NULL,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE estudiante (
    id                BIGINT       PRIMARY KEY REFERENCES usuario (id) ON DELETE CASCADE,
    carrera           VARCHAR(30)  NOT NULL CHECK (carrera IN ('ADMINISTRACION', 'ELECTRICIDAD', 'MECANICA_AUTOMOTRIZ', 'PROGRAMACION')),
    fecha_nacimiento  DATE         NOT NULL,
    direccion         VARCHAR(120) NOT NULL
);

CREATE TABLE profesor (
    id            BIGINT      PRIMARY KEY REFERENCES usuario (id) ON DELETE CASCADE,
    departamento  VARCHAR(30) NOT NULL CHECK (departamento IN ('ADMINISTRACION', 'ELECTRICIDAD', 'MECANICA_AUTOMOTRIZ', 'PROGRAMACION'))
);

CREATE TABLE empresa (
    id              BIGSERIAL PRIMARY KEY,
    rut             VARCHAR(12)  NOT NULL UNIQUE,
    nombre          VARCHAR(80)  NOT NULL,
    rubro           VARCHAR(60)  NOT NULL,
    direccion       VARCHAR(120) NOT NULL,
    comuna          VARCHAR(40)  NOT NULL,
    telefono        VARCHAR(11)  NOT NULL CHECK (telefono ~ '^[0-9] [0-9]{4} [0-9]{4}$'),
    email           VARCHAR(120) NOT NULL,
    creado_en       TIMESTAMP    NOT NULL,
    creado_por      VARCHAR(80)  NOT NULL,
    modificado_en   TIMESTAMP    NOT NULL,
    modificado_por  VARCHAR(80)  NOT NULL,
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE jefe_directo (
    id              BIGSERIAL PRIMARY KEY,
    empresa_id      BIGINT       NOT NULL REFERENCES empresa (id),
    nombre          VARCHAR(60)  NOT NULL,
    cargo           VARCHAR(60)  NOT NULL,
    email           VARCHAR(120) NOT NULL,
    telefono        VARCHAR(11)  NOT NULL CHECK (telefono ~ '^[0-9] [0-9]{4} [0-9]{4}$'),
    creado_en       TIMESTAMP    NOT NULL,
    creado_por      VARCHAR(80)  NOT NULL,
    modificado_en   TIMESTAMP    NOT NULL,
    modificado_por  VARCHAR(80)  NOT NULL,
    version         BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uq_jefe_empresa_email UNIQUE (empresa_id, email)
);

CREATE TABLE practica (
    id               BIGSERIAL PRIMARY KEY,
    estudiante_id    BIGINT       NOT NULL REFERENCES estudiante (id),
    empresa_id       BIGINT       NOT NULL REFERENCES empresa (id),
    jefe_directo_id  BIGINT       NOT NULL REFERENCES jefe_directo (id),
    profesor_id      BIGINT       NOT NULL REFERENCES profesor (id),
    fecha_inicio     DATE         NOT NULL,
    fecha_termino    DATE         NOT NULL,
    descripcion      VARCHAR(500) NOT NULL,
    creado_en        TIMESTAMP    NOT NULL,
    creado_por       VARCHAR(80)  NOT NULL,
    modificado_en    TIMESTAMP    NOT NULL,
    modificado_por   VARCHAR(80)  NOT NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT ck_practica_fechas CHECK (fecha_termino > fecha_inicio)
);

CREATE INDEX ix_practica_estudiante ON practica (estudiante_id);
CREATE INDEX ix_practica_profesor ON practica (profesor_id);
CREATE INDEX ix_jefe_empresa ON jefe_directo (empresa_id);
