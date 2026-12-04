-- =============================================================================
-- Datos de ejemplo de AguaAlerta (PostgreSQL / Neon)
--
-- Se corre UNA sola vez, completo, en el SQL Editor de Neon, después de sql/auth.sql.
-- Llena el territorio, la infraestructura, los sensores con 24 h de lecturas, los
-- abastecimientos, los técnicos, los ciudadanos y los reportes con sus asignaciones.
--
-- - Todo va en una transacción: si algo falla, no se guarda nada.
-- - Si ya hay municipios, se detiene sin cambiar nada (para no duplicar datos).
-- - No escribe ids: todas las tablas usan GENERATED ALWAYS AS IDENTITY, así que cada
--   llave foránea se busca por nombre, correo o código.
-- - Las fechas son relativas a hoy (hora de la Ciudad de México) para que el panel
--   siempre muestre datos recientes.
-- - Las cuentas de técnicos y ciudadanos se crean SIN contraseña (contrasena_hash NULL):
--   no pueden iniciar sesión hasta que un administrador les ponga una desde Usuarios → Editar.
-- =============================================================================

BEGIN;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM municipios) THEN
        RAISE EXCEPTION 'La base ya tiene datos (municipios no está vacía): no se cargaron los datos de ejemplo';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM roles WHERE nombre_rol = 'tecnico')
       OR NOT EXISTS (SELECT 1 FROM roles WHERE nombre_rol = 'ciudadano') THEN
        RAISE EXCEPTION 'Faltan los roles: corre primero sql/auth.sql';
    END IF;
END $$;

-- Hora de referencia de todo el script.
CREATE TEMP TABLE semilla_ahora ON COMMIT DROP AS
SELECT date_trunc('minute', NOW() AT TIME ZONE 'America/Mexico_City')::timestamp AS t;

-- -----------------------------------------------------------------------------
-- Territorio
-- -----------------------------------------------------------------------------
INSERT INTO municipios (nombre_municipio) VALUES ('Cuernavaca');

INSERT INTO codigo_postal (codigo_postal, id_municipio)
SELECT cp, (SELECT id_municipio FROM municipios WHERE nombre_municipio = 'Cuernavaca')
FROM (VALUES ('62000'), ('62030'), ('62040'), ('62050'), ('62060')) AS v (cp);

INSERT INTO colonias (codigo_postal, nombre_colonia, descripcion, latitud, longitud, estado) VALUES
    ('62000', 'Centro',          'Zona centro y comercial',    18.9460, -99.2540, 'activa'),
    ('62030', 'San Baltazar',    'Zona habitacional oriente',  18.9490, -99.2283, 'activa'),
    ('62040', 'Los Fuertes',     'Zona habitacional norte',    18.9545, -99.2622, 'activa'),
    ('62050', 'La Paz',          'Zona habitacional poniente', 18.9400, -99.2750, 'activa'),
    ('62060', 'Lomas del Valle', 'Zona habitacional sur',      18.9507, -99.2253, 'activa');

-- -----------------------------------------------------------------------------
-- Infraestructura
-- -----------------------------------------------------------------------------
INSERT INTO redes_hidraulicas (nombre_red, tipo_red, longitud_metros, fecha_instalacion, estado, descripcion)
SELECT nombre, tipo, longitud, (SELECT t::date FROM semilla_ahora) - dias, 'operativa', descripcion
FROM (VALUES
    ('Red troncal norte',       'Troncal',      12400, 4200, 'Conduce agua de pozos a tanques elevados'),
    ('Red de distribución sur', 'Distribución',  8600, 3600, 'Distribuye a colonias del sur')
) AS v (nombre, tipo, longitud, dias, descripcion);

INSERT INTO redes_colonias (id_red, id_colonia, fecha_inicio_servicio)
SELECT r.id_red, c.id_colonia, (SELECT t::date FROM semilla_ahora) - v.dias
FROM (VALUES
    ('Red troncal norte',       'Centro',          4100),
    ('Red troncal norte',       'San Baltazar',    4000),
    ('Red troncal norte',       'Los Fuertes',     3900),
    ('Red de distribución sur', 'La Paz',          3500),
    ('Red de distribución sur', 'Lomas del Valle', 3400)
) AS v (red, colonia, dias)
JOIN redes_hidraulicas r ON r.nombre_red = v.red
JOIN colonias c ON c.nombre_colonia = v.colonia;

INSERT INTO tuberias (id_red, codigo_tuberia, material, diametro, longitud_metros, fecha_instalacion, estado, ubicacion)
SELECT r.id_red, v.codigo, v.material, v.diametro, v.longitud, (SELECT t::date FROM semilla_ahora) - v.dias, v.estado, v.ubicacion
FROM (VALUES
    ('Red troncal norte',       'TB-LF-014', 'PVC',           6, 320, 4000, 'dañada',      'Av. Reforma, Los Fuertes'),
    ('Red troncal norte',       'TB-SB-022', 'Polietileno',   4, 210, 3500, 'en revisión', 'Calle Fresno, San Baltazar'),
    ('Red de distribución sur', 'TB-LP-008', 'Hierro dúctil', 8, 450, 3000, 'operativa',   'Priv. Norte, La Paz')
) AS v (red, codigo, material, diametro, longitud, dias, estado, ubicacion)
JOIN redes_hidraulicas r ON r.nombre_red = v.red;

INSERT INTO fuentes_abastecimiento (nombre_fuente, tipo_fuente, ubicacion, capacidad_suministro_litros, descripcion, estado) VALUES
    ('Pozo Profundo Norte',       'Pozo',      'Los Fuertes',     900000, 'Pozo principal de la zona norte',       'operativa'),
    ('Manantial Chapultepec',     'Manantial', 'San Baltazar',    850000, 'Manantial con conducción por gravedad', 'operativa'),
    ('Planta Potabilizadora Sur', 'Planta',    'Lomas del Valle', 600000, 'Tratamiento y bombeo al sur',           'operativa');

INSERT INTO depositos (id_red, id_colonia, nombre_deposito, capacidad_litros, nivel_actual_litros, tipo_deposito,
                       ubicacion, fecha_instalacion, estado)
SELECT r.id_red, c.id_colonia, v.nombre, v.capacidad, v.nivel, v.tipo, v.ubicacion,
       (SELECT t::date FROM semilla_ahora) - v.dias, 'operativo'
FROM (VALUES
    ('Red troncal norte',       'Los Fuertes',     'Tanque Los Fuertes',              50000,  9000, 'Tanque elevado',       'Av. Reforma y Calle 5', 2900),
    ('Red troncal norte',       'San Baltazar',    'Cisterna San Baltazar',           50000, 33500, 'Cisterna subterránea', 'Calle Fresno 40',       2500),
    ('Red de distribución sur', 'La Paz',          'Depósito La Paz',                 50000, 22000, 'Depósito superficial', 'Priv. Norte s/n',       2200),
    ('Red troncal norte',       'Centro',          'Tanque Centro',                   50000, 43000, 'Tanque elevado',       'Calle Hidalgo 10',      3100),
    ('Red troncal norte',       'Los Fuertes',     'Cisterna Reforma',                50000, 36500, 'Cisterna subterránea', 'Av. Reforma 300',       1900),
    ('Red de distribución sur', 'Lomas del Valle', 'Depósito Norte',                  50000,  8000, 'Depósito superficial', 'Calle Encino 2',        1800),
    ('Red troncal norte',       'Centro',          'Cisterna Mercado Centro',         30000, 21000, 'Cisterna subterránea', 'Mercado municipal',     2000),
    ('Red troncal norte',       'San Baltazar',    'Tanque Alto San Baltazar',        60000, 41000, 'Tanque elevado',       'Calle Pino 3',          2600),
    ('Red troncal norte',       'San Baltazar',    'Cisterna Escuela San Baltazar',   20000, 15000, 'Cisterna subterránea', 'Escuela primaria',      1500),
    ('Red troncal norte',       'Los Fuertes',     'Tanque Bajo Los Fuertes',         40000, 26000, 'Depósito superficial', 'Calle 9 s/n',           2300),
    ('Red troncal norte',       'Los Fuertes',     'Cisterna Los Fuertes Sur',        20000, 12000, 'Cisterna subterránea', 'Calle 2 y Reforma',     1400),
    ('Red de distribución sur', 'La Paz',          'Tanque La Paz Oriente',           50000, 30000, 'Tanque elevado',       'Av. de la Paz 80',      2100),
    ('Red de distribución sur', 'La Paz',          'Cisterna La Paz Poniente',        25000, 14000, 'Cisterna subterránea', 'Calle Olivo 15',        1300),
    ('Red de distribución sur', 'Lomas del Valle', 'Tanque Lomas Alto',               60000, 45000, 'Tanque elevado',       'Calle Roble 50',        1900),
    ('Red de distribución sur', 'Lomas del Valle', 'Cisterna Lomas Centro',           30000, 18000, 'Cisterna subterránea', 'Plaza Lomas',           1200),
    ('Red troncal norte',       'Centro',          'Tanque Elevado Centro',           40000, 32000, 'Tanque elevado',       'Calle Juárez 5',        3300),
    ('Red troncal norte',       'Centro',          'Cisterna Clínica Centro',         15000,  9000, 'Cisterna subterránea', 'Clínica municipal',     1100),
    ('Red troncal norte',       'San Baltazar',    'Tanque Mirador San Baltazar',     45000, 27000, 'Tanque elevado',       'Mirador',               2400),
    ('Red troncal norte',       'San Baltazar',    'Cisterna Deportivo San Baltazar', 20000, 11000, 'Cisterna subterránea', 'Unidad deportiva',      1000),
    ('Red troncal norte',       'Los Fuertes',     'Tanque Cerro Los Fuertes',        50000, 33000, 'Tanque elevado',       'Cerro de Los Fuertes',  3000),
    ('Red troncal norte',       'Los Fuertes',     'Cisterna Primaria Los Fuertes',   15000,  8000, 'Cisterna subterránea', 'Escuela primaria',       900),
    ('Red de distribución sur', 'La Paz',          'Tanque Jardines La Paz',          55000, 36000, 'Tanque elevado',       'Calle Jardín 1',        2800),
    ('Red de distribución sur', 'La Paz',          'Cisterna Mercado La Paz',         20000, 13000, 'Cisterna subterránea', 'Mercado La Paz',         800),
    ('Red de distribución sur', 'Lomas del Valle', 'Tanque Lomas Poniente',           45000, 29000, 'Depósito superficial', 'Calle Cedro 30',        1700),
    ('Red de distribución sur', 'Lomas del Valle', 'Cisterna Lomas Oriente',          20000, 10500, 'Cisterna subterránea', 'Calle Ciprés 12',        700)
) AS v (red, colonia, nombre, capacidad, nivel, tipo, ubicacion, dias)
JOIN redes_hidraulicas r ON r.nombre_red = v.red
JOIN colonias c ON c.nombre_colonia = v.colonia;

-- -----------------------------------------------------------------------------
-- Sensores y lecturas
-- -----------------------------------------------------------------------------
INSERT INTO modelos_sensor (marca, modelo, tipo_sensor) VALUES
    ('Siemens',        'LUT400',  'Nivel ultrasónico'),
    ('WIKA',           'A-10',    'Presión'),
    ('Endress+Hauser', 'FMU30',   'Nivel ultrasónico'),
    ('Honeywell',      'PX2',     'Presión'),
    ('Maxim',          'DS18B20', 'Temperatura');

-- Cada depósito tiene un sensor de nivel (LUT400) y uno de presión (A-10).
-- Los de presión de "Cisterna Reforma" y "Cisterna Clínica Centro" están sin conexión.
INSERT INTO sensores (id_deposito, id_modelo, fecha_instalacion, ultima_conexion, estado)
SELECT d.id_deposito, m.id_modelo, d.fecha_instalacion,
       CASE WHEN sin_senal THEN a.t - INTERVAL '190 minutes' ELSE a.t - INTERVAL '1 minute' END,
       CASE WHEN sin_senal THEN 'sin conexión' ELSE 'en línea' END
FROM depositos d
CROSS JOIN semilla_ahora a
JOIN modelos_sensor m ON m.modelo IN ('LUT400', 'A-10')
CROSS JOIN LATERAL (
    SELECT m.modelo = 'A-10' AND d.nombre_deposito IN ('Cisterna Reforma', 'Cisterna Clínica Centro') AS sin_senal
) s
ORDER BY d.id_deposito, m.modelo DESC;

-- Una lectura por hora en las últimas 24 h de cada sensor de nivel. La más reciente
-- (hace 1 min) coincide con depositos.nivel_actual_litros. Los depósitos bajo el 20 %
-- muestran una caída brusca hace 8 h.
INSERT INTO lecturas_sensor (id_sensor, fecha_hora, nivel_agua_litros, temperatura, observaciones)
SELECT s.id_sensor,
       CASE WHEN h = 0 THEN a.t - INTERVAL '1 minute' ELSE a.t - make_interval(hours => h) END,
       CASE WHEN h = 0 THEN d.nivel_actual_litros
            ELSE ROUND(d.capacidad_litros * LEAST(98, GREATEST(2,
                     CASE WHEN p.actual < 20
                          THEN LEAST(95, p.actual + CASE WHEN h >= 8 THEN 30 ELSE 0 END + h * 0.9)
                          ELSE p.actual + SIN((h + d.id_deposito) / 3.0) * 4 + h * 0.15
                     END)) / 100)
       END,
       ROUND((21.5 - COS(h / 4.0) * 1.5)::numeric, 1),
       NULL
FROM sensores s
JOIN modelos_sensor m ON m.id_modelo = s.id_modelo AND m.modelo = 'LUT400'
JOIN depositos d ON d.id_deposito = s.id_deposito
CROSS JOIN semilla_ahora a
CROSS JOIN LATERAL (SELECT 100.0 * d.nivel_actual_litros / d.capacidad_litros AS actual) p
CROSS JOIN generate_series(24, 0, -1) AS h;

-- -----------------------------------------------------------------------------
-- Personal y ciudadanos (sin contraseña: ver el encabezado)
-- -----------------------------------------------------------------------------
INSERT INTO especialidades (especialidad) VALUES
    ('Reparación de tuberías'), ('Fugas y tuberías'), ('Tuberías'), ('Calibración de sensores'),
    ('Telemetría IoT'), ('Sensores IoT'), ('Operación de válvulas'), ('Válvulas'),
    ('Presión y bombeo'), ('Diagnóstico hidráulico'), ('Calidad del agua');

INSERT INTO usuarios (id_rol, nombre, apellido_paterno, apellido_materno, correo, contrasena_hash, telefono,
                      fecha_registro, estado)
SELECT r.id_rol, v.nombre, v.paterno, v.materno, v.correo, NULL, v.telefono,
       a.t - make_interval(days => v.dias), 'activo'
FROM (VALUES
    ('tecnico',   'Mario',  'Cortés',    'Ibarra',  'mario.cortes@municipio.gob.mx',   '777 310 4602', 380),
    ('tecnico',   'Ana',    'Valdés',    'Romero',  'ana.valdes@municipio.gob.mx',     '777 310 4603', 360),
    ('tecnico',   'Jorge',  'Ríos',      'Herrera', 'jorge.rios@municipio.gob.mx',     '777 310 4604', 355),
    ('tecnico',   'Sofía',  'Lara',      'Núñez',   'sofia.lara@municipio.gob.mx',     '777 310 4605', 300),
    ('tecnico',   'Iván',   'Castillo',  'Lara',    'ivan.castillo@municipio.gob.mx',  '777 310 4606', 280),
    ('tecnico',   'Sofía',  'Navarro',   'Cruz',    'sofia.navarro@municipio.gob.mx',  '777 310 4607', 240),
    ('tecnico',   'Andrés', 'Vega',      'Rojas',   'andres.vega@municipio.gob.mx',    '777 310 4608', 200),
    ('tecnico',   'Paola',  'Ríos',      'Aguilar', 'paola.rios@municipio.gob.mx',     '777 310 4609', 150),
    ('tecnico',   'Luis',   'Pérez',     'Ochoa',   'luis.perez@municipio.gob.mx',     '777 310 4610',  90),
    ('ciudadano', 'Carmen', 'López',     'Durán',   'carmen.lopez@example.com',        '777 455 1201', 120),
    ('ciudadano', 'Miguel', 'Hernández', 'Sosa',    'miguel.hernandez@example.com',    '777 455 1202',  95),
    ('ciudadano', 'Rosa',   'Jiménez',   'Mora',    'rosa.jimenez@example.com',        '777 455 1203',  60),
    ('ciudadano', 'Tomás',  'García',    'Peña',    'tomas.garcia@example.com',        '777 455 1204',  30)
) AS v (rol, nombre, paterno, materno, correo, telefono, dias)
JOIN roles r ON r.nombre_rol = v.rol
CROSS JOIN semilla_ahora a;

INSERT INTO tecnicos (id_usuario, id_especialidad, fecha_contratacion, disponibilidad)
SELECT u.id_usuario, e.id_especialidad, (SELECT t::date FROM semilla_ahora) - v.dias, v.disponibilidad
FROM (VALUES
    ('mario.cortes@municipio.gob.mx',  'Reparación de tuberías', 380, 'En servicio'),
    ('ana.valdes@municipio.gob.mx',    'Calibración de sensores', 360, 'En servicio'),
    ('jorge.rios@municipio.gob.mx',    'Operación de válvulas',   355, 'Disponible'),
    ('sofia.lara@municipio.gob.mx',    'Diagnóstico hidráulico',  300, 'Fuera de turno'),
    ('ivan.castillo@municipio.gob.mx', 'Telemetría IoT',          280, 'En servicio'),
    ('sofia.navarro@municipio.gob.mx', 'Presión y bombeo',        240, 'En servicio'),
    ('andres.vega@municipio.gob.mx',   'Fugas y tuberías',        200, 'En servicio'),
    ('paola.rios@municipio.gob.mx',    'Calidad del agua',        150, 'En servicio'),
    ('luis.perez@municipio.gob.mx',    'Reparación de tuberías',   90, 'Disponible')
) AS v (correo, especialidad, dias, disponibilidad)
JOIN usuarios u ON u.correo = v.correo
JOIN especialidades e ON e.especialidad = v.especialidad;

INSERT INTO ciudadanos (id_usuario)
SELECT u.id_usuario
FROM usuarios u
JOIN roles r ON r.id_rol = u.id_rol AND r.nombre_rol = 'ciudadano'
WHERE u.correo LIKE '%@example.com'
ORDER BY u.id_usuario;

INSERT INTO viviendas (id_colonia, id_ciudadano, calle, numero_exterior, numero_interior, referencia,
                       numero_habitantes, tipo_vivienda)
SELECT c.id_colonia, ci.id_ciudadano, v.calle, v.ext, v.interior, v.referencia, v.habitantes, v.tipo
FROM (VALUES
    ('Los Fuertes',     'carmen.lopez@example.com',     'Av. Reforma',   '184', NULL, 'Frente al parque',       4, 'Casa'),
    ('San Baltazar',    'miguel.hernandez@example.com', 'Calle Fresno',  '22',  NULL, 'Portón verde',           5, 'Casa'),
    ('La Paz',          'rosa.jimenez@example.com',     'Priv. Norte',   '8',   'B',  'Al fondo de la privada', 3, 'Departamento'),
    ('Centro',          'tomas.garcia@example.com',     'Calle Hidalgo', '45',  NULL, 'Junto al mercado',       6, 'Casa'),
    ('Lomas del Valle', 'miguel.hernandez@example.com', 'Calle Encino',  '17',  NULL, 'Esquina con Roble',      4, 'Casa')
) AS v (colonia, correo, calle, ext, interior, referencia, habitantes, tipo)
JOIN colonias c ON c.nombre_colonia = v.colonia
JOIN usuarios u ON u.correo = v.correo
JOIN ciudadanos ci ON ci.id_usuario = u.id_usuario;

-- -----------------------------------------------------------------------------
-- Abastecimientos (los registra el primer administrador de la base)
-- -----------------------------------------------------------------------------
INSERT INTO abastecimientos (id_deposito, id_fuente, id_usuario_responsable, fecha_hora, litros_recibidos, observaciones)
SELECT d.id_deposito, f.id_fuente,
       (SELECT MIN(u.id_usuario) FROM usuarios u JOIN roles r ON r.id_rol = u.id_rol WHERE r.nombre_rol = 'administrador'),
       (a.t::date - v.dias) + v.hora::time, v.litros, NULL
FROM (VALUES
    ('Tanque Centro',         'Manantial Chapultepec',     7, '06:00', 1750000),
    ('Tanque Los Fuertes',    'Pozo Profundo Norte',       6, '06:00', 1751500),
    ('Cisterna San Baltazar', 'Manantial Chapultepec',     5, '06:00', 1730000),
    ('Depósito La Paz',       'Pozo Profundo Norte',       4, '06:00', 1780000),
    ('Cisterna Reforma',      'Planta Potabilizadora Sur', 3, '06:00', 1745000),
    ('Tanque Centro',         'Manantial Chapultepec',     2, '06:00', 1760000),
    ('Tanque Los Fuertes',    'Pozo Profundo Norte',       1, '05:30',  900000),
    ('Cisterna San Baltazar', 'Manantial Chapultepec',     1, '07:00',  810000),
    ('Tanque Los Fuertes',    'Pozo Profundo Norte',       0, '00:30',  700000),
    ('Cisterna San Baltazar', 'Manantial Chapultepec',     0, '00:45',  620000),
    ('Cisterna Reforma',      'Planta Potabilizadora Sur', 0, '01:00',  500000)
) AS v (deposito, fuente, dias, hora, litros)
JOIN depositos d ON d.nombre_deposito = v.deposito
JOIN fuentes_abastecimiento f ON f.nombre_fuente = v.fuente
CROSS JOIN semilla_ahora a;

-- -----------------------------------------------------------------------------
-- Reportes, asignaciones y evidencias
-- -----------------------------------------------------------------------------
INSERT INTO categorias_problema (nombre_categoria, descripcion, nivel_gravedad, estado) VALUES
    ('Tubería rota',  'Ruptura de tubería con pérdida de agua',    'Crítica', 'activa'),
    ('Fuga en calle', 'Fuga visible en vía pública',               'Alta',    'activa'),
    ('Baja presión',  'El agua llega con poca presión',            'Media',   'activa'),
    ('Falta de agua', 'No llega agua en el horario de tandeo',     'Alta',    'activa'),
    ('Contaminación', 'Agua turbia, con olor, sabor o sedimento', 'Media',   'activa');

-- La hora de cada reporte es única: las asignaciones y evidencias lo buscan por ella.
INSERT INTO reportes (id_vivienda, id_categoria, id_tuberia, titulo, descripcion, fecha_reporte, hora_reporte,
                      ubicacion, nivel_prioridad, estado)
SELECT vi.id_vivienda, cp.id_categoria, tu.id_tuberia, v.titulo, v.descripcion,
       (SELECT t::date FROM semilla_ahora) - v.dias, v.hora::time,
       v.calle || ' ' || v.numero, v.prioridad, v.estado
FROM (VALUES
    ('Av. Reforma',   '184', 'Fuga en calle', 'TB-LF-014', 'Fuga en banqueta',                   'Fuga constante frente al domicilio.',                                                    50, '08:40', 'Alta',    'Cerrado'),
    ('Calle Fresno',  '22',  'Baja presión',  NULL,        'Poca presión en la mañana',          'El agua apenas sube al tinaco.',                                                         40, '08:10', 'Media',   'Cerrado'),
    ('Priv. Norte',   '8',   'Falta de agua', NULL,        'Sin agua desde ayer',                'No llegó el agua en el horario.',                                                        35, '07:55', 'Alta',    'Cerrado'),
    ('Calle Hidalgo', '45',  'Contaminación', NULL,        'Agua turbia',                        'Sale agua color café.',                                                                  20, '08:20', 'Media',   'Cerrado'),
    ('Calle Encino',  '17',  'Fuga en calle', NULL,        'Fuga en esquina',                    'Charco permanente en la esquina.',                                                       12, '08:35', 'Alta',    'Cerrado'),
    ('Av. Reforma',   '184', 'Baja presión',  NULL,        'Baja presión',                       'Presión baja toda la tarde.',                                                             8, '08:05', 'Media',   'Cerrado'),
    ('Av. Reforma',   '184', 'Contaminación', NULL,        'Olor en el agua',                    'El agua tiene olor a cloro fuerte.',                                                      6, '13:00', 'Baja',    'Sin asignar'),
    ('Calle Hidalgo', '45',  'Baja presión',  NULL,        'Presión irregular',                  'La presión sube y baja.',                                                                 5, '17:15', 'Baja',    'Sin asignar'),
    ('Calle Encino',  '17',  'Contaminación', NULL,        'Sedimento en el agua',               'Aparece arena en el filtro.',                                                             4, '08:50', 'Baja',    'En proceso'),
    ('Priv. Norte',   '8',   'Baja presión',  'TB-LP-008', 'Baja presión en privada',            'Toda la privada tiene poca presión.',                                                     4, '10:30', 'Media',   'Diagnóstico'),
    ('Calle Fresno',  '22',  'Contaminación', NULL,        'Agua blanquecina',                   'El agua sale con burbujas.',                                                              3, '11:05', 'Baja',    'En proceso'),
    ('Av. Reforma',   '184', 'Baja presión',  'TB-LF-014', 'Presión baja en la tarde',           'Después de las 16:00 casi no hay presión.',                                               3, '16:40', 'Media',   'En proceso'),
    ('Calle Hidalgo', '45',  'Contaminación', NULL,        'Sabor metálico',                     'El agua tiene sabor metálico.',                                                           2, '09:10', 'Baja',    'Diagnóstico'),
    ('Calle Hidalgo', '45',  'Falta de agua', NULL,        'Falta de agua',                      'No llegó el agua en el horario de tandeo.',                                               1, '15:31', 'Media',   'Programado'),
    ('Priv. Norte',   '8',   'Baja presión',  'TB-LP-008', 'Baja presión',                       'La presión bajó desde la mañana.',                                                        1, '18:05', 'Media',   'Diagnóstico'),
    ('Calle Fresno',  '22',  'Fuga en calle', 'TB-SB-022', 'Fuga en calle',                      'Fuga que corre por toda la calle.',                                                       0, '08:16', 'Alta',    'En proceso'),
    ('Av. Reforma',   '184', 'Tubería rota',  'TB-LF-014', 'Fuga abundante sobre vía principal', 'El agua está saliendo desde una grieta visible en el pavimento y ya cubre ambos carriles.', 0, '09:42', 'Crítica', 'Sin asignar'),
    ('Calle Hidalgo', '45',  'Contaminación', NULL,        'Agua turbia',                        'El agua salió turbia en la mañana.',                                                      0, '10:05', 'Baja',    'Sin asignar')
) AS v (calle, numero, categoria, tuberia, titulo, descripcion, dias, hora, prioridad, estado)
JOIN viviendas vi ON vi.calle = v.calle AND vi.numero_exterior = v.numero
JOIN categorias_problema cp ON cp.nombre_categoria = v.categoria
LEFT JOIN tuberias tu ON tu.codigo_tuberia = v.tuberia
ORDER BY (SELECT t::date FROM semilla_ahora) - v.dias, v.hora::time;

INSERT INTO asignaciones_tecnico (id_reporte, id_tecnico, fecha_asignacion, fecha_inicio, fecha_termino, observaciones,
                                  estado, resultado_atencion)
SELECT rp.id_reporte, te.id_tecnico,
       (a.t::date - v.dias) + v.asignada::time,
       (a.t::date - v.dias) + v.inicio::time,
       (a.t::date - v.dias) + v.termino::time,
       v.observaciones, v.estado, v.resultado
FROM (VALUES
    -- Concluidas (para el tiempo promedio de cierre)
    ('08:40', 'mario.cortes@municipio.gob.mx',  50, '09:00', '09:40', '13:40', 'Se cambió el tramo dañado.',          'Concluida',  'Fuga reparada'),
    ('08:10', 'ana.valdes@municipio.gob.mx',    40, '09:00', '09:30', '13:53', 'Se ajustó la válvula reguladora.',    'Concluida',  'Presión normalizada'),
    ('07:55', 'sofia.navarro@municipio.gob.mx', 35, '09:00', '09:50', '14:06', 'Se liberó la línea de conducción.',   'Concluida',  'Suministro restablecido'),
    ('08:20', 'sofia.lara@municipio.gob.mx',    20, '09:00', '09:20', '13:00', 'Se purgó la red.',                    'Concluida',  'Agua clara'),
    ('08:35', 'jorge.rios@municipio.gob.mx',    12, '09:00', '09:35', '13:18', 'Se selló la unión.',                  'Concluida',  'Fuga reparada'),
    ('08:05', 'ana.valdes@municipio.gob.mx',     8, '09:00', '09:25', '13:36', 'Se limpió el filtro de la toma.',     'Concluida',  'Presión normalizada'),
    -- Cuadrillas despachadas hoy
    ('08:50', 'paola.rios@municipio.gob.mx',     0, '07:10', NULL,    NULL,    NULL,                                  'En camino',  NULL),
    ('10:30', 'sofia.navarro@municipio.gob.mx',  0, '07:20', '07:55', NULL,    'Medición de presión en curso.',       'En sitio',   NULL),
    ('11:05', 'andres.vega@municipio.gob.mx',    0, '07:25', '08:00', NULL,    NULL,                                  'En sitio',   NULL),
    ('16:40', 'andres.vega@municipio.gob.mx',    0, '07:30', '08:05', NULL,    NULL,                                  'En sitio',   NULL),
    ('09:10', 'ivan.castillo@municipio.gob.mx',  0, '07:40', '08:10', NULL,    'Toma de muestra.',                    'En sitio',   NULL),
    ('15:31', 'jorge.rios@municipio.gob.mx',     1, '16:00', NULL,    NULL,    'Visita programada para revisar la válvula de la red sur.', 'Programada', NULL),
    ('18:05', 'mario.cortes@municipio.gob.mx',   0, '08:20', '08:45', NULL,    'Revisión de válvula.',                'En sitio',   NULL),
    ('08:16', 'ana.valdes@municipio.gob.mx',     0, '08:25', '08:50', NULL,    'Excavación para localizar la fuga.',  'En sitio',   NULL)
) AS v (hora_reporte, correo, dias, asignada, inicio, termino, observaciones, estado, resultado)
JOIN reportes rp ON rp.hora_reporte = v.hora_reporte::time
JOIN usuarios u ON u.correo = v.correo
JOIN tecnicos te ON te.id_usuario = u.id_usuario
CROSS JOIN semilla_ahora a;

-- Imágenes de ejemplo pequeñas (SVG en data-URI) para que quepan en url_fotografia.
INSERT INTO evidencias_reporte (id_reporte, url_fotografia, descripcion, fecha_carga)
SELECT rp.id_reporte,
       'data:image/svg+xml;charset=utf-8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 width=%22480%22 height=%22320%22%3E%3Crect width=%22480%22 height=%22320%22 fill=%22%23' || v.color || '%22/%3E%3C/svg%3E',
       v.descripcion,
       a.t::date + v.carga::time
FROM (VALUES
    ('09:42', 'bae6fd', 'Grieta por donde sale el agua.',     '09:43'),
    ('09:42', '7dd3fc', 'El agua ya cubre los dos carriles.', '09:44'),
    ('08:16', 'a7f3d0', 'Fuga visible frente al número 22.',  '08:17')
) AS v (hora_reporte, color, descripcion, carga)
JOIN reportes rp ON rp.hora_reporte = v.hora_reporte::time
CROSS JOIN semilla_ahora a;

-- -----------------------------------------------------------------------------
-- Notificaciones de la campana
-- -----------------------------------------------------------------------------
INSERT INTO notificaciones (id_sensor, id_reporte, tipo_alerta, mensaje, fecha_hora, leida, estado)
SELECT v.id_sensor, v.id_reporte, v.tipo, v.mensaje, v.fecha_hora, v.leida, 'activa'
FROM semilla_ahora a
CROSS JOIN LATERAL (VALUES
    (NULL::integer,
     (SELECT id_reporte FROM reportes WHERE hora_reporte = '09:42'),
     'Nuevo reporte', 'Reporte de prioridad crítica en Los Fuertes.', a.t::date + TIME '09:43', TRUE),
    ((SELECT s.id_sensor FROM sensores s JOIN depositos d ON d.id_deposito = s.id_deposito
      JOIN modelos_sensor m ON m.id_modelo = s.id_modelo
      WHERE d.nombre_deposito = 'Depósito Norte' AND m.modelo = 'LUT400'),
     NULL::integer,
     'Descenso repentino', 'Depósito Norte · posible fuga mayor', a.t - INTERVAL '4 minutes', FALSE),
    ((SELECT s.id_sensor FROM sensores s JOIN depositos d ON d.id_deposito = s.id_deposito
      JOIN modelos_sensor m ON m.id_modelo = s.id_modelo
      WHERE d.nombre_deposito = 'Cisterna Reforma' AND m.modelo = 'A-10'),
     NULL::integer,
     'Sensor sin señal', 'Cisterna Reforma · revisar enlace', a.t - INTERVAL '18 minutes', FALSE)
) AS v (id_sensor, id_reporte, tipo, mensaje, fecha_hora, leida);

COMMIT;
