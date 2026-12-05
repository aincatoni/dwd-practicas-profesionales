-- Script de preparacion de base de datos MySQL para Sistema de Practicas Profesionales
CREATE DATABASE IF NOT EXISTS practicas_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE practicas_db;

-- Consultas utiles de verificacion post-arranque:
-- SHOW TABLES;
-- SELECT id, rut, nombre_completo, username, rol FROM personas;
-- SELECT * FROM estudiantes;
-- SELECT * FROM profesores_supervisores;
-- SELECT * FROM empresas;
-- SELECT * FROM jefes_directos;
-- SELECT * FROM practicas_profesionales;
-- SELECT id, accion, entidad, entidad_id, usuario_responsable, rol_responsable, fecha_hora FROM auditoria_eventos ORDER BY fecha_hora DESC;
