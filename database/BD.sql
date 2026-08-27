-- ══════════════════════════════════════════════════════════════
-- SCRIPT DE DATOS DE PRUEBA — BolsaEmpleos EIF209
-- Ejecutar manualmente en MySQL Workbench
--
-- CONTRASEÑAS DE PRUEBA (texto plano → hash BCrypt cost=10):
--   Admins   : bren123 | nicky123 | yoel123 | sanchez123
--   Empresas : tech123 | cloud123 | data123 | web123 | fin123
--              segu123 | logi123  | inno123 | dbri123 | green123
--   Oferentes: carlos123 | maria123 | luis123 | ana123   | pedro123
--              sofia123  | diego123 | vale123 | andres123| camila123
-- ══════════════════════════════════════════════════════════════

USE bolsaempleo;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE puesto_caracteristica;
TRUNCATE TABLE oferente_caracteristica;
TRUNCATE TABLE puesto;
TRUNCATE TABLE caracteristica;
TRUNCATE TABLE oferente;
TRUNCATE TABLE empresa;
TRUNCATE TABLE admin;
SET FOREIGN_KEY_CHECKS = 1;

-- ══════════════════════════════════════════════════════════════
-- ADMINISTRADORES
-- ══════════════════════════════════════════════════════════════
INSERT INTO admin (identificacion, clave, nombre) VALUES
('Bren01',    '$2b$10$VwRvBIG8VU3N4UqgOUEGWeoZBW3vMvkUtOJTxO/e61AaIWb9UfC0q', 'Brenda Serrano'),
('Nicky02',   '$2b$10$jq0ZsLsZm4VKfHBLUsJmWeXc4xQQgq1kCGcMr/i6mxSb2XjoJP7tS', 'Nicole Masis'),
('Yoel03',    '$2b$10$McSKEG5vH.Jw0y1yU2eT/.OF5AweDCIiGGHWKhJ2.UYcsRdrZqMJC', 'Yoel Hernandez'),
('Sanchez04', '$2b$10$tM0NNL11r0MTrqqSUL3q8.qe6kK3yeO9T0NE/Oeane7UEhlMsUcai', 'Jose Sánchez');

-- ══════════════════════════════════════════════════════════════
-- EMPRESAS (7 aprobadas, 3 pendientes)
-- ══════════════════════════════════════════════════════════════
INSERT INTO empresa (nombre, localizacion, correo, telefono, descripcion, clave, aprobada) VALUES
('TechCorp Solutions', 'San José, Costa Rica',  'rh@techcorp.cr',        '2222-1111', 'Empresa líder en desarrollo de software empresarial.',        '$2b$10$YYNhzXc1YPSaf9pcG.81TOmeNUtHXb93.WUU1eMGTRK2NMzdM3i2S', true),
('CloudNet CR',        'Heredia, Costa Rica',   'rh@cloudnet.cr',        '2233-4455', 'Especialistas en infraestructura cloud y servicios AWS.',      '$2b$10$SzdXQ6CgsDbg9LCbU8hyA.h2CBwM9QOwykg4kJaHJncZZQu/GbF0y', true),
('DataMinds S.A.',     'San José, Costa Rica',  'contacto@dataminds.cr', '2244-5566', 'Consultoría en análisis de datos e inteligencia artificial.', '$2b$10$RQ4K7P4./m1bH28sgT0vh.ocj5fxxpfXzNeOgYnhBnBA1FUO94DPW', true),
('WebFactory CR',      'Alajuela, Costa Rica',  'jobs@webfactory.cr',    '2255-6677', 'Agencia de desarrollo web y aplicaciones móviles.',           '$2b$10$jilV0fFxb5CLxCYcbFuK.O//7gGxqd5X.y1OGahnx60Il/QEBmhvi', true),
('FinTech Latina',     'San José, Costa Rica',  'hr@fintechlat.cr',      '2266-7788', 'Soluciones financieras digitales para Latinoamérica.',        '$2b$10$Qr1BNgO6WEVupee.RcIXou9uikSumIlQayg0SKzpfK3WwbeA/gWA6', true),
('SeguriData CR',      'Cartago, Costa Rica',   'rh@seguri.cr',          '2277-8899', 'Empresa especializada en ciberseguridad corporativa.',        '$2b$10$Tb2kNRlL5WPmgtz5A//i9umMAawPwR7yzmVnQ/aVy5CbcZFS9S2zS', true),
('LogiSoft',           'Liberia, Guanacaste',   'talento@logisoft.cr',   '2288-9900', 'Software de logística y cadena de suministro.',               '$2b$10$6OEN.IiJNpTcwEdHfYu.vu9ZnqKMDok.AOb53MzVZOektQMcimZ7C', true),
('InnovaStartup',      'San José, Costa Rica',  'hr@innova.cr',          '8811-2233', 'Startup de innovación tecnológica en etapa de crecimiento.',  '$2b$10$NcoveBHoQSIP0vKluHZyrePHMiwy2O8ZnXCpfry1fS3W9GCFycm7.', false),
('DigitalBridge S.A.', 'Heredia, Costa Rica',   'jobs@dbridge.cr',       '8822-3344', 'Consultoría en transformación digital para PYMES.',           '$2b$10$T57rPWHEEpTWIREGLmIqr.eYUNTQR8iUB9CcRb4JhV8FIPYkmxSG6', false),
('GreenCode CR',       'San José, Costa Rica',  'rh@greencode.cr',       '8833-4455', 'Desarrollo de software sostenible y open source.',            '$2b$10$nlOQTecyu4kUazoWMHF6Se/SNui9ZukjX3VQm/8/SjTEdrOi0cfYm', false);

-- ══════════════════════════════════════════════════════════════
-- OFERENTES (7 aprobados, 3 pendientes)
-- ══════════════════════════════════════════════════════════════
INSERT INTO oferente (identificacion, nombre, primer_apellido, nacionalidad, telefono, correo, lugar_residencia, clave, curriculum_pdf, aprobado) VALUES
('101110001', 'Carlos',  'Jiménez',  'Costarricense', '8801-1111', 'carlos.jimenez@gmail.com', 'San José',  '$2b$10$lc6xdrxJsaYebC.OY2VuUuF/G.UIeoXes.W7dP0G3YFEsVtnL8yVO', NULL, true),
('101110002', 'María',   'González', 'Costarricense', '8802-2222', 'maria.gonzalez@gmail.com', 'Heredia',   '$2b$10$HwjctQ0RXhhU7BoTiQvktuKTxGkVgdpcdGlvOXHpXoxMhgKqwmb7K', NULL, true),
('101110003', 'Luis',    'Mora',     'Costarricense', '8803-3333', 'luis.mora@gmail.com',      'Alajuela',  '$2b$10$yWqH9JVhH5fAQR0MKKFFsuPSnymU6O8rvoSb4Y7e8AkEtD0eJTqKO', NULL, true),
('101110004', 'Ana',     'Vargas',   'Costarricense', '8804-4444', 'ana.vargas@gmail.com',     'Cartago',   '$2b$10$1rHdarf1muJnrxeFRictr.DfTYSfKnzZffqKnOo5sq6Zat/tuM6qa', NULL, true),
('101110005', 'Pedro',   'Solís',    'Costarricense', '8805-5555', 'pedro.solis@gmail.com',    'San José',  '$2b$10$nvIzEss44Z/0H4MQFFb3VegAg7ZL3ysEe20ZIpiNTAYWdD9a3v7Oa', NULL, true),
('101110006', 'Sofía',   'Castro',   'Nicaragüense',  '8806-6666', 'sofia.castro@gmail.com',   'San José',  '$2b$10$5tTNnsKHfWl6Grg9OUsZUed1CTjsIDmTXrHGreb0NkoUHm1usix0W', NULL, true),
('101110007', 'Diego',   'Herrera',  'Costarricense', '8807-7777', 'diego.herrera@gmail.com',  'Heredia',   '$2b$10$ebx/MSsmaz.xe4P54WtNoOTlsuj/UQL9rbeOhV2op8iuwsF4sdbZO', NULL, true),
('101110008', 'Valeria', 'Rojas',    'Colombiana',    '8808-8888', 'valeria.rojas@gmail.com',  'San José',  '$2b$10$jvgbDk2t3telezCJAXoEielkSVWk/SM8Sm53RMtepT1h9tdDB1YJO', NULL, false),
('101110009', 'Andrés',  'Pérez',    'Costarricense', '8809-9999', 'andres.perez@gmail.com',   'Liberia',   '$2b$10$FDULHL8Jep6IHfqakt.6pe48QE80q2G7FMpcpbNKVBElmeMGD7bpm', NULL, false),
('101110010', 'Camila',  'Núñez',    'Mexicana',      '8810-0000', 'camila.nunez@gmail.com',   'Alajuela',  '$2b$10$kHCyOfXasAxu4zvASzIE8OUI71mZILAsqMpDnw/e8iS2Wc/o58kSy', NULL, false);

-- ══════════════════════════════════════════════════════════════
-- CARACTERÍSTICAS JERÁRQUICAS
-- ══════════════════════════════════════════════════════════════

-- Categorías raíz
INSERT INTO caracteristica (nombre, padre_id) VALUES
('Lenguajes de Programación', NULL),  -- id 1
('Tecnologías Web',           NULL),  -- id 2
('Bases de Datos',            NULL),  -- id 3
('Cloud y DevOps',            NULL),  -- id 4
('Habilidades Blandas',       NULL);  -- id 5

-- Hijos de Lenguajes de Programación (padre_id = 1)
INSERT INTO caracteristica (nombre, padre_id) VALUES
('Java',        1),  -- id 6
('Python',      1),  -- id 7
('JavaScript',  1),  -- id 8
('C#',          1),  -- id 9
('PHP',         1);  -- id 10

-- Hijos de Tecnologías Web (padre_id = 2)
INSERT INTO caracteristica (nombre, padre_id) VALUES
('HTML/CSS',    2),  -- id 11
('React',       2),  -- id 12
('Spring Boot', 2),  -- id 13
('Angular',     2),  -- id 14
('Vue.js',      2);  -- id 15

-- Hijos de Bases de Datos (padre_id = 3)
INSERT INTO caracteristica (nombre, padre_id) VALUES
('MySQL',       3),  -- id 16
('PostgreSQL',  3),  -- id 17
('MongoDB',     3),  -- id 18
('Oracle',      3),  -- id 19
('SQL Server',  3);  -- id 20

-- Hijos de Cloud y DevOps (padre_id = 4)
INSERT INTO caracteristica (nombre, padre_id) VALUES
('AWS',         4),  -- id 21
('Docker',      4),  -- id 22
('Kubernetes',  4),  -- id 23
('Azure',       4);  -- id 24

-- Hijos de Habilidades Blandas (padre_id = 5)
INSERT INTO caracteristica (nombre, padre_id) VALUES
('Trabajo en Equipo', 5),  -- id 25
('Comunicación',      5),  -- id 26
('Liderazgo',         5);  -- id 27

-- ══════════════════════════════════════════════════════════════
-- PUESTOS (2 por empresa aprobada = 14 puestos)
-- Mix de fechas distintas para que el reporte por mes tenga datos
-- ══════════════════════════════════════════════════════════════
INSERT INTO puesto (descripcion, salario, es_publico, activo, fecha_registro, empresa_id) VALUES
-- TechCorp (empresa 1)
('Desarrollador Java Backend con experiencia en Spring Boot y MySQL.',        1500000, true,  true,  '2026-01-10', 1),  -- puesto 1
('Analista de Sistemas para proyectos de transformación digital.',            1200000, false, true,  '2026-01-20', 1),  -- puesto 2
-- CloudNet CR (empresa 2)
('Ingeniero Cloud AWS para gestión de infraestructura en producción.',        1800000, true,  true,  '2026-01-15', 2),  -- puesto 3
('DevOps Engineer con manejo de Docker y Kubernetes.',                        1700000, true,  true,  '2026-02-05', 2),  -- puesto 4
-- DataMinds (empresa 3)
('Científico de Datos con Python y manejo de bases de datos NoSQL.',          1600000, true,  true,  '2026-02-10', 3),  -- puesto 5
('Desarrollador de Dashboards con Power BI y SQL Server.',                    1300000, false, true,  '2026-02-18', 3),  -- puesto 6
-- WebFactory CR (empresa 4)
('Desarrollador Frontend React con manejo de HTML/CSS avanzado.',             1100000, true,  true,  '2026-02-20', 4),  -- puesto 7
('Desarrollador Full Stack JavaScript (Node.js + Vue.js).',                   1250000, true,  true,  '2026-03-01', 4),  -- puesto 8
-- FinTech Latina (empresa 5)
('Desarrollador Java para sistema de pagos y microservicios.',                1700000, true,  true,  '2026-03-05', 5),  -- puesto 9
('Especialista en seguridad de aplicaciones web.',                            1500000, false, true,  '2026-03-08', 5),  -- puesto 10
-- SeguriData CR (empresa 6)
('Analista de Ciberseguridad con manejo de herramientas SIEM.',               1600000, true,  true,  '2026-03-10', 6),  -- puesto 11
('Pentester Junior con conocimientos de redes y Linux.',                      1100000, true,  true,  '2026-03-12', 6),  -- puesto 12
-- LogiSoft (empresa 7)
('Desarrollador C# para sistema de gestión logística.',                       1300000, true,  true,  '2026-03-15', 7),  -- puesto 13
('DBA Oracle para administración de base de datos de producción.',            1400000, false, false, '2026-03-18', 7);  -- puesto 14

-- ══════════════════════════════════════════════════════════════
-- REQUISITOS DE PUESTOS (puesto_caracteristica)
-- ══════════════════════════════════════════════════════════════
INSERT INTO puesto_caracteristica (puesto_id, caracteristica_id, nivel) VALUES
-- Puesto 1: Java Backend
(1, 6,  3),  -- Java nivel Avanzado
(1, 13, 3),  -- Spring Boot nivel Avanzado
(1, 16, 2),  -- MySQL nivel Intermedio
-- Puesto 2: Analista de Sistemas
(2, 6,  2),  -- Java nivel Intermedio
(2, 16, 2),  -- MySQL nivel Intermedio
-- Puesto 3: Cloud AWS
(3, 21, 3),  -- AWS nivel Avanzado
(3, 22, 2),  -- Docker nivel Intermedio
-- Puesto 4: DevOps
(4, 22, 3),  -- Docker nivel Avanzado
(4, 23, 2),  -- Kubernetes nivel Intermedio
(4, 21, 2),  -- AWS nivel Intermedio
-- Puesto 5: Científico de Datos
(5, 7,  3),  -- Python nivel Avanzado
(5, 18, 2),  -- MongoDB nivel Intermedio
-- Puesto 6: Dashboards
(6, 20, 2),  -- SQL Server nivel Intermedio
-- Puesto 7: Frontend React
(7, 12, 3),  -- React nivel Avanzado
(7, 11, 3),  -- HTML/CSS nivel Avanzado
-- Puesto 8: Full Stack JS
(8, 8,  3),  -- JavaScript nivel Avanzado
(8, 15, 2),  -- Vue.js nivel Intermedio
-- Puesto 9: Java Microservicios
(9, 6,  4),  -- Java nivel Experto
(9, 13, 3),  -- Spring Boot nivel Avanzado
(9, 22, 2),  -- Docker nivel Intermedio
-- Puesto 10: Seguridad Web
(10, 11, 2), -- HTML/CSS nivel Intermedio
-- Puesto 11: Analista Ciberseguridad
(11, 25, 3), -- Trabajo en Equipo nivel Avanzado
-- Puesto 12: Pentester
(12, 26, 2), -- Comunicación nivel Intermedio
-- Puesto 13: C# Logística
(13, 9,  3), -- C# nivel Avanzado
(13, 16, 2), -- MySQL nivel Intermedio
-- Puesto 14: DBA Oracle
(14, 19, 4), -- Oracle nivel Experto
(14, 17, 2); -- PostgreSQL nivel Intermedio

-- ══════════════════════════════════════════════════════════════
-- HABILIDADES DE OFERENTES (oferente_caracteristica)
-- ══════════════════════════════════════════════════════════════
INSERT INTO oferente_caracteristica (oferente_id, caracteristica_id, nivel) VALUES
-- Carlos (1): Java, Spring Boot, MySQL
(1, 6,  4),  -- Java Experto
(1, 13, 3),  -- Spring Boot Avanzado
(1, 16, 3),  -- MySQL Avanzado
-- María (2): React, HTML/CSS, JavaScript
(2, 12, 4),  -- React Experto
(2, 11, 4),  -- HTML/CSS Experto
(2, 8,  3),  -- JavaScript Avanzado
-- Luis (3): Python, MongoDB, Docker
(3, 7,  3),  -- Python Avanzado
(3, 18, 3),  -- MongoDB Avanzado
(3, 22, 2),  -- Docker Intermedio
-- Ana (4): AWS, Docker, Kubernetes
(4, 21, 3),  -- AWS Avanzado
(4, 22, 3),  -- Docker Avanzado
(4, 23, 2),  -- Kubernetes Intermedio
-- Pedro (5): JavaScript, Vue.js, MySQL
(5, 8,  3),  -- JavaScript Avanzado
(5, 15, 3),  -- Vue.js Avanzado
(5, 16, 2),  -- MySQL Intermedio
-- Sofía (6): Java, C#, SQL Server
(6, 6,  2),  -- Java Intermedio
(6, 9,  3),  -- C# Avanzado
(6, 20, 2),  -- SQL Server Intermedio
-- Diego (7): Oracle, PostgreSQL, MySQL
(7, 19, 4),  -- Oracle Experto
(7, 17, 3),  -- PostgreSQL Avanzado
(7, 16, 3);  -- MySQL Avanzado
