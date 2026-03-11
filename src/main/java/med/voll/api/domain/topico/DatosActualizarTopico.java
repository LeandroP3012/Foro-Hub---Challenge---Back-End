package med.voll.api.domain.topico;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para actualizar un tópico")
public record DatosActualizarTopico(
        @Schema(description = "Nuevo título del tópico", example = "Duda resuelta de Spring Security")
        String titulo,
        @Schema(description = "Nuevo mensaje del tópico", example = "Ya pude validar JWT con filtro")
        String mensaje,
        @Schema(description = "Autor", example = "Juan Perez")
        String autor,
        @Schema(description = "Curso", example = "Spring Boot 3")
        String curso,
        @Schema(description = "Estado del tópico", example = "RESUELTO")
        StatusTopico status
) {
}
