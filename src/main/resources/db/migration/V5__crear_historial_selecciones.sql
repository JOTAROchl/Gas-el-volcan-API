CREATE TABLE selecciones (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    metodo_pago VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    direccion_entrega VARCHAR(300),
    total DECIMAL(12,2) NOT NULL,
    creado_en TIMESTAMP(6) NOT NULL,
    actualizado_en TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_selecciones_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE seleccion_items_historial (
    id BIGINT NOT NULL AUTO_INCREMENT,
    seleccion_id BIGINT NOT NULL,
    producto_codigo VARCHAR(35) NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,
    cantidad INTEGER NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_seleccion_historial FOREIGN KEY (seleccion_id)
        REFERENCES selecciones (id) ON DELETE CASCADE
);
