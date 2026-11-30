package mx.clinica.cambranes.agenda.domain.validation.rules;

import lombok.RequiredArgsConstructor;
import mx.clinica.cambranes.agenda.domain.model.Room;
import mx.clinica.cambranes.agenda.domain.model.Therapist;
import mx.clinica.cambranes.agenda.domain.repository.TherapistRepository;
import mx.clinica.cambranes.agenda.domain.validation.AppointmentValidator;
import mx.clinica.cambranes.agenda.domain.validation.ValidationContext;
import mx.clinica.cambranes.agenda.domain.validation.ValidationError;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Verifica que la sala elegida sea la sala asignada al terapeuta.
 * Se ejecuta antes que los demás validadores (orden 5).
 */
@Component
@Order(5)
@RequiredArgsConstructor
public class TherapistRoomValidator implements AppointmentValidator {

    private final TherapistRepository therapistRepository;

    /**
     * Compara la sala del contexto con la sala del terapeuta.
     * Si el terapeuta no existe no agrega errores: de eso se encarga
     * AppointmentService.create, que responde 404 antes de la cadena.
     *
     * @param ctx datos de la cita que se está validando
     * @return lista con un error de tipo "room", o vacía si todo es correcto
     */
    @Override
    public List<ValidationError> validate(ValidationContext ctx) {
        Long therapistId = ctx.getTherapistId();
        if (therapistId == null) return List.of();

        Optional<Therapist> therapist = therapistRepository.findById(therapistId);
        if (therapist.isEmpty()) return List.of();

        Room room = therapist.get().getRoom();
        if (room == null) {
            return List.of(ValidationError.of("room",
                    "El terapeuta seleccionado no tiene una sala asignada."));
        }
        if (!room.getId().equals(ctx.getRoomId())) {
            return List.of(ValidationError.of("room",
                    "La sala no corresponde al terapeuta seleccionado."));
        }
        return List.of();
    }
}