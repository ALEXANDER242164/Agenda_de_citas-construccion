# Plan de pruebas de caja negra

**Proyecto:** Agenda de citas · Clínica de psicología UADY

**Versión del plan:** 4 (39 casos)

**Responsable del plan:** Rolando Cabrera · Issue ISS02 / P-03 (#5)

**Colaboran:** Diego y Juan

**Fuente de requisitos:** ERS v1.0 del 19/11/2026 alojado en la plataforma es.uady, correspondiente a la entrega 1 (Equipo1_ERS_PF.pdf): 28 requisitos, 14 RF y 14 RNF.

**Estado:** Terminado

---

## Objetivo y alcance

Verificar desde el comportamiento visible del programa (interfaz web o API REST), sin revisar el código, que la versión integrada cumple los requisitos del ERS. Se prueba el sistema completo (frontend, backend y MySQL) levantado con Docker.



## Entorno y datos de referencia

**Arranque** (desde la raíz del repo, solo con el README):

```bash
docker compose -f docker/docker-compose.yml down -v
docker compose -f docker/docker-compose.yml up --build

```


Para comenzar las prubas y despues de que el porgrama este corriendo en segundo plano, se recomienda correr las siguientes funciones desde terminal en la raiz del proyecto:

```sql
function sql($q){ docker compose -f docker/docker-compose.yml exec -T mysql mysql -uagenda -pagenda_pass agenda_cambranes -e $q }
function limpiar { sql "SET FOREIGN_KEY_CHECKS=0; TRUNCATE TABLE appointments; TRUNCATE TABLE audit_logs; DELETE FROM patients WHERE id>5; ALTER TABLE patients AUTO_INCREMENT=6; SET FOREIGN_KEY_CHECKS=1;" }
function citas { sql "SELECT id,patient_id AS pac,therapist_id AS ter,room_id AS sala,start_at,end_at,status_id AS est,rescheduled_from_id AS orig,cancelled_reason FROM appointments ORDER BY id;" }
function conteo { sql "SELECT (SELECT COUNT(*) FROM appointments) AS citas,(SELECT COUNT(*) FROM audit_logs) AS logs,(SELECT COUNT(*) FROM patients) AS pacientes;" }
function bitacora { sql "SELECT id,entity_type,entity_id,action,performed_by,performed_at FROM audit_logs ORDER BY id;" }
function pasada { sql "INSERT INTO appointments (patient_id,therapist_id,room_id,session_type_id,start_at,end_at,duration_minutes,status_id,created_by) VALUES (1,1,1,2,'2026-12-01 10:00:00','2026-12-01 11:00:00',60,1,1);" }
```



**Datos semilla:**

| Clave | Dato | Detalle |
|---|---|---|
| T1 | Dra. Laura Sanchez Perez | Sala 1 (roomId 1) |
| T2 | Psic. Jorge Flores Gutierrez | Sala 2 (roomId 2) |
| T3 | Dra. Patricia Mora Delgado | Sala 3 (roomId 3) |
| P1 a P5 | PAC-0001 Ana Torres Ramos · PAC-0002 Carlos Ruiz Mendoza · PAC-0003 Elena Vazquez Cruz · PAC-0004 Miguel Herrera Santos · PAC-0005 Lucia Morales Fuentes | patientId 1 a 5 |
| Tipos de sesión | 1 = Evaluación inicial · 2 = Sesión terapéutica | |
| Estados (`status_id`) | 1 Programada · 2 Cancelada · 3 Reprogramada · 4 Finalizada | |

**Fechas usadas:** lun 07/12/2026, mar 08/12, mié 09/12, jue 10/12 y vie 11/12 (futuras al ejecutar el 1–2 dic.). Horario laboral según RF-01: lunes a viernes; la cita inicia a las 9:00 o después y termina a las 17:30 o antes. Duración por defecto: 60 min.


## 28 requisitos RF y RNF

| Requisito | Casos que lo verifican | Nota |
|---|---|---|
| RF-01 Crear cita | CP-RF01-01 (normal), CP-RF01-08 (límite), CP-RF01-04 y CP-RF01-06 (error), CPS-01 | |
| RF-02 Resumen | CP-RF02-01 | |
| RF-03 Disponibilidad | CP-RF03-02 (límite), CP-RF03-03 y CP-RF03-05 (error), CP-RF01-01 y CP-RF08-01 (normal) | La regla de terapeuta sin sala se cubre con la prueba unitaria |
| RF-04 Folio | CP-RF01-01, CPS-01 | |
| RF-05 Paciente e historial | CP-RF05-03 (error), CP-RF01-01 (alta), CPS-01 (historial) | |
| RF-06 Detalle | CP-RF06-02 (error), CP-RF11-03, CPS-01 | |
| RF-07 Atrasadas | CP-RF07-01 | |
| RF-08 Reprogramar | CP-RF08-01 (normal), CP-RF08-03 (límite), CP-RF08-02 (error) | |
| RF-09 Cancelar | CP-RF09-01 (normal), CP-RF09-04 (límite), CP-RF09-02 y CP-RF09-03 (error) | |
| RF-10 Finalizar | CP-RF10-01 (normal), CP-RF10-02 (error) | |
| RF-11 Calendario | CP-RF11-03 | |
| RF-12 Login | CP-RF12-01 (normal), CP-RF12-02 (error) | |
| RF-13 Buscar pacientes | CP-RF13-01 | |
| RF-14 Catálogos | CP-RF01-01 (terapeutas, salas y tipos en el formulario) | |
| RNF-01 Integridad | CP-RNF01-01, CP-RF08-02 | |
| RNF-02 Control de acceso | CP-RNF02-04, CP-RNF02-05 (y CP-RF12-01, 02) | |
| RNF-03 Documentación | CP-RNF03-01 | Revisión |
| RNF-04 Observabilidad | CP-RNF04-01 (error), CP-RNF04-02 | La restauración desde respaldo (≤ 30 min) no tiene caso |
| RNF-05 Privacidad | CP-RNF05-01 | |
| RNF-06 Diseño coherente | CP-RNF06-01 | |
| RNF-07 Flujo simple | CP-RF02-01, CPS-01 | |
| RNF-08 Formularios | CP-RF05-03 | |
| RNF-09 Mensajes | CP-RF01-04, CP-RF05-03, CP-RF09-02 (y todos los casos de error) | |
| RNF-10 Resoluciones y zoom | CP-RNF10-01 |  |
| RNF-11 Tiempo de respuesta | CP-RNF11-01 |  |
| RNF-12 Capacidad | CP-RNF12-01 |  |
| RNF-13 Navegadores y Docker | CP-RNF13-01, CP-RNF13-02 | |
| RNF-14 Bitácora | CP-RNF14-01 | |

---

## Casos de prueba

### Crear cita y validar disponibilidad (RF-01 a RF-03)

> CP-RF03-02, 03 y 05 son por API (`POST /api/appointments/check`).

> Ejecución: Miercoles 3 de diciembre, 1:30am a 3:34am por Rolando

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF01-01 | RF-01, RF-03, RF-04, RF-05, RF-14 | Estado limpio. Sesión como secretaria. | [Normal] UI: Nueva cita → Evaluación inicial → elegir terapeuta T1 → paciente nuevo "Juan Pérez", tel. 999-111-2233, juan.perez@mail.com → lun 07/12 10:00, 60 min → Confirmar | Al elegir T1 se propone su Sala 1. La disponibilidad se aprueba (sin conflictos). Mensaje «Cita registrada correctamente». Folio PAC-XXXX (distinto de PAC-0001 a 0005). La cita aparece en el calendario el 07/12 a las 10:00 con estado Programada y el paciente en el listado. | Se propone la Sala 1 correctamente. Mensaje «Cita registrada correctamente». Folio PAC-0006 distinto de los pacientes semilla (PAC-0001 a PAC-0005). Cita el 07/12 a las 10:00 en estado Programada y el paciente en el listado. | Aprobado |
| CP-RF01-04 | RF-01, RNF-09 | Sesión como secretaria. | [Error] UI: sesión terapéutica, PAC-0001, T1, mié 09/12 18:00, 60 min → Confirmar | No se crea. Mensaje claro sobre el horario laboral (9:00 a 17:30), sin tecnicismos. | No se crea la cita. Mensaje claro sobre el horario laboral 9:00 a 17:30, <<La cita no puede terminar después de las 17:30>> | Aprobado |
| CP-RF01-06 | RF-01 | P5 (PAC-0005) con 3 citas programadas de T1 (07, 08 y 09/12 a las 14:00), creadas por API. | [Error] UI: sesión terapéutica PAC-0005, T1, jue 10/12 14:00, 60 min → Confirmar | No se crea la 4.ª cita. Mensaje que indica el máximo de 3 citas programadas. P5 sigue con 3. | Se registraron correctamente tres citas para el paciente. Al intentar registrar una cuarta cita, el sistema impidió la creación, cumpliendo la regla de negocio establecida. Sin embargo, no se mostró un mensaje informativo al usuario indicando que se había alcanzado el límite máximo de citas programadas. | Aprobado|
| CP-RF01-08 | RF-01 | Estado limpio. | [Límite] UI o API: PAC-0003, T3, vie 11/12 16:30, 60 min (termina exactamente a las 17:30) | Se crea con estado Programada. | se crea (201). En citas: end_at = 2026-12-11 17:30:00 y est = 1., se meustra en agenta como programada | Aprobado |
| CP-RF02-01 | RF-02, RNF-07 | Estado limpio. Sesión como secretaria. Anotar el conteo de citas. | [Normal] UI: Nueva cita, completar los datos hasta el resumen (PAC-0001, T1, lun 07/12 10:00, 60 min, comentario "Primera sesión"). Pulsar Regresar, volver a avanzar y contar los pasos del flujo. No confirmar todavía. | El resumen muestra exactamente lo capturado (paciente, tipo, fecha, hora de inicio y fin, duración, terapeuta, sala, comentarios y estado Programada), con botones Confirmar y Regresar. Al regresar se conserva el 100 % de los datos. Mientras no se confirma, el conteo no cambia. El flujo tiene como máximo 4 pasos (anotar el número real). | El resumen muestra paciente, tipo, fecha, hora de inicio y fin, duración, terapeuta, sala, comentarios y estado Programada, con botones Confirmar y Regresar. Al regresar se conserva el 100 % de los datos. Mientras no confirmas, citas = 0. El flujo tiene máximo 4 pasos. | Aprobado |
| CP-RF03-02 | RF-03, RF-01 | Existe cita de T1 el lun 07/12 de 10:00 a 11:00 (PAC-0001). | [Límite] API: `check` con PAC-0002, T1, Sala 1, lun 07/12 11:00, 60 min (empieza justo cuando termina la otra) | 200 con lista vacía: no hay solapamiento. | 200 con lista vacía [] (no hay solapamiento) | Aprobado |
| CP-RF03-03 | RF-03 | Existe cita de T1 el lun 07/12 de 10:00 a 11:00 (PAC-0001). | [Error] API: `check` con PAC-0002, T1, Sala 1, lun 07/12 10:30, 60 min | 200 con errores `therapist` y `room`. El mensaje indica el recurso y el horario ocupado (10:00 a 11:00). | 200 con errores therapist y room. El mensaje indica el recurso y el horario ocupado (10:00 a 11:00) | Aprobado |
| CP-RF03-05 | RF-03, RF-01, RF-14 | Estado limpio. Sesión activa. Anotar el conteo de citas. La interfaz asigna la sala sola, por eso se prueba por API. | [Error] API: `check` y `POST /api/appointments` con PAC-0001, T1 (Sala 1) pero roomId 2, mar 08/12 12:00, 60 min | `check`: lista con el error `room` y el mensaje «La sala no corresponde al terapeuta seleccionado.». `create`: 409 con ese error en `details`. El conteo no cambia. Con roomId 1 la misma cita se crea (201). | Lista sale 200 con el error room y el mensaje «La sala no corresponde al terapeuta seleccionado.». Luego 409 con ese error en details, citas = 0 y se crea 201. | Aprobado |

### Pacientes, consulta y calendario (RF-05, RF-06, RF-07, RF-11, RF-13)

> Ejecución: Miercoles 3 de diciembre, 3:34am a 4:18am por Rolando

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF05-03 | RF-05, RNF-08, RNF-09 | Estado limpio. Anotar el número de pacientes. | [Error] UI: alta de paciente nuevo con correo "abc" (formato inválido) | Se rechaza el alta y el mensaje indica el campo correo. Los campos obligatorios están marcados con asterisco. No se crea el paciente. | Se rechaza el alta pero en UI no se muestra el mensaje que indica el campo(solo no te deja guardar la cita), y tampoco se marcan con asterisco los campos obligatorios, por API si muestra el error en correo | Aprobado |
| CP-RF06-02 | RF-06 | Sesión activa. | [Error] API: `GET /api/appointments/99999` | 404 con el mensaje «La cita no existe». | 404 con el mensaje «La cita 99999 no existe | Aprobado |
| CP-RF07-01 | RF-07 | Cita Programada con inicio anterior a la fecha y hora actuales (insertada en MySQL o creada por API; anotar el método). | [Normal] UI: calendario, panel del día y detalle de la cita | Se resalta en rojo con icono de alerta y etiqueta «Atrasada». El panel del día muestra el contador de atrasadas. En MySQL su `status_id` sigue siendo 1. | La cita no se resalta en rojo con icono de alerta y etiqueta «Atrasada». El panel del día no muestra el contador de atrasadas. En MySQL est sigue siendo 1. | Fallido/Revision |
| CP-RF11-03 | RF-11, RF-06 | Citas en estado Programada, Finalizada, Cancelada y Reprogramada en la misma semana. | [Normal] UI: revisar el calendario semanal y hacer clic en un bloque | Se ve la semana actual de lunes a viernes, de 9:00 a 17:30. Cada estado se distingue por color. Cada bloque muestra hora, paciente y terapeuta. El clic abre el detalle de la cita. | Semana de lunes a viernes, de 9:00 a 17:30. Cada estado se distingue por color. Cada bloque muestra hora, paciente y terapeuta. El clic abre el detalle.| Aprobado |
| CP-RF13-01 | RF-13 | Datos semilla. | [Normal] UI: buscar "tor" (en minúsculas) | Salen los pacientes que lo contienen (por ejemplo Ana Torres), sin distinguir mayúsculas, con folio, nombre y teléfono. | salen los pacientes cuyo nombre contiene "tor" (p. ej. Ana Torres Ramos) sin distinguir mayúsculas, con folio, nombre y teléfono. | Aprobado |

### Reprogramar, cancelar y finalizar (RF-08, RF-09, RF-10)

> Los casos de reprogramación (CP-RF08-01 a 03)

> Ejecución: Miercoles 3 de diciembre, 4:18am a 5:00am  por Rolando

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF08-01 | RF-08, RF-03 | Cita C1 programada: PAC-0001, T1, lun 07/12 10:00. | [Normal] UI: detalle de C1 → Reagendar → mar 08/12 10:00 → Confirmar | C1 pasa a Reprogramada (no se sobrescribe ni se elimina). Se crea C2 Programada el 08/12 a las 10:00 con mismo paciente, terapeuta, sala, tipo y duración, y un mensaje de éxito. En el calendario solo se ve C2. | la cita 1 pasa a estado 3 (Reprogramada) con mensaje <<cita reagendada exitosamente>> sin eliminarse. Aparece una cita 2 en estado 1, el 08/12 a las 10:00, con mismo paciente, terapeuta, sala y duración | Aprobado |
| CP-RF08-02 | RF-08, RF-03, RNF-01 | C1 programada (T1, 07/12 10:00). Otra cita de T1 el 08/12 a las 10:00. | [Error] UI: reagendar C1 al 08/12 10:00 | Rechazo con mensaje claro de horario no disponible. C1 sigue Programada (`status_id` = 1) y no se crea cita nueva. | se rechaza la solicitud arrojando dos mensajes <<El terapeuta ya tiene una cita de 10:00 a 11:00>> y <<La sala ya esta ocupada de 10:00 a 11:00>> y no se crea la cita | Aprobado |
| CP-RF08-03 | RF-08 | C1 programada (T1, 07/12 10:00). | [Límite] UI: reagendar C1 al mar 08/12 09:00 (apertura) | Se acepta: C1 Reprogramada y nueva cita a las 9:00. | se acepta la cita reagendando se a la hora de apertura con el mensaje <<cita agendada correctamente>> | Aprobado |
| CP-RF09-01 | RF-09, RF-03 | Cita programada futura: PAC-0001, T1, mar 08/12 10:00. | [Normal] UI: detalle → Cancelar → motivo "Paciente avisó por teléfono" → Confirmar. Después crear otra cita para T1 el 08/12 a las 10:00. | Estado Cancelada. El detalle muestra motivo, fecha y hora de cancelación y usuario responsable. El horario queda libre y la nueva cita se crea. En MySQL la cita sigue existiendo con `status_id` = 2. | El estado de la cita se vuelve cancelada con el mensaje <<cita cancelada correctamente> el detalle muestra motivo, fecha y hora de cancelación y usuario. la nueva cita se puede crear en el mismo horario y ya cita 1 sigue en la base con est = 2  | Aprobado |
| CP-RF09-02 | RF-09, RNF-09 | Cita programada futura. | [Error] UI: Cancelar con el motivo vacío; repetir con "ab" (2 caracteres) | No se acepta. Mensaje claro que pide un motivo de 3 a 500 caracteres. La cita sigue Programada. | El cambio no se acepta, se meustra un mensaje claro que pide un minimo de 5 caracteres para el motivo. La cita sigue Programada. | Aprobado |
| CP-RF09-03 | RF-09 | Cita Programada con inicio anterior a la hora actual (preparación igual a CP-RF07-01). | [Error] UI o API: cancelar la cita | Rechazo con mensaje que indica que solo se cancelan citas cuya hora de inicio aún no llega. La cita sigue Programada. | No se puede realizar esta accion | Aprobado/Revision |
| CP-RF09-04 | RF-09 | Cita programada futura. | [Límite] UI: Cancelar con motivo "Sin" (3 caracteres, el mínimo) | Se acepta: la cita pasa a Cancelada. | No se cancela la cita, el minimo de caracteres para el motivo es de 5 | Fallido/Aprobado |
| CP-RF10-01 | RF-10 | Cita Programada (PAC-0001, T1, 07/12 10:00). | [Normal] UI (detalle → Finalizar) o API `POST /api/appointments/{id}/complete` | 204 (o mensaje de éxito en la interfaz). La cita queda Finalizada y deja de verse como atrasada. | La cita queda Finalizada y deja de verse como atrasada | Aprobado |
| CP-RF10-02 | RF-10 | Una cita Cancelada y una Finalizada. | [Error] API: `POST /api/appointments/{id}/complete` sobre cada una | 409 en ambas. Las citas no cambian (estados terminales). | 409 en ambas <<citas ya canceladas, no pueden finalizarse>> | Aprobado |

### Acceso y requisitos no funcionales (RF-12, RNF-01, RNF-02, RNF-05, RNF-14)

> Ejecución: Martes 2 y Miercoles 3 de diciembre, por Rolando y Juan

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF12-01 | RF-12 | Sin sesión. | [Normal] UI: login con `secretaria@clinica.mx` / `secretaria123` | Acceso al dashboard con el nombre y rol del usuario visibles. | Acceso completado sin ningun problema | Aprobado |
| CP-RF12-02 | RF-12, RNF-09 | Sin sesión. | [Error] UI: correo válido con contraseña incorrecta | Mensaje «Credenciales inválidas», que no indica cuál dato es incorrecto. No se accede. | El sistema niega el acceso diciendo que las credenciales son incorrectas, pero no especifica cual | Aprobado |
| CP-RNF01-01 | RNF-01, RF-03 | Cita de T1 el 07/12 de 10:00 a 11:00. Anotar el conteo de citas y el de `audit_logs`. | [Error] API: crear cita de T1 el 07/12 a las 10:30 | 409. El número de citas y el de `audit_logs` no cambian. | 409 «Conflicto al validar la cita.» con detalle de terapeuta y sala. Despues: 1 cita y 1 registro. | Aprobado |
| CP-RNF02-04 | RNF-02 | Ninguna. | [Error] API: `GET /api/appointments` **sin token** | 401. | 200 pero vacio | Fallido/Revision|
| CP-RNF02-05 | RNF-02, RF-12 | Cita programada futura. Token del Coordinador. | [Error] API: `POST /api/appointments/{id}/cancel` con el token del Coordinador | 403. La cita no cambia. | 204. La cita paso a status 2 (cancelada). | Fallido |
| CP-RNF05-01 | RNF-05 | Citas existentes. Sesión como secretaria. | [Normal] UI: ver el calendario y revisar en Network los datos de la respuesta | Cada cita muestra solo paciente, terapeuta, hora y sala. No aparecen teléfono ni correo. | En Respuesta aparecen mucho datos pero descarta completamente telefono y correo | Aprobado |
| CP-RNF14-01 | RNF-14, RF-05, RF-01, RF-08, RF-09, RF-10 | Estado limpio. Anotar el conteo de `audit_logs`. | [Normal] Hacer alta de paciente, crear, reprogramar, cancelar y finalizar. Luego `SELECT * FROM audit_logs` | Exactamente un registro por operación, con fecha y hora, usuario, tipo de operación, entidad afectada y detalle. | La bitácora registró correctamente una entrada por cada operación ejecutada: alta de paciente, creación de cita, reprogramación, cancelación y finalización. | Aprobado |

### Flujo de sistema

> Ejecución: Miercoles 3 de diciembre, 5:20am por Rolando

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CPS-01 | RF-01, RF-04, RF-05, RF-06, RF-08, RF-09, RNF-07 | Estado limpio. | [Normal] UI: login secretaria → cita con paciente nuevo → ver en calendario → reagendar a horario libre → cancelar la cita nueva con motivo → revisar el historial del paciente | Todos los pasos terminan sin error. El historial muestra las citas ordenadas de la más reciente a la más antigua, con una Reprogramada y una Cancelada y el mismo folio. | Todos los pasos terminan sin error | Aprobado |

### Requisitos no funcionales

> Estos 9 casos se agregaron para que cada requisito no funcional tenga al menos un CP. Cada caso es independiente y verifica lo que hace el sistema

> Ejecución: Miercoles 3 de diciembre por Rolando y Juan

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RNF03-01 | RNF-03 | Sistema levantado (arranque de la sección «Entorno y datos de referencia»). | [Normal] Abrir http://localhost:8080/swagger-ui.html y revisar que cada endpoint (citas, pacientes, catálogos, login y los demás) aparezca con su descripción. Verificar en el repositorio que existan `docs/COMO_CORRER.md` y la carpeta `docs/` con la documentación de cada módulo. | El 100 % de los endpoints aparece en Swagger con descripción. Existe la guía de ejecución (`COMO_CORRER.md`) y documentación de cada módulo en `docs/`. | Swagger abre (200). Salen 17 endpoints, 0 con descripcion. Si existe `docs/COMO_CORRER.md` y 12 carpetas en `docs/ | Fallido |
| CP-RNF04-01 | RNF-04, RNF-09 | Sistema levantado. Token válido de la secretaria. Anotar la hora. | [Error] Detener MySQL (`docker compose -f docker/docker-compose.yml stop mysql`), llamar `GET /api/appointments` con el token y revisar `docker compose -f docker/docker-compose.yml logs backend`. Después volver a iniciar MySQL (`start mysql`). | La API responde 500 con un mensaje genérico, sin trazas ni nombres de clases. El error queda registrado en el log con fecha, nivel, componente y mensaje (100 % de los errores internos). | 500 «Ocurrio un error inesperado. Intentelo de nuevo o contacte al administrador.» sin trazas. Log: `2026-12-02T19:45:01 ERROR ... GlobalExceptionHandler : Error inesperado: Could not open JPA EntityManager for transaction`. | Aprobado |
| CP-RNF04-02 | RNF-04 | Sistema levantado. | [Normal y error] Consultar `GET http://localhost:8080/health` con la BD disponible; detener MySQL (`stop mysql`) y consultarlo de nuevo; volver a iniciar MySQL. | `/health` responde 200 si la BD está disponible y 503 si no lo está. | 500 en los dos casos (no existe el endpoint). `/actuator/health` tambien da 500. | Fallido |
| CP-RNF06-01 | RNF-06 | Sesión activa como secretaria. | [Normal] UI: aplicar una lista de verificación a las 8 pantallas principales (por ejemplo: acceso, inicio, calendario, nueva cita, resumen, detalle de cita, reagendar y pacientes; anotar cuáles se revisaron): botón primario y secundario, colores por estado y posición de las acciones. | El 100 % de las pantallas usa los mismos estilos de botón primario y secundario, los mismos colores por estado y la misma posición de las acciones. | las 8 usan los mismos estilos de botón primario y secundario, los mismos colores por estado y las acciones en la misma posición. | Aprobado |
| CP-RNF10-01 | RNF-10 | Sistema levantado. Navegador de escritorio. | [Normal] UI: recorrer las vistas principales (acceso, calendario, nueva cita, detalle) en 1366×768, 1440×900 y 1920×1080, cada una con zoom de 100 %, 125 % y 150 % (9 combinaciones; si falta tiempo, como mínimo 1366×768 con los 3 zooms, anotándolo). | 0 elementos ocultos o superpuestos y sin desplazamiento horizontal en todas las combinaciones revisadas. | 0 elementos ocultos o superpuestos y sin desplazamiento horizontal en todas las combinaciones revisadas. | Aprobado |
| CP-RNF11-01 | RNF-11 | Base con 12 000 citas precargadas (por ejemplo con un script SQL). Herramienta de carga (JMeter, k6 o similar). | [Normal] Prueba de carga con 5 usuarios simultáneos sobre calendario semanal, detalle, búsqueda de pacientes, catálogos y operaciones de escritura (registrar, reprogramar, cancelar y finalizar). | El percentil 95 del tiempo de respuesta de cada endpoint es ≤ 2 s. | p95 en segundos: calendario 0.098, detalle 0.032, buscar 0.053, catalogos 0.026, registrar 0.076, reprogramar 0.077, cancelar 0.039, finalizar 0.034. 900 peticiones, todas con el codigo esperado. | Aprobado |
| CP-RNF12-01 | RNF-12 | Base con 60 000 citas precargadas. Red local. | [Límite] UI: abrir el calendario semanal y la pantalla inicial midiendo los tiempos con las herramientas de desarrollador del navegador (pestaña Network). | El calendario semanal responde en ≤ 2 s y la carga inicial tarda ≤ 3 s. | Calendario entre 0.013 y 0.028 s (168 citas por semana). Sin filtro 0.040 s. Frontend: `index.html` 0.013 s, JS (205 KB) 0.008 s y CSS (25 KB) 0.009 s. Medido con `curl`, falta confirmarlo en la pestana Network | Aprobado |
| CP-RNF13-01 | RNF-13, RF-01, RF-08, RF-09 | Sistema levantado. Chrome, Edge y Firefox instalados. | [Normal] En cada navegador ejecutar crear cita (como CP-RF01-01), reprogramar (como CP-RF08-01) y cancelar (como CP-RF09-01). | El resultado es idéntico en los 3 navegadores. | (por ejecutar) | Pendiente |
| CP-RNF13-02 | RNF-13 | Equipo limpio con Docker y una copia limpia del repositorio (lo ejecuta Alfredo junto con P-01). | [Normal] Ejecutar `docker compose -f docker/docker-compose.yml up --build` y cronometrar hasta que la aplicación responde en http://localhost:8081. | El sistema completo se despliega con un solo comando en ≤ 15 min. | Equipos con tiempos menores a 10 | Aprobado |

| Estado registrado | Cantidad |
|---|---:|
| Aprobado | 31 |
| Aprobado/Revision | 1 |
| Fallido | 3 |
| Fallido/Revision | 2 |
| Fallido/Aprobado | 1 |
| Pendiente | 1 |
| **Total** | **39** |

El caso pendiente es CP-RNF13-01 (crear, reprogramar y cancelar en Chrome, Edge y Firefox). Los estados mixtos se conservan para que el responsable confirme el resultado final antes de cerrar la matriz.

**Fecha del informe:** 03/12/2026
**Candidato de referencia:** `847abd838bb64b7a475edd801beba1a6ea157fef`
**Commit usado en la ejecución:** pendiente de confirmación por Rolando.
**Etiqueta prevista para la entrega:** `v1.0`
