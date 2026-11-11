-- Datos de ejemplo del microservicio de Espacios (espacios, servicios y alquileres).
-- Spring lo ejecuta en cada arranque, después de schema.sql.
-- Cada tabla solo se rellena si está vacía, así que no duplica datos ni vuelve
-- a crear lo que se haya borrado mientras quede algo en la tabla.
-- Compatible con PostgreSQL y H2 (MODE=PostgreSQL).
-- Los festivales son los de Eventos: 1 Subsonic Belgium, 2 Subsonic Thailand y 3 Subsonic Brasil.

-- ---------------------------------------------------------------- Espacios
-- Los 4 primeros son para alquilar. Del 5 al 9 son los escenarios del cartel (no se alquilan):
-- 5 Main Stage y 6 Trance Stage (Belgium), 7 Ocean Stage y 8 Jungle Stage (Thailand) y
-- 9 Carnival Stage (Brasil). Los horarios de Artistas apuntan a estos ids.
INSERT INTO espacios (tipo, tamano, ubicacion, dimensiones, precio, capacidad_maxima, disponibilidad,
                      id_festival, descripcion)
SELECT tipo, tamano, ubicacion, dimensiones, precio, capacidad_maxima, disponibilidad, id_festival, descripcion
FROM (
    SELECT 1 AS orden, 'puesto gastronómico' AS tipo, 'mediano' AS tamano, 'Zona de restauración' AS ubicacion,
           '3x3 m' AS dimensiones, 350.0 AS precio, 100 AS capacidad_maxima, TRUE AS disponibilidad,
           1 AS id_festival, 'Puesto de comida junto al escenario principal.' AS descripcion
    UNION ALL
    SELECT 2, 'stand comercial', 'grande', 'Entrada principal', '6x4 m', 600.0, 200, TRUE, 1,
           'Stand para marcas a la entrada del recinto.'
    UNION ALL
    SELECT 3, 'puesto gastronómico', 'pequeño', 'Zona de playa', '2x2 m', 250.0, 50, TRUE, 2,
           'Puesto de bebidas frente al mar.'
    UNION ALL
    SELECT 4, 'carpa', 'grande', 'Zona chill out', '10x10 m', 900.0, 300, TRUE, 3,
           'Carpa cubierta para actividades y descanso.'
    UNION ALL
    SELECT 5, 'escenario', 'grande', 'Main Stage', '40x20 m', 0.0, 20000, FALSE, 1,
           'Escenario principal de Subsonic Belgium.'
    UNION ALL
    SELECT 6, 'escenario', 'mediano', 'Trance Stage', '25x15 m', 0.0, 8000, FALSE, 1,
           'Escenario de trance de Subsonic Belgium.'
    UNION ALL
    SELECT 7, 'escenario', 'grande', 'Ocean Stage', '40x20 m', 0.0, 15000, FALSE, 2,
           'Escenario frente al mar de Subsonic Thailand.'
    UNION ALL
    SELECT 8, 'escenario', 'mediano', 'Jungle Stage', '25x15 m', 0.0, 6000, FALSE, 2,
           'Escenario en la zona de selva de Subsonic Thailand.'
    UNION ALL
    SELECT 9, 'escenario', 'grande', 'Carnival Stage', '40x20 m', 0.0, 18000, FALSE, 3,
           'Escenario principal de Subsonic Brasil.'
) datos
WHERE NOT EXISTS (SELECT 1 FROM espacios)
ORDER BY orden;

-- ---------------------------------------------------------------- Servicios
-- Se unen con su espacio por festival y ubicación
INSERT INTO servicios (id_espacio, nombre)
SELECT e.id, d.nombre
FROM (
    SELECT 1 AS orden, 1 AS id_festival, 'Zona de restauración' AS ubicacion, 'agua' AS nombre
    UNION ALL SELECT 2, 1, 'Zona de restauración', 'electricidad'
    UNION ALL SELECT 3, 1, 'Entrada principal', 'electricidad'
    UNION ALL SELECT 4, 1, 'Entrada principal', 'wifi'
    UNION ALL SELECT 5, 2, 'Zona de playa', 'agua'
    UNION ALL SELECT 6, 3, 'Zona chill out', 'electricidad'
    UNION ALL SELECT 7, 3, 'Zona chill out', 'agua'
    UNION ALL SELECT 8, 3, 'Zona chill out', 'iluminación'
) d
JOIN espacios e ON e.id_festival = d.id_festival AND e.ubicacion = d.ubicacion
WHERE NOT EXISTS (SELECT 1 FROM servicios)
ORDER BY d.orden;

-- ---------------------------------------------------------------- Alquileres
-- Una solicitud pendiente del proveedor de prueba en Subsonic Belgium. proveedor_id es su
-- identificador en Usuario: 2 es el de proveedor@subsonic.com si Usuario se rellenó con
-- scripts/poblar_bd.py sobre una base de datos vacía. Si en tu Usuario tiene otro id, cámbialo aquí.
INSERT INTO alquileres (id_espacio, proveedor_id, evento_id, negocio, contacto, fecha_ini, fecha_fin,
                        comentarios, estado, precio_espacio, dimensiones_espacio)
SELECT e.id, '2', e.id_festival, 'Tacos Subsonic', '+34 600 000 000',
       TIMESTAMP WITH TIME ZONE '2026-07-17 08:00:00+00', TIMESTAMP WITH TIME ZONE '2026-07-28 20:00:00+00',
       'Necesitamos dos tomas de corriente.', 'pendiente', e.precio, e.dimensiones
FROM espacios e
WHERE e.id_festival = 1 AND e.ubicacion = 'Zona de restauración'
  AND NOT EXISTS (SELECT 1 FROM alquileres);
