-- Esquema para PostgreSQL (Supabase, Neon u otro proveedor compatible).
-- Las fechas se almacenan como VARCHAR ISO (AAAA-MM-DD), tal como requiere el modelo.

CREATE TABLE IF NOT EXISTS editoriales (
    id INT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    contacto VARCHAR(100) NOT NULL,
    presupuesto DOUBLE PRECISION NOT NULL
);

CREATE TABLE IF NOT EXISTS stands (
    id INT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL,
    ubicacion VARCHAR(100) NOT NULL,
    precio DOUBLE PRECISION NOT NULL,
    area DOUBLE PRECISION NOT NULL,
    estado VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservas (
    id INT PRIMARY KEY,
    stand_id INT NOT NULL,
    editorial_id INT NOT NULL,
    fecha_reserva VARCHAR(30) NOT NULL,
    fecha_vencimiento VARCHAR(30) NOT NULL,
    costo_total DOUBLE PRECISION NOT NULL,
    saldo_pendiente DOUBLE PRECISION NOT NULL,
    estado_reserva VARCHAR(30) NOT NULL,
    CONSTRAINT fk_reservas_stand FOREIGN KEY (stand_id) REFERENCES stands(id),
    CONSTRAINT fk_reservas_editorial FOREIGN KEY (editorial_id) REFERENCES editoriales(id)
);

CREATE TABLE IF NOT EXISTS pagos (
    id INT PRIMARY KEY,
    reserva_id INT NOT NULL,
    editorial_id INT NOT NULL,
    monto_abono DOUBLE PRECISION NOT NULL,
    fecha_pago VARCHAR(30) NOT NULL,
    mes_pago INT NOT NULL,
    concepto VARCHAR(150) NOT NULL,
    CONSTRAINT fk_pagos_reserva FOREIGN KEY (reserva_id) REFERENCES reservas(id),
    CONSTRAINT fk_pagos_editorial FOREIGN KEY (editorial_id) REFERENCES editoriales(id)
);

INSERT INTO editoriales (id, nombre, contacto, presupuesto) VALUES
    (1, 'UADY', 'contacto@uady.mx', 100000.00),
    (2, 'Larousse', 'contacto@larousse.com.mx', 120000.00),
    (3, 'SEP', 'contacto@sep.gob.mx', 150000.00)
ON CONFLICT (id) DO NOTHING;

INSERT INTO stands (id, codigo, ubicacion, precio, area, estado) VALUES
    (1, 'S-01', 'Pabellón A', 5000.00, 12.0, 'DISPONIBLE'),
    (2, 'S-02', 'Pabellón B', 6500.00, 15.0, 'DISPONIBLE'),
    (3, 'S-03', 'Pabellón C', 8000.00, 20.0, 'DISPONIBLE')
ON CONFLICT (id) DO NOTHING;
