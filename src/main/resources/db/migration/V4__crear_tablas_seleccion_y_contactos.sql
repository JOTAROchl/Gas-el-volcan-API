CREATE TABLE seleccion_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    producto_codigo VARCHAR(35) NOT NULL,
    cantidad INTEGER NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_seleccion_usuario_producto UNIQUE (usuario_id, producto_codigo),
    CONSTRAINT fk_seleccion_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT fk_seleccion_producto FOREIGN KEY (producto_codigo)
        REFERENCES productos (codigo) ON DELETE CASCADE
);

CREATE TABLE contactos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(30),
    mensaje VARCHAR(2000) NOT NULL,
    creado_en TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id)
);
