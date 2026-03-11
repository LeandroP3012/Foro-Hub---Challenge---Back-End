package med.voll.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import med.voll.api.domain.ValidacionException;
import med.voll.api.domain.topico.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/topicos")
@SecurityRequirement(name = "bearer-key")
@Tag(name = "Topicos", description = "CRUD de tópicos del foro")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @PostMapping
    @Transactional
        @Operation(summary = "Registrar tópico", description = "Crea un nuevo tópico. No permite duplicados con mismo título y mensaje")
        @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tópico creado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = DatosRespuestaTopico.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o tópico duplicado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "No autorizado", content = @Content)
        })
    public ResponseEntity<DatosRespuestaTopico> registrarTopico(
            @RequestBody @Valid DatosRegistroTopico datos,
            UriComponentsBuilder uriComponentsBuilder) {

        // Validar que no exista un tópico duplicado (mismo título y mensaje)
        if (topicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())) {
            throw new ValidacionException("Ya existe un tópico con el mismo título y mensaje");
        }

        Topico topico = topicoRepository.save(new Topico(datos));
        var uri = uriComponentsBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DatosRespuestaTopico(topico));
    }

    @GetMapping
        @Operation(summary = "Listar tópicos", description = "Retorna tópicos paginados. Permite filtro opcional por curso y año")
        @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "No autorizado", content = @Content)
        })
    public ResponseEntity<Page<DatosListadoTopico>> listadoTopicos(
            @Parameter(description = "Paginación y ordenamiento. Default: size=10, sort=fechaCreacion,asc")
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.ASC) Pageable paginacion,
            @Parameter(description = "Filtro por nombre de curso (opcional)", example = "Spring Boot 3")
            @RequestParam(required = false) String curso,
            @Parameter(description = "Filtro por año de creación (opcional). Debe enviarse junto a curso", example = "2026")
            @RequestParam(required = false) Integer anio) {

        Page<Topico> topicos;
        if (curso != null && anio != null) {
            topicos = topicoRepository.findByCursoAndAnio(curso, anio, paginacion);
        } else {
            topicos = topicoRepository.findAll(paginacion);
        }

        return ResponseEntity.ok(topicos.map(DatosListadoTopico::new));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de tópico", description = "Retorna el detalle de un tópico por su id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DatosRespuestaTopico.class))),
            @ApiResponse(responseCode = "404", description = "Tópico no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<DatosRespuestaTopico> detalleTopico(@PathVariable Long id) {
        var topico = topicoRepository.findById(id);
        if (topico.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new DatosRespuestaTopico(topico.get()));
    }

    @PutMapping("/{id}")
    @Transactional
    @Operation(summary = "Actualizar tópico", description = "Actualiza un tópico por id. Valida existencia y evita duplicados")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tópico actualizado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DatosRespuestaTopico.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o tópico duplicado", content = @Content),
        @ApiResponse(responseCode = "404", description = "Tópico no encontrado", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<DatosRespuestaTopico> actualizarTopico(
            @PathVariable Long id,
            @RequestBody @Valid DatosActualizarTopico datos) {

        var optional = topicoRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Validar duplicado si se cambia título o mensaje
        if (datos.titulo() != null || datos.mensaje() != null) {
            String titulo = datos.titulo() != null ? datos.titulo() : optional.get().getTitulo();
            String mensaje = datos.mensaje() != null ? datos.mensaje() : optional.get().getMensaje();
            // Solo verificar si realmente cambian los valores
            if (!titulo.equals(optional.get().getTitulo()) || !mensaje.equals(optional.get().getMensaje())) {
                if (topicoRepository.existsByTituloAndMensaje(titulo, mensaje)) {
                    throw new ValidacionException("Ya existe un tópico con el mismo título y mensaje");
                }
            }
        }

        var topico = optional.get();
        topico.actualizarDatos(datos);
        return ResponseEntity.ok(new DatosRespuestaTopico(topico));
    }

    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "Eliminar tópico", description = "Elimina un tópico por id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tópico eliminado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Tópico no encontrado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity eliminarTopico(@PathVariable Long id) {
        var optional = topicoRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        topicoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
