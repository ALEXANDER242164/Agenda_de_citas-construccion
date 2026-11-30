# Insumos para la matriz y el plan de caja negra

Para: Rolando (P-03, plan de caja negra)
De: Juan (P-05, matriz de trazabilidad)
Fecha: 30 nov 2026 · Codigo revisado: `main` (`dc4e81b`) + PR #10

Este documento junta, por cada requisito, las clases y metodos que lo implementan, los CP que ya existen y las pruebas unitarias que lo cubren. Sirve para que armes el plan de caja negra y para que yo cierre la matriz con los mismos IDs.

**Fuente de requisitos:** el ERS v1.0 que entregamos al profe el 19/11/2026 (`Equipo1_ERS_PF.docx`). Son **28 requisitos: 14 RF y 14 RNF**. La carpeta `docs/02_requirements/requirements/` solo tiene 19 (los de la primera entrega), le faltan RF-10 a RF-14 y RNF-11 a RNF-14. Los IDs de RF-01 a RF-09 y RNF-01 a RNF-10 son los mismos en los dos.

Los CP existentes estan en `docs/07_functional_testing/functional_test_cases.md`. Se escribieron para el prototipo con `localStorage`, asi que hay que volver a ejecutarlos contra backend + MySQL. Si un CP sigue representando el mismo escenario, se reutiliza su ID.

Rutas de codigo relativas a `backend/src/main/java/mx/clinica/cambranes/agenda/` y `frontend/src/components/`.

---

## ⚠️ Resumen: faltan CP para 15 de 28 requisitos

| Situacion | Cuantos | Requisitos |
|---|---|---|
| Tienen CP | 13 | RF-01, RF-02, RF-04, RF-05, RF-06, RF-07, RF-08, RF-09, RF-12, RNF-07, RNF-08, RNF-09, RNF-10 |
| **CP incompleto** | **1** | **RNF-02** (solo hay CP de rol, falta el `401` sin token y revisar BCrypt) |
| **Sin ningun CP** | **14** | **RF-03, RF-10, RF-11, RF-13, RF-14, RNF-01, RNF-03, RNF-04, RNF-05, RNF-06, RNF-11, RNF-12, RNF-13, RNF-14** |

**Sin estos CP no puedo cerrar la matriz.** Cada uno necesita un CP tuyo o que acordemos ponerlo como "Verificado por revision tecnica" con su motivo. En la seccion 2 te dejo una propuesta para todos.

Ademas, los 13 que si tienen CP **hay que volver a ejecutarlos** contra backend + MySQL.

---

## 1. Requisitos con su codigo y sus pruebas

Las filas en **negritas** son las que no tienen CP o lo tienen incompleto.

### Requisitos funcionales (14)

| Req | Que pide (corto) | Clases y metodos | CP existentes | Pruebas unitarias |
|---|---|---|---|---|
| RF-01 | Crear cita (evaluacion inicial o terapia) | `AppointmentController#create`, `AppointmentService#create`, `AppointmentFactory#newScheduled`, `modals/NewAppointmentModal.tsx` | CP-RF01-01 a CP-RF01-06 | `AppointmentServiceTest#create_conDatosValidos_guardaCitaProgramadaYPublicaEvento`, `AppointmentFactoryTest` (5), `CreateAppointmentRequestValidationTest` (3) |
| RF-02 | Resumen antes de confirmar | `modals/NewAppointmentModal.tsx` (paso 4 "Resumen") | CP-RF02-01 | Ninguna (es solo frontend) |
| **RF-03** | **Validar disponibilidad de terapeuta, sala y paciente** | `AppointmentController#check`, `AppointmentService#check`, `AppointmentValidationChain#run`, `OverlapValidator`, `WorkingHoursValidator`, `PatientLimitValidator`, `AppointmentRepository#findOverlapping` | **❌ Ninguno propio** (se toca en CP-RF01-03, CP-RF08-02 y CPS-02) | `OverlapValidatorTest` (5), `WorkingHoursValidatorTest` (8), `PatientLimitValidatorTest` (3), `AppointmentValidationChainTest` (2) |
| RF-04 | Folio automatico del paciente | `PatientController`, `PatientService#create` (genera `PAC-0001`, `PAC-0002`...) | CP-RF04-01 | Ninguna |
| RF-05 | Alta de paciente e historial de citas | `PatientService#create`, `PatientController` (`GET /api/patients/{id}/appointments`), `AppointmentRepository#findByPatientId`, `patients/PatientsView.tsx` (`HistoryModal`) | CP-RF05-01 | Ninguna |
| RF-06 | Consultar detalle de una cita | `AppointmentController#get`, `AppointmentService#get`, `modals/AppointmentDetailModal.tsx` | CP-RF06-01 | Ninguna |
| RF-07 | Ver citas atrasadas | `calendar/AppointmentBlock.tsx`, `dashboard/DashboardView.tsx` ("Alertas de atraso") | CP-RF07-01 | Ninguna (es solo frontend) |
| RF-08 | Reprogramar sin perder historial | `AppointmentController#reschedule`, `AppointmentService#reschedule`, `AppointmentFactory#fromReschedule`, `ScheduledState#reschedule`, `modals/RescheduleModal.tsx` | CP-RF08-01, CP-RF08-02 | `AppointmentServiceTest#reschedule_horarioLibre_archivaOriginalYCreaNuevaCita`, `#reschedule_horarioOcupado_lanzaBusinessRuleExceptionYNoArchivaOriginal`, `AppointmentStateTest#citaProgramada_puedeReprogramarse` |
| RF-09 | Cancelar y liberar el horario | `AppointmentController#cancel`, `AppointmentService#cancel`, `ScheduledState#cancel`, `AuditLogListener`, `modals/CancelModal.tsx` | CP-RF09-01 a CP-RF09-03 | `AppointmentServiceTest#cancel_citaProgramada_cambiaAEstadoCanceladaYGuardaMotivo`, `#cancel_citaYaCancelada_lanzaIllegalStateTransitionYNoGuarda`, `AppointmentStateTest` (cancelar) |
| **RF-10** | **Marcar cita como Finalizada** | `AppointmentController#complete` (`POST /api/appointments/{id}/complete`), `AppointmentService#complete`, `ScheduledState#complete`, `TerminalState#complete`, `modals/AppointmentDetailModal.tsx` | **❌ Ninguno** | `AppointmentStateTest#citaProgramada_puedeCompletarse`, `#completarUnaCitaCompletada_lanzaExcepcion` |
| **RF-11** | **Calendario semanal L-V de 9:00 a 17:30** | `AppointmentController` (`GET /api/appointments`), `calendar/CalendarView.tsx`, `calendar/CalendarGrid.tsx`, `calendar/AppointmentBlock.tsx` | **❌ Ninguno** | Ninguna |
| RF-12 | Login y cerrar sesion | `AuthController#login`, `AuthService#authenticate`, `JwtService`, `auth/LoginPage.tsx`, `layout/Header.tsx` (cerrar sesion) | CP-RNF02-01, CP-RNF02-02 (en el prototipo el login estaba en RNF-02, ver nota) | Ninguna |
| **RF-13** | **Buscar pacientes por nombre o folio** | `PatientController` (`GET /api/patients/search`), `PatientService#search`, `PatientRepository#searchByNameOrFolio`, `patients/PatientsView.tsx` | **❌ Ninguno** | Ninguna |
| **RF-14** | **Catalogos de terapeutas, salas, tipos y estados** | `CatalogController` (`/api/therapists`, `/api/rooms`, `/api/session-types`, `/api/appointment-statuses`), migracion `V2__seed_catalog_and_demo.sql` | **❌ Ninguno** | Ninguna |

> **Nota RF-12:** CP-RNF02-01 (login valido) y CP-RNF02-02 (contrasena incorrecta) ahora prueban RF-12. Tu decides si les cambias el ID a `CP-RF12-xx` o los dejas igual. Solo avisame para usar el mismo en la matriz.

### Requisitos no funcionales (14)

| Req | Que pide (corto) | Clases y metodos | CP existentes | Pruebas unitarias |
|---|---|---|---|---|
| **RNF-01** | **No guardar datos a medias si algo falla** | `@Transactional` en `AppointmentService`, `PatientService`, `AuthService`; revalidacion despues de guardar en `AppointmentService#create` y `#reschedule` | **❌ Ninguno** | `AppointmentServiceTest#create_horarioConConflictos_lanzaBusinessRuleExceptionYNoGuarda`, `#create_pacienteInexistente_lanzaNotFoundExceptionYNoGuarda`, `#reschedule_horarioOcupado_...NoArchivaOriginal`, `#cancel_citaYaCancelada_...NoGuarda` |
| **RNF-02** | **Control de acceso: token, roles y BCrypt** | `JwtService`, `api/security/JwtAuthFilter`, `config/WebConfig`, `AuthService` (BCrypt), `layout/Sidebar.tsx` | **⚠️ Incompleto:** CP-RNF02-03 (rol). Falta `401` sin token, `403` del Coordinador y contrasenas con hash | Ninguna |
| **RNF-03** | **Documentacion tecnica y de usuario** | `README.md`, `docs/`, `docs/COMO_CORRER.md`, Swagger (`OpenApiConfig`, `/swagger-ui.html`), Javadoc HTML (lo genera Cesar en P-04) | **❌ Ninguno** | No aplica |
| **RNF-04** | **Logs, `/health` y respaldos** | `GlobalExceptionHandler` (registra los errores 500 con `log.error`), `AuditLogListener` + tabla `audit_logs` | **❌ Ninguno** | Ninguna |
| **RNF-05** | **Mostrar solo los datos necesarios del paciente** | `DtoMapper`, `AppointmentDto`, `PatientDto`, `calendar/AppointmentBlock.tsx`, `modals/AppointmentDetailModal.tsx` | **❌ Ninguno** | Ninguna |
| **RNF-06** | **Diseno coherente en las 8 pantallas** | `styles/globals.css`, `ui/Modal.tsx`, `ui/Toast.tsx`, `ui/Badge.tsx`, `layout/Header.tsx`, `layout/Sidebar.tsx` | **❌ Ninguno** | No aplica |
| RNF-07 | Flujo simple (maximo 4 pasos) | `modals/NewAppointmentModal.tsx` (wizard), `modals/RescheduleModal.tsx` | CP-RNF07-01 | Ninguna |
| RNF-08 | Formularios claros | `NewAppointmentModal.tsx`, `RescheduleModal.tsx`, `CancelModal.tsx`, validaciones de `CreateAppointmentRequest` | CP-RNF08-01 | `CreateAppointmentRequestValidationTest` (3) |
| RNF-09 | Mensajes claros al usuario | `ui/Toast.tsx`, `GlobalExceptionHandler` (mensajes de error de la API) | CP-RNF09-01 | Ninguna |
| RNF-10 | Escritorio y zoom | `styles/globals.css` | CP-RNF10-01 | No aplica |
| **RNF-11** | **Respuesta en 2 s o menos** | Todos los endpoints de `AppointmentController`, `PatientController`, `CatalogController` | **❌ Ninguno** | Ninguna |
| **RNF-12** | **5 sesiones, 60 000 citas, carga inicial 3 s o menos** | Base MySQL, indices de las migraciones, `nginx` + build de React | **❌ Ninguno** | Ninguna |
| **RNF-13** | **Chrome, Edge, Firefox y despliegue con Docker** | `docker/docker-compose.yml`, `docker/` (Dockerfiles, `nginx`) | **❌ Ninguno** | No aplica |
| **RNF-14** | **Bitacora de toda escritura** | `AuditLogListener#onAppointmentEvent`, `#onPatientCreated`, `AppointmentEvent`, `PatientEvent`, tabla `audit_logs` | **❌ Ninguno** | Ninguna |

---

## 2. Requisitos sin CP: propuesta

**Aqui esta lo que falta.** Te propongo estos CP siguiendo la regla de la guia (normal, limite y error). Cambia lo que creas necesario, solo avisame los IDs finales antes de ejecutarlos para usar los mismos en la matriz.

### RF-03 · Validar disponibilidad

Se prueba con `POST /api/appointments/check`, que valida sin guardar.

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RF03-01 | Normal | Terapeuta 1, lunes 10:00, 60 min, sin citas ese dia | `200` con lista vacia `[]` |
| CP-RF03-02 | Limite | Ya existe cita 10:00-11:00 con terapeuta 1. Revisar 11:00-12:00 con el mismo terapeuta | `200` con `[]` (termina una y empieza la otra, no se enciman) |
| CP-RF03-03 | Error | Ya existe cita 10:00-11:00. Revisar 10:30 con el mismo terapeuta y la misma sala | `200` con errores `therapist` y `room` |
| CP-RF03-04 | Error | Mismo paciente en dos terapeutas a la misma hora | `200` con error `patient` |

### RF-10 · Finalizar cita

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RF10-01 | Normal | Finalizar una cita Programada (`POST /api/appointments/{id}/complete`) | `204`, la cita queda en Finalizada y deja de verse como atrasada |
| CP-RF10-02 | Error | Finalizar una cita que ya esta Cancelada o Finalizada | `409`, la cita no cambia |
| CP-RF10-03 | Normal | Revisar `audit_logs` despues de CP-RF10-01 | Hay un registro de la finalizacion |

### RF-11 · Calendario semanal

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RF11-01 | Normal | Abrir la agenda | Se ve la semana actual, de lunes a viernes, de 9:00 a 17:30 |
| CP-RF11-02 | Normal | Ir a la semana anterior y a la siguiente | Cambian las fechas y las citas mostradas |
| CP-RF11-03 | Normal | Tener citas en los 4 estados en la misma semana | Cada estado se ve con su color; al dar clic en un bloque se abre el detalle |

### RF-13 · Buscar pacientes

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RF13-01 | Normal | Buscar parte del nombre en minusculas (ej. `mar`) | Salen los pacientes que lo contienen, sin importar mayusculas |
| CP-RF13-02 | Normal | Buscar por folio (`PAC-0001`) | Sale ese paciente |
| CP-RF13-03 | Limite | Buscar con texto vacio | No se ejecuta la busqueda |
| CP-RF13-04 | Error | Buscar un nombre que no existe | Mensaje "No se encontraron pacientes" |

### RF-14 · Catalogos

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RF14-01 | Normal | `GET /api/therapists`, `/api/rooms`, `/api/session-types`, `/api/appointment-statuses` | `200` con 3 terapeutas, 3 salas, 2 tipos y 4 estados |
| CP-RF14-02 | Normal | En nueva cita, elegir un terapeuta | Se propone su sala asignada |

### RNF-01 · Integridad (no guardar a medias)

Revisar en MySQL con `SELECT COUNT(*) FROM appointments` y `SELECT * FROM audit_logs` antes y despues.

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF01-01 | Error | Crear cita encimada con otra | `409` y el numero de citas y de `audit_logs` no cambia |
| CP-RNF01-02 | Error | Reprogramar una cita a un horario ocupado | `409`, la cita original sigue en `status_id = 1` y no se crea ninguna cita nueva |
| CP-RNF01-03 | Error | Cancelar una cita que ya esta cancelada | `409`, la cita no cambia y no se agrega registro en `audit_logs` |

### RNF-02 · Control de acceso (completar)

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF02-04 | Error | `GET /api/appointments` **sin token** | Esperado `401`. **Hoy responde `200`** (ver hallazgos) |
| CP-RNF02-05 | Error | Como Coordinador, `POST /api/appointments/{id}/cancel` | Esperado `403` |
| CP-RNF02-06 | Normal | `SELECT password_hash FROM users` | Ninguna contrasena en texto plano (empiezan con `$2a$`) |

### RNF-03 · Documentacion

La mayor parte se verifica por **revision tecnica** (leer y seguir los documentos). Propongo un CP para lo que si se puede ejecutar:

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF03-01 | Normal | Abrir `http://localhost:8080/swagger-ui.html` | Se ven documentados los endpoints de citas, pacientes, catalogos y login |
| CP-RNF03-02 | Normal | Seguir solo el README y `COMO_CORRER.md` desde una copia limpia (lo hace Alfredo en P-01) | La app levanta y se puede agendar, cancelar y reprogramar |

Lo demas (Javadoc HTML de Cesar, manual de usuario, lineamientos) va como "Verificado por revision tecnica" en la matriz.

### RNF-04 · Observabilidad y recuperacion

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF04-01 | Error | Provocar un error interno y revisar `docker logs agenda-backend` | La API responde `500` con mensaje generico y en el log aparece una linea `ERROR` con fecha, nivel, componente y mensaje |
| CP-RNF04-02 | Normal | `GET http://localhost:8080/health` con la BD arriba | `200` |
| CP-RNF04-03 | Error | `GET /health` con el contenedor de MySQL detenido | `503` |
| CP-RNF04-04 | Normal | Restaurar la BD desde un respaldo | Se restaura en 30 min o menos |

**Ojo:** hoy `main` **no tiene `/health`** ni respaldo automatico. CP-RNF04-02 a 04 van a salir **Fallidos**. En la matriz lo pondre como "Cumple parcial" con esa justificacion, salvo que el equipo decida agregar el endpoint antes del 2 de diciembre.

### RNF-05 · Minimizar datos del paciente

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF05-01 | Normal | Como secretaria, ver la agenda (calendario) | Cada cita muestra solo paciente, terapeuta, hora y sala. No aparecen telefono ni correo |
| CP-RNF05-02 | Normal | Como secretaria, abrir el detalle de una cita | Solo datos para gestionar la cita, sin datos clinicos |
| CP-RNF05-03 | Normal | Navegar por todas las vistas y revisar la URL | Ninguna URL tiene nombre, telefono ni correo |

### RNF-06 · Diseno coherente

El ERS pide una lista de verificacion sobre las 8 pantallas. Se verifica sobre todo por **revision tecnica**. Un CP para el flujo:

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF06-01 | Normal | Recorrer las 8 pantallas con la lista de verificacion | Mismos botones primario y secundario, mismos colores por estado y acciones en la misma posicion |

### RNF-11 · Tiempo de respuesta

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF11-01 | Normal | Prueba de carga con 5 usuarios simultaneos y 12 000 citas (por ejemplo con JMeter o k6) | Percentil 95 de cada endpoint en 2 s o menos |

### RNF-12 · Capacidad y carga inicial

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF12-01 | Limite | Precargar 60 000 citas y abrir el calendario semanal | Responde en 2 s o menos |
| CP-RNF12-02 | Normal | Medir con las herramientas de desarrollador la carga inicial en red local | 3 s o menos |

Si no da tiempo de armar la prueba de carga, RNF-11 y RNF-12 van como "No verificado" con justificacion en la matriz.

### RNF-13 · Navegadores y despliegue

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF13-01 | Normal | Ejecutar los CP de crear, reprogramar y cancelar en Chrome, Edge y Firefox | Mismo resultado en los 3 |
| CP-RNF13-02 | Normal | En un equipo limpio, `docker compose -f docker/docker-compose.yml up --build` | La app levanta con un solo comando en 15 min o menos |

### RNF-14 · Bitacora

| ID | Tipo | Entrada | Resultado esperado |
|---|---|---|---|
| CP-RNF14-01 | Normal | Hacer alta de paciente, crear, reprogramar, cancelar y finalizar. Luego `SELECT * FROM audit_logs` | Exactamente un registro por operacion, con fecha y hora, usuario, tipo de operacion, entidad y detalle |

---

## 3. Hallazgos que te pueden afectar al ejecutar

1. **Error 500 al crear cita (ya corregido en PR #10).** En `main` la API respondia `500` aunque la cita si se guardaba. Ejecuta los CP de crear cita **despues** de que se integre el PR #10, o te van a salir fallidos.
2. **Las consultas `GET` funcionan sin token.** `JwtAuthFilter` solo lee el token si viene, pero no rechaza la peticion si falta. Probe `GET /api/appointments` sin token y respondio `200`. Esto afecta RNF-02 (CP-RNF02-04) y RNF-05.
3. **No hay endpoint `/health`** (no esta actuator). Afecta RNF-04.
4. **RNF-07 pide maximo 4 pasos** y el wizard de nueva cita tiene 5. Revisa si cuentas el resumen como paso o si sale Fallido.
5. **Sala que no corresponde al terapeuta** solo se puede probar por API, porque la interfaz asigna la sala sola (esto ya lo trae tu issue).

---

## 4. Lo que necesito de ti

- [ ] **Los CP de los 15 requisitos que no tienen** (los de arriba o los que tu decidas), con sus IDs finales **antes de ejecutarlos**.
- [ ] Decidir si CP-RNF02-01 y CP-RNF02-02 se quedan con ese ID o pasan a `CP-RF12-xx`.
- [ ] Al ejecutar: fecha, commit y resultado (Aprobado o Fallido) de cada CP, con el formato del profe.
- [ ] Si algun requisito se queda sin CP, dime y lo pongo como "Verificado por revision tecnica" o "No verificado" con su motivo.

Cualquier duda me dices.
