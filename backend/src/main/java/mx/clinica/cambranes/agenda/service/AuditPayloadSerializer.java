package mx.clinica.cambranes.agenda.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Serializa a JSON el payload que acompaña a los eventos de auditoría.
 *
 * <p>Centraliza la conversión que antes estaba duplicada en
 * {@link AppointmentService} y {@link PatientService}, de modo que los
 * servicios ya no dependen de {@link ObjectMapper}.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditPayloadSerializer {

    private final ObjectMapper objectMapper;

    /**
     * Convierte el mapa recibido en una cadena JSON.
     *
     * <p>Si la serialización falla, registra un {@code warn} y devuelve
     * {@code "{}"} para no romper la transacción por un payload de auditoría.</p>
     *
     * @param data claves y valores que forman el payload
     * @return el JSON del mapa, o {@code "{}"} si no se pudo serializar
     */
    public String toJson(Map<String, ?> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            // No deberia ocurrir con Map<String, Object> de tipos basicos,
            // pero si pasa, no rompemos la transaccion por un payload de audit.
            log.warn("No se pudo serializar payload de auditoria: {}", e.getMessage());
            return "{}";
        }
    }
}
