ALTER TABLE roles ADD CONSTRAINT roles_nombre_rol_unique UNIQUE (nombre_rol);
ALTER TABLE roles ALTER COLUMN estado SET DEFAULT 'activo';

ALTER TABLE usuarios ADD CONSTRAINT usuarios_correo_unique UNIQUE (correo);
ALTER TABLE usuarios ALTER COLUMN estado SET DEFAULT 'activo';
ALTER TABLE usuarios ALTER COLUMN fecha_registro SET DEFAULT CURRENT_TIMESTAMP;

INSERT INTO roles (nombre_rol, descripcion, estado)
SELECT v.nombre_rol, v.descripcion, 'activo'
FROM (VALUES
    ('administrador', 'Gestión total del sistema y alta de empleados'),
    ('tecnico',       'Atención de reportes y mantenimiento en campo'),
    ('ciudadano',     'Levanta reportes y consulta el abastecimiento')
) AS v (nombre_rol, descripcion)
WHERE NOT EXISTS (SELECT 1 FROM roles r WHERE r.nombre_rol = v.nombre_rol);