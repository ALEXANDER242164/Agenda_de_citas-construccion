# Matriz de trazabilidad

**Version:** 3 · **Fecha:** 3 dic 2026
**Responsable:** Juan (P-05, issue #4)
**Requisitos:** ERS v1.0 entregado el 19/11/2026. Son 28: 14 RF y 14 RNF. Ver la seccion 1.1 para su relacion con `docs/02_requirements/`.
**Codigo revisado:** `main` (`a049d95`), que incluye P-01 (PR #18), P-02 (PR #15), P-03 (PR #11 y #13), P-04 (PR #16), P-05 (PR #10), la correccion de DV-08 (PR #17) y los resultados de caja negra (PR #19).
**Casos de prueba:** plan de caja negra de Rolando, `docs/07_functional_testing/black_box_plan.md`. Son 39 CP, ejecutados el 2 y 3 dic (PR #19); solo falta CP-RNF13-01. Pruebas unitarias: 48, en `backend/src/test/java/mx/clinica/cambranes/agenda/`.

**Cambios de la version 2:** se agregan los 9 CP nuevos de RNF-03, RNF-04, RNF-06, RNF-10, RNF-11, RNF-12 y RNF-13, con lo que los 28 requisitos tienen caso de prueba. Se agrega `TherapistRoomValidator` (PR #11) en RF-01, RF-03 y RF-14. Se agrega el resultado del `Test-Path` (seccion 7).

**Cambios de la version 3:** se revisa contra `7914927`. Se agrega `AuditPayloadSerializer` (P-04) en RF-05, RF-09 y RNF-14, con sus 2 pruebas unitarias. Se agregan los metodos que extrajo P-02 en RF-01 y RF-08. RNF-03 ya cuenta el Javadoc HTML de `docs/11_javadoc/`. Se agrega la relacion entre el ERS y `docs/02_requirements/` (seccion 1.1) y la evidencia en MySQL (seccion 8). Se repite el `Test-Path` (seccion 7). Se agregan los resultados de los CP de RNF ejecutados el 2 dic: cambian RNF-11, RNF-12 y RNF-14, y por el fallo nuevo DV-08 (alta de paciente) RF-04 y RF-05 pasan a No cumplido. Despues se integra la correccion de DV-08 (PR #17, `61d9b30`) y RF-04, RF-05 y RNF-14 regresan a Cumplido. Al final se agregan los resultados del plan de caja negra del 3 dic (PR #19) y los metodos que extrajo P-01 (PR #18). Por esos resultados RF-07 pasa a No cumplido (DV-10), RNF-08 y RNF-09 a Cumplido parcial (DV-11) y RNF-10 a Cumplido. Se agregan DV-09, DV-10 y DV-11.

Esta matriz reemplaza la version del 8 de mayo, que evaluaba el prototipo frontend con `localStorage`.

---

## 1. Criterio de lectura

**Estado**

- **Cumplido:** el codigo implementa todas las reglas del requisito en el ERS.
- **Cumplido parcial:** el codigo implementa el requisito, pero falta una regla o una parte de la verificacion.
- **No cumplido:** el requisito no esta implementado o el codigo lo contradice.
- **No verificado:** no se puede comprobar revisando el codigo; depende de ejecutar su CP (rendimiento, resoluciones).

El estado se decidio revisando el codigo y las pruebas unitarias, y despues se confirmo o corrigio con los resultados de caja negra: los CP de RNF por API del 2 dic (`docs/07_functional_testing/resultados_caja_negra_rnf.md`) y el plan completo del 3 dic (`black_box_plan.md`, PR #19). Si un CP esta Aprobado pero el resultado obtenido muestra que falta algo del ERS, el requisito queda como Cumplido parcial y se explica en la justificacion.

**Casos de prueba**

- **Caja negra:** IDs del plan de Rolando (`CP-...` y `CPS-01`). Son los mismos que aparecen en el plan.
- **Unitarias:** pruebas JUnit del backend, como `Clase#metodo`. No forman parte del plan de caja negra; se agregan porque tambien verifican el requisito.

**Rutas**

- Clases del backend: relativas a `backend/src/main/java/mx/clinica/cambranes/agenda/`.
- Componentes del frontend: relativos a `frontend/src/components/`. En el frontend la columna Clase(s) lista los componentes de React.

**Hallazgos:** se nombran `DV-xx` (desviacion). No confundir con `D-01` a `D-03` del plan de caja negra, que son terapeutas.

### 1.1 Requisitos del ERS y `docs/02_requirements/`

La matriz usa los 28 IDs del ERS v1.0, que es el documento de requisitos entregado. En `docs/02_requirements/requirements/` solo hay 19 descripciones detalladas (de la etapa anterior). Los IDs son los mismos y tienen el mismo tema, solo que el ERS agrega 9 requisitos que no tienen archivo propio en esa carpeta.

| IDs | En el ERS v1.0 | En `docs/02_requirements/requirements/` |
|---|---|---|
| RF-01 a RF-09 | Si | Si (`rf01` a `rf09`) |
| RF-10 a RF-14 | Si | No, solo en el ERS |
| RNF-01 a RNF-10 | Si | Si (`rnf01` a `rnf10`) |
| RNF-11 a RNF-14 | Si | No, solo en el ERS |

El plan de caja negra usa los mismos 28 IDs, asi que la matriz y el plan coinciden.

---

## 2. Requisitos funcionales

| Requisito | Clase(s) | Metodo(s) o archivo | Casos de prueba | Estado | Justificacion |
|---|---|---|---|---|---|
| RF-01 Registrar cita | `AppointmentController`, `AppointmentService`, `AppointmentFactory`, `CreateAppointmentRequest`, `NewAppointmentModal` | `AppointmentController#create`, `AppointmentService#create`, `AppointmentService#loadCatalogs`, `AppointmentService#publishCreated`, `AppointmentService#validateOrThrow`, `AppointmentFactory#newScheduled`, `modals/NewAppointmentModal.tsx` | **Caja negra:** CP-RF01-01, CP-RF01-04, CP-RF01-06, CP-RF01-08, CPS-01 · **Unitarias:** `AppointmentServiceTest#create_conDatosValidos_guardaCitaProgramadaYPublicaEvento`, `AppointmentServiceTest#create_terapeutaInexistente_lanzaNotFoundExceptionYNoGuarda`, `AppointmentFactoryTest#newScheduled_comentariosNulos_seGuardanComoCadenaVacia`, `CreateAppointmentRequestValidationTest` (3) | Cumplido parcial | Los 5 CP salieron Aprobados el 3 dic. Falta: la pantalla de nueva cita no tiene cuota ni referencia de pago para sesion terapeutica (DV-05), y en CP-RF01-06 la 4.a cita no se crea pero la pantalla no dice que se llego al maximo de 3 (DV-11). |
| RF-02 Resumen antes de confirmar | `NewAppointmentModal` | `modals/NewAppointmentModal.tsx` (paso de resumen) | **Caja negra:** CP-RF02-01 | Cumplido | |
| RF-03 Validar disponibilidad | `AppointmentValidationChain`, `TherapistRoomValidator`, `OverlapValidator`, `WorkingHoursValidator`, `PatientLimitValidator`, `AppointmentRepository` | `AppointmentController#check`, `AppointmentService#check`, `AppointmentValidationChain#run`, `TherapistRoomValidator#validate`, `AppointmentRepository#findOverlapping` | **Caja negra:** CP-RF03-02, CP-RF03-03, CP-RF03-05, CP-RF01-01, CP-RF08-01 · **Unitarias:** `TherapistRoomValidatorTest` (4), `OverlapValidatorTest` (5), `WorkingHoursValidatorTest` (8), `PatientLimitValidatorTest` (3), `AppointmentValidationChainTest` (2) | Cumplido | |
| RF-04 Folio automatico | `PatientService`, `PatientController`, `Patient` | `PatientService#create` (genera `PAC-NNNN`), `domain/model/Patient.java` | **Caja negra:** CP-RF01-01, CPS-01 | Cumplido | DV-08 corregido en el PR #17. CP-RF01-01 (folio `PAC-0006`) y CPS-01 Aprobados el 3 dic. |
| RF-05 Alta de paciente e historial | `PatientService`, `PatientController`, `AppointmentRepository`, `AuditLogListener`, `AuditPayloadSerializer`, `PatientsView` | `PatientService#create`, `PatientController` (`GET /api/patients/{id}/appointments`), `AppointmentRepository#findByPatientId`, `AuditLogListener#onPatientCreated`, `AuditPayloadSerializer#toJson`, `patients/PatientsView.tsx` | **Caja negra:** CP-RF05-03, CP-RF01-01, CPS-01, CP-RNF14-01 | Cumplido | DV-08 corregido en el PR #17. CP-RF01-01, CPS-01 (historial) y CP-RNF14-01 Aprobados el 3 dic. En CP-RF05-03 el alta con correo invalido si se rechaza; lo que falta del mensaje se anota en RNF-08. |
| RF-06 Detalle de una cita | `AppointmentController`, `AppointmentService`, `AppointmentDetailModal` | `AppointmentController#get`, `AppointmentService#get`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RF06-02, CP-RF11-03, CPS-01 | Cumplido | |
| RF-07 Citas atrasadas | `AppointmentBlock`, `DashboardView`, `AppointmentDetailModal` | `calendar/AppointmentBlock.tsx`, `dashboard/DashboardView.tsx`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RF07-01 | No cumplido | CP-RF07-01 Fallido el 3 dic: una cita Programada del 01/12 no se marca como atrasada ni cuenta en el panel. La logica existe (`isOverdue` en `utils/helpers.ts`), pero las pantallas comparan contra una fecha fija de demo (`DEMO_NOW` = 27/04/2026 en `data/seed.ts`), no contra la hora actual (DV-10). |
| RF-08 Reprogramar cita | `AppointmentService`, `AppointmentFactory`, `ScheduledState`, `RescheduleModal` | `AppointmentController#reschedule`, `AppointmentService#reschedule`, `AppointmentService#buildRescheduleContext`, `AppointmentService#revalidateAfterWrite`, `AppointmentFactory#fromReschedule`, `ScheduledState#reschedule`, `modals/RescheduleModal.tsx` | **Caja negra:** CP-RF08-01, CP-RF08-02, CP-RF08-03 · **Unitarias:** `AppointmentServiceTest#reschedule_horarioLibre_archivaOriginalYCreaNuevaCita`, `#reschedule_horarioOcupado_lanzaBusinessRuleExceptionYNoArchivaOriginal`, `AppointmentFactoryTest#fromReschedule_heredaRecursosDeLaCitaOriginal`, `AppointmentStateTest#citaProgramada_puedeReprogramarse` | Cumplido | |
| RF-09 Cancelar cita | `AppointmentService`, `ScheduledState`, `AuditLogListener`, `AuditPayloadSerializer`, `CancelModal` | `AppointmentController#cancel`, `AppointmentService#cancel`, `ScheduledState#cancel`, `AuditPayloadSerializer#toJson`, `modals/CancelModal.tsx` | **Caja negra:** CP-RF09-01, CP-RF09-02, CP-RF09-03, CP-RF09-04 · **Unitarias:** `AppointmentServiceTest#cancel_citaProgramada_cambiaAEstadoCanceladaYGuardaMotivo`, `#cancel_citaYaCancelada_lanzaIllegalStateTransitionYNoGuarda`, `AppointmentStateTest#citaProgramada_puedeCancelarse`, `#cancelarUnaCitaCancelada_lanzaExcepcion` | Cumplido parcial | CP-RF09-01 y CP-RF09-02 Aprobados. CP-RF09-04 Fallido: el motivo "Sin" (3 caracteres) no se acepta porque `CancelModal` pide minimo 5, aunque el ERS y `CancelRequest` piden 3 (DV-09). CP-RF09-03 en la interfaz no deja cancelar, pero `AppointmentService#cancel` no revisa la hora y por API si se puede (DV-03). |
| RF-10 Finalizar cita | `AppointmentService`, `ScheduledState`, `TerminalState`, `AppointmentDetailModal` | `AppointmentController#complete`, `AppointmentService#complete`, `ScheduledState#complete`, `TerminalState#complete`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RF10-01, CP-RF10-02 · **Unitarias:** `AppointmentStateTest#citaProgramada_puedeCompletarse`, `#completarUnaCitaCompletada_lanzaExcepcion` | Cumplido | |
| RF-11 Calendario semanal | `AppointmentController`, `CalendarView`, `CalendarGrid`, `AppointmentBlock` | `AppointmentController` (`GET /api/appointments`), `calendar/CalendarView.tsx`, `calendar/CalendarGrid.tsx`, `calendar/AppointmentBlock.tsx` | **Caja negra:** CP-RF11-03 | Cumplido | |
| RF-12 Iniciar y cerrar sesion | `AuthController`, `AuthService`, `JwtService`, `LoginPage`, `Sidebar` | `AuthController#login`, `AuthService#authenticate`, `JwtService` (expira a los 480 min), `auth/LoginPage.tsx`, `layout/Sidebar.tsx` | **Caja negra:** CP-RF12-01, CP-RF12-02 | Cumplido parcial | El login, el mensaje de credenciales invalidas y la expiracion de 8 h si estan. Falta la regla 3: el Coordinador puede hacer lo mismo que la Secretaria (DV-02). |
| RF-13 Buscar pacientes | `PatientController`, `PatientService`, `PatientRepository`, `PatientsView` | `PatientController` (`GET /api/patients/search`), `PatientService#search`, `PatientRepository#searchByNameOrFolio`, `patients/PatientsView.tsx` | **Caja negra:** CP-RF13-01 | Cumplido | |
| RF-14 Catalogos | `CatalogController`, `TherapistRoomValidator` | `CatalogController` (`/api/therapists`, `/api/rooms`, `/api/session-types`, `/api/appointment-statuses`), `TherapistRoomValidator#validate` (sala fija por terapeuta), `backend/src/main/resources/db/migration/V2__seed_catalog_and_demo.sql` | **Caja negra:** CP-RF01-01, CP-RF03-05 · **Unitarias:** `TherapistRoomValidatorTest#salaCoincidente_noReportaErrores`, `#salaDistinta_reportaErrorRoom`, `#terapeutaSinSala_reportaErrorRoom`, `#terapeutaInexistente_devuelveListaVacia` | Cumplido | |

**Resumen RF:** 14 requisitos → 10 cumplidos, 3 cumplidos parcial, 1 no cumplido (RF-07).

---

## 3. Requisitos no funcionales

| Requisito | Clase(s) | Metodo(s) o archivo | Casos de prueba | Estado | Justificacion |
|---|---|---|---|---|---|
| RNF-01 Integridad transaccional | `AppointmentService`, `PatientService` | `@Transactional` en `AppointmentService#create`, `#reschedule`, `#cancel`, `#complete` y `PatientService#create` | **Caja negra:** CP-RNF01-01, CP-RF08-02 · **Unitarias:** `AppointmentServiceTest#create_horarioConConflictos_lanzaBusinessRuleExceptionYNoGuarda`, `#create_pacienteInexistente_lanzaNotFoundExceptionYNoGuarda`, `#reschedule_horarioOcupado_lanzaBusinessRuleExceptionYNoArchivaOriginal`, `#cancel_citaYaCancelada_lanzaIllegalStateTransitionYNoGuarda` | Cumplido | CP-RNF01-01 y CP-RF08-02 Aprobados: con conflicto no cambian las citas ni `audit_logs`. |
| RNF-02 Control de acceso | `JwtAuthFilter`, `JwtService`, `CurrentUserArgumentResolver`, `AuthService`, `Sidebar` | `api/security/JwtAuthFilter.java`, `api/security/CurrentUserArgumentResolver.java`, `AuthService#authenticate` (BCrypt), `layout/Sidebar.tsx` | **Caja negra:** CP-RNF02-04, CP-RNF02-05, CP-RF12-01, CP-RF12-02 | Cumplido parcial | CP-RF12-01 y CP-RF12-02 Aprobados; CP-RNF02-04 y CP-RNF02-05 Fallidos. Las contrasenas se guardan con BCrypt. Pero los `GET` responden sin token, las escrituras sin token devuelven 404 en lugar de 401 (DV-06) y no hay restriccion por rol ni 403 para el Coordinador (DV-02). |
| RNF-03 Documentacion | `OpenApiConfig` | `config/OpenApiConfig.java`, `README.md`, `docs/COMO_CORRER.md`, `docs/11_javadoc/index.html` | **Caja negra:** CP-RNF03-01 | Cumplido parcial | Hay Swagger, guia para correr, documentacion por modulo y Javadoc HTML en `docs/11_javadoc/` (P-04, PR #16). CP-RNF03-01 Fallido: Swagger muestra 17 endpoints y ninguno tiene descripcion (no hay `@Operation`). |
| RNF-04 Logs, salud y respaldos | `GlobalExceptionHandler`, `AuditLogListener` | `api/error/GlobalExceptionHandler.java` (`log.error` en errores 500) | **Caja negra:** CP-RNF04-01, CP-RNF04-02. La restauracion desde respaldo va por revision tecnica (sin CP) | Cumplido parcial | Los errores 500 se registran en el log. CP-RNF04-01 Aprobado: error 500 con mensaje generico y registro en el log. CP-RNF04-02 Fallido: no existe `/health` ni un procedimiento de respaldo y restauracion (DV-07). |
| RNF-05 Privacidad de datos | `DtoMapper`, `AppointmentDto`, `PatientDto`, `AppointmentBlock`, `AppointmentDetailModal` | `api/mapper/DtoMapper.java`, `calendar/AppointmentBlock.tsx`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RNF05-01 | Cumplido | CP-RNF05-01 Aprobado: el calendario no muestra ni recibe telefono ni correo. |
| RNF-06 Diseno coherente | `Modal`, `Toast`, `Badge`, `Header`, `Sidebar` | `frontend/src/styles/globals.css`, `ui/Modal.tsx`, `ui/Toast.tsx`, `ui/Badge.tsx`, `layout/Header.tsx`, `layout/Sidebar.tsx` | **Caja negra:** CP-RNF06-01 | Cumplido parcial | CP-RNF06-01 Aprobado: las 8 pantallas usan los mismos botones, colores por estado y posicion de acciones. Falta la guia de estilo escrita que pide el ERS. |
| RNF-07 Flujo simplificado | `NewAppointmentModal`, `RescheduleModal` | `modals/NewAppointmentModal.tsx`, `modals/RescheduleModal.tsx` | **Caja negra:** CP-RF02-01, CPS-01 | Cumplido parcial | CP-RF02-01 y CPS-01 Aprobados: el registro tiene 4 pasos y despues la pantalla de exito. Falta la prueba con 3 usuarios sin experiencia (DV-Pendiente-02). |
| RNF-08 Claridad de formularios | `CreateAppointmentRequest`, `NewAppointmentModal`, `CancelModal` | `api/dto/CreateAppointmentRequest.java`, `modals/NewAppointmentModal.tsx`, `modals/CancelModal.tsx` | **Caja negra:** CP-RF05-03 · **Unitarias:** `CreateAppointmentRequestValidationTest#solicitudCompletaYValida_noTieneErrores`, `#cuotaCero_valorMinimo_esValida`, `#cuotaNegativa_esRechazada` | Cumplido parcial | CP-RF05-03: la interfaz no deja guardar con correo invalido, pero no dice que campo esta mal ni marca los obligatorios con asterisco (DV-11). Por API si regresa el error en `email`. |
| RNF-09 Mensajes al usuario | `GlobalExceptionHandler`, `Toast` | `api/error/GlobalExceptionHandler.java`, `ui/Toast.tsx` | **Caja negra:** CP-RF01-04, CP-RF05-03, CP-RF09-02 y los demas CP de error | Cumplido parcial | La mayoria de los CP de error muestran mensajes claros (CP-RF01-04, CP-RF08-02, CP-RF09-02, CP-RF12-02). Faltan mensajes en dos casos: limite de 3 citas (CP-RF01-06) y correo invalido (CP-RF05-03) (DV-11). |
| RNF-10 Resoluciones y zoom | `CalendarView`, `PatientsView`, `NewAppointmentModal` | `frontend/src/styles/globals.css`, `calendar/CalendarView.tsx`, `patients/PatientsView.tsx`, `modals/NewAppointmentModal.tsx` | **Caja negra:** CP-RNF10-01 | Cumplido | CP-RNF10-01 Aprobado el 3 dic: 1366x768, 1440x900 y 1920x1080 con zoom de 100, 125 y 150 %, sin elementos ocultos ni scroll horizontal. |
| RNF-11 Tiempo de respuesta | `AppointmentController`, `PatientController`, `CatalogController` | Todos los endpoints de esos controladores | **Caja negra:** CP-RNF11-01 | Cumplido | CP-RNF11-01 Aprobado (2 dic): 5 usuarios con 12 005 citas, el p95 mas alto fue 0.098 s. |
| RNF-12 Capacidad y carga inicial | `AppointmentRepository`, `CalendarView` | `AppointmentRepository#findOverlapping`, `calendar/CalendarView.tsx`, `docker/docker-compose.yml` | **Caja negra:** CP-RNF12-01 | Cumplido | CP-RNF12-01 Aprobado (2 dic): con 60 305 citas el calendario semanal responde en menos de 0.03 s y el frontend carga en menos de 0.02 s (medido con `curl`). |
| RNF-13 Navegadores y despliegue | `App` (frontend) | `frontend/src/App.tsx`, `frontend/nginx.conf`, `docker/docker-compose.yml` | **Caja negra:** CP-RNF13-01, CP-RNF13-02 | Cumplido parcial | CP-RNF13-02 Aprobado: el sistema levanta con un solo comando en menos de 10 min. Falta ejecutar CP-RNF13-01 en Chrome, Edge y Firefox. |
| RNF-14 Bitacora | `AuditLogListener`, `AuditPayloadSerializer`, `AppointmentEvent`, `PatientEvent`, `AuditLog` | `AuditLogListener#onAppointmentEvent`, `AuditLogListener#onPatientCreated`, `AuditPayloadSerializer#toJson` | **Caja negra:** CP-RNF14-01 · **Unitarias:** `AuditPayloadSerializerTest#toJson_mapaValido_devuelveJsonEsperado`, `#toJson_falloDeSerializacion_registraWarnYDevuelveObjetoVacio` | Cumplido | CP-RNF14-01 salio Fallido el 2 dic solo por DV-08. Se repitio el 3 dic con el PR #17 y salio Aprobado: un registro por cada operacion, incluida el alta de paciente. |

**Resumen RNF:** 14 requisitos → 6 cumplidos, 8 cumplidos parcial.

---

## 4. Hallazgos

| ID | Situacion | Que pasa | Requisitos |
|---|---|---|---|
| DV-01 (antes D-01) | **Resuelto** | El limite de 3 citas programadas ya se aplica en `PatientLimitValidator` (`app.business.max-active-appointments-per-patient: 3`). Se comprobo con MySQL en el PR #10 (pasos 4a a 4f, ver seccion 8). | RF-01 |
| DV-02 (antes D-02) | Abierto | No hay diferencia real entre roles. El Coordinador ve los mismos botones y la API le deja escribir. | RF-12, RNF-02 |
| DV-03 (antes D-03) | Abierto | Se puede cancelar una cita cuya hora de inicio ya paso. | RF-09 |
| DV-04 (antes D-04) | **Resuelto** | El ERS v1.0 solo pide nombre, telefono y correo del paciente, y el modelo `Patient` los tiene. | RF-05 |
| DV-05 (antes D-05) | Abierto | La pantalla de nueva cita no captura cuota ni referencia de pago, aunque el backend si las recibe. | RF-01 |
| DV-06 | Abierto (nuevo) | `JwtAuthFilter` no rechaza peticiones sin token. Los `GET` responden 200 y las escrituras responden 404 en lugar de 401. | RNF-02 |
| DV-07 | Abierto (nuevo) | No existe `/health` ni procedimiento de respaldo. | RNF-04 |
| DV-08 | **Resuelto** (PR #17) | `POST /api/patients` respondia 500 (`Column 'updated_at' cannot be null`). En `Patient` faltaba `updatable = false` en `updated_at` y `PatientService#create` guarda dos veces. Se corrigio en `Patient`, `Appointment` y `User`. En local: alta 201 con folio, registro en `audit_logs` y `updated_at` de las citas ya se actualiza. | RF-04, RF-05, RNF-14 |
| DV-09 | Abierto (nuevo) | `CancelModal` pide un motivo de minimo 5 caracteres; el ERS y `CancelRequest` piden 3. CP-RF09-04 Fallido. | RF-09 |
| DV-10 | Abierto (nuevo) | Las pantallas calculan las atrasadas con la fecha fija de demo `DEMO_NOW` (`data/seed.ts`, 27/04/2026) y no con la hora actual, asi que ninguna cita real se ve atrasada. CP-RF07-01 Fallido. | RF-07 |
| DV-11 | Abierto (nuevo) | La interfaz no muestra mensaje cuando se llega al limite de 3 citas (CP-RF01-06) ni cuando el correo es invalido, y no marca los campos obligatorios con asterisco (CP-RF05-03). | RF-01, RNF-08, RNF-09 |
| DV-T1 (antes D-T1) | **Resuelto** | Ya existe backend Spring Boot con MySQL compartido. Las citas, pacientes y bitacora se guardan en la base y no en `localStorage`. | RF-01, RF-04, RF-05, RF-08, RF-09, RNF-01, RNF-02, RNF-04 |
| DV-Pendiente-01 | **Resuelto** | CP-RNF10-01 se ejecuto el 3 dic en las 9 combinaciones y salio Aprobado. | RNF-10 |
| DV-Pendiente-02 | Pendiente | No se ha hecho la prueba con usuarios sin experiencia. | RNF-07 |

---

## 5. Resultado global

| Grupo | Cumplido | Cumplido parcial | No cumplido | No verificado | Total |
|---|---:|---:|---:|---:|---:|
| RF | 10 | 3 | 1 | 0 | 14 |
| RNF | 6 | 8 | 0 | 0 | 14 |
| **Total** | **16** | **11** | **1** | **0** | **28** |

Los 28 requisitos tienen clases, metodos y al menos un CP. De los 39 CP del plan, 38 ya tienen resultado y solo falta CP-RNF13-01. Los fallos que quedan abiertos (DV-02, DV-03, DV-05, DV-06, DV-07, DV-09, DV-10 y DV-11) no se corrigen en esta entrega.

---

## 6. Pendiente para cerrar esta matriz

- [x] Agregar al plan de caja negra los CP de RNF-03, RNF-04, RNF-06, RNF-10, RNF-11, RNF-12 y RNF-13, y ponerlos en esta matriz (PR #13).
- [x] Relacionar los 28 IDs del ERS con `docs/02_requirements/` (seccion 1.1).
- [x] Registrar la evidencia en MySQL de P-05 (seccion 8).
- [x] Ejecutar los CP de RNF por API (Juan, 2 dic, `resultados_caja_negra_rnf.md`).
- [x] Integrar la correccion de DV-08 (PR #17) y repetir CP-RF01-01, CPS-01 y CP-RNF14-01 (Aprobados el 3 dic).
- [x] Ejecutar los CP del plan de caja negra (Rolando, 3 dic, PR #19) y confirmar o corregir cada estado.
- [x] Contrastar clases y metodos con `main` despues de P-01 (`a049d95`) y repetir el `Test-Path` (seccion 7).
- [ ] Ejecutar CP-RNF13-01 en Chrome, Edge y Firefox. Si sale Aprobado, RNF-13 pasa a Cumplido.

---

## 7. Comprobacion de identificadores (Test-Path)

Se reviso con un script de PowerShell que todo lo citado en las secciones 2 y 3 existe:

- cada archivo citado existe (`Test-Path`);
- cada clase o componente tiene su archivo `.java` o `.tsx`;
- cada `Clase#metodo` aparece dentro de su archivo;
- cada CP citado aparece en `black_box_plan.md`.

**Fecha:** 3 dic 2026 · **Codigo y plan:** `main` `a049d95` (incluye P-01, P-02, P-04, DV-08 y los resultados del PR #19)

En esta version el script cuenta por separado la columna Metodo(s) y las pruebas unitarias de la columna Casos de prueba. Por eso los numeros no son iguales a los de la version 2.

| Revision | Encontrados | Fallos |
|---|---:|---:|
| Rutas de archivo | 51 | 0 |
| Clases y componentes (columna Clase(s)) | 96 | 0 |
| Metodos (columna Metodo(s)) | 47 | 0 |
| Pruebas unitarias citadas | 32 | 0 |
| CP de la matriz que estan en el plan | 39 de 39 | 0 |
| CP del plan que no estan en la matriz | 0 | 0 |

---

## 8. Evidencia en MySQL (P-05)

Acuerdo de la guia: comprobar en MySQL que las citas programadas y completadas ocupan el horario y que solo las programadas cuentan para el limite por paciente. Las pruebas unitarias usan un repositorio simulado y no revisan las consultas JPQL, por eso se probo con la base real.

**Fecha:** 29 nov 2026 · **Commit:** `e767d11` (P-05, PR #10) · **Por:** Juan · **Como:** API REST con base limpia (`docker compose -f docker/docker-compose.yml down -v` y `up --build`)

| Paso | Que se hizo | Esperado | Obtenido | Resultado |
|---|---|---|---|---|
| 1a | Crear A (pac 1, ter 1, 07/12 10:00) | 201 | 201 | OK |
| 1b | Crear B encimada (pac 2, ter 1, 10:30) | 409 therapist | 409 therapist,room | OK |
| 2a | Completar A (id 1) | 204 | 204 | OK |
| 2b | Repetir B | 409 therapist | 409 therapist,room | OK |
| 3a | Crear C (pac 3, ter 2, 07/12 10:00) | 201 | 201 | OK |
| 3b | Cancelar C (id 2) | 204 | 204 | OK |
| 3c | Crear otra en el horario de C | 201 | 201 | OK |
| 3d | Crear D (pac 3, ter 2, 07/12 12:00) | 201 | 201 | OK |
| 3e | Reprogramar D (id 4) a las 15:00 | 200 | 200 | OK |
| 3f | Crear otra en el horario original de D | 201 | 201 | OK |
| 4a | Paciente 5, cita 1 (08/12 09:00) | 201 | 201 | OK |
| 4b | Paciente 5, cita 2 (10:00) | 201 | 201 | OK |
| 4c | Paciente 5, cita 3 (11:00) | 201 | 201 | OK |
| 4d | Paciente 5, cita 4 (13:00) | 409 patient | 409 patient | OK |
| 4e | Completar la cita 1 (id 7) | 204 | 204 | OK |
| 4f | Repetir la cita 4 | 201 | 201 | OK |

**Resultado:** 16 de 16 pasos OK.

- Programadas y completadas ocupan el horario (pasos 1b y 2b).
- Canceladas y reprogramadas lo liberan (pasos 3c y 3f).
- Solo las programadas cuentan para el limite de 3 (pasos 4d a 4f).

Las capturas estan en el PR #10. Esta prueba se hizo antes de P-02 y P-04. Esos cambios no tocan las consultas JPQL, P-01 (PR #18) tampoco las toca. Ademas, CP-RNF01-01 y los CP de RF-03, RF-08 y RF-10 del 3 dic dieron el mismo comportamiento.