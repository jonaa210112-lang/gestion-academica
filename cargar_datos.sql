-- Insertar usuarios de ejemplo
USE gestion_academica;

-- Limpiar datos previos
DELETE FROM usuarios WHERE usuario IN ('admin', 'jonathan', 'crodriguez', 'afernandez', 'dgarcia', 'plopez', 'jgarcia', 'mlopez', 'cmartinez', 'agonzalez', 'psalchez', 'lramirez', 'rflores', 'cmora');

-- Insertar Admin
INSERT INTO usuarios (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, rol, activo) VALUES
('1001001001', 'Carlos', 'Administrador', 'admin@universidad.edu', '3001234567', 'Calle Rectoria #100', 'admin', 'admin123', 'ADMIN', TRUE);

-- Insertar usuario jonathan (administrador principal)
INSERT INTO usuarios (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, rol, activo) VALUES
('9999999999', 'Jonathan', 'Admin', 'jonathan@universidad.edu', '3009999999', 'Calle Principal #1', 'jonathan', '1234', 'ADMIN', TRUE);

-- Insertar Profesores en tabla usuarios (requerido para login)
INSERT INTO usuarios (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, rol, activo) VALUES
('4444444444', 'Dr. Carlos', 'Rodriguez', 'carlos.rodriguez@university.edu', '3004444444', 'Calle Universitaria #40', 'crodriguez', 'prof123', 'PROFESOR', TRUE),
('5555555555', 'Ing. Ana', 'Fernandez', 'ana.fernandez@university.edu', '3005555555', 'Calle Academica #50', 'afernandez', 'prof123', 'PROFESOR', TRUE),
('6666666666', 'Lic. David', 'Garcia', 'david.garcia@university.edu', '3006666666', 'Calle Tecnica #30', 'dgarcia', 'prof123', 'PROFESOR', TRUE),
('7777777777', 'Ing. Patricia', 'Lopez', 'patricia.lopez@university.edu', '3007777777', 'Calle Administrativa #60', 'plopez', 'prof123', 'PROFESOR', TRUE);

-- Insertar Estudiantes en tabla usuarios (requerido para login)
INSERT INTO usuarios (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, rol, activo) VALUES
('1111111111', 'Juan', 'Garcia', 'juan.garcia@student.edu', '3001111111', 'Calle Principal #10', 'jgarcia', 'pass123', 'ESTUDIANTE', TRUE),
('2222222222', 'Maria', 'Lopez', 'maria.lopez@student.edu', '3002222222', 'Calle Secundaria #20', 'mlopez', 'pass123', 'ESTUDIANTE', TRUE),
('3333333333', 'Carlos', 'Martinez', 'carlos.martinez@student.edu', '3003333333', 'Calle Terciaria #30', 'cmartinez', 'pass123', 'ESTUDIANTE', TRUE),
('4444444441', 'Ana', 'Gonzalez', 'ana.gonzalez@student.edu', '3004444441', 'Calle Cuarta #40', 'agonzalez', 'pass123', 'ESTUDIANTE', TRUE),
('5555555541', 'Pedro', 'Sanchez', 'pedro.sanchez@student.edu', '3005555541', 'Calle Quinta #50', 'psalchez', 'pass123', 'ESTUDIANTE', TRUE),
('6666666641', 'Lucia', 'Ramirez', 'lucia.ramirez@student.edu', '3006666641', 'Calle Sexta #60', 'lramirez', 'pass123', 'ESTUDIANTE', TRUE),
('7777777741', 'Roberto', 'Flores', 'roberto.flores@student.edu', '3007777741', 'Calle Septima #70', 'rflores', 'pass123', 'ESTUDIANTE', TRUE),
('8888888841', 'Camila', 'Mora', 'camila.mora@student.edu', '3008888841', 'Calle Octava #80', 'cmora', 'pass123', 'ESTUDIANTE', TRUE);

-- Insertar Profesores
INSERT INTO profesores (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, numero_empleado, departamento, especialidad, titulo, salario, hora_consulta, activo) VALUES
('4444444444', 'Dr. Carlos', 'Rodriguez', 'carlos.rodriguez@university.edu', '3004444444', 'Calle Universitaria #40', 'crodriguez', 'prof123', 'PROF001', 'Sistemas', 'Programacion', 'PhD', 5000000, 'Lunes 10:00-11:00', TRUE),
('5555555555', 'Ing. Ana', 'Fernandez', 'ana.fernandez@university.edu', '3005555555', 'Calle Academica #50', 'afernandez', 'prof123', 'PROF002', 'Administracion', 'Gerencia', 'Maestria', 4500000, 'Miercoles 14:00-15:00', TRUE),
('6666666666', 'Lic. David', 'Garcia', 'david.garcia@university.edu', '3006666666', 'Calle Tecnica #30', 'dgarcia', 'prof123', 'PROF003', 'Sistemas', 'Bases de Datos', 'Maestria', 4200000, 'Jueves 09:00-10:00', TRUE),
('7777777777', 'Ing. Patricia', 'Lopez', 'patricia.lopez@university.edu', '3007777777', 'Calle Administrativa #60', 'plopez', 'prof123', 'PROF004', 'Administracion', 'Marketing', 'Licenciatura', 3800000, 'Viernes 15:00-16:00', TRUE);

-- Insertar Estudiantes
INSERT INTO estudiantes (cedula, nombre, apellido, email, telefono, direccion, usuario, contrasena, matricula, carrera, semestre, promedio, fecha_ingreso, activo) VALUES
('1111111111', 'Juan', 'Garcia', 'juan.garcia@student.edu', '3001111111', 'Calle Principal #10', 'jgarcia', 'pass123', 'EST001', 'Ingenieria de Sistemas', 2, 7.5, '2023-08-15', TRUE),
('2222222222', 'Maria', 'Lopez', 'maria.lopez@student.edu', '3002222222', 'Calle Secundaria #20', 'mlopez', 'pass123', 'EST002', 'Ingenieria de Sistemas', 2, 8.2, '2023-08-15', TRUE),
('3333333333', 'Carlos', 'Martinez', 'carlos.martinez@student.edu', '3003333333', 'Calle Terciaria #30', 'cmartinez', 'pass123', 'EST003', 'Ingenieria de Sistemas', 2, 7.8, '2023-08-15', TRUE),
('4444444441', 'Ana', 'Gonzalez', 'ana.gonzalez@student.edu', '3004444441', 'Calle Cuarta #40', 'agonzalez', 'pass123', 'EST004', 'Ingenieria de Sistemas', 1, 0.0, '2024-08-15', TRUE),
('5555555541', 'Pedro', 'Sanchez', 'pedro.sanchez@student.edu', '3005555541', 'Calle Quinta #50', 'psalchez', 'pass123', 'EST005', 'Ingenieria de Sistemas', 1, 0.0, '2024-08-15', TRUE),
('6666666641', 'Lucia', 'Ramirez', 'lucia.ramirez@student.edu', '3006666641', 'Calle Sexta #60', 'lramirez', 'pass123', 'EST006', 'Administracion', 2, 8.0, '2023-08-15', TRUE),
('7777777741', 'Roberto', 'Flores', 'roberto.flores@student.edu', '3007777741', 'Calle Septima #70', 'rflores', 'pass123', 'EST007', 'Administracion', 2, 5.5, '2023-08-15', TRUE),
('8888888841', 'Camila', 'Mora', 'camila.mora@student.edu', '3008888841', 'Calle Octava #80', 'cmora', 'pass123', 'EST008', 'Administracion', 1, 0.0, '2024-08-15', TRUE);

SELECT 'Datos cargados correctamente' as Resultado;

