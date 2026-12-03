# Cómo correr el proyecto

Consulta el [arranque con Docker en el README principal](../README.md#arranque-con-docker) para levantar el sistema, ver los puertos y encontrar las cuentas demo.

## Referencia rápida de la API

La base de la API es `http://localhost:8080/api`. Para las operaciones autenticadas, envía el token JWT del login en `Authorization: Bearer <token>`.

### Autenticación

- `POST /auth/login` recibe el correo y la contraseña y devuelve el token JWT y los datos del usuario.

### Pacientes

- `GET /patients` lista los pacientes.
- `GET /patients/search?q=...` busca por nombre o folio.
- `POST /patients` registra un paciente.
- `GET /patients/{id}/appointments` consulta sus citas.

### Citas

- `GET /appointments?date=YYYY-MM-DD` consulta el calendario. También admite el rango `from` y `to`.
- `POST /appointments/check` valida la cita y devuelve la lista de conflictos.
- `POST /appointments` agenda una cita.
- `POST /appointments/{id}/cancel` cancela la cita.
- `POST /appointments/{id}/reschedule` reprograma la cita.
- `POST /appointments/{id}/complete` marca la cita como completada.

### Catálogos

- `GET /therapists`, `GET /rooms`, `GET /session-types` y `GET /appointment-statuses`.
