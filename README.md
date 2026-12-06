# EVALUACIÓN SUMATIVA UNIDAD Nº 3
## DESARROLLO DE SOFTWARE WEB II

---

### DATOS DE IDENTIFICACIÓN
* **Institución:** Instituto Profesional San Sebastián (IPSS)
* **Carrera:** Ingeniería en Conectividad y Redes / Informática
* **Asignatura:** Desarrollo de Software Web II (`IF205IINF`)
* **Unidad Temática:** Unidad 3 – Integración de Bases de Datos y Operaciones CRUD con Spring Boot
* **Docente:** Víctor Israel Cofré Farías
* **Estudiante(s):** Ain Cortés Catoni - Pía Alarcón Cabello
* **Sección:** 51
* **Año:** 2026

---

# Sistema de Gestión de Prácticas Profesionales

Aplicación web y API REST desarrollada con **Spring Boot 3.5.7 (Java 21)** para gestionar y dar seguimiento al registro de prácticas profesionales de estudiantes egresados de un colegio técnico profesional.

El sistema expone una **interfaz dual sobre la misma capa de servicios (`@Service`)**:
- **API REST (`/api/**`):** arquitectura stateless con **HTTP Basic Auth** y respuestas uniformes JSON (éxito y error).
- **Vistas Web MVC (`/**`):** interfaz servidor con **Thymeleaf**, **Form Login (`/login`)**, protección **CSRF**, patrón **PRG (Post/Redirect/Get)** y control visual de acciones según rol (`ROLE_ESTUDIANTE` vs `ROLE_PROFESOR`).

---

## Requisitos

- **Java 21** (Temurin OpenJDK `21.0.13`)
- **MySQL 8+** (verificado en MySQL `26.10.0`)
- **Maven Wrapper** incluido (`./mvnw`)

---

## Ejecución

### 1. Preparar la base de datos MySQL

Ejecuta [`sql/01_preparar_mysql.sql`](sql/01_preparar_mysql.sql) para crear el esquema `practicas_db` con codificación `utf8mb4_unicode_ci`:

```bash
mysql -u root < sql/01_preparar_mysql.sql
```

*(Opcional)* Si tu instancia MySQL usa credenciales o URL distintas a `root` sin clave en `localhost:3306`, define las variables de entorno:

```bash
export DB_URL="jdbc:mysql://localhost:3306/practicas_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago&characterEncoding=UTF-8"
export DB_USERNAME="root"
export DB_PASSWORD="tu_password"
```

### 2. Levantar la aplicación

```bash
./mvnw spring-boot:run
```

- **Aplicación Web:** `http://localhost:8080/login`
- **API REST:** `http://localhost:8080/api/practicas`

### 3. Ejecutar suite de pruebas automatizadas (TDD)

```bash
./mvnw test
```

Las pruebas automatizadas utilizan **H2 en memoria en modo MySQL** (`application-test.properties`), por lo que no modifican los datos locales de MySQL.

---

## Usuarios de Prueba (Seed inicial)

Al arrancar por primera vez con la base vacía, [`DataInitializer`](src/main/java/cl/ipss/practicas/config/DataInitializer.java) carga de manera idempotente 2 estudiantes, 1 profesor supervisor, 2 empresas, 2 jefes directos, 2 prácticas y 2 eventos iniciales de auditoría:

| Perfil | Rol Spring Security | Usuario | Contraseña | Permisos principales |
|---|---|---|---|---|
| **Estudiante 1** | `ROLE_ESTUDIANTE` | `estudiante1` | `Est12345!` | Crea prácticas propias y consulta únicamente sus prácticas |
| **Estudiante 2** | `ROLE_ESTUDIANTE` | `estudiante2` | `Est12345!` | Crea prácticas propias y consulta únicamente sus prácticas |
| **Profesor Supervisor** | `ROLE_PROFESOR` | `profesor1` | `Prof12345!` | CRUD completo de prácticas, gestión de catálogos y consulta de auditoría |

---

## Persistencia, Modelo de Datos y Auditoría

### Conexión a Base de Datos (MySQL + HikariCP)

La configuración principal en [`src/main/resources/application.properties`](src/main/resources/application.properties) optimiza el pool de conexiones y el comportamiento de Hibernate:

- **Pool HikariCP (`PracticasHikariPool`):** `maximum-pool-size=10`, `minimum-idle=2`, `connection-timeout=30000`, `idle-timeout=300000`, `max-lifetime=1800000`.
- **Optimización JPA / Hibernate:** `spring.jpa.open-in-view=false` (evita mantener conexiones abiertas al renderizar JSON/HTML), `jdbc.batch_size=25`, `order_inserts=true`, `order_updates=true`.
- **Variables externalizadas:** `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` con valores por defecto seguros para entorno local y `characterEncoding=UTF-8`, `serverTimezone=America/Santiago`.
- **Perfil NoSQL preparado:** [`src/main/resources/application-nosql.properties`](src/main/resources/application-nosql.properties) deja configurada la conexión a **MongoDB** (`MONGO_URI`, timeouts y pool) desacoplada tras la interfaz `AuditoriaEventoPort`.

### Diagrama Entidad-Relación

```mermaid
erDiagram
    personas {
        BIGINT id PK
        VARCHAR rut UK
        VARCHAR nombre_completo
        VARCHAR email UK
        VARCHAR telefono
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR rol
        DATETIME creado_en
        DATETIME actualizado_en
        VARCHAR creado_por
        VARCHAR actualizado_por
    }

    estudiantes {
        BIGINT id PK,FK
        VARCHAR carrera
        INT anio_egreso
        VARCHAR seccion
    }

    profesores_supervisores {
        BIGINT id PK,FK
        VARCHAR departamento
        VARCHAR especialidad
        VARCHAR titulo_profesional
    }

    empresas {
        BIGINT id PK
        VARCHAR rut_empresa UK
        VARCHAR nombre
        VARCHAR rubro
        VARCHAR direccion
        VARCHAR telefono
        VARCHAR email_contacto
        DATETIME creado_en
        DATETIME actualizado_en
        VARCHAR creado_por
        VARCHAR actualizado_por
    }

    jefes_directos {
        BIGINT id PK
        VARCHAR nombre_completo
        VARCHAR cargo
        VARCHAR telefono
        VARCHAR email
        BIGINT empresa_id FK
        DATETIME creado_en
        DATETIME actualizado_en
        VARCHAR creado_por
        VARCHAR actualizado_por
    }

    practicas_profesionales {
        BIGINT id PK
        DATE fecha_inicio
        DATE fecha_termino
        TEXT descripcion_actividades
        INT horas_totales
        VARCHAR estado
        BIGINT estudiante_id FK
        BIGINT profesor_id FK
        BIGINT empresa_id FK
        BIGINT jefe_directo_id FK
        DATETIME creado_en
        DATETIME actualizado_en
        VARCHAR creado_por
        VARCHAR actualizado_por
    }

    auditoria_eventos {
        BIGINT id PK
        VARCHAR accion
        VARCHAR entidad
        BIGINT entidad_id
        VARCHAR usuario_responsable
        VARCHAR rol_responsable
        DATETIME fecha_hora
        TEXT detalle_anterior
        TEXT detalle_nuevo
    }

    personas ||--o| estudiantes : "hereda (JOINED)"
    personas ||--o| profesores_supervisores : "hereda (JOINED)"
    empresas ||--o{ jefes_directos : "tiene"
    estudiantes ||--o{ practicas_profesionales : "realiza"
    profesores_supervisores ||--o{ practicas_profesionales : "supervisa"
    empresas ||--o{ practicas_profesionales : "recibe"
    jefes_directos ||--o{ practicas_profesionales : "dirige"
```

### Decisiones de Diseño, Validaciones y Transacciones

- **Herencia JPA (`InheritanceType.JOINED`):** `Persona` concentra atributos comunes y credenciales (`username`, `passwordHash` con `BCrypt`, `rol`), mientras `Estudiante` y `ProfesorSupervisor` extienden en tablas propias enlazadas por PK compartida sin columnas nulas cruzadas.
- **Auditoría estructural (`@MappedSuperclass Auditable`):** Spring Data JPA Auditing (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`) heredada por `Persona`, `Empresa`, `JefeDirecto` y `PracticaProfesional`.
- **Auditoría de eventos en tiempo real (`auditoria_eventos`):** `AuditoriaEventoPort` + `JpaAuditoriaEventoAdapter` registran cada operación `CREAR`, `ACTUALIZAR` y `ELIMINAR` con estado anterior, estado nuevo, usuario responsable, rol y timestamp dentro de la misma transacción.
- **Validaciones avanzadas e integridad de negocio:**
  - `@RutChileno` (validación matemática de formato y dígito verificador módulo 11).
  - `@RangoFechasValido` (exige `fechaTermino > fechaInicio`).
  - Consistencia `JefeDirecto`–`Empresa` (impide asignar a una práctica un jefe directo de otra empresa).
  - Protección contra borrado referencial (`409 Conflict` al eliminar una `Empresa` o `JefeDirecto` con prácticas asociadas).
  - Seguridad de dominio para `ROLE_ESTUDIANTE`: al crear vía API o Web siempre fuerza su propio `estudianteId`.
- **Transacciones (`@Transactional`):** lecturas marcadas con `@Transactional(readOnly = true)` y mutaciones con `@Transactional(rollbackFor = Exception.class)` para garantizar atomicidad entre persistencia y auditoría.

---

## Estructura de Paquetes (`cl.ipss.practicas`)

```text
src/main/java/cl/ipss/practicas/
├── PracticasApplication.java
├── audit/              # AuditoriaEventoPort, JpaAuditoriaEventoAdapter, AuditorAwareImpl
├── config/             # JpaAuditingConfig, PasswordEncoderConfig, DataInitializer
├── controller/
│   ├── api/            # @RestController (/api/practicas, /api/estudiantes, /api/profesores, /api/empresas, /api/jefes-directos, /api/auditoria)
│   └── web/            # @Controller Thymeleaf (AuthWebController, PracticaWebController, CatalogoWebController, AuditoriaWebController)
├── dto/
│   ├── request/        # DTOs de entrada con Bean Validation (PracticaRequest, EmpresaRequest, JefeDirectoRequest)
│   └── response/       # DTOs de salida (PracticaResponse, AuditoriaResponse, ApiErrorResponse, etc.)
├── exception/          # Excepciones de dominio y GlobalApiExceptionHandler (@RestControllerAdvice)
├── model/              # Auditable, Persona (JOINED), Estudiante, ProfesorSupervisor, Empresa, JefeDirecto, PracticaProfesional, AuditoriaEvento
├── repository/         # JpaRepository con @EntityGraph y consultas JPQL filtradas
├── security/           # SecurityConfig (2 FilterChain), CustomUserDetails, CustomUserDetailsService, SecurityUtils
├── service/            # Lógica transaccional de negocio
└── validation/         # @RutChileno, @RangoFechasValido y utilidades de validación
```

---

## Endpoints principales

### API REST (`/api/**`, HTTP Basic + JSON)

| Método | Ruta | Descripción | Estudiante | Profesor | Códigos HTTP |
|---|---|---|---|---|---|
| `GET` | `/api/practicas` | Lista prácticas (`estudianteId`, `empresaId`, `estado` para profesor; solo propias para estudiante) | Solo suyas | Todas + filtros | `200`, `401` |
| `GET` | `/api/practicas/{id}` | Detalle completo de una práctica | Solo si es suya | Cualquiera | `200`, `401`, `403`, `404` |
| `POST` | `/api/practicas` | Crea una nueva práctica y registra evento de auditoría | Sí (forzado a su ID) | Sí (para cualquier estudiante) | `201`, `400`, `401`, `404` |
| `PUT` | `/api/practicas/{id}` | Actualiza una práctica existente y audita estado anterior/nuevo | `403` | Sí | `200`, `400`, `401`, `403`, `404` |
| `DELETE` | `/api/practicas/{id}` | Elimina una práctica existente y audita el borrado | `403` | Sí | `204`, `401`, `403`, `404` |
| `GET` | `/api/estudiantes` | Lista estudiantes visibles según perfil | Solo su perfil | Todos | `200`, `401` |
| `GET` | `/api/profesores` | Lista profesores supervisores | Sí | Sí | `200`, `401` |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/empresas` (`/{id}`) | Consulta (`GET`: ambos) y administración CRUD (`POST/PUT/DELETE`: profesor) | Solo `GET` | CRUD completo | `200/201/204`, `400`, `401`, `403`, `404`, `409` |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/jefes-directos` (`/{id}`) | Consulta filtrable por `?empresaId=` y CRUD | Solo `GET` | CRUD completo | `200/201/204`, `400`, `401`, `403`, `404`, `409` |
| `GET` | `/api/auditoria` | Consulta bitácora en tiempo real (filtrable por `entidad` y `accion`) | `403` | Sí | `200`, `401`, `403` |

### Rutas Web MVC (`/**`, Form Login + Thymeleaf + CSRF + PRG)

| Método | Ruta Web | Acción | Estudiante | Profesor |
|---|---|---|---|---|
| `GET` | `/login` | Pantalla de inicio de sesión con usuarios demo | Público | Público |
| `GET` | `/practicas` | Listado de prácticas según rol (con filtros para profesor) | Solo suyas | Todas |
| `GET` | `/practicas/{id}` | Ficha completa (Estudiante, Práctica, Empresa, Jefe Directo, Profesor, Auditoría) | Solo suya (`403` si ajena) | Cualquiera |
| `GET` / `POST` | `/practicas/nueva` / `/practicas` | Alta con `@InitBinder`, `@Valid` y flujo PRG | Sí (fija su ID) | Sí (elige estudiante) |
| `GET` / `POST` | `/practicas/{id}/editar` / `/practicas/{id}` | Edición precargada + auditoría | `403` | Sí |
| `GET` / `POST` | `/practicas/{id}/eliminar` | Confirmación segura (`GET`) y borrado (`POST`) + auditoría | `403` | Sí |
| `GET` / `POST` | `/empresas`, `/empresas/nueva` | Listado y registro de empresas | Solo listado | Listado + crear |
| `GET` / `POST` | `/jefes-directos`, `/jefes-directos/nuevo` | Listado y registro de jefes directos | Solo listado | Listado + crear |
| `GET` | `/auditoria` | Bitácora visual de auditoría en tiempo real | `403` | Sí |

---

## Pruebas (TDD, HTTP Client y Postman / Bruno)

- **HTTP Client en IntelliJ IDEA / VS Code:** ejecutar los 21 escenarios secuenciales (`API-01` a `API-21`) incluidos en [`peticiones.http`](peticiones.http).
- **Postman o Bruno:** importar la colección [`postman/practicas-api.postman_collection.json`](postman/practicas-api.postman_collection.json) (21 casos agrupados en 4 carpetas con Basic Auth ya configurado y variable `baseUrl = http://localhost:8080`).

### Matriz de Trazabilidad (Requisitos ↔ Pruebas)

| ID | Requisito | Criterio Rúbrica | API / Web | Clases de Test TDD |
|---|---|---|---|---|
| `RF-01` | Modelo ER con herencia `JOINED`, relaciones y `Auditable` | Modelo de datos (13 pts) | Tablas MySQL | `PersonaHerenciaRepositoryTest`, `PracticaRepositoryTest` |
| `RF-02` | Validaciones de formato (`@RutChileno`), fechas y consistencia negocio | Validaciones/Auditoría (12 pts) | `POST/PUT /api/**`, `POST /practicas/**` | `ValidacionDominioTest`, `PracticaServiceTest` |
| `RF-03` | Estudiante agrega práctica (siempre vinculada a sí mismo) | CRUD Estudiantes (15 pts) | `POST /api/practicas`, `POST /practicas` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-04` | Estudiante lee solo sus prácticas y detalle | CRUD Estudiantes (15 pts) | `GET /api/practicas/**`, `GET /practicas/**` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-05` | Bloqueo a estudiante: editar, eliminar, ver ajenas, auditoría | CRUD Est. + Seguridad | `403 Forbidden` / `error/403.html` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-06` | Profesor agrega práctica en nombre de cualquier estudiante | CRUD Profesores (15 pts) | `POST /api/practicas`, `POST /practicas` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-07` | Profesor lee todas las prácticas con filtros | CRUD Profesores (15 pts) | `GET /api/practicas?...`, `GET /practicas?...` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-08` | Profesor actualiza cualquier práctica existente | CRUD Profesores (15 pts) | `PUT /api/practicas/{id}`, `POST /practicas/{id}` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-09` | Profesor elimina práctica existente (con confirmación web) | CRUD Profesores (15 pts) | `DELETE /api/practicas/{id}`, `POST /practicas/{id}/eliminar` | `PracticaApiControllerTest`, `PracticaWebControllerTest` |
| `RF-10` | Auditoría en tiempo real + transacciones con rollback | Org./Transac. (15) + Audit (12) | `GET /api/auditoria`, `GET /auditoria` | `PracticaServiceTest`, `PracticaTransaccionIntegrationTest` |
| `RF-11` | Gestión de catálogos (Empresas, Jefes Directos) + `409 Conflict` | Modelo + CRUD Prof. | `/api/empresas`, `/api/jefes-directos`, `/empresas` | `CatalogosApiControllerTest`, `PracticaWebControllerTest` |
| `RF-12` | Conexión MySQL optimizada (HikariCP + env vars) y perfil NoSQL | Conexiones BD (12 pts) | `application.properties`, `application-nosql.properties` | Verificación en MySQL real |

---

## Evidencias de Pruebas

Todas las capturas de configuración, base de datos, pruebas automatizadas y ejecución de endpoints se encuentran en [`docs/evidencias/`](docs/evidencias/).

### Configuración y Conexión a Base de Datos

| Caso | Evidencia |
|---|---|
| Configuración de DataSource MySQL en IntelliJ (`practicas_db`) | ![Conexión DB](docs/evidencias/config/coneccion_db.png) |
| Prueba de conexión `Succeeded` en IntelliJ IDEA | ![Test Connection IntelliJ](docs/evidencias/config/conect_db_intellij.png) |

### Pruebas Automatizadas TDD (`./mvnw test`)

| Caso | Evidencia |
|---|---|
| Ejecución completa de las 9 clases de test en verde | ![Ejecución mvnw test](docs/evidencias/pruebas/automatizadas/ejecucion_mvnw_test.png) |

### Verificación en Base de Datos MySQL

| Caso | Evidencia |
|---|---|
| Preparación de esquema con `sql/01_preparar_mysql.sql` | ![Creación BD MySQL](docs/evidencias/pruebas/db/script_mysql_creacion.png) |
| Listado de las 7 tablas (`SHOW TABLES;`) | ![Show tables](docs/evidencias/pruebas/db/show_tables.png) |
| Tabla padre `personas` (herencia `JOINED`) | ![Select personas](docs/evidencias/pruebas/db/select_personas_id_rut.png) |
| Subtabla `estudiantes` | ![Select estudiantes](docs/evidencias/pruebas/db/select_from_estudiantes.png) |
| Subtabla `profesores_supervisores` | ![Select profesores](docs/evidencias/pruebas/db/select_from_profesores.png) |
| Catálogo `empresas` | ![Select empresas](docs/evidencias/pruebas/db/select_from_empresas.png) |
| Catálogo `jefes_directos` | ![Select jefes directos](docs/evidencias/pruebas/db/select_from_jefes_directos.png) |
| Tabla `practicas_profesionales` | ![Select practicas profesionales](docs/evidencias/pruebas/db/select_from_practica_profesional.png) |
| Consulta de detalle y bitácora | ![Select detalle y auditoría](docs/evidencias/pruebas/db/select_with_details.png) |

### Pruebas API REST (`peticiones.http` / `API-01` a `API-21`)

#### 1. Autenticación (`401 Unauthorized`)

| Caso | Evidencia |
|---|---|
| `API-01`. Listar prácticas sin credenciales (`GET /api/practicas`, `401 Unauthorized` JSON) | ![API-01 401 practicas](docs/evidencias/pruebas/api_rest/api_01_practicas_sin_credenciales_401.png) |
| `API-02`. Consultar auditoría sin credenciales (`GET /api/auditoria`, `401 Unauthorized` JSON) | ![API-02 401 auditoria](docs/evidencias/pruebas/api_rest/api_02_auditoria_sin_credenciales_401.png) |

#### 2. Perfil Estudiante (`estudiante1`)

| Caso | Evidencia |
|---|---|
| `API-03`. Listar prácticas propias (`GET /api/practicas`, `200 OK`) | ![API-03 Listar practicas estudiante](docs/evidencias/pruebas/api_rest/api_03_estudiante_listar_practicas_200.png) |
| `API-04`. Crear práctica propia ignorando `estudianteId` ajeno (`POST /api/practicas`, `201 Created`) | ![API-04 Crear practica estudiante](docs/evidencias/pruebas/api_rest/api_04_estudiante_crear_practica_201.png) |
| `API-05`. Leer práctica ajena como estudiante (`GET /api/practicas/2`, `403 Forbidden`) | ![API-05 Leer practica ajena 403](docs/evidencias/pruebas/api_rest/api_05_estudiante_leer_practica_ajena_403.png) |
| `API-06`. Actualizar práctica como estudiante (`PUT /api/practicas/1`, `403 Forbidden`) | ![API-06 Actualizar practica estudiante 403](docs/evidencias/pruebas/api_rest/api_06_estudiante_actualizar_practica_403.png) |
| `API-07`. Eliminar práctica como estudiante (`DELETE /api/practicas/1`, `403 Forbidden`) | ![API-07 Eliminar practica estudiante 403](docs/evidencias/pruebas/api_rest/api_07_estudiante_eliminar_practica_403.png) |
| `API-08`. Consultar auditoría como estudiante (`GET /api/auditoria`, `403 Forbidden`) | ![API-08 Auditoria estudiante 403](docs/evidencias/pruebas/api_rest/api_08_estudiante_consultar_auditoria_403.png) |
| `API-09`. Crear empresa como estudiante (`POST /api/empresas`, `403 Forbidden`) | ![API-09 Crear empresa estudiante 403](docs/evidencias/pruebas/api_rest/api_09_estudiante_crear_empresa_403.png) |

#### 3. Perfil Profesor y Auditoría (`profesor1`)

| Caso | Evidencia |
|---|---|
| `API-10`. Listar todas las prácticas sin filtros (`GET /api/practicas`, `200 OK`) | ![API-10 Listar todas las practicas profesor 200](docs/evidencias/pruebas/api_rest/api_10_profesor_listar_todas_practicas_200.png) |
| `API-11`. Listar prácticas con filtro (`GET /api/practicas?estado=EN_CURSO`, `200 OK`) | ![API-11 Listar practicas con filtros](docs/evidencias/pruebas/api_rest/api_11_profesor_listar_con_filtros_200.png) |
| `API-12`. Crear práctica para `estudiante2` (`POST /api/practicas`, `201 Created`) | ![API-12 Crear practica profesor](docs/evidencias/pruebas/api_rest/api_12_profesor_crear_practica_201.png) |
| `API-13`. Actualizar práctica existente (`PUT /api/practicas/1`, `200 OK`) | ![API-13 Actualizar practica profesor](docs/evidencias/pruebas/api_rest/api_13_profesor_actualizar_practica_200.png) |
| `API-14`. Eliminar práctica como profesor (`DELETE /api/practicas/{id}`, `204 No Content`) | ![API-14 Eliminar practica profesor](docs/evidencias/pruebas/api_rest/api_14_profesor_eliminar_practica_204.png) |
| `API-15`. Consultar bitácora de auditoría en tiempo real (`GET /api/auditoria`, `200 OK`) | ![API-15 Auditoria tiempo real](docs/evidencias/pruebas/api_rest/api_15_profesor_consultar_auditoria_200.png) |

#### 4. Validaciones y Casos de Error (`400` / `404` / `409`)

| Caso | Evidencia |
|---|---|
| `API-16`. Error de validación: fechas invertidas, horas `0` y descripción corta (`400 Bad Request`) | ![API-16 Validacion fechas horas 400](docs/evidencias/pruebas/api_rest/api_16_validacion_fechas_horas_400.png) |
| `API-17`. Regla de negocio: jefe directo no pertenece a la empresa (`400 Bad Request`) | ![API-17 Regla negocio empresa jefe 400](docs/evidencias/pruebas/api_rest/api_17_regla_negocio_empresa_jefe_400.png) |
| `API-18`. RUT chileno inválido al crear empresa (`400 Bad Request`) | ![API-18 RUT invalido 400](docs/evidencias/pruebas/api_rest/api_18_validacion_rut_invalido_400.png) |
| `API-19`. Recurso inexistente (`GET /api/practicas/99999`, `404 Not Found`) | ![API-19 Recurso inexistente 404](docs/evidencias/pruebas/api_rest/api_19_recurso_inexistente_404.png) |
| `API-20`. Conflicto al eliminar empresa con prácticas asociadas (`409 Conflict`) | ![API-20 Conflicto eliminar empresa 409](docs/evidencias/pruebas/api_rest/api_20_conflicto_eliminar_empresa_409.png) |
| `API-21`. Conflicto al crear empresa con RUT duplicado (`409 Conflict`) | ![API-21 Conflicto RUT duplicado 409](docs/evidencias/pruebas/api_rest/api_21_conflicto_rut_duplicado_409.png) |

### Pruebas Vistas Web (`http://localhost:8080/login`)

#### 1. Autenticación y Sesión

| Caso | Evidencia |
|---|---|
| `WEB-01`. Redirección anónima a `/login` y pantalla de inicio de sesión | ![WEB-01 Login](docs/evidencias/pruebas/vistas_web/web_01.png) |
| Error de credenciales (`Usuario o contraseña incorrectos`) | ![Login error credenciales](docs/evidencias/pruebas/vistas_web/usuario_o_pass_incorrectos.png) |
| `WEB-07`. Cierre de sesión (`POST /logout`) con aviso de confirmación | ![Logout](docs/evidencias/pruebas/vistas_web/sesion_cerrada_correctamente.png) |

#### 2. Perfil Estudiante (`estudiante1`)

| Caso | Evidencia |
|---|---|
| `WEB-02` / `WEB-03`. Listado de prácticas del estudiante (sin editar, eliminar ni auditoría) | ![WEB-02 Estudiante practicas](docs/evidencias/pruebas/vistas_web/web_02.png) ![WEB-02-01](docs/evidencias/pruebas/vistas_web/web_02_01.png) ![WEB-02-02](docs/evidencias/pruebas/vistas_web/web_02_02.png) |
| Consulta de catálogo de empresas (solo lectura) | ![Estudiante empresas](docs/evidencias/pruebas/vistas_web/estudiante_empresas.png) |
| Consulta de catálogo de jefes directos (solo lectura) | ![Estudiante jefes](docs/evidencias/pruebas/vistas_web/estudiante_jefes_directos.png) |
| `WEB-04`. Validación de fechas invertidas en `/practicas/nueva` | ![Validacion fechas invertidas](docs/evidencias/pruebas/vistas_web/fechas_invertidas.png) ![Validacion fechas invertidas detalle](docs/evidencias/pruebas/vistas_web/fechas_invertidas_01.png) |
| `WEB-06`. Acceso denegado a recurso no autorizado (`403 Forbidden`) | ![Vista 403](docs/evidencias/pruebas/vistas_web/403_acceso_denegado.png) |

#### 3. Perfil Profesor (`profesor1`)

| Caso | Evidencia |
|---|---|
| `WEB-08`. Listado completo de prácticas con filtros y acciones | ![Profesor practicas](docs/evidencias/pruebas/vistas_web/profesor_practicas.png) |
| `WEB-09`. Filtros en `/practicas` por estudiante, empresa y estado | ![Filtro estudiante](docs/evidencias/pruebas/vistas_web/profesor_filtrar_practicas_por_estudiante.png) ![Filtro empresa](docs/evidencias/pruebas/vistas_web/profesor_practicas_filtrar_por_empresas.png) ![Filtro estado](docs/evidencias/pruebas/vistas_web/profesor_practicas_filtrar_por_estado.png) |
| Ficha de detalle (`/practicas/{id}`) | ![Ver detalle practica](docs/evidencias/pruebas/vistas_web/profesor_ver_practica.png) |
| `WEB-10`. Creación de nueva práctica (`/practicas/nueva`) | ![Crear practica](docs/evidencias/pruebas/vistas_web/creacion_practica.png) ![Crear practica resultado](docs/evidencias/pruebas/vistas_web/creacion_practica_01.png) |
| `WEB-11`. Edición de práctica (`/practicas/{id}/editar`) | ![Editar practica 1](docs/evidencias/pruebas/vistas_web/profesor_editar_practica_01.png) ![Editar practica 2](docs/evidencias/pruebas/vistas_web/profesor_editar_practica_01_01.png) ![Editar practica 3](docs/evidencias/pruebas/vistas_web/profesor_editar_practica_01_02.png) |
| `WEB-12`. Confirmación y eliminación de práctica (`/practicas/{id}/eliminar`) | ![Eliminar practica 1](docs/evidencias/pruebas/vistas_web/profesor_eliminar_practica_01.png) ![Eliminar practica 2](docs/evidencias/pruebas/vistas_web/profesor_eliminar_practica_02.png) ![Eliminar practica 3](docs/evidencias/pruebas/vistas_web/profesor_eliminar_practica_03.png) |
| `WEB-13`. Catálogo de empresas, registro nuevo y validación de RUT duplicado | ![Empresas](docs/evidencias/pruebas/vistas_web/profesor_empresas.png) ![Nueva empresa](docs/evidencias/pruebas/vistas_web/registrar_nueva_empresa.png) ![Empresa registrada](docs/evidencias/pruebas/vistas_web/nueva_empresa_registrada.png) ![RUT duplicado 1](docs/evidencias/pruebas/vistas_web/empresas_rut_duplicado.png) ![RUT duplicado 2](docs/evidencias/pruebas/vistas_web/empresas_rut_duplicado_01.png) |
| `WEB-14`. Catálogo de jefes directos y registro nuevo | ![Jefes directos](docs/evidencias/pruebas/vistas_web/profesor_jefes_directos.png) ![Nuevo jefe](docs/evidencias/pruebas/vistas_web/creacion_jefe_directo.png) ![Jefe registrado](docs/evidencias/pruebas/vistas_web/creacion_jefe_directo_01.png) |
| `WEB-15`. Bitácora de auditoría (`/auditoria`) y filtro por entidad e ID | ![Auditoria](docs/evidencias/pruebas/vistas_web/profesor_auditoria.png) ![Filtro auditoria](docs/evidencias/pruebas/vistas_web/profesor_filtrar_auditoria.png) ![Filtro auditoria 01](docs/evidencias/pruebas/vistas_web/profesor_filtrar_auditoria_01.png) |
| `WEB-16`. Recurso inexistente (`404 Not Found`) | ![Vista 404](docs/evidencias/pruebas/vistas_web/vista_404.png) |
