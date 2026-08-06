# Sistema de Gestion Academica Universitaria

Proyecto final de Programacion IV (Java Swing + JDBC + MariaDB/MySQL).

## Requisitos

- Java JDK 17+ (o version compatible con `javac`)
- MariaDB o MySQL activo
- Base de datos `gestion_academica`

## Configuracion de base de datos

Puedes usar variables de entorno o dejar los valores por defecto de `DatabaseConnection`.

Variables soportadas:

- `DB_URL` (ejemplo: `jdbc:mariadb://localhost:3306/gestion_academica`)
- `DB_USER`
- `DB_PASSWORD`

## Crear esquema y datos

Ejecuta en la base de datos:

1. `db_schema.sql`
2. `cargar_datos.sql`

## Compilar

```powershell
Set-Location "C:\Users\Josselyn Gamboa\Desktop\proyectos progra 4\proyecto_1progra_4"
if (-not (Test-Path out)) { New-Item -ItemType Directory -Path out | Out-Null }
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/*" -d out $sources
```

## Ejecutar

```powershell
Set-Location "C:\Users\Josselyn Gamboa\Desktop\proyectos progra 4\proyecto_1progra_4"
java -cp "out;lib/*" Main
```

## Modulos implementados

- Login y sesion por roles (`ADMIN`, `PROFESOR`, `ESTUDIANTE`)
- CRUD de estudiantes
- CRUD de profesores
- CRUD de cursos
- CRUD de matriculas con validacion de duplicados y cupos
- CRUD de calificaciones y consulta de promedios
- Dashboard con paneles por rol
- Persistencia con JDBC y DAOs
- Multihilos en carga de tablas con `SwingWorker`

## Estructura del proyecto

- `src/com/gestion/academica/modelo`: entidades
- `src/com/gestion/academica/dao`: acceso a datos
- `src/com/gestion/academica/controlador`: servicios
- `src/com/gestion/academica/vista`: interfaz Swing
- `src/com/gestion/academica/util`: utilidades y conexion

## Nota para defensa

- Mostrar login con cada rol y evidenciar que cambian las opciones visibles.
- Mostrar un flujo completo: registrar estudiante/profesor -> crear curso -> matricular -> registrar nota.
- Explicar uso de herencia (`Usuario` -> `Estudiante`/`Profesor`) y polimorfismo (`getResumenRol`).
- Explicar multihilo con `SwingWorker` para cargas en segundo plano.

