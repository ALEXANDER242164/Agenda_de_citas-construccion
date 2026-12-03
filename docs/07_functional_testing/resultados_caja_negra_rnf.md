# Resultados de caja negra · Requisitos no funcionales

**Ejecuto:** Juan (apoyo a Rolando, issue #12)
**Fecha:** 2 dic 2026, 19:44 a 19:50
**Version probada:** `main` `7914927` (incluye P-02, P-03, P-04 y P-05)
**Entorno:** `docker compose -f docker/docker-compose.yml down -v` y `up --build`, base limpia con los datos semilla. Se probo por API REST con `curl` y un script de carga en Python. Usuarios: secretaria y coordinador de los datos demo.

Los casos de interfaz (RNF-05 en pantalla, RNF-06 y RNF-10) y CP-RNF13-02 los ejecuto Rolando el 3 dic; sus resultados estan en `black_box_plan.md` (PR #19) y se copian aqui. CP-RNF14-01 se repitio el 3 dic despues del PR #17.

| ID | Requisito | Precondicion | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RNF01-01 | RNF-01, RF-03 | Cita de T1 el 07/12 de 10:00 a 11:00. Antes: 1 cita y 1 registro en `audit_logs`. | `POST /api/appointments` T1, PAC-0002, 07/12 10:30 | 409. No cambian las citas ni `audit_logs`. | 409 «Conflicto al validar la cita.» con detalle de terapeuta y sala. Despues: 1 cita y 1 registro. | Aprobado |
| CP-RNF02-04 | RNF-02 | Ninguna. | `GET /api/appointments` sin token | 401 | 200 con la lista de citas. Tambien `GET /api/patients` sin token da 200 con telefono y correo. | Fallido |
| CP-RNF02-05 | RNF-02, RF-12 | Cita 1 programada (status 1). Token del coordinador. | `POST /api/appointments/1/cancel` con token del coordinador | 403. La cita no cambia. | 204. La cita paso a status 2 (cancelada). | Fallido |
| CP-RNF03-01 | RNF-03 | Sistema levantado. | Abrir `http://localhost:8080/swagger-ui.html` y revisar `/v3/api-docs`. Revisar `docs/COMO_CORRER.md` y `docs/`. | 100 % de endpoints con descripcion. Existe guia y docs por modulo. | Swagger abre (200). Salen 17 endpoints, 0 con descripcion. Si existe `docs/COMO_CORRER.md` y 12 carpetas en `docs/`. | Fallido |
| CP-RNF04-01 | RNF-04, RNF-09 | Sistema levantado. Token de secretaria. | Detener MySQL, `GET /api/appointments` con token, revisar log del backend, iniciar MySQL. | 500 con mensaje generico sin trazas. Error en el log con fecha, nivel, componente y mensaje. | 500 «Ocurrio un error inesperado. Intentelo de nuevo o contacte al administrador.» sin trazas. Log: `2026-12-02T19:45:01 ERROR ... GlobalExceptionHandler : Error inesperado: Could not open JPA EntityManager for transaction`. | Aprobado |
| CP-RNF04-02 | RNF-04 | Sistema levantado. | `GET /health` con BD arriba y con MySQL detenido | 200 con BD y 503 sin BD | 500 en los dos casos (no existe el endpoint). `/actuator/health` tambien da 500. | Fallido |
| CP-RNF05-01 | RNF-05 | Citas existentes. Token de secretaria. | `GET /api/appointments` (lo que recibe el calendario) | Cada cita solo trae paciente, terapeuta, hora y sala. Sin telefono ni correo. | Cada cita trae ids de paciente, terapeuta y sala, horas y estado. No trae telefono ni correo. En la pantalla (3 dic, Rolando) tampoco aparecen telefono ni correo. | Aprobado |
| CP-RNF06-01 | RNF-06 | Sesion como secretaria. | Lista de verificacion en 8 pantallas | Mismos estilos y posicion de acciones | 3 dic (Rolando): las 8 usan los mismos botones, colores por estado y posicion de acciones. | Aprobado |
| CP-RNF10-01 | RNF-10 | Navegador de escritorio. | 1366x768, 1440x900 y 1920x1080 con zoom 100, 125 y 150 % | Sin elementos ocultos ni scroll horizontal | 3 dic (Rolando): sin elementos ocultos ni scroll horizontal en las 9 combinaciones. | Aprobado |
| CP-RNF11-01 | RNF-11 | 12 005 citas cargadas por SQL. | 5 usuarios a la vez, 20 vueltas cada uno: calendario semanal, detalle, buscar paciente, catalogos, registrar, reprogramar, cancelar y finalizar | p95 de cada endpoint ≤ 2 s | p95 en segundos: calendario 0.098, detalle 0.032, buscar 0.053, catalogos 0.026, registrar 0.076, reprogramar 0.077, cancelar 0.039, finalizar 0.034. 900 peticiones, todas con el codigo esperado. | Aprobado |
| CP-RNF12-01 | RNF-12 | 60 305 citas cargadas por SQL. Red local. | Calendario semanal (`GET /api/appointments?from&to`, 5 veces) y carga inicial del frontend (`http://localhost:8081`) | Calendario ≤ 2 s y carga inicial ≤ 3 s | Calendario entre 0.013 y 0.028 s (168 citas por semana). Sin filtro 0.040 s. Frontend: `index.html` 0.013 s, JS (205 KB) 0.008 s y CSS (25 KB) 0.009 s. Medido con `curl`, falta confirmarlo en la pestana Network. | Aprobado |
| CP-RNF13-01 | RNF-13, RF-01, RF-08, RF-09 | Chrome, Edge y Firefox. | Crear, reprogramar y cancelar en cada navegador | Mismo resultado en los 3 | (por ejecutar) | Pendiente |
| CP-RNF13-02 | RNF-13 | Equipo limpio (lo hace Alfredo con P-01). | `docker compose ... up --build` cronometrado | ≤ 15 min | 3 dic: equipos con tiempos menores a 10 min. En mi equipo (con imagenes ya descargadas) tardo 1 min 30 s. | Aprobado |
| CP-RNF14-01 | RNF-14, RF-05, RF-01, RF-08, RF-09, RF-10 | Base limpia. Antes: 3 registros en `audit_logs`. | Alta de paciente, crear, reprogramar, cancelar y finalizar. Luego `SELECT * FROM audit_logs` | Un registro por operacion con fecha, usuario, operacion, entidad y detalle | Alta de paciente: 500, no se crea (ver F-01). Las otras 5 operaciones (con PAC-0004) dejaron 5 registros, uno por operacion: CREATE, RESCHEDULE, CANCEL, CREATE, UPDATE, con fecha, usuario, entidad y detalle. **Repetido el 3 dic con el PR #17:** un registro por cada operacion, incluida el alta de paciente. | Aprobado |

## Fallos encontrados

**F-01 · No se puede dar de alta un paciente (500).** `POST /api/patients` con nombre, telefono y correo validos responde 500. El log dice `Column 'updated_at' cannot be null` en el `update patients`. Afecta RF-04, RF-05, CP-RF01-01 (paciente nuevo), CPS-01 y CP-RNF14-01.

Causa: en `Patient` la columna `updated_at` tiene `insertable = false` pero no `updatable = false`. `PatientService#create` guarda dos veces (la segunda para poner el folio) y en la segunda manda `updated_at` en null.

Correccion propuesta (una linea en `domain/model/Patient.java`):

```java
@Column(name = "updated_at", insertable = false, updatable = false)
```

**Corregido en el PR #17 (`61d9b30`)**, en `Patient`, `Appointment` y `User`. En local: el alta responde 201 con folio y queda el registro `patient CREATE` en `audit_logs`. El 3 dic se repitieron CP-RF01-01, CPS-01 y CP-RNF14-01 y salieron Aprobados.

**Fallos ya conocidos en la matriz:** CP-RNF02-04 (DV-06), CP-RNF02-05 (DV-02), CP-RNF04-02 (DV-07) y CP-RNF03-01 (sin `@Operation`). No se corrigen en esta entrega. Impacto: la API no exige token ni distingue roles, no hay endpoint de salud y Swagger no describe los endpoints. Las funciones principales si funcionan.

## Resumen (3 dic)

| Estado | Casos |
|---|---:|
| Aprobado | 9 |
| Fallido | 4 |
| Pendiente | 1 |
| **Total** | **14** |
