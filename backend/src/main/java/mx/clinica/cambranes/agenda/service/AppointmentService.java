package mx.clinica.cambranes.agenda.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.clinica.cambranes.agenda.api.dto.CreateAppointmentRequest;
import mx.clinica.cambranes.agenda.api.dto.RescheduleRequest;
import mx.clinica.cambranes.agenda.domain.event.AppointmentEvent;
import mx.clinica.cambranes.agenda.domain.factory.AppointmentFactory;
import mx.clinica.cambranes.agenda.domain.model.*;
import mx.clinica.cambranes.agenda.domain.repository.*;
import mx.clinica.cambranes.agenda.domain.state.AppointmentStateResolver;
import mx.clinica.cambranes.agenda.domain.validation.AppointmentValidationChain;
import mx.clinica.cambranes.agenda.domain.validation.ValidationContext;
import mx.clinica.cambranes.agenda.domain.validation.ValidationError;
import mx.clinica.cambranes.agenda.service.exception.BusinessRuleException;
import mx.clinica.cambranes.agenda.service.exception.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final TherapistRepository therapistRepository;
    private final RoomRepository roomRepository;
    private final SessionTypeRepository sessionTypeRepository;
    private final AppointmentFactory factory;
    private final AppointmentValidationChain validationChain;
    private final AppointmentStateResolver stateResolver;
    private final ApplicationEventPublisher events;
    private final AuditPayloadSerializer auditPayloadSerializer;

    @Transactional(readOnly = true)
    public List<Appointment> findByDate(LocalDate date) {
        return appointmentRepository.findInRange(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public List<Appointment> findByRange(LocalDate from, LocalDate to) {
        return appointmentRepository.findInRange(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public Appointment get(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cita " + id + " no existe."));
    }

    @Transactional(readOnly = true)
    public List<Appointment> findByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @Transactional(readOnly = true)
    public List<ValidationError> check(CreateAppointmentRequest req, Long excludeId) {
        ValidationContext ctx = buildContext(req, excludeId);
        return validationChain.run(ctx);
    }

    /** Agrupa el paciente y los recursos necesarios para crear una cita. */
    private record CatalogosCita(Patient patient, Therapist therapist, Room room, SessionType sessionType) {
    }

    /**
     * Carga el paciente, terapeuta, sala y tipo de sesión solicitados.
     * Se aplicó Extract Method para concentrar las búsquedas y simplificar
     * {@link #create}.
     */
    private CatalogosCita loadCatalogs(CreateAppointmentRequest req) {
        Patient patient = patientRepository.findById(req.patientId())
                .orElseThrow(() -> new NotFoundException("Paciente " + req.patientId() + " no existe."));
        Therapist therapist = therapistRepository.findById(req.therapistId())
                .orElseThrow(() -> new NotFoundException("Terapeuta " + req.therapistId() + " no existe."));
        Room room = roomRepository.findById(req.roomId())
                .orElseThrow(() -> new NotFoundException("Sala " + req.roomId() + " no existe."));
        SessionType sessionType = sessionTypeRepository.findById(req.sessionTypeId())
                .orElseThrow(() -> new NotFoundException("Tipo de sesion " + req.sessionTypeId() + " no existe."));
        return new CatalogosCita(patient, therapist, room, sessionType);
    }

    /**
     * Valida y guarda una cita programada, la revalida y publica el evento de
     * creación.
     *
     * @param req datos de la cita
     * @param by  usuario que realiza el alta
     * @return cita guardada
     */
    @Transactional
    public Appointment create(CreateAppointmentRequest req, User by) {
        CatalogosCita catalogos = loadCatalogs(req);

        ValidationContext ctx = buildContext(req, null);
        validateOrThrow(ctx, null);

        Appointment toSave = factory.newScheduled(req, catalogos.patient(), catalogos.therapist(), catalogos.room(),
                catalogos.sessionType(), by);
        Appointment saved = appointmentRepository.save(toSave);

        // Revalidar despues del flush y excluir la cita recien insertada evita
        // detectarla como conflicto consigo misma. Si se detecta un conflicto,
        // la excepcion revierte la operacion dentro de esta transaccion.
        ctx = buildContext(req, saved.getId());
        revalidateAfterWrite(ctx, "crear cita id=" + saved.getId());
        publishCreated(saved, catalogos.patient(), by);
        log.info("Cita creada id={} paciente={} terapeuta={} inicio={} por usuario={}",
                saved.getId(), catalogos.patient().getId(), catalogos.therapist().getId(), saved.getStartAt(),
                by.getId());
        return saved;
    }

    /**
     * Construye el payload de auditoría y publica el evento de cita creada.
     * Se aplicó Extract Method para separar la publicación del guardado en {@link #create}.
     */
    private void publishCreated(Appointment saved, Patient patient, User by) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("patientId", patient.getId());
        payload.put("startAt", saved.getStartAt().toString());
        events.publishEvent(new AppointmentEvent.Created(saved, by, auditPayloadSerializer.toJson(payload)));
    }

    @Transactional
    public void cancel(Long id, String reason, User by) {
        Appointment appt = get(id);
        AppointmentStatus next = stateResolver.resolve(appt).cancel(appt);
        appt.setStatus(next);
        appt.setCancelledReason(reason);
        appt.setCancelledAt(java.time.OffsetDateTime.now());
        Appointment saved = appointmentRepository.save(appt);

        events.publishEvent(new AppointmentEvent.Cancelled(saved, by,
                auditPayloadSerializer.toJson(Map.of("reason", reason == null ? "" : reason))));
        log.info("Cita cancelada id={} motivo='{}' por usuario={}", id, reason, by.getId());
    }

    @Transactional
    public void complete(Long id, User by) {
        Appointment appt = get(id);
        AppointmentStatus next = stateResolver.resolve(appt).complete(appt);
        appt.setStatus(next);
        Appointment saved = appointmentRepository.save(appt);

        events.publishEvent(new AppointmentEvent.Completed(saved, by,
                auditPayloadSerializer.toJson(Map.of("newStatus", "COMPLETED"))));
        log.info("Cita completada id={} por usuario={}", id, by.getId());
    }

    @Transactional
    public Appointment reschedule(Long id, RescheduleRequest req, User by) {
        Appointment original = get(id);

        // Excluir la cita original evita detectarla como conflicto consigo misma
        // mientras todavia conserva el estado Programada.
        ValidationContext ctx = buildRescheduleContext(original, req.startAt(), original.getId());
        validateOrThrow(ctx, null);

        // Archivar original via State pattern.
        AppointmentStatus archived = stateResolver.resolve(original).reschedule(original);
        original.setStatus(archived);
        appointmentRepository.save(original);

        Appointment newAppt = factory.fromReschedule(original, req.startAt(), by);
        Appointment saved = appointmentRepository.save(newAppt);

        // Revalidar la cita nueva y excluirla del chequeo. Si hay un conflicto,
        // la excepcion tambien revierte el cambio de estado de la original.
        ctx = buildRescheduleContext(original, req.startAt(), saved.getId());
        revalidateAfterWrite(ctx, "reprogramar cita original=" + original.getId() + " nueva=" + saved.getId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("newAppointmentId", saved.getId());
        payload.put("newStartAt", req.startAt().toString());
        events.publishEvent(new AppointmentEvent.Rescheduled(original, by, auditPayloadSerializer.toJson(payload)));
        log.info("Cita reprogramada original={} nueva={} inicio={} por usuario={}",
                original.getId(), saved.getId(), req.startAt(), by.getId());
        return saved;
    }

    private ValidationContext buildContext(CreateAppointmentRequest req, Long excludeId) {
        LocalDateTime end = req.startAt().plusMinutes(req.durationMinutes());
        return ValidationContext.builder()
                .patientId(req.patientId())
                .therapistId(req.therapistId())
                .roomId(req.roomId())
                .startAt(req.startAt())
                .endAt(end)
                .excludeAppointmentId(excludeId)
                .build();
    }

    /**
     * Ejecuta la cadena de validaciones y lanza una excepcion si encuentra errores.
     *
     * @param ctx         contexto con los datos necesarios para validar la cita
     * @param postWriteOp descripcion de la operacion posterior a una escritura,
     *                    usada para registrar conflictos detectados; puede ser null
     * @throws BusinessRuleException si la cadena devuelve uno o mas errores
     */
    private void validateOrThrow(ValidationContext ctx, String postWriteOp) {
        List<ValidationError> errors = validationChain.run(ctx);
        if (errors.isEmpty())
            return;
        if (postWriteOp != null)
            log.warn("TOCTOU detectado al {}: {}", postWriteOp, errors);
        throw new BusinessRuleException(errors); // único throw con errores de la cadena
    }

    /**
     * Sincroniza los cambios pendientes con la base de datos y vuelve a validar
     * el contexto para detectar conflictos visibles despues de la escritura.
     *
     * @param ctx         contexto con los datos necesarios para validar la cita
     * @param postWriteOp descripcion de la operacion, usada en el registro de
     *                    conflictos
     * @throws BusinessRuleException si la validacion posterior a la escritura falla
     */
    private void revalidateAfterWrite(ValidationContext ctx, String postWriteOp) {
        appointmentRepository.flush();
        validateOrThrow(ctx, postWriteOp);
    }

    /**
     * Construye el contexto de validacion para el nuevo horario de una cita,
     * conservando sus recursos y calculando el fin con su duracion actual.
     *
     * @param original    cita que se desea reprogramar
     * @param nuevoInicio fecha y hora de inicio propuestas
     * @param excludeId   identificador de la cita que se excluira de la validacion
     * @return contexto con paciente, terapeuta, sala y rango horario de la nueva
     *         cita
     */
    private ValidationContext buildRescheduleContext(Appointment original, LocalDateTime nuevoInicio, Long excludeId) {
        return ValidationContext.builder()
                .patientId(original.getPatient().getId())
                .therapistId(original.getTherapist().getId())
                .roomId(original.getRoom().getId())
                .startAt(nuevoInicio)
                .endAt(nuevoInicio.plusMinutes(original.getDurationMinutes()))
                .excludeAppointmentId(excludeId)
                .build();
    }
}
