package mx.clinica.cambranes.agenda.domain.validation;

import mx.clinica.cambranes.agenda.domain.model.Room;
import mx.clinica.cambranes.agenda.domain.model.Therapist;
import mx.clinica.cambranes.agenda.domain.repository.TherapistRepository;
import mx.clinica.cambranes.agenda.domain.validation.rules.TherapistRoomValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TherapistRoomValidatorTest {

    private TherapistRepository repo;
    private TherapistRoomValidator validator;

    @BeforeEach
    void setUp() {
        repo = mock(TherapistRepository.class);
        validator = new TherapistRoomValidator(repo);
    }

    @Test
    void salaCoincidente_noReportaErrores() {
        when(repo.findById(2L)).thenReturn(Optional.of(terapeuta(2L, room(3L))));

        assertThat(validator.validate(ctx(2L, 3L))).isEmpty();
    }

    @Test
    void salaDistinta_reportaErrorRoom() {
        when(repo.findById(2L)).thenReturn(Optional.of(terapeuta(2L, room(3L))));

        List<ValidationError> errors = validator.validate(ctx(2L, 4L));

        assertThat(errors).containsExactly(ValidationError.of("room",
                "La sala no corresponde al terapeuta seleccionado."));
    }

    @Test
    void terapeutaSinSala_reportaErrorRoom() {
        when(repo.findById(2L)).thenReturn(Optional.of(terapeuta(2L, null)));

        List<ValidationError> errors = validator.validate(ctx(2L, 3L));

        assertThat(errors).containsExactly(ValidationError.of("room",
                "El terapeuta seleccionado no tiene una sala asignada."));
    }

    @Test
    void terapeutaInexistente_devuelveListaVacia() {
        when(repo.findById(2L)).thenReturn(Optional.empty());

        assertThat(validator.validate(ctx(2L, 3L))).isEmpty();
    }

    private ValidationContext ctx(Long therapistId, Long roomId) {
        return ValidationContext.builder()
                .patientId(1L).therapistId(therapistId).roomId(roomId)
                .startAt(LocalDateTime.of(2026, 5, 13, 10, 0))
                .endAt(LocalDateTime.of(2026, 5, 13, 11, 0))
                .build();
    }

    private Therapist terapeuta(Long id, Room room) {
        Therapist t = new Therapist();
        t.setId(id);
        t.setRoom(room);
        return t;
    }

    private Room room(Long id) {
        Room r = new Room();
        r.setId(id);
        return r;
    }
}