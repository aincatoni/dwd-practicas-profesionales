# Sistema de Gestión de Prácticas Profesionales (EVA3)

Proyecto Spring Boot 3.5.7 + Java 21 para el registro, seguimiento, validación, seguridad por perfiles y auditoría en tiempo real de prácticas profesionales (IPSS — Desarrollo de Software Web II).

## Requisitos
- Java 21
- MySQL 8.x (para ejecución local)
- Maven Wrapper (`./mvnw`)

## Usuarios de Prueba (Seed inicial)
| Perfil | Usuario | Contraseña | Permisos |
|---|---|---|---|
| Estudiante 1 | `estudiante1` | `Est12345!` | Crea prácticas propias y lee solo sus prácticas |
| Estudiante 2 | `estudiante2` | `Est12345!` | Crea prácticas propias y lee solo sus prácticas |
| Profesor Supervisor | `profesor1` | `Prof12345!` | CRUD completo de prácticas, catálogos y consulta de auditoría |

## Ejecución de Pruebas (TDD)
```bash
./mvnw test
```

## Ejecución Local con MySQL
1. Preparar la base de datos:
   ```bash
   mysql -u root < sql/01_preparar_mysql.sql
   ```
2. Configurar variables opcionales (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) y ejecutar:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Acceder vía navegador a `http://localhost:8080/login` o probar la API REST con `peticiones.http`.

## Estructura de Paquetes (`cl.ipss.practicas`)
- `audit/`: Puerto y adaptador de auditoría en tiempo real + `AuditorAwareImpl`.
- `config/`: Configuración JPA Auditing y carga inicial idempotente (`DataInitializer`).
- `controller/api/`: Endpoints REST (`/api/**`) con HTTP Basic.
- `controller/web/`: Controladores MVC Thymeleaf (`/**`) con Form Login, `@InitBinder`, CSRF y PRG.
- `dto/`: Objetos de entrada (Bean Validation) y salida.
- `exception/`: Excepciones de negocio y manejadores uniformes API/Web.
- `model/`: Entidades JPA con herencia `JOINED` (`Persona` → `Estudiante`, `ProfesorSupervisor`) y `@MappedSuperclass Auditable`.
- `repository/`: Repositorios JPA con `@EntityGraph` para evitar consultas N+1.
- `security/`: Configuración dual de Spring Security (API stateless + Web con sesión).
- `service/`: Lógica de negocio y transacciones (`@Transactional`).
- `validation/`: Validadores personalizados (`@RutChileno`, `@RangoFechasValido`).
