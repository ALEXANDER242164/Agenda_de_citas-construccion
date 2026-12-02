package mx.clinica.cambranes.agenda.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas del serializador del payload de auditoría: conversión correcta
 * de un mapa y respaldo a {@code "{}"} con {@code warn} cuando Jackson falla.
 */
@ExtendWith(OutputCaptureExtension.class)
class AuditPayloadSerializerTest {

    private final AuditPayloadSerializer serializer = new AuditPayloadSerializer(new ObjectMapper());

    @Test
    void toJson_mapaValido_devuelveJsonEsperado() {
        assertThat(serializer.toJson(Map.of("folio", "PAC-0001")))
                .isEqualTo("{\"folio\":\"PAC-0001\"}");
    }

    @Test
    void toJson_falloDeSerializacion_registraWarnYDevuelveObjetoVacio(CapturedOutput output) {
        // Jackson no sabe serializar un Object sin propiedades: lanza
        // InvalidDefinitionException, subclase de JsonProcessingException.
        String json = serializer.toJson(Map.of("x", new Object()));

        assertThat(json).isEqualTo("{}");
        assertThat(output).contains("WARN").contains("No se pudo serializar payload de auditoria");
    }
}
