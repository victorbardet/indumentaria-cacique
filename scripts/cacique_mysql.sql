-- Tienda Oficial y Estampado "Indumentaria del Cacique"
-- ADVERTENCIA: borra la base de datos anterior.
-- Esquema en 3FN: la entidad Camiseta (datos comunes) se especializa en tres tablas 1:1
-- (titular, alternativa, especial). El precio del servicio NO se almacena: se calcula en el modelo
-- (calcularServicio()), porque depende de parches / manga / caja (evita dependencia transitiva)


DROP DATABASE IF EXISTS cacique;
CREATE DATABASE cacique CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cacique;

-- Cliente (C4)
CREATE TABLE hincha (
    rut      VARCHAR(10)  NOT NULL,            -- formato normalizado 12345678-5
    nombre   VARCHAR(100) NOT NULL,
    telefono CHAR(9)      NOT NULL,
    CONSTRAINT pk_hincha PRIMARY KEY (rut),
    CONSTRAINT ck_hincha_tel CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- Entidad principal (C1): datos comunes a todos los tipos
CREATE TABLE camiseta (
    id            INT AUTO_INCREMENT NOT NULL,
    identificador VARCHAR(6)  NOT NULL,        -- C5
    tipo          VARCHAR(12) NOT NULL,        -- TITULAR / ALTERNATIVA / ESPECIAL (discriminador)
    talla         VARCHAR(2)  NOT NULL,
    anio          SMALLINT    NOT NULL,
    dorsal        TINYINT     NOT NULL,
    rut_hincha    VARCHAR(10) NOT NULL,
    estado        VARCHAR(20) NOT NULL DEFAULT 'Recibida',   -- C6
    CONSTRAINT pk_camiseta PRIMARY KEY (id),
    CONSTRAINT uq_camiseta_ident UNIQUE (identificador),
    CONSTRAINT fk_camiseta_hincha FOREIGN KEY (rut_hincha) REFERENCES hincha(rut)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_tipo   CHECK (tipo IN ('TITULAR','ALTERNATIVA','ESPECIAL')),
    CONSTRAINT ck_talla  CHECK (talla IN ('S','M','L','XL')),
    CONSTRAINT ck_anio   CHECK (anio BETWEEN 1925 AND 2026),
    CONSTRAINT ck_dorsal CHECK (dorsal BETWEEN 1 AND 99),
    CONSTRAINT ck_estado CHECK (estado IN ('Recibida','En estampado','Lista para retiro','Entregada'))
) ENGINE=InnoDB;

-- Datos propios de la camiseta Titular
CREATE TABLE titular (
    id_camiseta INT         NOT NULL,
    parches     TINYINT     NOT NULL,
    tipografia  VARCHAR(20) NOT NULL,
    CONSTRAINT pk_titular PRIMARY KEY (id_camiseta),
    CONSTRAINT fk_titular_camiseta FOREIGN KEY (id_camiseta) REFERENCES camiseta(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_titular_parches CHECK (parches BETWEEN 0 AND 4),
    CONSTRAINT ck_titular_tipografia CHECK (tipografia IN ('liga nacional','copa internacional'))
) ENGINE=InnoDB;

-- Datos propios de la camiseta Alternativa
CREATE TABLE alternativa (
    id_camiseta   INT         NOT NULL,
    manga         VARCHAR(10) NOT NULL,
    nombre_dorsal VARCHAR(15) NOT NULL,
    CONSTRAINT pk_alternativa PRIMARY KEY (id_camiseta),
    CONSTRAINT fk_alternativa_camiseta FOREIGN KEY (id_camiseta) REFERENCES camiseta(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_alt_manga CHECK (manga IN ('corta','larga')),
    CONSTRAINT ck_alt_nombre CHECK (CHAR_LENGTH(nombre_dorsal) BETWEEN 3 AND 15)
) ENGINE=InnoDB;


-- Datos propios de la Edición Especial
CREATE TABLE especial (
    id_camiseta INT         NOT NULL,
    serie       SMALLINT    NOT NULL,
    caja        VARCHAR(10) NOT NULL,
    CONSTRAINT pk_especial PRIMARY KEY (id_camiseta),
    CONSTRAINT fk_especial_camiseta FOREIGN KEY (id_camiseta) REFERENCES camiseta(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_esp_serie CHECK (serie BETWEEN 1 AND 1925),
    CONSTRAINT ck_esp_caja CHECK (caja IN ('estándar','de lujo'))
) ENGINE=InnoDB;

-- Datos iniciales
INSERT INTO hincha (rut, nombre, telefono) VALUES
 ('12345678-5','Juan Pérez Soto','912345678'),
 ('18765432-7','María González Rojas','987654321'),
 ('15234567-4','Carlos Muñoz Díaz','956781234'),
 ('20111222-2','Camila Fuentes Vera','923456789');

INSERT INTO camiseta (id,identificador,tipo,talla,anio,dorsal,rut_hincha,estado) VALUES
 (1,'CACI10','TITULAR','L',2024,10,'12345678-5','Recibida'),
 (2,'CO1925','TITULAR','M',1925,1,'12345678-5','En estampado'),
 (3,'NEGR07','ALTERNATIVA','S',2023,7,'18765432-7','Lista para retiro'),
 (4,'CC2024','ALTERNATIVA','XL',2022,9,'15234567-4','Recibida'),
 (5,'CEN01','ESPECIAL','L',2025,25,'20111222-2','Recibida'),
 (6,'DOR02','ESPECIAL','M',2025,11,'18765432-7','Entregada');

INSERT INTO titular (id_camiseta,parches,tipografia) VALUES
 (1,2,'liga nacional'),
 (2,4,'copa internacional');

INSERT INTO alternativa (id_camiseta,manga,nombre_dorsal) VALUES
 (3,'larga','CACIQUE'),
 (4,'corta','COLO COLO');

INSERT INTO especial (id_camiseta,serie,caja) VALUES
 (5,1,'de lujo'),
 (6,1925,'estándar');

-- Verificación:
-- SELECT c.*, h.nombre FROM cacique.camiseta c JOIN cacique.hincha h ON h.rut=c.rut_hincha ORDER BY c.id;
