-- Esquema para PostgreSQL / Supabase.
-- Ejecuta este script en el editor SQL de Supabase antes de arrancar la aplicación.

CREATE TABLE IF NOT EXISTS EMPRESA (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    sector VARCHAR(100),
    web VARCHAR(255),
    fecharegistro DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS OFERTA (
    id BIGSERIAL PRIMARY KEY,
    id_empresa BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(30) NOT NULL,
    fechapostulacion DATE NOT NULL,
    enlace VARCHAR(255),
    salario NUMERIC(10, 2),
    CONSTRAINT fk_oferta_empresa
        FOREIGN KEY (id_empresa) REFERENCES EMPRESA(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS ENTREVISTA (
    id BIGSERIAL PRIMARY KEY,
    id_oferta BIGINT NOT NULL,
    fecha DATE NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    notas TEXT,
    resultado VARCHAR(30) NOT NULL,
    CONSTRAINT fk_entrevista_oferta
        FOREIGN KEY (id_oferta) REFERENCES OFERTA(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS NOTA (
    id BIGSERIAL PRIMARY KEY,
    id_oferta BIGINT NOT NULL,
    contenido TEXT NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT fk_nota_oferta
        FOREIGN KEY (id_oferta) REFERENCES OFERTA(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS CONTACTO (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    telefono VARCHAR(40),
    id_empresa BIGINT NOT NULL,
    puesto VARCHAR(120),
    fechacontacto DATE,
    notas TEXT,
    CONSTRAINT fk_contacto_empresa
        FOREIGN KEY (id_empresa) REFERENCES EMPRESA(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);
