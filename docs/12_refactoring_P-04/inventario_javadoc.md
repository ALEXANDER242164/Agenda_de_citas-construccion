# Inventario de Javadoc pendiente del backend

Inventario de los elementos públicos y protegidos del backend que no tienen Javadoc, con el autor de cada uno. Incluye las clases anteriores a esta entrega. Lo pide la tarea de Javadoc del issue P-04.

## 1. Cómo se obtuvo

1. Se ejecutó una vez desde `backend/`:

   ```powershell
   .\mvnw.cmd javadoc:javadoc "-Ddoclint=all"
   ```

   El comando terminó con `BUILD SUCCESS`, pero javadoc se detiene en **100 advertencias** (es su límite por defecto, `-Xmaxwarns 100`). El inventario completo tiene 198, así que con esa salida quedaba incompleto.
2. El plugin `maven-javadoc-plugin` 3.6.3 no permite pasar `-Xmaxwarns` desde la línea de comandos: la propiedad `additionalOptions` no se aplica. Por eso se volvió a ejecutar el mismo `javadoc.exe` que lanza Maven, con los archivos `options` y `packages` que genera el plugin (se conservan con `-Ddebug=true`), y solo se agregó `-Xmaxwarns 10000`. Las opciones son las mismas: `-protected`, `-Xdoclint:all`, `--release 17`, el mismo classpath y los mismos 16 paquetes.
3. Cada advertencia `warning: no comment` cuenta como un **faltante**, como pide el issue. Las demás advertencias de doclint se listan aparte, en la sección 4.
4. El autor de cada línea se obtuvo con `git blame --porcelain -L <línea>,<línea>`.

Se ejecutó sobre `f9761f0` (`main`) más los cambios de P-04, que todavía no tienen commit. Los cambios de P-04 no agregan faltantes: `AuditPayloadSerializer` tiene Javadoc en la clase y en `toJson`. Su única advertencia es la del constructor que genera Lombok.

| Medida | `f9761f0` (`main`) | Con P-04 |
|---|---:|---:|
| Tipos públicos en `backend/src/main/java` | 71 | 72 |
| Bloques Javadoc (`/**`) | 36 | 38 |
| Archivos con al menos una advertencia | — | 71 de 72 |

> El issue habla de unos 67 tipos públicos y 26 bloques. Esas cifras son de un `main` anterior. P-02 y P-03 ya agregaron clases y Javadoc.

### Asignación de autores (pendiente de acordar con Alfredo)

- **`c933d9d` (Juan-Hernandez-Miranda, 2026-05-13, «la version ultima del proyecto, con codigo»)** es una carga masiva del proyecto. Por eso `git blame` le atribuye 171 de las 198 advertencias, aunque esas clases pueden haberlas escrito otras personas. Hay que confirmar con Alfredo quién documenta cada módulo.
- **`ae235c1` (Gervi_67, 2026-05-14)** no tiene commits posteriores en el repositorio. Si ya no está en el equipo, hay que acordar con Alfredo quién documenta sus 25 elementos (`AuthController`, `LoginResponse`, `DtoMapper`, `JwtAuthFilter`, `JwtService`, `OpenApiConfig`, `WebConfig`).
- La columna **Estado** empieza en `Pendiente`. Cuando el autor corrija su módulo en un PR, el revisor cambia la fila a `Corregido (PR #N, verificado)`, después de volver a ejecutar el comando del paso 1 y comprobar que la advertencia ya no sale.
- Las advertencias `use of default constructor` en clases con constructores de Lombok (`@RequiredArgsConstructor`, `@AllArgsConstructor`, `@NoArgsConstructor`, `@Builder`, `@Data`, `@Value`) aparecen como **Limitación aceptada**. Javadoc no ve el constructor que genera Lombok. El issue acepta esta limitación.

## 2. Resumen

| Autor según `git blame` | Commit | Faltantes («no comment») | Otras advertencias | Total |
|---|---|---:|---:|---:|
| Juan-Hernandez-Miranda | `c933d9d` | 129 | 42 | 171 |
| Gervi_67 | `ae235c1` | 15 | 10 | 25 |
| Ronnie | `e6ecfe0` | 0 | 1 | 1 |
| P-04 (este cambio) | `-` | 0 | 1 | 1 |
| **Total** | | **144** | **54** | **198** |

| Tipo de advertencia | Cantidad |
|---|---:|
| no comment | 144 |
| use of default constructor, which does not provide a comment | 37 |
| no @param | 11 |
| no @return | 6 |

## 3. Faltantes por archivo («no comment»)

Rutas relativas a `backend/src/main/java/mx/clinica/cambranes/agenda/`.

| # | Archivo | Línea | Elemento sin Javadoc | Autor (`git blame`) | Commit | Estado |
|---:|---|---:|---|---|---|---|
| 1 | AgendaApplication.java | 7 | `public class AgendaApplication` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 2 | AgendaApplication.java | 8 | `public static void main(String[] args)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 3 | api/AppointmentController.java | 23 | `public class AppointmentController` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 4 | api/AppointmentController.java | 29 | `public List<AppointmentDto> list` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 5 | api/AppointmentController.java | 47 | `public AppointmentDto get(@PathVariable Long id)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 6 | api/AppointmentController.java | 52 | `public List<ValidationError> check(@Valid @RequestBody CreateAppointmentRequest req,` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 7 | api/AppointmentController.java | 58 | `public ResponseEntity<AppointmentDto> create(@Valid @RequestBody CreateAppointmentRequest req,` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 8 | api/AppointmentController.java | 66 | `public ResponseEntity<Void> cancel(@PathVariable Long id,` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 9 | api/AppointmentController.java | 74 | `public ResponseEntity<Void> complete(@PathVariable Long id, @CurrentUser User user)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 10 | api/AppointmentController.java | 80 | `public ResponseEntity<AppointmentDto> reschedule(@PathVariable Long id,` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 11 | api/AuthController.java | 17 | `public class AuthController` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 12 | api/AuthController.java | 24 | `public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req)` | Gervi_67 | `ae235c1` | Pendiente |
| 13 | api/CatalogController.java | 16 | `public class CatalogController` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 14 | api/CatalogController.java | 22 | `public List<TherapistDto> therapists()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 15 | api/CatalogController.java | 27 | `public List<RoomDto> rooms()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 16 | api/CatalogController.java | 32 | `public List<SessionTypeDto> sessionTypes()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 17 | api/CatalogController.java | 37 | `public List<AppointmentStatusDto> statuses()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 18 | api/PatientController.java | 23 | `public class PatientController` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 19 | api/PatientController.java | 30 | `public List<PatientDto> list()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 20 | api/PatientController.java | 35 | `public List<PatientDto> search(@RequestParam("q") String q)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 21 | api/PatientController.java | 40 | `public PatientDto get(@PathVariable Long id)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 22 | api/PatientController.java | 45 | `public List<AppointmentDto> appointments(@PathVariable Long id)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 23 | api/PatientController.java | 50 | `public ResponseEntity<PatientDto> create(@Valid @RequestBody CreatePatientRequest req,` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 24 | api/dto/AppointmentDto.java | 7 | `public record AppointmentDto` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 25 | api/dto/AppointmentStatusDto.java | 3 | `public record AppointmentStatusDto(Short id, String code, String description)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 26 | api/dto/AuditLogDto.java | 5 | `public record AuditLogDto` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 27 | api/dto/CancelRequest.java | 6 | `public record CancelRequest(@NotBlank @Size(min = 3, max = 500) String reason)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 28 | api/dto/CreateAppointmentRequest.java | 8 | `public record CreateAppointmentRequest` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 29 | api/dto/CreatePatientRequest.java | 9 | `public record CreatePatientRequest` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 30 | api/dto/LoginRequest.java | 6 | `public record LoginRequest(@Email @NotBlank String email, @NotBlank String password)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 31 | api/dto/PatientDto.java | 6 | `public record PatientDto` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 32 | api/dto/RescheduleRequest.java | 7 | `public record RescheduleRequest(@NotNull LocalDateTime startAt)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 33 | api/dto/RoomDto.java | 3 | `public record RoomDto(Long id, String name, String location)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 34 | api/dto/SessionTypeDto.java | 3 | `public record SessionTypeDto(Short id, String name)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 35 | api/dto/TherapistDto.java | 3 | `public record TherapistDto` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 36 | api/dto/UserDto.java | 3 | `public record UserDto(Long id, String email, String fullName, String role)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 37 | api/error/ApiError.java | 8 | `public record ApiError` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 38 | api/error/ApiError.java | 15 | `public static ApiError of(int status, String error, String message)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 39 | api/error/ApiError.java | 18 | `public static ApiError of(int status, String error, String message, List<ValidationError> details)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 40 | api/error/GlobalExceptionHandler.java | 18 | `public class GlobalExceptionHandler` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 41 | api/error/GlobalExceptionHandler.java | 21 | `public ResponseEntity<ApiError> notFound(NotFoundException ex)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 42 | api/error/GlobalExceptionHandler.java | 27 | `public ResponseEntity<ApiError> business(BusinessRuleException ex)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 43 | api/error/GlobalExceptionHandler.java | 33 | `public ResponseEntity<ApiError> illegalState(IllegalStateTransitionException ex)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 44 | api/error/GlobalExceptionHandler.java | 39 | `public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 45 | api/error/GlobalExceptionHandler.java | 50 | `public ResponseEntity<ApiError> generic(Exception ex)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 46 | api/mapper/DtoMapper.java | 17 | `PatientDto toDto(Patient p);` | Gervi_67 | `ae235c1` | Pendiente |
| 47 | api/mapper/DtoMapper.java | 20 | `TherapistDto toDto(Therapist t);` | Gervi_67 | `ae235c1` | Pendiente |
| 48 | api/mapper/DtoMapper.java | 22 | `RoomDto toDto(Room r);` | Gervi_67 | `ae235c1` | Pendiente |
| 49 | api/mapper/DtoMapper.java | 24 | `SessionTypeDto toDto(SessionType s);` | Gervi_67 | `ae235c1` | Pendiente |
| 50 | api/mapper/DtoMapper.java | 28 | `AppointmentStatusDto toDto(AppointmentStatus s);` | Gervi_67 | `ae235c1` | Pendiente |
| 51 | api/mapper/DtoMapper.java | 30 | `UserDto toDto(User u);` | Gervi_67 | `ae235c1` | Pendiente |
| 52 | api/mapper/DtoMapper.java | 33 | `AuditLogDto toDto(AuditLog log);` | Gervi_67 | `ae235c1` | Pendiente |
| 53 | api/mapper/DtoMapper.java | 43 | `AppointmentDto toDto(Appointment a);` | Gervi_67 | `ae235c1` | Pendiente |
| 54 | api/security/CurrentUser.java | 8 | `public @interface CurrentUser` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 55 | api/security/JwtAuthFilter.java | 26 | `public static final String USER_ID_ATTRIBUTE = "auth.userId";` | Gervi_67 | `ae235c1` | Pendiente |
| 56 | api/security/JwtService.java | 47 | `public String issue(Long userId)` | Gervi_67 | `ae235c1` | Pendiente |
| 57 | api/security/JwtService.java | 73 | `public long expirationMinutes()` | Gervi_67 | `ae235c1` | Pendiente |
| 58 | config/OpenApiConfig.java | 11 | `public class OpenApiConfig` | Gervi_67 | `ae235c1` | Pendiente |
| 59 | config/OpenApiConfig.java | 14 | `public OpenAPI agendaOpenAPI()` | Gervi_67 | `ae235c1` | Pendiente |
| 60 | config/WebConfig.java | 19 | `public class WebConfig implements WebMvcConfigurer` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 61 | config/WebConfig.java | 43 | `public JwtAuthFilter jwtAuthFilter(JwtService jwt)` | Gervi_67 | `ae235c1` | Pendiente |
| 62 | domain/event/AppointmentEvent.java | 13 | `Appointment appointment();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 63 | domain/event/AppointmentEvent.java | 14 | `User performedBy();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 64 | domain/event/AppointmentEvent.java | 15 | `String action();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 65 | domain/event/AppointmentEvent.java | 16 | `String payload();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 66 | domain/event/AppointmentEvent.java | 18 | `record Created(Appointment appointment, User performedBy, String payload) implements AppointmentEvent` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 67 | domain/event/AppointmentEvent.java | 22 | `record Cancelled(Appointment appointment, User performedBy, String payload) implements AppointmentEvent` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 68 | domain/event/AppointmentEvent.java | 26 | `record Rescheduled(Appointment appointment, User performedBy, String payload) implements AppointmentEvent` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 69 | domain/event/AppointmentEvent.java | 30 | `record Completed(Appointment appointment, User performedBy, String payload) implements AppointmentEvent` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 70 | domain/event/AuditLogListener.java | 22 | `public void onAppointmentEvent(AppointmentEvent event)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 71 | domain/event/AuditLogListener.java | 34 | `public void onPatientCreated(PatientEvent event)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 72 | domain/event/PatientEvent.java | 6 | `public record PatientEvent(Patient patient, User performedBy, String payload)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 73 | domain/factory/AppointmentFactory.java | 21 | `public Appointment newScheduled` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 74 | domain/model/Appointment.java | 14 | `public class Appointment` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 75 | domain/model/AppointmentStatus.java | 10 | `public class AppointmentStatus` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 76 | domain/model/AppointmentStatus.java | 12 | `public static final short SCHEDULED   = 1;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 77 | domain/model/AppointmentStatus.java | 13 | `public static final short CANCELLED   = 2;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 78 | domain/model/AppointmentStatus.java | 14 | `public static final short RESCHEDULED = 3;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 79 | domain/model/AppointmentStatus.java | 15 | `public static final short COMPLETED   = 4;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 80 | domain/model/AuditLog.java | 12 | `public class AuditLog` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 81 | domain/model/Patient.java | 13 | `public class Patient` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 82 | domain/model/Room.java | 12 | `public class Room` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 83 | domain/model/SessionType.java | 10 | `public class SessionType` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 84 | domain/model/SessionType.java | 12 | `public static final short EVALUACION_INICIAL = 1;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 85 | domain/model/SessionType.java | 13 | `public static final short SESION_TERAPEUTICA = 2;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 86 | domain/model/Therapist.java | 12 | `public class Therapist` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 87 | domain/model/User.java | 12 | `public class User` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 88 | domain/repository/AppointmentStatusRepository.java | 6 | `public interface AppointmentStatusRepository extends JpaRepository<AppointmentStatus, Short>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 89 | domain/repository/AuditLogRepository.java | 8 | `public interface AuditLogRepository extends JpaRepository<AuditLog, Long>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 90 | domain/repository/AuditLogRepository.java | 9 | `List<AuditLog> findByEntityTypeAndEntityIdOrderByPerformedAtDesc(String entityType, Long entityId);` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 91 | domain/repository/PatientRepository.java | 11 | `public interface PatientRepository extends JpaRepository<Patient, Long>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 92 | domain/repository/PatientRepository.java | 13 | `Optional<Patient> findByFolio(String folio);` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 93 | domain/repository/PatientRepository.java | 21 | `List<Patient> searchByNameOrFolio(@Param("q") String query);` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 94 | domain/repository/RoomRepository.java | 6 | `public interface RoomRepository extends JpaRepository<Room, Long>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 95 | domain/repository/SessionTypeRepository.java | 6 | `public interface SessionTypeRepository extends JpaRepository<SessionType, Short>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 96 | domain/repository/TherapistRepository.java | 8 | `public interface TherapistRepository extends JpaRepository<Therapist, Long>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 97 | domain/repository/TherapistRepository.java | 9 | `List<Therapist> findAllByActiveTrue();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 98 | domain/repository/UserRepository.java | 8 | `public interface UserRepository extends JpaRepository<User, Long>` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 99 | domain/repository/UserRepository.java | 9 | `Optional<User> findByEmail(String email);` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 100 | domain/state/AppointmentState.java | 13 | `short id();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 101 | domain/state/AppointmentStateResolver.java | 21 | `public AppointmentStateResolver(List<AppointmentState> states)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 102 | domain/state/AppointmentStateResolver.java | 25 | `public AppointmentState resolve(Appointment a)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 103 | domain/state/CancelledState.java | 7 | `public class CancelledState extends TerminalState` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 104 | domain/state/CompletedState.java | 7 | `public class CompletedState extends TerminalState` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 105 | domain/state/IllegalStateTransitionException.java | 3 | `public class IllegalStateTransitionException extends RuntimeException` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 106 | domain/state/IllegalStateTransitionException.java | 4 | `public IllegalStateTransitionException(String message)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 107 | domain/state/RescheduledState.java | 7 | `public class RescheduledState extends TerminalState` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 108 | domain/state/ScheduledState.java | 11 | `public class ScheduledState implements AppointmentState` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 109 | domain/state/TerminalState.java | 12 | `protected abstract String label();` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 110 | domain/validation/AppointmentValidationChain.java | 21 | `public List<ValidationError> run(ValidationContext ctx)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 111 | domain/validation/AppointmentValidator.java | 10 | `List<ValidationError> validate(ValidationContext ctx);` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 112 | domain/validation/ValidationError.java | 3 | `public record ValidationError(String type, String message)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 113 | domain/validation/ValidationError.java | 4 | `public static ValidationError of(String type, String message)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 114 | domain/validation/rules/PatientLimitValidator.java | 17 | `public class PatientLimitValidator implements AppointmentValidator` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 115 | domain/validation/rules/WorkingHoursValidator.java | 17 | `public class WorkingHoursValidator implements AppointmentValidator` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 116 | domain/validation/rules/WorkingHoursValidator.java | 22 | `public WorkingHoursValidator` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 117 | service/AppointmentService.java | 30 | `public class AppointmentService` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 118 | service/AppointmentService.java | 44 | `public List<Appointment> findByDate(LocalDate date)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 119 | service/AppointmentService.java | 50 | `public List<Appointment> findByRange(LocalDate from, LocalDate to)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 120 | service/AppointmentService.java | 56 | `public Appointment get(Long id)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 121 | service/AppointmentService.java | 62 | `public List<Appointment> findByPatient(Long patientId)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 122 | service/AppointmentService.java | 67 | `public List<ValidationError> check(CreateAppointmentRequest req, Long excludeId)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 123 | service/AppointmentService.java | 73 | `public Appointment create(CreateAppointmentRequest req, User by)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 124 | service/AppointmentService.java | 105 | `public void cancel(Long id, String reason, User by)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 125 | service/AppointmentService.java | 118 | `public void complete(Long id, User by)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 126 | service/AppointmentService.java | 129 | `public Appointment reschedule(Long id, RescheduleRequest req, User by)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 127 | service/AuthService.java | 14 | `public class AuthService` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 128 | service/AuthService.java | 19 | `public User authenticate(LoginRequest req)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 129 | service/AuthService.java | 29 | `public User getById(Long id)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 130 | service/CatalogService.java | 14 | `public class CatalogService` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 131 | service/CatalogService.java | 21 | `public List<Therapist> therapists()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 132 | service/CatalogService.java | 22 | `public List<Room>      rooms()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 133 | service/CatalogService.java | 23 | `public List<SessionType>        sessionTypes()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 134 | service/CatalogService.java | 24 | `public List<AppointmentStatus>  statuses()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 135 | service/PatientService.java | 22 | `public class PatientService` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 136 | service/PatientService.java | 29 | `public List<Patient> listAll()` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 137 | service/PatientService.java | 32 | `public Patient get(Long id)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 138 | service/PatientService.java | 38 | `public List<Patient> search(String q)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 139 | service/PatientService.java | 44 | `public Patient create(CreatePatientRequest req, User createdBy)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 140 | service/exception/BusinessRuleException.java | 9 | `public class BusinessRuleException extends RuntimeException` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 141 | service/exception/BusinessRuleException.java | 10 | `private final List<ValidationError> errors;` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 142 | service/exception/BusinessRuleException.java | 12 | `public BusinessRuleException(List<ValidationError> errors)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 143 | service/exception/NotFoundException.java | 3 | `public class NotFoundException extends RuntimeException` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 144 | service/exception/NotFoundException.java | 4 | `public NotFoundException(String message)` | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |

## 4. Otras advertencias de doclint

No cuentan como faltantes según el criterio del issue, pero son defectos de Javadoc que ya existe (`no @param`, `no @return`) o del constructor que javadoc ve (`use of default constructor`).

| # | Archivo | Línea | Elemento | Advertencia | Autor (`git blame`) | Commit | Estado |
|---:|---|---:|---|---|---|---|---|
| 1 | AgendaApplication.java | 7 | `public class AgendaApplication` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 2 | api/AppointmentController.java | 23 | `public class AppointmentController` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 3 | api/AuthController.java | 17 | `public class AuthController` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 4 | api/CatalogController.java | 16 | `public class CatalogController` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 5 | api/PatientController.java | 23 | `public class PatientController` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 6 | api/dto/LoginResponse.java | 7 | `public record LoginResponse` | no @param for token | Gervi_67 | `ae235c1` | Pendiente |
| 7 | api/dto/LoginResponse.java | 7 | `public record LoginResponse` | no @param for expiresInMinutes | Gervi_67 | `ae235c1` | Pendiente |
| 8 | api/dto/LoginResponse.java | 7 | `public record LoginResponse` | no @param for user | Gervi_67 | `ae235c1` | Pendiente |
| 9 | api/error/GlobalExceptionHandler.java | 18 | `public class GlobalExceptionHandler` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 10 | api/security/CurrentUserArgumentResolver.java | 24 | `public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 11 | api/security/JwtAuthFilter.java | 24 | `public class JwtAuthFilter extends OncePerRequestFilter` | use of default constructor | Gervi_67 | `ae235c1` | Limitación aceptada (constructor de Lombok) |
| 12 | api/security/JwtService.java | 27 | `public class JwtService` | use of default constructor | Gervi_67 | `ae235c1` | Pendiente |
| 13 | api/security/JwtService.java | 59 | `public Long verify(String token)` | no @param for token | Gervi_67 | `ae235c1` | Pendiente |
| 14 | api/security/JwtService.java | 59 | `public Long verify(String token)` | no @return | Gervi_67 | `ae235c1` | Pendiente |
| 15 | config/DemoUserSeeder.java | 22 | `public class DemoUserSeeder implements CommandLineRunner` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 16 | config/OpenApiConfig.java | 11 | `public class OpenApiConfig` | use of default constructor | Gervi_67 | `ae235c1` | Pendiente |
| 17 | config/WebConfig.java | 19 | `public class WebConfig implements WebMvcConfigurer` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 18 | config/WebConfig.java | 53 | `public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration(JwtAuthFilter filter)` | no @param for filter | Gervi_67 | `ae235c1` | Pendiente |
| 19 | config/WebConfig.java | 53 | `public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration(JwtAuthFilter filter)` | no @return | Gervi_67 | `ae235c1` | Pendiente |
| 20 | domain/event/AuditLogListener.java | 16 | `public class AuditLogListener` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 21 | domain/factory/AppointmentFactory.java | 17 | `public class AppointmentFactory` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 22 | domain/factory/AppointmentFactory.java | 50 | `public Appointment fromReschedule(Appointment original, java.time.LocalDateTime newStartAt, User by)` | no @param for original | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 23 | domain/factory/AppointmentFactory.java | 50 | `public Appointment fromReschedule(Appointment original, java.time.LocalDateTime newStartAt, User by)` | no @param for newStartAt | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 24 | domain/factory/AppointmentFactory.java | 50 | `public Appointment fromReschedule(Appointment original, java.time.LocalDateTime newStartAt, User by)` | no @param for by | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 25 | domain/factory/AppointmentFactory.java | 50 | `public Appointment fromReschedule(Appointment original, java.time.LocalDateTime newStartAt, User by)` | no @return | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 26 | domain/model/Appointment.java | 14 | `public class Appointment` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 27 | domain/model/AppointmentStatus.java | 10 | `public class AppointmentStatus` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 28 | domain/model/AuditLog.java | 12 | `public class AuditLog` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 29 | domain/model/Patient.java | 13 | `public class Patient` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 30 | domain/model/Room.java | 12 | `public class Room` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 31 | domain/model/SessionType.java | 10 | `public class SessionType` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 32 | domain/model/Therapist.java | 12 | `public class Therapist` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 33 | domain/model/User.java | 12 | `public class User` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 34 | domain/state/AppointmentState.java | 16 | `AppointmentStatus cancel(Appointment appt);` | no @param for appt | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 35 | domain/state/AppointmentState.java | 16 | `AppointmentStatus cancel(Appointment appt);` | no @return | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 36 | domain/state/AppointmentState.java | 19 | `AppointmentStatus complete(Appointment appt);` | no @param for appt | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 37 | domain/state/AppointmentState.java | 19 | `AppointmentStatus complete(Appointment appt);` | no @return | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 38 | domain/state/AppointmentState.java | 22 | `AppointmentStatus reschedule(Appointment appt);` | no @param for appt | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 39 | domain/state/AppointmentState.java | 22 | `AppointmentStatus reschedule(Appointment appt);` | no @return | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 40 | domain/state/CancelledState.java | 7 | `public class CancelledState extends TerminalState` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 41 | domain/state/CompletedState.java | 7 | `public class CompletedState extends TerminalState` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 42 | domain/state/RescheduledState.java | 7 | `public class RescheduledState extends TerminalState` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 43 | domain/state/ScheduledState.java | 11 | `public class ScheduledState implements AppointmentState` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 44 | domain/state/TerminalState.java | 10 | `public abstract class TerminalState implements AppointmentState` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Pendiente |
| 45 | domain/validation/AppointmentValidationChain.java | 17 | `public class AppointmentValidationChain` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 46 | domain/validation/ValidationContext.java | 14 | `public class ValidationContext` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 47 | domain/validation/rules/OverlapValidator.java | 24 | `public class OverlapValidator implements AppointmentValidator` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 48 | domain/validation/rules/PatientLimitValidator.java | 17 | `public class PatientLimitValidator implements AppointmentValidator` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 49 | domain/validation/rules/TherapistRoomValidator.java | 23 | `public class TherapistRoomValidator implements AppointmentValidator` | use of default constructor | Ronnie | `e6ecfe0` | Limitación aceptada (constructor de Lombok) |
| 50 | service/AppointmentService.java | 30 | `public class AppointmentService` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 51 | service/AuditPayloadSerializer.java | 21 | `public class AuditPayloadSerializer` | use of default constructor | P-04 (este cambio) | `-` | Limitación aceptada (constructor de Lombok) |
| 52 | service/AuthService.java | 14 | `public class AuthService` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 53 | service/CatalogService.java | 14 | `public class CatalogService` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
| 54 | service/PatientService.java | 22 | `public class PatientService` | use of default constructor | Juan-Hernandez-Miranda | `c933d9d` | Limitación aceptada (constructor de Lombok) |
