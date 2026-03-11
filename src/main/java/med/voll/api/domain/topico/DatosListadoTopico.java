package med.voll.api.domain.topico;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Datos de tópico para listados")
public record DatosListadoTopico(
    @Schema(description = "Identificador único", example = "1")
        Long id,
    @Schema(description = "Título", example = "Duda con Spring Security")
        String titulo,
    @Schema(description = "Mensaje", example = "Como valido JWT en cada request?")
        String mensaje,
    @Schema(description = "Fecha de creación", example = "2026-03-10T21:10:00")
        LocalDateTime fechaCreacion,
    @Schema(description = "Estado", example = "ABIERTO")
        StatusTopico status,
    @Schema(description = "Autor", example = "Juan Perez")
        String autor,
    @Schema(description = "Curso", example = "Spring Boot 3")
        String curso
) {
    public DatosListadoTopico(Topico topico) {
        this(topico.getId(), topico.getTitulo(), topico.getMensaje(),
                topico.getFechaCreacion(), topico.getStatus(),
                topico.getAutor(), topico.getCurso());
    }
}
