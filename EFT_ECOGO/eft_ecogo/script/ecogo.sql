BEGIN EXECUTE IMMEDIATE 'DROP TABLE material CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE cliente CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE tipo_material CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE sucursal CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE estado_material CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE seq_material';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -2289 THEN RAISE; END IF; END;
/


CREATE TABLE tipo_material (
    id_tipo      NUMBER(2)     NOT NULL,
    descripcion  VARCHAR2(30)  NOT NULL,
    CONSTRAINT pk_tipo_material PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_material_desc UNIQUE (descripcion)
);

CREATE TABLE sucursal (
    id_sucursal  NUMBER(2)     NOT NULL,
    nombre       VARCHAR2(40)  NOT NULL,
    CONSTRAINT pk_sucursal PRIMARY KEY (id_sucursal),
    CONSTRAINT uq_sucursal_nombre UNIQUE (nombre)
);

CREATE TABLE estado_material (
    id_estado    NUMBER(2)     NOT NULL,
    descripcion  VARCHAR2(30)  NOT NULL,
    orden        NUMBER(2)     NOT NULL,
    CONSTRAINT pk_estado_material PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_material_desc UNIQUE (descripcion),
    CONSTRAINT uq_estado_material_orden UNIQUE (orden)
);


CREATE TABLE cliente (
    rut       CHAR(8)       NOT NULL,
    nombre    VARCHAR2(80)  NOT NULL,
    telefono  CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (REGEXP_LIKE(rut, '^[0-9]{8}$')
                                     AND TO_NUMBER(rut) BETWEEN 1000000 AND 49999999),
    CONSTRAINT ck_cliente_nombre CHECK (LENGTH(TRIM(nombre)) >= 3),
    CONSTRAINT ck_cliente_telefono CHECK (REGEXP_LIKE(telefono, '^9[0-9]{8}$'))
);


CREATE SEQUENCE seq_material START WITH 1 INCREMENT BY 1 MAXVALUE 9999 NOCACHE NOCYCLE;

CREATE TABLE material (
    codigo        VARCHAR2(8)   NOT NULL,
    id_tipo       NUMBER(2)     NOT NULL,
    rut_cliente   CHAR(8)       NOT NULL,
    id_sucursal   NUMBER(2)     NOT NULL,
    peso_gramos   NUMBER(5)     NOT NULL,
    id_estado     NUMBER(2)     NOT NULL,
    resina        VARCHAR2(4),
    lavado        NUMBER(1),
    envase        VARCHAR2(10),
    compactado    NUMBER(1),
    color         VARCHAR2(15),
    retornable    NUMBER(1),
    CONSTRAINT pk_material PRIMARY KEY (codigo),
    CONSTRAINT fk_material_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_material (id_tipo),
    CONSTRAINT fk_material_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT fk_material_sucursal FOREIGN KEY (id_sucursal) REFERENCES sucursal (id_sucursal),
    CONSTRAINT fk_material_estado FOREIGN KEY (id_estado) REFERENCES estado_material (id_estado),
    CONSTRAINT ck_material_codigo CHECK (REGEXP_LIKE(codigo, '^REC-[0-9]{4}$')),
    CONSTRAINT ck_material_peso CHECK (peso_gramos BETWEEN 100 AND 50000),
    CONSTRAINT ck_material_resina CHECK (resina IN ('PET', 'HDPE', 'PP')),
    CONSTRAINT ck_material_lavado CHECK (lavado IN (0, 1)),
    CONSTRAINT ck_material_envase CHECK (envase IN ('Lata', 'Otro')),
    CONSTRAINT ck_material_compactado CHECK (compactado IN (0, 1)),
    CONSTRAINT ck_material_color CHECK (color IN ('Transparente', 'De color')),
    CONSTRAINT ck_material_retornable CHECK (retornable IN (0, 1)),
    -- Cada tipo debe traer sus dos datos propios y ninguno de los otros tipos.
    CONSTRAINT ck_material_datos_tipo CHECK (
        (id_tipo = 1 AND resina IS NOT NULL AND lavado IS NOT NULL
             AND envase IS NULL AND compactado IS NULL AND color IS NULL AND retornable IS NULL)
     OR (id_tipo = 2 AND envase IS NOT NULL AND compactado IS NOT NULL
             AND resina IS NULL AND lavado IS NULL AND color IS NULL AND retornable IS NULL)
     OR (id_tipo = 3 AND color IS NOT NULL AND retornable IS NOT NULL
             AND resina IS NULL AND lavado IS NULL AND envase IS NULL AND compactado IS NULL)
    )
);

CREATE INDEX ix_material_cliente ON material (rut_cliente);


INSERT INTO tipo_material (id_tipo, descripcion) VALUES (1, 'Plástico');
INSERT INTO tipo_material (id_tipo, descripcion) VALUES (2, 'Aluminio');
INSERT INTO tipo_material (id_tipo, descripcion) VALUES (3, 'Vidrio');

INSERT INTO sucursal (id_sucursal, nombre) VALUES (1, 'Providencia');
INSERT INTO sucursal (id_sucursal, nombre) VALUES (2, 'Ñuñoa');
INSERT INTO sucursal (id_sucursal, nombre) VALUES (3, 'Macul');

INSERT INTO estado_material (id_estado, descripcion, orden) VALUES (1, 'Registrado', 1);
INSERT INTO estado_material (id_estado, descripcion, orden) VALUES (2, 'Verificado', 2);
INSERT INTO estado_material (id_estado, descripcion, orden) VALUES (3, 'Acreditado', 3);

INSERT INTO cliente (rut, nombre, telefono) VALUES ('12345678', 'Camila Rojas Fuentes', '912345678');
INSERT INTO cliente (rut, nombre, telefono) VALUES ('08765432', 'Diego Muñoz Tapia', '987654321');
INSERT INTO cliente (rut, nombre, telefono) VALUES ('20111222', 'Valentina Soto Pérez', '955512345');

COMMIT;
