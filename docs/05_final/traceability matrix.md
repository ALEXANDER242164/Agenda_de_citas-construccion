# Matriz de trazabilidad

**Version:** 2 (borrador) · **Fecha:** 1 dic 2026
**Responsable:** Juan (P-05, issue #4)
**Requisitos:** ERS v1.0 entregado el 19/11/2026. Son 28: 14 RF y 14 RNF.
**Codigo revisado:** `main` (`ca14b63`), que ya incluye los PR #10, #11 y #13. Pendiente contrastar con el commit candidato de P-01.
**Casos de prueba:** plan de caja negra de Rolando, `docs/07_functional_testing/black_box_plan.md`. Son 39 CP, todos en `main` (PR #11 y PR #13). Pruebas unitarias: 46, en `backend/src/test/java/mx/clinica/cambranes/agenda/`.

**Cambios de la version 2:** se agregan los 9 CP nuevos de RNF-03, RNF-04, RNF-06, RNF-10, RNF-11, RNF-12 y RNF-13, con lo que los 28 requisitos tienen caso de prueba. Se agrega `TherapistRoomValidator` (PR #11) en RF-01, RF-03 y RF-14. Se agrega el resultado del `Test-Path` (seccion 7).

Esta matriz reemplaza la version del 8 de mayo, que evaluaba el prototipo frontend con `localStorage`.

---

## 1. Criterio de lectura

**Estado**

- **Cumplido:** el codigo implementa todas las reglas del requisito en el ERS.
- **Cumplido parcial:** el codigo implementa el requisito, pero falta una regla o una parte de la verificacion.
- **No cumplido:** el requisito no esta implementado o el codigo lo contradice.
- **No verificado:** no se puede comprobar revisando el codigo; depende de ejecutar su CP (rendimiento, resoluciones).

El estado se decidio revisando el codigo y las pruebas unitarias. **Los CP de caja negra todavia no se ejecutan** (todos estan en "Pendiente" en el plan de Rolando). Cuando se ejecuten, el estado se confirma o se corrige.

**Casos de prueba**

- **Caja negra:** IDs del plan de Rolando (`CP-...` y `CPS-01`). Son los mismos que aparecen en el plan.
- **Unitarias:** pruebas JUnit del backend, como `Clase#metodo`. No forman parte del plan de caja negra; se agregan porque tambien verifican el requisito.

**Rutas**

- Clases del backend: relativas a `backend/src/main/java/mx/clinica/cambranes/agenda/`.
- Componentes del frontend: relativos a `frontend/src/components/`. En el frontend la columna Clase(s) lista los componentes de React.

**Hallazgos:** se nombran `DV-xx` (desviacion). No confundir con `D-01` a `D-03` del plan de caja negra, que son terapeutas.

---

## 2. Requisitos funcionales

| Requisito | Clase(s) | Metodo(s) o archivo | Casos de prueba | Estado | Justificacion |
|---|---|---|---|---|---|
| RF-01 Registrar cita | `AppointmentController`, `AppointmentService`, `AppointmentFactory`, `CreateAppointmentRequest`, `NewAppointmentModal` | `AppointmentController#create`, `AppointmentService#create`, `AppointmentFactory#newScheduled`, `modals/NewAppointmentModal.tsx` | **Caja negra:** CP-RF01-01, CP-RF01-04, CP-RF01-06, CP-RF01-08, CPS-01 · **Unitarias:** `AppointmentServiceTest#create_conDatosValidos_guardaCitaProgramadaYPublicaEvento`, `AppointmentServiceTest#create_terapeutaInexistente_lanzaNotFoundExceptionYNoGuarda`, `AppointmentFactoryTest#newScheduled_comentariosNulos_seGuardanComoCadenaVacia`, `CreateAppointmentRequestValidationTest` (3) | Cumplido parcial | El backend recibe cuota y referencia de pago, pero la pantalla de nueva cita no tiene esos campos para sesion terapeutica (DV-05). |
| RF-02 Resumen antes de confirmar | `NewAppointmentModal` | `modals/NewAppointmentModal.tsx` (paso de resumen) | **Caja negra:** CP-RF02-01 | Cumplido | |
| RF-03 Validar disponibilidad | `AppointmentValidationChain`, `TherapistRoomValidator`, `OverlapValidator`, `WorkingHoursValidator`, `PatientLimitValidator`, `AppointmentRepository` | `AppointmentController#check`, `AppointmentService#check`, `AppointmentValidationChain#run`, `TherapistRoomValidator#validate`, `AppointmentRepository#findOverlapping` | **Caja negra:** CP-RF03-02, CP-RF03-03, CP-RF03-05, CP-RF01-01, CP-RF08-01 · **Unitarias:** `TherapistRoomValidatorTest` (4), `OverlapValidatorTest` (5), `WorkingHoursValidatorTest` (8), `PatientLimitValidatorTest` (3), `AppointmentValidationChainTest` (2) | Cumplido | |
| RF-04 Folio automatico | `PatientService`, `PatientController` | `PatientService#create` (genera `PAC-NNNN`) | **Caja negra:** CP-RF01-01, CPS-01 | Cumplido | |
| RF-05 Alta de paciente e historial | `PatientService`, `PatientController`, `AppointmentRepository`, `AuditLogListener`, `PatientsView` | `PatientService#create`, `PatientController` (`GET /api/patients/{id}/appointments`), `AppointmentRepository#findByPatientId`, `AuditLogListener#onPatientCreated`, `patients/PatientsView.tsx` | **Caja negra:** CP-RF05-03, CP-RF01-01, CPS-01 | Cumplido | |
| RF-06 Detalle de una cita | `AppointmentController`, `AppointmentService`, `AppointmentDetailModal` | `AppointmentController#get`, `AppointmentService#get`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RF06-02, CP-RF11-03, CPS-01 | Cumplido | |
| RF-07 Citas atrasadas | `AppointmentBlock`, `DashboardView`, `AppointmentDetailModal` | `calendar/AppointmentBlock.tsx`, `dashboard/DashboardView.tsx`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RF07-01 | Cumplido | |
| RF-08 Reprogramar cita | `AppointmentService`, `AppointmentFactory`, `ScheduledState`, `RescheduleModal` | `AppointmentController#reschedule`, `AppointmentService#reschedule`, `AppointmentFactory#fromReschedule`, `ScheduledState#reschedule`, `modals/RescheduleModal.tsx` | **Caja negra:** CP-RF08-01, CP-RF08-02, CP-RF08-03 · **Unitarias:** `AppointmentServiceTest#reschedule_horarioLibre_archivaOriginalYCreaNuevaCita`, `#reschedule_horarioOcupado_lanzaBusinessRuleExceptionYNoArchivaOriginal`, `AppointmentFactoryTest#fromReschedule_heredaRecursosDeLaCitaOriginal`, `AppointmentStateTest#citaProgramada_puedeReprogramarse` | Cumplido | |
| RF-09 Cancelar cita | `AppointmentService`, `ScheduledState`, `AuditLogListener`, `CancelModal` | `AppointmentController#cancel`, `AppointmentService#cancel`, `ScheduledState#cancel`, `modals/CancelModal.tsx` | **Caja negra:** CP-RF09-01, CP-RF09-02, CP-RF09-03, CP-RF09-04 · **Unitarias:** `AppointmentServiceTest#cancel_citaProgramada_cambiaAEstadoCanceladaYGuardaMotivo`, `#cancel_citaYaCancelada_lanzaIllegalStateTransitionYNoGuarda`, `AppointmentStateTest#citaProgramada_puedeCancelarse`, `#cancelarUnaCitaCancelada_lanzaExcepcion` | Cumplido parcial | El ERS dice que solo se cancela antes de la hora de inicio. `AppointmentService#cancel` no revisa la hora, asi que se puede cancelar una cita que ya paso (DV-03). |
| RF-10 Finalizar cita | `AppointmentService`, `ScheduledState`, `TerminalState`, `AppointmentDetailModal` | `AppointmentController#complete`, `AppointmentService#complete`, `ScheduledState#complete`, `TerminalState#complete`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RF10-01, CP-RF10-02 · **Unitarias:** `AppointmentStateTest#citaProgramada_puedeCompletarse`, `#completarUnaCitaCompletada_lanzaExcepcion` | Cumplido | |
| RF-11 Calendario semanal | `AppointmentController`, `CalendarView`, `CalendarGrid`, `AppointmentBlock` | `AppointmentController` (`GET /api/appointments`), `calendar/CalendarView.tsx`, `calendar/CalendarGrid.tsx`, `calendar/AppointmentBlock.tsx` | **Caja negra:** CP-RF11-03 | Cumplido | |
| RF-12 Iniciar y cerrar sesion | `AuthController`, `AuthService`, `JwtService`, `LoginPage`, `Sidebar` | `AuthController#login`, `AuthService#authenticate`, `JwtService` (expira a los 480 min), `auth/LoginPage.tsx`, `layout/Sidebar.tsx` | **Caja negra:** CP-RF12-01, CP-RF12-02 | Cumplido parcial | El login, el mensaje de credenciales invalidas y la expiracion de 8 h si estan. Falta la regla 3: el Coordinador puede hacer lo mismo que la Secretaria (DV-02). |
| RF-13 Buscar pacientes | `PatientController`, `PatientService`, `PatientRepository`, `PatientsView` | `PatientController` (`GET /api/patients/search`), `PatientService#search`, `PatientRepository#searchByNameOrFolio`, `patients/PatientsView.tsx` | **Caja negra:** CP-RF13-01 | Cumplido | |
| RF-14 Catalogos | `CatalogController`, `TherapistRoomValidator` | `CatalogController` (`/api/therapists`, `/api/rooms`, `/api/session-types`, `/api/appointment-statuses`), `TherapistRoomValidator#validate` (sala fija por terapeuta), `backend/src/main/resources/db/migration/V2__seed_catalog_and_demo.sql` | **Caja negra:** CP-RF01-01, CP-RF03-05 · **Unitarias:** `TherapistRoomValidatorTest#salaCoincidente_noReportaErrores`, `#salaDistinta_reportaErrorRoom`, `#terapeutaSinSala_reportaErrorRoom`, `#terapeutaInexistente_devuelveListaVacia` | Cumplido | |

**Resumen RF:** 14 requisitos → 11 cumplidos, 3 cumplidos parcial.

---

## 3. Requisitos no funcionales

| Requisito | Clase(s) | Metodo(s) o archivo | Casos de prueba | Estado | Justificacion |
|---|---|---|---|---|---|
| RNF-01 Integridad transaccional | `AppointmentService`, `PatientService` | `@Transactional` en `AppointmentService#create`, `#reschedule`, `#cancel`, `#complete` y `PatientService#create` | **Caja negra:** CP-RNF01-01, CP-RF08-02 · **Unitarias:** `AppointmentServiceTest#create_horarioConConflictos_lanzaBusinessRuleExceptionYNoGuarda`, `#create_pacienteInexistente_lanzaNotFoundExceptionYNoGuarda`, `#reschedule_horarioOcupado_lanzaBusinessRuleExceptionYNoArchivaOriginal`, `#cancel_citaYaCancelada_lanzaIllegalStateTransitionYNoGuarda` | Cumplido | |
| RNF-02 Control de acceso | `JwtAuthFilter`, `JwtService`, `CurrentUserArgumentResolver`, `AuthService`, `Sidebar` | `api/security/JwtAuthFilter.java`, `api/security/CurrentUserArgumentResolver.java`, `AuthService#authenticate` (BCrypt), `layout/Sidebar.tsx` | **Caja negra:** CP-RNF02-04, CP-RNF02-05, CP-RF12-01, CP-RF12-02 | Cumplido parcial | Las contrasenas se guardan con BCrypt. Pero los `GET` responden sin token, las escrituras sin token devuelven 404 en lugar de 401 (DV-06) y no hay restriccion por rol ni 403 para el Coordinador (DV-02). |
| RNF-03 Documentacion | `OpenApiConfig` | `config/OpenApiConfig.java`, `README.md`, `docs/COMO_CORRER.md`, `docs/` | **Caja negra:** CP-RNF03-01 | Cumplido parcial | Hay Swagger, guia para correr y documentacion por modulo. Los endpoints no tienen descripcion en Swagger (no hay `@Operation`), y el Javadoc HTML lo genera P-04 (#7). |
| RNF-04 Logs, salud y respaldos | `GlobalExceptionHandler`, `AuditLogListener` | `api/error/GlobalExceptionHandler.java` (`log.error` en errores 500) | **Caja negra:** CP-RNF04-01, CP-RNF04-02. La restauracion desde respaldo va por revision tecnica (sin CP) | Cumplido parcial | Los errores 500 se registran en el log. No existe el endpoint `/health` (CP-RNF04-02 va a salir Fallido) ni un procedimiento de respaldo y restauracion (DV-07). |
| RNF-05 Privacidad de datos | `DtoMapper`, `AppointmentDto`, `PatientDto`, `AppointmentBlock`, `AppointmentDetailModal` | `api/mapper/DtoMapper.java`, `calendar/AppointmentBlock.tsx`, `modals/AppointmentDetailModal.tsx` | **Caja negra:** CP-RNF05-01 | Cumplido | |
| RNF-06 Diseno coherente | `Modal`, `Toast`, `Badge`, `Header`, `Sidebar` | `frontend/src/styles/globals.css`, `ui/Modal.tsx`, `ui/Toast.tsx`, `ui/Badge.tsx`, `layout/Header.tsx`, `layout/Sidebar.tsx` | **Caja negra:** CP-RNF06-01 | Cumplido parcial | Las pantallas comparten estilos, pero no hay una guia de estilo escrita. La lista de verificacion de las 8 pantallas se aplica al ejecutar CP-RNF06-01. |
| RNF-07 Flujo simplificado | `NewAppointmentModal`, `RescheduleModal` | `modals/NewAppointmentModal.tsx`, `modals/RescheduleModal.tsx` | **Caja negra:** CP-RF02-01, CPS-01 | Cumplido parcial | El wizard de nueva cita tiene 5 pasos y el ERS pide maximo 4 (CP-RF02-01 anota el numero real). Falta la prueba con 3 usuarios sin experiencia (DV-Pendiente-02). |
| RNF-08 Claridad de formularios | `CreateAppointmentRequest`, `NewAppointmentModal`, `CancelModal` | `api/dto/CreateAppointmentRequest.java`, `modals/NewAppointmentModal.tsx`, `modals/CancelModal.tsx` | **Caja negra:** CP-RF05-03 · **Unitarias:** `CreateAppointmentRequestValidationTest#solicitudCompletaYValida_noTieneErrores`, `#cuotaCero_valorMinimo_esValida`, `#cuotaNegativa_esRechazada` | Cumplido | |
| RNF-09 Mensajes al usuario | `GlobalExceptionHandler`, `Toast` | `api/error/GlobalExceptionHandler.java`, `ui/Toast.tsx` | **Caja negra:** CP-RF01-04, CP-RF05-03, CP-RF09-02 y los demas CP de error | Cumplido | |
| RNF-10 Resoluciones y zoom | `CalendarView`, `PatientsView`, `NewAppointmentModal` | `frontend/src/styles/globals.css`, `calendar/CalendarView.tsx`, `patients/PatientsView.tsx`, `modals/NewAppointmentModal.tsx` | **Caja negra:** CP-RNF10-01 | No verificado | CP-RNF10-01 aun no se ejecuta: falta probar en 1366x768, 1440x900 y 1920x1080 con zoom de 100, 125 y 150 % (DV-Pendiente-01). |
| RNF-11 Tiempo de respuesta | `AppointmentController`, `PatientController`, `CatalogController` | Todos los endpoints de esos controladores | **Caja negra:** CP-RNF11-01 | No verificado | CP-RNF11-01 aun no se ejecuta: falta la prueba de carga con 5 usuarios y 12 000 citas. |
| RNF-12 Capacidad y carga inicial | `AppointmentRepository`, `CalendarView` | `AppointmentRepository#findOverlapping`, `calendar/CalendarView.tsx`, `docker/docker-compose.yml` | **Caja negra:** CP-RNF12-01 | No verificado | CP-RNF12-01 aun no se ejecuta: falta la prueba con 60 000 citas y la medicion de carga inicial. |
| RNF-13 Navegadores y despliegue | `App` (frontend) | `frontend/src/App.tsx`, `frontend/nginx.conf`, `docker/docker-compose.yml` | **Caja negra:** CP-RNF13-01, CP-RNF13-02 | Cumplido parcial | El sistema levanta con `docker compose up --build` (comprobado en el PR #10). Falta ejecutar CP-RNF13-01 en Chrome, Edge y Firefox. |
| RNF-14 Bitacora | `AuditLogListener`, `AppointmentEvent`, `PatientEvent`, `AuditLog` | `AuditLogListener#onAppointmentEvent`, `AuditLogListener#onPatientCreated` | **Caja negra:** CP-RNF14-01 | Cumplido | |

**Resumen RNF:** 14 requisitos → 5 cumplidos, 6 cumplidos parcial, 3 no verificados.

---

## 4. Hallazgos

| ID | Situacion | Que pasa | Requisitos |
|---|---|---|---|
| DV-01 (antes D-01) | **Resuelto** | El limite de 3 citas programadas ya se aplica en `PatientLimitValidator` (`app.business.max-active-appointments-per-patient: 3`). Se comprobo con MySQL en el PR #10 (pasos 4a a 4f). | RF-01 |
| DV-02 (antes D-02) | Abierto | No hay diferencia real entre roles. El Coordinador ve los mismos botones y la API le deja escribir. | RF-12, RNF-02 |
| DV-03 (antes D-03) | Abierto | Se puede cancelar una cita cuya hora de inicio ya paso. | RF-09 |
| DV-04 (antes D-04) | **Resuelto** | El ERS v1.0 solo pide nombre, telefono y correo del paciente, y el modelo `Patient` los tiene. | RF-05 |
| DV-05 (antes D-05) | Abierto | La pantalla de nueva cita no captura cuota ni referencia de pago, aunque el backend si las recibe. | RF-01 |
| DV-06 | Abierto (nuevo) | `JwtAuthFilter` no rechaza peticiones sin token. Los `GET` responden 200 y las escrituras responden 404 en lugar de 401. | RNF-02 |
| DV-07 | Abierto (nuevo) | No existe `/health` ni procedimiento de respaldo. | RNF-04 |
| DV-T1 (antes D-T1) | **Resuelto** | Ya existe backend Spring Boot con MySQL compartido. Las citas, pacientes y bitacora se guardan en la base y no en `localStorage`. | RF-01, RF-04, RF-05, RF-08, RF-09, RNF-01, RNF-02, RNF-04 |
| DV-Pendiente-01 | Pendiente | No se ha probado en varias resoluciones y niveles de zoom. | RNF-10 |
| DV-Pendiente-02 | Pendiente | No se ha hecho la prueba con usuarios sin experiencia. | RNF-07 |

---

## 5. Resultado global

| Grupo | Cumplido | Cumplido parcial | No cumplido | No verificado | Total |
|---|---:|---:|---:|---:|---:|
| RF | 11 | 3 | 0 | 0 | 14 |
| RNF | 5 | 6 | 0 | 3 | 14 |
| **Total** | **16** | **9** | **0** | **3** | **28** |

---

## 6. Pendiente para cerrar esta matriz

- [x] Agregar al plan de caja negra los CP de RNF-03, RNF-04, RNF-06, RNF-10, RNF-11, RNF-12 y RNF-13, y ponerlos en esta matriz (PR #13).
- [x] Comprobar con `Test-Path` las rutas citadas y los CP (seccion 7). Repetir sobre el commit candidato.
- [ ] Ejecutar los CP del plan de caja negra (Rolando) y confirmar o corregir cada estado.
- [ ] Contrastar clases y metodos con el commit candidato de P-01.

---

## 7. Comprobacion de identificadores (Test-Path)

Se reviso con un script de PowerShell que todo lo citado en las secciones 2 y 3 existe:

- cada archivo citado existe (`Test-Path`);
- cada clase o componente tiene su archivo `.java` o `.tsx`;
- cada `Clase#metodo` aparece dentro de su archivo;
- cada CP citado aparece en `black_box_plan.md`.

**Fecha:** 2 dic 2026 · **Codigo y plan:** `main` `ca14b63` (incluye el PR #13)

| Revision | Encontrados | Fallos |
|---|---:|---:|
| Rutas de archivo | 50 | 0 |
| Clases y componentes | 103 | 0 |
| Metodos | 64 | 0 |
| CP en el plan | 39 de 39 | 0 |