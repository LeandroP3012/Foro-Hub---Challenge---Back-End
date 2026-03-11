package med.voll.api.domain.topico;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos para registrar un nuevo tópico")
public record DatosRegistroTopico(
        @Schema(description = "Título del tópico", example = "Duda con Spring Security")
        @NotBlank
        String titulo,
        @Schema(description = "Mensaje principal del tópico", example = "Como valido JWT en cada request?")
        @NotBlank
        String mensaje,
        @Schema(description = "Autor del tópico", example = "Juan Perez")
        @NotBlank
        String autor,
        @Schema(description = "Curso relacionado", example = "Spring Boot 3")
        @NotBlank
        String curso
) {
}
