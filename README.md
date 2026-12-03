# Agenda de citas · Clínica de Psicología UADY

La agenda permite registrar pacientes, consultar el calendario y agendar, cancelar, reprogramar y finalizar citas. El sistema integra un frontend React con una API Spring Boot y una base de datos MySQL.

## Requisitos

- Docker con Compose para levantar el sistema completo.
- JDK 17 o superior para ejecutar el backend o sus pruebas en local.
- Node.js 20 para desarrollar el frontend en local.

## Arranque con Docker

Desde la raíz del repositorio:

```powershell
docker compose -f docker/docker-compose.yml up --build
```

Cuando termine el arranque, abre el frontend e inicia sesión con una cuenta demo. Flyway aplica las migraciones de la base de datos al iniciar el backend.

## Accesos y cuentas demo

| Servicio | Acceso desde el equipo |
|---|---|
| Frontend | [localhost:8081](http://localhost:8081) |
| API | `http://localhost:8080/api` |
| Swagger | [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| MySQL | `localhost:3307` |

| Rol | Correo | Contraseña demo |
|---|---|---|
| Secretaria | `secretaria@clinica.mx` | `secretaria123` |
| Coordinador | `coordinador@clinica.mx` | `coordinador123` |

`POST /api/auth/login` recibe el correo y la contraseña y devuelve un token JWT. En las peticiones autenticadas a la API, envía `Authorization: Bearer <token>`. Consulta la [referencia rápida de la API](docs/COMO_CORRER.md) para ver las rutas principales.

## Pruebas unitarias

Desde la raíz, en PowerShell:

```powershell
cd backend
.\mvnw.cmd clean test
```

Consulta el [inventario de pruebas unitarias](docs/08_unit_testing/pruebas_unitarias.md) para conocer su cobertura.

## Backend local con MySQL en Docker

Desde la raíz, en otra terminal de PowerShell, levanta únicamente MySQL y arranca Spring Boot en local:

```powershell
docker compose -f docker/docker-compose.yml up -d mysql
cd backend
$env:DB_URL = 'jdbc:mysql://localhost:3307/agenda_cambranes?useSSL=false&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true'
$env:DB_USER = 'agenda'
$env:DB_PASSWORD = 'agenda_pass'
.\mvnw.cmd spring-boot:run
```

El backend local y el del Compose usan el puerto 8080. Si el del Compose está levantado, detenlo primero desde la raíz con `docker compose -f docker/docker-compose.yml stop backend`. Las variables del ejemplo corresponden al entorno local de desarrollo.

## Detener el entorno y preparar una base de prueba

Desde la raíz, ejecuta `docker compose -f docker/docker-compose.yml down` para detener los servicios y conservar los datos. En un entorno de prueba desechable, `docker compose -f docker/docker-compose.yml down -v` también **borra el volumen de MySQL y sus datos**. En el siguiente arranque Flyway preparará una base nueva.

Para validar el sistema desde una copia limpia, levántalo con los pasos de esta guía. Abre el frontend y Swagger, e inicia sesión. En el frontend, da de alta un paciente ficticio, agenda una cita, cancélala y reprograma otra. En la pestaña **Network**, comprueba que las operaciones envían peticiones a `/api/...` y que el alta devuelve `201` con un folio. Si la consola muestra `[api] backend no disponible`, el frontend pasó a modo demo y esa ejecución no sirve como evidencia del backend.

## Arquitectura y estructura del repositorio

| Carpeta | Contenido |
|---|---|
| [frontend/](frontend/) | SPA con React, TypeScript y Vite. nginx sirve la interfaz y reenvía `/api` al backend en Docker. El modo demo usa `localStorage`. |
| [backend/](backend/) | API REST con Spring Boot, JPA/Hibernate y autenticación JWT. Flyway gestiona el esquema de MySQL 8.4. |
| [docker/](docker/) | Configuración de Compose para levantar el frontend, el backend y MySQL. |
| [docs/](docs/) | Requisitos, diseño, pruebas y evidencias del proyecto. |

## Documentación del proyecto

- [Índice documental e historia del sistema](docs/README.md)
- [ADR de arquitectura](docs/05_final/adr_001_arquitectura_objetivo.md) y [patrones de diseño](docs/PATRONES_DE_DISE%C3%91O.md)
- [Matriz de trazabilidad](docs/05_final/traceability%20matrix.md) y [plan de caja negra](docs/07_functional_testing/black_box_plan.md)
- [Guía de contribución](CONTRIBUTING.md)
