package mx.clinica.cambranes.agenda.domain.repository;

import mx.clinica.cambranes.agenda.domain.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio de citas ({@link Appointment}).
 * <p>
 * Las consultas que filtran por estado usan las constantes de
 * {@link mx.clinica.cambranes.agenda.domain.model.AppointmentStatus}
 * con su nombre completo, en lugar de escribir los ids 1 y 4 a mano.
 * Spring Data valida estas consultas al arrancar la aplicacion.
 */
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Busca las citas que se enciman con un horario y que todavia ocupan
     * recursos, es decir, las que estan en estado SCHEDULED o COMPLETED.
     * Las CANCELLED y RESCHEDULED no se toman en cuenta porque liberan el horario.
     *
     * @param startAt   inicio del horario que se quiere revisar
     * @param endAt     fin del horario que se quiere revisar
     * @param excludeId id de una cita que no se debe contar (por ejemplo la que
     *                  se esta reprogramando); puede ser {@code null}
     * @return citas que se enciman con el horario; lista vacia si no hay ninguna
     */
    @Query("""
        SELECT a FROM Appointment a
        WHERE a.status.id IN (mx.clinica.cambranes.agenda.domain.model.AppointmentStatus.SCHEDULED,
                              mx.clinica.cambranes.agenda.domain.model.AppointmentStatus.COMPLETED)
          AND a.startAt < :endAt
          AND a.endAt   > :startAt
          AND (:excludeId IS NULL OR a.id <> :excludeId)
    """)
    List<Appointment> findOverlapping(
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt")   LocalDateTime endAt,
            @Param("excludeId") Long excludeId
    );

    /**
     * Obtiene las citas que empiezan dentro de un rango de fechas, ordenadas
     * de la mas proxima a la mas lejana. Se usa para mostrar la agenda.
     * <p>
     * Usa JOIN FETCH para traer paciente, terapeuta, sala y tipo de sesion en
     * la misma consulta y evitar el problema N+1 cuando el mapper arma el DTO.
     *
     * @param from inicio del rango (incluido)
     * @param to   fin del rango (no incluido)
     * @return citas del rango ordenadas por fecha de inicio ascendente
     */
    @Query("""
        SELECT DISTINCT a FROM Appointment a
        JOIN FETCH a.patient
        JOIN FETCH a.therapist
        JOIN FETCH a.room
        JOIN FETCH a.sessionType
        WHERE a.startAt >= :from AND a.startAt < :to
        ORDER BY a.startAt ASC
    """)
    List<Appointment> findInRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /**
     * Obtiene el historial de citas de un paciente, de la mas reciente a la
     * mas antigua, sin importar su estado.
     *
     * @param patientId id del paciente
     * @return citas del paciente ordenadas por fecha de inicio descendente
     */
    @Query("""
        SELECT DISTINCT a FROM Appointment a
        JOIN FETCH a.patient
        JOIN FETCH a.therapist
        JOIN FETCH a.room
        JOIN FETCH a.sessionType
        WHERE a.patient.id = :patientId
        ORDER BY a.startAt DESC
    """)
    List<Appointment> findByPatientId(@Param("patientId") Long patientId);

    /**
     * Cuenta las citas programadas (SCHEDULED) de un paciente. Se usa para
     * validar el limite de citas activas por paciente. Las completadas,
     * canceladas y reprogramadas no cuentan.
     *
     * @param patientId id del paciente
     * @param excludeId id de una cita que no se debe contar; puede ser {@code null}
     * @return numero de citas programadas del paciente
     */
    @Query("""
        SELECT COUNT(a) FROM Appointment a
        WHERE a.patient.id = :patientId
          AND a.status.id  = mx.clinica.cambranes.agenda.domain.model.AppointmentStatus.SCHEDULED
          AND (:excludeId IS NULL OR a.id <> :excludeId)
    """)
    long countScheduledByPatient(@Param("patientId") Long patientId, @Param("excludeId") Long excludeId);
}
