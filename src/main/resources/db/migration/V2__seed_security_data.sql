INSERT INTO permisos (codigo, descripcion) VALUES
('USER_VIEW', 'Ver usuarios'),
('USER_CREATE', 'Crear usuarios'),
('USER_EDIT', 'Editar usuarios'),
('USER_DISABLE', 'Deshabilitar usuarios'),
('CMS_WEB_VIEW', 'Ver webs'),
('CMS_WEB_EDIT', 'Crear y editar webs'),
('CMS_SECTION_EDIT', 'Gestionar secciones'),
('CMS_RESOURCE_EDIT', 'Gestionar recursos');

INSERT INTO roles (nombre, descripcion) VALUES
('ADMIN', 'Rol administrador'),
('EDITOR_CMS', 'Rol editor del contenido CMS');

INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r
JOIN permisos p ON p.codigo IN (
    'USER_VIEW',
    'USER_CREATE',
    'USER_EDIT',
    'USER_DISABLE',
    'CMS_WEB_VIEW',
    'CMS_WEB_EDIT',
    'CMS_SECTION_EDIT',
    'CMS_RESOURCE_EDIT'
)
WHERE r.nombre = 'ADMIN';

INSERT INTO rol_permisos (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r
JOIN permisos p ON p.codigo IN (
    'CMS_WEB_VIEW',
    'CMS_WEB_EDIT',
    'CMS_SECTION_EDIT',
    'CMS_RESOURCE_EDIT'
)
WHERE r.nombre = 'EDITOR_CMS';

INSERT INTO usuarios (nombre, correo, password_hash, estado)
VALUES ('Administrador CMS', 'admin@cms.local', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ACTIVO');

INSERT INTO usuario_roles (usuario_id, rol_id)
SELECT u.id, r.id
FROM usuarios u
JOIN roles r ON r.nombre = 'ADMIN'
WHERE u.correo = 'admin@cms.local';
