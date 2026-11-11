-- Tablas del microservicio de Eventos. Compatibles con H2 (MODE=MySQL) y MySQL 8.
-- Se ejecuta en cada arranque; IF NOT EXISTS evita borrar datos.

CREATE TABLE IF NOT EXISTS pases (
    id_pase INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(100)  NOT NULL,
    precio  DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS festivales (
    id_festival         INT AUTO_INCREMENT PRIMARY KEY,
    nombre_evento       VARCHAR(200)  NOT NULL,
    fecha_inicio        DATETIME      NOT NULL,
    fecha_fin           DATETIME      NOT NULL,
    ubicacion           VARCHAR(200)  NOT NULL,
    espacios_utilizados VARCHAR(500),
    descripcion         VARCHAR(2000),
    url_imagen          VARCHAR(500)
);

-- Un pase puede estar en varios festivales y un festival tiene varios pases
CREATE TABLE IF NOT EXISTS festival_pases (
    id_festival INT NOT NULL,
    id_pase     INT NOT NULL,
    PRIMARY KEY (id_festival, id_pase),
    FOREIGN KEY (id_festival) REFERENCES festivales (id_festival) ON DELETE CASCADE,
    FOREIGN KEY (id_pase) REFERENCES pases (id_pase) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS festival_patrocinadores (
    id_festival INT          NOT NULL,
    posicion    INT          NOT NULL,
    nombre      VARCHAR(200) NOT NULL,
    PRIMARY KEY (id_festival, posicion),
    FOREIGN KEY (id_festival) REFERENCES festivales (id_festival) ON DELETE CASCADE
);

-- Sin clave foránea a festivales: la entrada guarda una copia de los datos del
-- evento y se conserva aunque se borre el festival.
CREATE TABLE IF NOT EXISTS entradas (
    id_entrada            VARCHAR(64)   PRIMARY KEY,
    id_festival           INT           NOT NULL,
    evento                VARCHAR(200),
    fecha                 VARCHAR(100),
    lugar                 VARCHAR(200),
    tipo                  VARCHAR(100)  NOT NULL,
    precio                DECIMAL(10,2) NOT NULL,
    estado                VARCHAR(30)   NOT NULL,
    comprador_nombre      VARCHAR(200),
    comprador_email       VARCHAR(255)  NOT NULL,
    codigo_qr             VARCHAR(64),
    solicitud_cancelacion BOOLEAN       NOT NULL DEFAULT FALSE,
    INDEX idx_entradas_festival (id_festival),
    INDEX idx_entradas_email (comprador_email)
);
