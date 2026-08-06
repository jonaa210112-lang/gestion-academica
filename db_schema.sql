-- =====================================================
-- SCRIPT COMPLETO - SISTEMA DE GESTION ACADEMICA
-- Basado en los requerimientos del proyecto:
-- Java + Swing + JDBC + CRUD + Roles + Herencia
-- =====================================================

DROP DATABASE IF EXISTS gestion_academica;
CREATE DATABASE gestion_academica CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_academica;

-- =====================================================
-- TABLA BASE: usuarios
-- Se usa para login y control de acceso por roles
-- =====================================================
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cedula VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(15),
    direccion VARCHAR(200),
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(100) NOT NULL,
    rol ENUM('ADMIN', 'ESTUDIANTE', 'PROFESOR') NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (CHAR_LENGTH(usuario) >= 3),
    CHECK (CHAR_LENGTH(contrasena) >= 1)
);

-- =====================================================
-- TABLA: estudiantes
-- =====================================================
CREATE TABLE estudiantes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cedula VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(15),
    direccion VARCHAR(200),
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(100) NOT NULL,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    carrera VARCHAR(100) NOT NULL,
    semestre INT DEFAULT 1,
    promedio DECIMAL(4,2) DEFAULT 0.00,
    fecha_ingreso DATE NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (semestre BETWEEN 1 AND 8),
    CHECK (promedio BETWEEN 0.00 AND 10.00)
);

-- =====================================================
-- TABLA: profesores
-- =====================================================
CREATE TABLE profesores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cedula VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(15),
    direccion VARCHAR(200),
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(100) NOT NULL,
    numero_empleado VARCHAR(20) NOT NULL UNIQUE,
    departamento VARCHAR(100) NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    titulo VARCHAR(50) NOT NULL,
    salario DECIMAL(10,2) NOT NULL,
    hora_consulta VARCHAR(50),
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (salario > 0)
);

-- =====================================================
-- TABLA: cursos
-- =====================================================
CREATE TABLE cursos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    creditos INT NOT NULL,
    horas INT NOT NULL,
    id_profesor INT NOT NULL,
    nombre_profesor VARCHAR(200),
    capacidad INT NOT NULL,
    estudiantes_matriculados INT DEFAULT 0,
    estado ENUM('ACTIVO', 'INACTIVO') DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (creditos > 0),
    CHECK (horas > 0),
    CHECK (capacidad > 0),
    CHECK (estudiantes_matriculados >= 0 AND estudiantes_matriculados <= capacidad),
    CONSTRAINT fk_cursos_profesor
        FOREIGN KEY (id_profesor) REFERENCES profesores(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- =====================================================
-- TABLA: matriculas
-- =====================================================
CREATE TABLE matriculas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_estudiante INT NOT NULL,
    nombre_estudiante VARCHAR(200),
    id_curso INT NOT NULL,
    nombre_curso VARCHAR(100),
    fecha_matricula DATE NOT NULL,
    estado ENUM('ACTIVA', 'RETIRADA', 'COMPLETADA') DEFAULT 'ACTIVA',
    nota_final DECIMAL(4,2) DEFAULT 0.00,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (nota_final BETWEEN 0.00 AND 10.00),
    CONSTRAINT uk_matricula UNIQUE (id_estudiante, id_curso),
    CONSTRAINT fk_matricula_estudiante
        FOREIGN KEY (id_estudiante) REFERENCES estudiantes(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_matricula_curso
        FOREIGN KEY (id_curso) REFERENCES cursos(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- =====================================================
-- TABLA: calificaciones
-- =====================================================
CREATE TABLE calificaciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_matricula INT NOT NULL,
    id_estudiante INT NOT NULL,
    nombre_estudiante VARCHAR(200),
    id_curso INT NOT NULL,
    nombre_curso VARCHAR(100),
    parcial1 DECIMAL(4,2) DEFAULT 0.00,
    parcial2 DECIMAL(4,2) DEFAULT 0.00,
    parcial3 DECIMAL(4,2) DEFAULT 0.00,
    trabajos DECIMAL(4,2) DEFAULT 0.00,
    participacion DECIMAL(4,2) DEFAULT 0.00,
    examen_final DECIMAL(4,2) DEFAULT 0.00,
    nota_final DECIMAL(4,2) DEFAULT 0.00,
    estado ENUM('ACTIVA', 'ANULADA') DEFAULT 'ACTIVA',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (parcial1 BETWEEN 0.00 AND 10.00),
    CHECK (parcial2 BETWEEN 0.00 AND 10.00),
    CHECK (parcial3 BETWEEN 0.00 AND 10.00),
    CHECK (trabajos BETWEEN 0.00 AND 10.00),
    CHECK (participacion BETWEEN 0.00 AND 10.00),
    CHECK (examen_final BETWEEN 0.00 AND 10.00),
    CHECK (nota_final BETWEEN 0.00 AND 10.00),
    CONSTRAINT uk_calificacion_matricula UNIQUE (id_matricula),
    CONSTRAINT fk_calif_matricula
        FOREIGN KEY (id_matricula) REFERENCES matriculas(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_calif_estudiante
        FOREIGN KEY (id_estudiante) REFERENCES estudiantes(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_calif_curso
        FOREIGN KEY (id_curso) REFERENCES cursos(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- =====================================================
-- DATOS DE LOGIN Y USUARIOS BASE
-- IMPORTANTE: el login consulta la tabla usuarios
-- Por eso profesores y estudiantes también se insertan aquí
-- =====================================================
INSERT INTO usuarios (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, rol, activo) VALUES
('1001001001', 'Carlos', 'Administrador', 'admin@universidad.edu', '3001234567', 'Calle Rectoria #100', 'admin', 'admin123', 'ADMIN', TRUE),
('9999999999', 'Jonathan', 'Admin', 'jonathan@universidad.edu', '3009999999', 'Calle Principal #1', 'jonathan', '1234', 'ADMIN', TRUE),
('1001001002', 'Juan', 'Coordinador', 'coord@universidad.edu', '3002234567', 'Oficina Coordinacion', 'jcoord', 'coord123', 'ADMIN', TRUE),
('1001001003', 'Maria', 'Secretaria', 'secre@universidad.edu', '3003234567', 'Secretaria Central', 'msecre', 'secre123', 'ADMIN', TRUE),
('4444444444', 'Dr. Carlos', 'Rodriguez', 'carlos.rodriguez@university.edu', '3004444444', 'Calle Universitaria #40', 'crodriguez', 'prof123', 'PROFESOR', TRUE),
('5555555555', 'Ing. Ana', 'Fernandez', 'ana.fernandez@university.edu', '3005555555', 'Calle Academica #50', 'afernandez', 'prof123', 'PROFESOR', TRUE),
('6666666666', 'Lic. David', 'Garcia', 'david.garcia@university.edu', '3006666666', 'Calle Tecnica #30', 'dgarcia', 'prof123', 'PROFESOR', TRUE),
('7777777777', 'Ing. Patricia', 'Lopez', 'patricia.lopez@university.edu', '3007777777', 'Calle Administrativa #60', 'plopez', 'prof123', 'PROFESOR', TRUE),
('1111111111', 'Juan', 'Garcia', 'juan.garcia@student.edu', '3001111111', 'Calle Principal #10', 'jgarcia', 'pass123', 'ESTUDIANTE', TRUE),
('2222222222', 'Maria', 'Lopez', 'maria.lopez@student.edu', '3002222222', 'Calle Secundaria #20', 'mlopez', 'pass123', 'ESTUDIANTE', TRUE),
('3333333333', 'Carlos', 'Martinez', 'carlos.martinez@student.edu', '3003333333', 'Calle Terciaria #30', 'cmartinez', 'pass123', 'ESTUDIANTE', TRUE),
('4444444441', 'Ana', 'Gonzalez', 'ana.gonzalez@student.edu', '3004444441', 'Calle Cuarta #40', 'agonzalez', 'pass123', 'ESTUDIANTE', TRUE),
('5555555541', 'Pedro', 'Sanchez', 'pedro.sanchez@student.edu', '3005555541', 'Calle Quinta #50', 'psalchez', 'pass123', 'ESTUDIANTE', TRUE),
('6666666641', 'Lucia', 'Ramirez', 'lucia.ramirez@student.edu', '3006666641', 'Calle Sexta #60', 'lramirez', 'pass123', 'ESTUDIANTE', TRUE),
('7777777741', 'Roberto', 'Flores', 'roberto.flores@student.edu', '3007777741', 'Calle Septima #70', 'rflores', 'pass123', 'ESTUDIANTE', TRUE),
('8888888841', 'Camila', 'Mora', 'camila.mora@student.edu', '3008888841', 'Calle Octava #80', 'cmora', 'pass123', 'ESTUDIANTE', TRUE);

-- =====================================================
-- PROFESORES
-- =====================================================
INSERT INTO profesores (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, numero_empleado, departamento, especialidad, titulo, salario, hora_consulta, activo) VALUES
('4444444444', 'Dr. Carlos', 'Rodriguez', 'carlos.rodriguez@university.edu', '3004444444', 'Calle Universitaria #40', 'crodriguez', 'prof123', 'PROF001', 'Sistemas', 'Programacion', 'PhD', 5000000, 'Lunes 10:00-11:00', TRUE),
('5555555555', 'Ing. Ana', 'Fernandez', 'ana.fernandez@university.edu', '3005555555', 'Calle Academica #50', 'afernandez', 'prof123', 'PROF002', 'Administracion', 'Gerencia', 'Maestria', 4500000, 'Miercoles 14:00-15:00', TRUE),
('6666666666', 'Lic. David', 'Garcia', 'david.garcia@university.edu', '3006666666', 'Calle Tecnica #30', 'dgarcia', 'prof123', 'PROF003', 'Sistemas', 'Bases de Datos', 'Maestria', 4200000, 'Jueves 09:00-10:00', TRUE),
('7777777777', 'Ing. Patricia', 'Lopez', 'patricia.lopez@university.edu', '3007777777', 'Calle Administrativa #60', 'plopez', 'prof123', 'PROF004', 'Administracion', 'Marketing', 'Licenciatura', 3800000, 'Viernes 15:00-16:00', TRUE);

-- =====================================================
-- ESTUDIANTES
-- =====================================================
INSERT INTO estudiantes (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, matricula, carrera, semestre, promedio, fecha_ingreso, activo) VALUES
('1111111111', 'Juan', 'Garcia', 'juan.garcia@student.edu', '3001111111', 'Calle Principal #10', 'jgarcia', 'pass123', 'EST001', 'Ingenieria de Sistemas', 2, 7.50, '2023-08-15', TRUE),
('2222222222', 'Maria', 'Lopez', 'maria.lopez@student.edu', '3002222222', 'Calle Secundaria #20', 'mlopez', 'pass123', 'EST002', 'Ingenieria de Sistemas', 2, 8.20, '2023-08-15', TRUE),
('3333333333', 'Carlos', 'Martinez', 'carlos.martinez@student.edu', '3003333333', 'Calle Terciaria #30', 'cmartinez', 'pass123', 'EST003', 'Ingenieria de Sistemas', 2, 7.80, '2023-08-15', TRUE),
('4444444441', 'Ana', 'Gonzalez', 'ana.gonzalez@student.edu', '3004444441', 'Calle Cuarta #40', 'agonzalez', 'pass123', 'EST004', 'Ingenieria de Sistemas', 1, 0.00, '2024-08-15', TRUE),
('5555555541', 'Pedro', 'Sanchez', 'pedro.sanchez@student.edu', '3005555541', 'Calle Quinta #50', 'psalchez', 'pass123', 'EST005', 'Ingenieria de Sistemas', 1, 0.00, '2024-08-15', TRUE),
('6666666641', 'Lucia', 'Ramirez', 'lucia.ramirez@student.edu', '3006666641', 'Calle Sexta #60', 'lramirez', 'pass123', 'EST006', 'Administracion', 2, 8.00, '2023-08-15', TRUE),
('7777777741', 'Roberto', 'Flores', 'roberto.flores@student.edu', '3007777741', 'Calle Septima #70', 'rflores', 'pass123', 'EST007', 'Administracion', 2, 5.50, '2023-08-15', TRUE),
('8888888841', 'Camila', 'Mora', 'camila.mora@student.edu', '3008888841', 'Calle Octava #80', 'cmora', 'pass123', 'EST008', 'Administracion', 1, 0.00, '2024-08-15', TRUE);

-- =====================================================
-- CURSOS
-- =====================================================
INSERT INTO cursos (codigo, nombre, descripcion, creditos, horas, id_profesor, nombre_profesor, capacidad, estudiantes_matriculados, estado) VALUES
('SIS101', 'Programacion I', 'Fundamentos de programacion en Java', 4, 64, 1, 'Dr. Carlos Rodriguez', 30, 0, 'ACTIVO'),
('SIS102', 'Programacion II', 'Programacion orientada a objetos', 4, 64, 1, 'Dr. Carlos Rodriguez', 30, 0, 'ACTIVO'),
('ADM101', 'Introduccion a la Administracion', 'Conceptos basicos de administracion empresarial', 3, 48, 2, 'Ing. Ana Fernandez', 35, 0, 'ACTIVO'),
('ADM102', 'Gestion Empresarial', 'Administracion moderna de empresas', 3, 48, 2, 'Ing. Ana Fernandez', 35, 0, 'ACTIVO'),
('SIS201', 'Bases de Datos I', 'Diseno y administracion de bases de datos relacionales', 4, 64, 3, 'Lic. David Garcia', 25, 0, 'ACTIVO'),
('SIS202', 'Bases de Datos II', 'Bases de datos avanzadas y SQL', 4, 64, 3, 'Lic. David Garcia', 25, 0, 'ACTIVO'),
('ADM201', 'Marketing I', 'Fundamentos del marketing digital', 3, 48, 4, 'Ing. Patricia Lopez', 40, 0, 'ACTIVO'),
('ADM202', 'Marketing II', 'Estrategias avanzadas de marketing', 3, 48, 4, 'Ing. Patricia Lopez', 40, 0, 'ACTIVO');

-- =====================================================
-- MATRICULAS
-- =====================================================
INSERT INTO matriculas (id_estudiante, nombre_estudiante, id_curso, nombre_curso, fecha_matricula, estado, nota_final) VALUES
(1, 'Juan Garcia', 1, 'Programacion I', '2024-01-15', 'COMPLETADA', 8.00),
(1, 'Juan Garcia', 2, 'Programacion II', '2024-01-15', 'ACTIVA', 0.00),
(2, 'Maria Lopez', 1, 'Programacion I', '2024-01-15', 'COMPLETADA', 8.50),
(2, 'Maria Lopez', 5, 'Bases de Datos I', '2024-01-15', 'ACTIVA', 0.00),
(3, 'Carlos Martinez', 2, 'Programacion II', '2024-01-15', 'ACTIVA', 0.00),
(3, 'Carlos Martinez', 5, 'Bases de Datos I', '2024-01-15', 'ACTIVA', 0.00),
(4, 'Ana Gonzalez', 1, 'Programacion I', '2024-08-15', 'ACTIVA', 0.00),
(5, 'Pedro Sanchez', 2, 'Programacion II', '2024-08-15', 'ACTIVA', 0.00),
(6, 'Lucia Ramirez', 3, 'Introduccion a la Administracion', '2024-01-15', 'COMPLETADA', 8.20),
(6, 'Lucia Ramirez', 4, 'Gestion Empresarial', '2024-01-15', 'ACTIVA', 0.00),
(7, 'Roberto Flores', 3, 'Introduccion a la Administracion', '2024-01-15', 'COMPLETADA', 5.80),
(7, 'Roberto Flores', 7, 'Marketing I', '2024-01-15', 'ACTIVA', 0.00),
(8, 'Camila Mora', 4, 'Gestion Empresarial', '2024-08-15', 'ACTIVA', 0.00);

-- =====================================================
-- CALIFICACIONES
-- =====================================================
INSERT INTO calificaciones (
    id_matricula, id_estudiante, nombre_estudiante, id_curso, nombre_curso,
    parcial1, parcial2, parcial3, trabajos, participacion, examen_final, nota_final, estado
) VALUES
(1, 1, 'Juan Garcia', 1, 'Programacion I', 7.50, 8.00, 7.80, 8.50, 8.00, 8.20, 8.00, 'ACTIVA'),
(3, 2, 'Maria Lopez', 1, 'Programacion I', 8.50, 8.80, 8.20, 9.00, 9.00, 8.50, 8.50, 'ACTIVA'),
(9, 6, 'Lucia Ramirez', 3, 'Introduccion a la Administracion', 8.00, 8.50, 8.00, 8.50, 8.00, 7.80, 8.20, 'ACTIVA'),
(11, 7, 'Roberto Flores', 3, 'Introduccion a la Administracion', 5.50, 5.80, 5.60, 6.00, 5.50, 5.80, 5.80, 'ACTIVA');

-- =====================================================
-- INDICES
-- =====================================================
CREATE INDEX idx_estudiante_cedula ON estudiantes(cedula);
CREATE INDEX idx_estudiante_matricula ON estudiantes(matricula);
CREATE INDEX idx_estudiante_carrera ON estudiantes(carrera);
CREATE INDEX idx_estudiante_activo ON estudiantes(activo);

CREATE INDEX idx_profesor_cedula ON profesores(cedula);
CREATE INDEX idx_profesor_numero_empleado ON profesores(numero_empleado);
CREATE INDEX idx_profesor_departamento ON profesores(departamento);
CREATE INDEX idx_profesor_activo ON profesores(activo);

CREATE INDEX idx_curso_codigo ON cursos(codigo);
CREATE INDEX idx_curso_profesor ON cursos(id_profesor);
CREATE INDEX idx_curso_estado ON cursos(estado);

CREATE INDEX idx_matricula_estudiante ON matriculas(id_estudiante);
CREATE INDEX idx_matricula_curso ON matriculas(id_curso);
CREATE INDEX idx_matricula_estado ON matriculas(estado);
CREATE INDEX idx_matricula_fecha ON matriculas(fecha_matricula);

CREATE INDEX idx_calificacion_matricula ON calificaciones(id_matricula);
CREATE INDEX idx_calificacion_estudiante ON calificaciones(id_estudiante);
CREATE INDEX idx_calificacion_curso ON calificaciones(id_curso);
CREATE INDEX idx_calificacion_estado ON calificaciones(estado);

-- =====================================================
-- VISTAS UTILES
-- =====================================================
CREATE VIEW vista_estudiantes_riesgo AS
SELECT id, matricula, nombre, apellido, carrera, semestre, promedio
FROM estudiantes
WHERE promedio < 6.0 AND activo = TRUE
ORDER BY promedio ASC;

CREATE VIEW vista_cursos_ocupacion_alta AS
SELECT id, codigo, nombre, id_profesor, nombre_profesor, capacidad,
       estudiantes_matriculados,
       ROUND((estudiantes_matriculados / capacidad) * 100, 2) AS porcentaje_ocupacion
FROM cursos
WHERE estado = 'ACTIVO' AND (estudiantes_matriculados / capacidad) > 0.8
ORDER BY porcentaje_ocupacion DESC;

CREATE VIEW vista_desempenio_profesores AS
SELECT p.id, p.numero_empleado, p.nombre, p.apellido, p.departamento,
       COUNT(DISTINCT c.id) AS total_cursos,
       COUNT(DISTINCT m.id_estudiante) AS total_estudiantes,
       ROUND(AVG(cal.nota_final), 2) AS promedio_calificaciones
FROM profesores p
LEFT JOIN cursos c ON p.id = c.id_profesor
LEFT JOIN matriculas m ON c.id = m.id_curso
LEFT JOIN calificaciones cal ON m.id = cal.id_matricula
WHERE p.activo = TRUE
GROUP BY p.id, p.numero_empleado, p.nombre, p.apellido, p.departamento;

CREATE VIEW vista_resumen_matriculas AS
SELECT estado,
       COUNT(*) AS cantidad,
       COUNT(DISTINCT id_estudiante) AS estudiantes_unicos,
       COUNT(DISTINCT id_curso) AS cursos_unicos
FROM matriculas
GROUP BY estado;

-- =====================================================
-- VERIFICACION FINAL
-- =====================================================
SELECT 'usuarios' AS tabla, COUNT(*) AS registros FROM usuarios
UNION ALL
SELECT 'estudiantes', COUNT(*) FROM estudiantes
UNION ALL
SELECT 'profesores', COUNT(*) FROM profesores
UNION ALL
SELECT 'cursos', COUNT(*) FROM cursos
UNION ALL
SELECT 'matriculas', COUNT(*) FROM matriculas
UNION ALL
SELECT 'calificaciones', COUNT(*) FROM calificaciones;

-- Login de prueba:
-- usuario: jonathan
-- contrasena: 1234
-- (tambien disponible: admin / admin123)

