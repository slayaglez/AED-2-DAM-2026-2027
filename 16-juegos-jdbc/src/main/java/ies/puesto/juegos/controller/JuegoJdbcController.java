package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController("juegoController")
@RequestMapping("/api/v1/juegos")
@Tag(name="JDBC", description="Operaciones sobre BBDD con JDBC")
public class JuegoJdbcController {

    private final IJuegoService servicio;

    public JuegoJdbcController(IJuegoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Obtener todos los juegos ordenados por ID")
    @ApiResponses(
            @ApiResponse(responseCode = "200", description = "El listado de juegos se obtuvo con éxito")
    )
    public List<JuegoResponse> listar() {
        return servicio.listar().stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un juego por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El juego se obtuvo con éxito",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "El ID no es valido"),
            @ApiResponse(responseCode = "404", description = "El juego no se encontró",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        Optional<Juego> juego = servicio.buscarPorId(id);
        if (juego.isEmpty()) {
            return noEncontrado("No existe el juego con ID " + id);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @PostMapping
    @Operation(summary = "Crear un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "El juego se creó con éxito"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la peticion no es valido")
    })
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        comprobarJugadores(request);
        Juego creado = servicio.crear(JuegoApiMapper.toDomain(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getIdentificador())
                .toUri();
        return ResponseEntity.created(location).body(JuegoApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El juego se actualizó con éxito",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "El ID o el cuerpo no son validos"),
            @ApiResponse(responseCode = "404", description = "El juego no se encontró",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id, @Valid @RequestBody JuegoRequest request) {
        comprobarJugadores(request);
        Optional<Juego> actualizado = servicio.actualizar(id, JuegoApiMapper.toDomain(request));
        if (actualizado.isEmpty()) {
            return noEncontrado("No existe el juego con ID " + id);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(actualizado.get()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un juego por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "El juego se eliminó con éxito"),
            @ApiResponse(responseCode = "400", description = "El ID no es valido"),
            @ApiResponse(responseCode = "404", description = "El juego no se encontró",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        if (servicio.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return noEncontrado("No existe el juego con ID " + id);
    }

    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "Buscar juegos cuyo nombre contenga un texto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos ordenados por nombre e ID, o lista vacía"),
            @ApiResponse(responseCode = "400", description = "El texto falta, está en blanco, supera 120 caracteres o contiene % o _")
    })
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto que debe aparecer en el nombre", example = "Bruma")
            @RequestParam @NotBlank @Size(max = 120) @Pattern(regexp = "^[^%_]*$") String texto) {
        return servicio.buscarPorNombre(texto).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "Buscar juegos por intervalo de precio y duración máxima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos ordenados por precio e ID"),
            @ApiResponse(responseCode = "400", description = "Falta algún parámetro o está fuera de rango")
    })
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @Parameter(description = "Precio mínimo en cent", example = "1500")
            @RequestParam @Min(0) @Max(1000000) int desde,
            @Parameter(description = "Precio máximo en cent", example = "2900")
            @RequestParam @Min(0) @Max(1000000) int hasta,
            @Parameter(description = "Duración máxima en min", example = "45")
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "desde no puede ser mayor que hasta");
        }
        return servicio.buscarPorPrecioYDuracion(desde, hasta, maxMinutos).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Buscar juegos que admitan un número de jugadores")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos ordenados por duración e ID, o lista vacía"),
            @ApiResponse(responseCode = "400", description = "Falta el parámetro o está fuera de rango")
    })
    public List<JuegoResponse> buscarParaGrupo(
            @Parameter(description = "Tamaño del grupo", example = "5")
            @RequestParam @Min(1) @Max(20) int jugadores) {
        return servicio.buscarParaGrupo(jugadores).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Buscar el juego más corto de una categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "El juego de menor duración y, si hay empate, de menor ID",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "La categoría falta, está en blanco o supera 60 caracteres"),
            @ApiResponse(responseCode = "404", description = "No hay juegos de esa categoría",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<?> buscarMasCortoDeCategoria(
            @Parameter(description = "Categoría exacta", example = "Estrategia")
            @RequestParam @NotBlank @Size(max = 60) String categoria) {
        Optional<Juego> juego = servicio.buscarMasCortoDeCategoria(categoria);
        if (juego.isEmpty()) {
            return noEncontrado("No hay juegos de la categoría " + categoria);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Contar juegos por categoría con un mínimo de juegos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categorías ordenadas por cantidad descendente y nombre, o lista vacía"),
            @ApiResponse(responseCode = "400", description = "Falta el parámetro o es menor que 1")
    })
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(
            @Parameter(description = "Número mínimo de juegos de la categoría", example = "2")
            @RequestParam @Min(1) int minimo) {
        return servicio.buscarCategoriasConMinimoDeJuegos(minimo).stream().map(JuegoApiMapper::toApi).toList();
    }

    private void comprobarJugadores(JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "maxJugadores no puede ser menor que minJugadores");
        }
    }

    private ResponseEntity<?> noEncontrado(String detalle) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle));
    }
}
