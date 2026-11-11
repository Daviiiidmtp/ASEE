-- Datos de ejemplo del microservicio de Eventos (festivales, pases y entradas).
-- Spring lo ejecuta en cada arranque, después de schema.sql.
-- Cada tabla solo se rellena si está vacía, así que no duplica datos ni vuelve
-- a crear lo que se haya borrado mientras quede algo en la tabla.
-- Compatible con H2 (MODE=MySQL) y MySQL 8.
-- Las fechas se guardan en UTC.

-- ---------------------------------------------------------------- Pases
-- Cada festival tiene su Day Pass y su Weekend Pass con su propio precio.
INSERT INTO pases (nombre, precio)
SELECT nombre, precio FROM (
    SELECT 'Day Pass' AS nombre, 89.00 AS precio
    UNION ALL SELECT 'Weekend Pass', 199.00
    UNION ALL SELECT 'Day Pass', 75.00
    UNION ALL SELECT 'Weekend Pass', 160.00
    UNION ALL SELECT 'Day Pass', 65.00
    UNION ALL SELECT 'Weekend Pass', 140.00
) datos
WHERE NOT EXISTS (SELECT 1 FROM pases);

-- ---------------------------------------------------------------- Festivales
INSERT INTO festivales (nombre_evento, fecha_inicio, fecha_fin, ubicacion, descripcion, url_imagen)
SELECT nombre_evento, fecha_inicio, fecha_fin, ubicacion, descripcion, url_imagen FROM (
    SELECT 'Subsonic Belgium' AS nombre_evento,
           TIMESTAMP '2026-07-18 00:00:00' AS fecha_inicio,
           TIMESTAMP '2026-07-27 23:59:00' AS fecha_fin,
           'Dreamville Grounds, Boom, Bélgica' AS ubicacion,
           'La experiencia definitiva de música electrónica en los campos de Bélgica. Tres escenarios, más de 50 artistas internacionales y un ambiente único.' AS descripcion,
           '/subsonic_belgica.jpg' AS url_imagen
    UNION ALL
    SELECT 'Subsonic Thailand',
           TIMESTAMP '2026-08-08 00:00:00',
           TIMESTAMP '2026-08-17 23:59:00',
           'Maya Festival Site, Pattaya, Tailandia',
           'Sumérgete en la vibrante escena electrónica tailandesa con vistas al mar y los mejores DJs del mundo.',
           '/subsonic_tailandia.jpg'
    UNION ALL
    SELECT 'Subsonic Brasil',
           TIMESTAMP '2026-09-12 00:00:00',
           TIMESTAMP '2026-09-21 23:59:00',
           'Sambódromo, São Paulo, Brasil',
           'La energía de Brasil combinada con los mejores ritmos electrónicos del planeta. Una experiencia única en el corazón de São Paulo.',
           '/subsonic_brasil.jpg'
) datos
WHERE NOT EXISTS (SELECT 1 FROM festivales);

-- ---------------------------------------------------------------- Pases de cada festival
-- Se enlazan por nombre del festival y nombre + precio del pase, porque los ids
-- los genera la base de datos.
INSERT INTO festival_pases (id_festival, id_pase)
SELECT f.id_festival, p.id_pase
FROM (
    SELECT 'Subsonic Belgium' AS festival, 'Day Pass' AS pase, 89.00 AS precio
    UNION ALL SELECT 'Subsonic Belgium', 'Weekend Pass', 199.00
    UNION ALL SELECT 'Subsonic Thailand', 'Day Pass', 75.00
    UNION ALL SELECT 'Subsonic Thailand', 'Weekend Pass', 160.00
    UNION ALL SELECT 'Subsonic Brasil', 'Day Pass', 65.00
    UNION ALL SELECT 'Subsonic Brasil', 'Weekend Pass', 140.00
) datos
JOIN festivales f ON f.nombre_evento = datos.festival
JOIN pases p ON p.nombre = datos.pase AND p.precio = datos.precio
WHERE NOT EXISTS (SELECT 1 FROM festival_pases);

-- ---------------------------------------------------------------- Entradas
-- Compradas por el cliente de prueba (cliente@subsonic.com del microservicio de Usuario).
INSERT INTO entradas (id_entrada, id_festival, evento, fecha, lugar, tipo, precio, estado,
                      comprador_nombre, comprador_email, codigo_qr, solicitud_cancelacion)
SELECT datos.id_entrada, f.id_festival, f.nombre_evento, datos.fecha, f.ubicacion, datos.tipo, datos.precio,
       datos.estado, 'David García López', 'cliente@subsonic.com', datos.codigo_qr, datos.solicitud
FROM (
    SELECT 'entrada-test-001' AS id_entrada, 'Subsonic Belgium' AS festival, '18 – 27 Julio 2026' AS fecha,
           'Weekend Pass' AS tipo, 199.00 AS precio, 'activa' AS estado, 'QR-BE2026-001' AS codigo_qr,
           FALSE AS solicitud
    UNION ALL
    SELECT 'entrada-test-002', 'Subsonic Thailand', '8 – 17 Agosto 2026',
           'Day Pass', 75.00, 'activa', 'QR-TH2026-001', FALSE
    UNION ALL
    SELECT 'entrada-test-003', 'Subsonic Brasil', '12 – 21 Septiembre 2026',
           'Day Pass', 65.00, 'cancelada', 'QR-BR2026-001', TRUE
) datos
JOIN festivales f ON f.nombre_evento = datos.festival
WHERE NOT EXISTS (SELECT 1 FROM entradas);
