# Plan de pruebas de caja negra

**Proyecto:** Agenda de citas · Clínica de psicología UADY

**Versión del plan:** 3 (30 casos, borrador sin ejecutar)

**Responsable del plan:** Rolando Cabrera (Ronnie) · Issue ISS02 / P-03 (#5)

**Colaboran:** Diego (casos de reprogramación, RF-08) · Juan (matriz de trazabilidad)

**Fuente de requisitos:** ERS v1.0 del 19/11/2026 alojado en la plataforma es.uady, correspondiente a la entrega 1 (`Equipo1_ERS_PF.pdf`): 28 requisitos, 14 RF y 14 RNF.

**Estado:** todos los "Resultado obtenido" y "Estado" se llenan al ejecutar.

---

## Objetivo y alcance

Verificar desde el comportamiento visible del programa (interfaz web o API REST), sin revisar el código, que la versión integrada cumple los requisitos del ERS. Se prueba el sistema completo (frontend, backend y MySQL) levantado con Docker.

El plan se limita a **30 casos**, elegidos porque cada uno verifica varios requisitos a la vez y son sencillos de ejecutar. Los requisitos funcionales principales (RF-01, RF-03, RF-08 y RF-09) tienen caso normal, límite y de error. Los demás requisitos funcionales tienen casos normales y de error representativos. Los requisitos que no tienen caso de caja negra se justifican en la sección 7.



## Entorno y datos de referencia

**Arranque** (desde la raíz del repo, solo con el README):

```bash
docker compose -f docker/docker-compose.yml down -v
docker compose -f docker/docker-compose.yml up --build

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
| RNF-03 Documentación | Sin caso de caja negra | Revisión técnica |
| RNF-04 Observabilidad | Sin caso de caja negra | Revisión técnica |
| RNF-05 Privacidad | CP-RNF05-01 | |
| RNF-06 Diseño coherente | Sin caso de caja negra | Revisión técnica | 
| RNF-07 Flujo simple | CP-RF02-01, CPS-01 | |
| RNF-08 Formularios | CP-RF05-03 | |
| RNF-09 Mensajes | CP-RF01-04, CP-RF05-03, CP-RF09-02 (y todos los casos de error) | |
| RNF-10 Resoluciones y zoom | Sin caso de caja negra | No verificado |
| RNF-11 Tiempo de respuesta | Sin caso de caja negra | No verificado |
| RNF-12 Capacidad | Sin caso de caja negra | No verificado |
| RNF-13 Navegadores y Docker | Sin caso de caja negra | Verificación parcial |
| RNF-14 Bitácora | CP-RNF14-01 | |

---

## Casos de prueba

### Crear cita y validar disponibilidad (RF-01 a RF-03)

> CP-RF03-02, 03 y 05 son por API (`POST /api/appointments/check` valida sin guardar).

> Ejecución: (pendiente)

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF01-01 | RF-01, RF-03, RF-04, RF-05, RF-14 | Estado limpio. Sesión como secretaria. | [Normal] UI: Nueva cita → Evaluación inicial → elegir terapeuta T1 → paciente nuevo "Juan Pérez", tel. 999-111-2233, juan.perez@mail.com → lun 07/12 10:00, 60 min → Confirmar | Al elegir T1 se propone su Sala 1. La disponibilidad se aprueba (sin conflictos). Mensaje «Cita registrada correctamente». Folio PAC-XXXX (distinto de PAC-0001 a 0005). La cita aparece en el calendario el 07/12 a las 10:00 con estado Programada y el paciente en el listado. | (por ejecutar) | Pendiente |
| CP-RF01-04 | RF-01, RNF-09 | Sesión como secretaria. | [Error] UI: sesión terapéutica, PAC-0001, T1, mié 09/12 18:00, 60 min → Confirmar | No se crea. Mensaje claro sobre el horario laboral (9:00 a 17:30), sin tecnicismos. | (por ejecutar) | Pendiente |
| CP-RF01-06 | RF-01 | P5 (PAC-0005) con 3 citas programadas de T1 (07, 08 y 09/12 a las 14:00), creadas por API. | [Error] UI: sesión terapéutica PAC-0005, T1, jue 10/12 14:00, 60 min → Confirmar | No se crea la 4.ª cita. Mensaje que indica el máximo de 3 citas programadas. P5 sigue con 3. | (por ejecutar) | Pendiente |
| CP-RF01-08 | RF-01 | Estado limpio. | [Límite] UI o API: PAC-0003, T3, vie 11/12 16:30, 60 min (termina exactamente a las 17:30) | Se crea con estado Programada. | (por ejecutar) | Pendiente |
| CP-RF02-01 | RF-02, RNF-07 | Estado limpio. Sesión como secretaria. Anotar el conteo de citas. | [Normal] UI: Nueva cita, completar los datos hasta el resumen (PAC-0001, T1, lun 07/12 10:00, 60 min, comentario "Primera sesión"). Pulsar Regresar, volver a avanzar y contar los pasos del flujo. No confirmar todavía. | El resumen muestra exactamente lo capturado (paciente, tipo, fecha, hora de inicio y fin, duración, terapeuta, sala, comentarios y estado Programada), con botones Confirmar y Regresar. Al regresar se conserva el 100 % de los datos. Mientras no se confirma, el conteo no cambia. El flujo tiene como máximo 4 pasos (anotar el número real). | (por ejecutar) | Pendiente |
| CP-RF03-02 | RF-03, RF-01 | Existe cita de T1 el lun 07/12 de 10:00 a 11:00 (PAC-0001). | [Límite] API: `check` con PAC-0002, T1, Sala 1, lun 07/12 11:00, 60 min (empieza justo cuando termina la otra) | 200 con lista vacía: no hay solapamiento. | (por ejecutar) | Pendiente |
| CP-RF03-03 | RF-03 | Existe cita de T1 el lun 07/12 de 10:00 a 11:00 (PAC-0001). | [Error] API: `check` con PAC-0002, T1, Sala 1, lun 07/12 10:30, 60 min | 200 con errores `therapist` y `room`. El mensaje indica el recurso y el horario ocupado (10:00 a 11:00). | (por ejecutar) | Pendiente |
| CP-RF03-05 | RF-03, RF-01, RF-14 | Estado limpio. Sesión activa. Anotar el conteo de citas. La interfaz asigna la sala sola, por eso se prueba por API. | [Error] API: `check` y `POST /api/appointments` con PAC-0001, T1 (Sala 1) pero roomId 2, mar 08/12 12:00, 60 min | `check`: lista con el error `room` y el mensaje «La sala no corresponde al terapeuta seleccionado.». `create`: 409 con ese error en `details`. El conteo no cambia. Con roomId 1 la misma cita se crea (201). | (por ejecutar) | Pendiente |

### Pacientes, consulta y calendario (RF-05, RF-06, RF-07, RF-11, RF-13)

> Ejecución: (pendiente)

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF05-03 | RF-05, RNF-08, RNF-09 | Estado limpio. Anotar el número de pacientes. | [Error] UI: alta de paciente nuevo con correo "abc" (formato inválido) | Se rechaza el alta y el mensaje indica el campo correo. Los campos obligatorios están marcados con asterisco. No se crea el paciente. | (por ejecutar) | Pendiente |
| CP-RF06-02 | RF-06 | Sesión activa. | [Error] API: `GET /api/appointments/99999` | 404 con el mensaje «La cita no existe». | (por ejecutar) | Pendiente |
| CP-RF07-01 | RF-07 | Cita Programada con inicio anterior a la fecha y hora actuales (insertada en MySQL o creada por API; anotar el método). | [Normal] UI: calendario, panel del día y detalle de la cita | Se resalta en rojo con icono de alerta y etiqueta «Atrasada». El panel del día muestra el contador de atrasadas. En MySQL su `status_id` sigue siendo 1. | (por ejecutar) | Pendiente |
| CP-RF11-03 | RF-11, RF-06 | Citas en estado Programada, Finalizada, Cancelada y Reprogramada en la misma semana. | [Normal] UI: revisar el calendario semanal y hacer clic en un bloque | Se ve la semana actual de lunes a viernes, de 9:00 a 17:30. Cada estado se distingue por color. Cada bloque muestra hora, paciente y terapeuta. El clic abre el detalle de la cita. | (por ejecutar) | Pendiente |
| CP-RF13-01 | RF-13 | Datos semilla. | [Normal] UI: buscar "tor" (en minúsculas) | Salen los pacientes que lo contienen (por ejemplo Ana Torres), sin distinguir mayúsculas, con folio, nombre y teléfono. | (por ejecutar) | Pendiente |

### Reprogramar, cancelar y finalizar (RF-08, RF-09, RF-10)

> Los casos de reprogramación (CP-RF08-01 a 03)

> Ejecución: (pendiente)

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF08-01 | RF-08, RF-03 | Cita C1 programada: PAC-0001, T1, lun 07/12 10:00. | [Normal] UI: detalle de C1 → Reagendar → mar 08/12 10:00 → Confirmar | C1 pasa a Reprogramada (no se sobrescribe ni se elimina). Se crea C2 Programada el 08/12 a las 10:00 con mismo paciente, terapeuta, sala, tipo y duración, y un mensaje de éxito. En el calendario solo se ve C2. | (por ejecutar) | Pendiente |
| CP-RF08-02 | RF-08, RF-03, RNF-01 | C1 programada (T1, 07/12 10:00). Otra cita de T1 el 08/12 a las 10:00. | [Error] UI: reagendar C1 al 08/12 10:00 | Rechazo con mensaje claro de horario no disponible. C1 sigue Programada (`status_id` = 1) y no se crea cita nueva. | (por ejecutar) | Pendiente |
| CP-RF08-03 | RF-08 | C1 programada (T1, 07/12 10:00). | [Límite] UI: reagendar C1 al mar 08/12 09:00 (apertura) | Se acepta: C1 Reprogramada y nueva cita a las 9:00. | (por ejecutar) | Pendiente |
| CP-RF09-01 | RF-09, RF-03 | Cita programada futura: PAC-0001, T1, mar 08/12 10:00. | [Normal] UI: detalle → Cancelar → motivo "Paciente avisó por teléfono" → Confirmar. Después crear otra cita para T1 el 08/12 a las 10:00. | Estado Cancelada. El detalle muestra motivo, fecha y hora de cancelación y usuario responsable. El horario queda libre y la nueva cita se crea. En MySQL la cita sigue existiendo con `status_id` = 2. | (por ejecutar) | Pendiente |
| CP-RF09-02 | RF-09, RNF-09 | Cita programada futura. | [Error] UI: Cancelar con el motivo vacío; repetir con "ab" (2 caracteres) | No se acepta. Mensaje claro que pide un motivo de 3 a 500 caracteres. La cita sigue Programada. | (por ejecutar) | Pendiente |
| CP-RF09-03 | RF-09 | Cita Programada con inicio anterior a la hora actual (preparación igual a CP-RF07-01). | [Error] UI o API: cancelar la cita | Rechazo con mensaje que indica que solo se cancelan citas cuya hora de inicio aún no llega. La cita sigue Programada. | (por ejecutar) | Pendiente |
| CP-RF09-04 | RF-09 | Cita programada futura. | [Límite] UI: Cancelar con motivo "Sin" (3 caracteres, el mínimo) | Se acepta: la cita pasa a Cancelada. | (por ejecutar) | Pendiente |
| CP-RF10-01 | RF-10 | Cita Programada (PAC-0001, T1, 07/12 10:00). | [Normal] UI (detalle → Finalizar) o API `POST /api/appointments/{id}/complete` | 204 (o mensaje de éxito en la interfaz). La cita queda Finalizada y deja de verse como atrasada. | (por ejecutar) | Pendiente |
| CP-RF10-02 | RF-10 | Una cita Cancelada y una Finalizada. | [Error] API: `POST /api/appointments/{id}/complete` sobre cada una | 409 en ambas. Las citas no cambian (estados terminales). | (por ejecutar) | Pendiente |

### Acceso y requisitos no funcionales (RF-12, RNF-01, RNF-02, RNF-05, RNF-14)

> Ejecución: (pendiente)

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-RF12-01 | RF-12 | Sin sesión. | [Normal] UI: login con `secretaria@clinica.mx` / `secretaria123` | Acceso al dashboard con el nombre y rol del usuario visibles. | (por ejecutar) | Pendiente |
| CP-RF12-02 | RF-12, RNF-09 | Sin sesión. | [Error] UI: correo válido con contraseña incorrecta | Mensaje «Credenciales inválidas», que no indica cuál dato es incorrecto. No se accede. | (por ejecutar) | Pendiente |
| CP-RNF01-01 | RNF-01, RF-03 | Cita de T1 el 07/12 de 10:00 a 11:00. Anotar el conteo de citas y el de `audit_logs`. | [Error] API: crear cita de T1 el 07/12 a las 10:30 | 409. El número de citas y el de `audit_logs` no cambian. | (por ejecutar) | Pendiente |
| CP-RNF02-04 | RNF-02 | Ninguna. | [Error] API: `GET /api/appointments` **sin token** | 401. | (por ejecutar) | Pendiente |
| CP-RNF02-05 | RNF-02, RF-12 | Cita programada futura. Token del Coordinador. | [Error] API: `POST /api/appointments/{id}/cancel` con el token del Coordinador | 403. La cita no cambia. | (por ejecutar) | Pendiente |
| CP-RNF05-01 | RNF-05 | Citas existentes. Sesión como secretaria. | [Normal] UI: ver el calendario y revisar en Network los datos de la respuesta | Cada cita muestra solo paciente, terapeuta, hora y sala. No aparecen teléfono ni correo. | (por ejecutar) | Pendiente |
| CP-RNF14-01 | RNF-14, RF-05, RF-01, RF-08, RF-09, RF-10 | Estado limpio. Anotar el conteo de `audit_logs`. | [Normal] Hacer alta de paciente, crear, reprogramar, cancelar y finalizar. Luego `SELECT * FROM audit_logs` | Exactamente un registro por operación, con fecha y hora, usuario, tipo de operación, entidad afectada y detalle. | (por ejecutar) | Pendiente |

### Flujo de sistema

> Ejecución: fecha (pendiente)

| ID | Requisito | Precondición | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CPS-01 | RF-01, RF-04, RF-05, RF-06, RF-08, RF-09, RNF-07 | Estado limpio. | [Normal] UI: login secretaria → cita con paciente nuevo → ver en calendario → reagendar a horario libre → cancelar la cita nueva con motivo → revisar el historial del paciente | Todos los pasos terminan sin error. El historial muestra las citas ordenadas de la más reciente a la más antigua, con una Reprogramada y una Cancelada y el mismo folio. | (por ejecutar) | Pendiente |

## 7. Requisitos sin caso de caja negra y complementos

Propuesta de situación para la matriz (la decisión final es del equipo y de Juan):

| Requisito | Situación propuesta | Motivo |
|---|---|---|
| RNF-03 Documentación | Verificado por revisión técnica | Existen README, `docs/COMO_CORRER.md`, Swagger y `docs/`. El Javadoc HTML lo genera César (P-04) y el arranque desde una copia limpia lo prueba Alfredo (P-01). |
| RNF-06 Diseño coherente | Verificado por revisión técnica | Se revisan los estilos compartidos de la interfaz. |
| RNF-10 Resoluciones y zoom | No verificado | No se contó con las tres resoluciones y los tres niveles de zoom; también quedó pendiente en el prototipo. |
| RNF-11 Tiempo de respuesta | No verificado | No se armó la prueba de carga (5 usuarios y 12 000 citas). |
| RNF-12 Capacidad | No verificado | No se precargaron 60 000 citas. |
| RNF-13 Navegadores y Docker | Verificación parcial | Alfredo comprueba que levanta con un solo comando (P-01). No se probó en Chrome, Edge y Firefox. |

## Resumen de resultados (completar tras la ejecución final)

| Estado | Cantidad |
|---|---|
| Aprobado | |
| Fallido (corregido y repetido) | |
| Fallido (justificado) | |
| Pendiente | |
| **Total** | 30 |

**Fecha de la ejecución final:** (pendiente) · **Etiqueta:** v1.0
