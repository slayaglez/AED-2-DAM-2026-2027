package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos", description = "Catalogo de juegos de mesa con JDBC y SQLite")
public class JuegoJdbcController {

    private final IJuegoService service;

    public JuegoJdbcController(IJuegoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar juegos", description = "Devuelve todos los juegos ordenados por ID ascendente.")
    @ApiResponse(responseCode = "200", description = "Lista de juegos, vacia si no hay ninguno",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = JuegoResponse.class))))
    @GetMapping
    public List<JuegoResponse> listar() {
        return aRespuestas(service.listar());
    }

    @Operation(summary = "Consultar un juego por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "ID invalido", content = @Content),
            @ApiResponse(responseCode = "404", description = "El juego no existe",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "ID del juego, entero positivo")
            @PathVariable("id") @Positive long id) {
        Optional<Juego> juego = service.buscarPorId(id);
        if (juego.isEmpty()) {
            return noEncontrado("No existe el juego con ID " + id);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @Operation(summary = "Crear un juego", description = "Guarda un juego nuevo y devuelve sus datos con el ID generado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Juego creado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Cuerpo invalido o minJugadores mayor que maxJugadores",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody JuegoRequest request) {
        if (!jugadoresValidos(request)) {
            return jugadoresInvalidos();
        }
        Juego creado = service.crear(JuegoApiMapper.toDomain(request));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getIdentificador())
                .toUri();
        return ResponseEntity.created(ubicacion).body(JuegoApiMapper.toApi(creado));
    }

    @Operation(summary = "Actualizar un juego", description = "Sustituye los seis valores del juego indicado conservando su ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego actualizado",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "ID o cuerpo invalidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "El juego no existe",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @Parameter(description = "ID del juego, entero positivo")
            @PathVariable("id") @Positive long id,
            @Valid @RequestBody JuegoRequest request) {
        if (!jugadoresValidos(request)) {
            return jugadoresInvalidos();
        }
        Optional<Juego> actualizado = service.actualizar(id, JuegoApiMapper.toDomain(request));
        if (actualizado.isEmpty()) {
            return noEncontrado("No existe el juego con ID " + id);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(actualizado.get()));
    }

    @Operation(summary = "Eliminar un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Juego eliminado, sin cuerpo", content = @Content),
            @ApiResponse(responseCode = "400", description = "ID invalido", content = @Content),
            @ApiResponse(responseCode = "404", description = "El juego no existe",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @Parameter(description = "ID del juego, entero positivo")
            @PathVariable("id") @Positive long id) {
        if (!service.eliminar(id)) {
            return noEncontrado("No existe el juego con ID " + id);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar juegos por nombre",
            description = "Devuelve los juegos cuyo nombre contiene el texto literal, distinguiendo mayusculas, "
                    + "minusculas y tildes. Ordenados por ID ascendente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos que coinciden, lista vacia si no hay ninguno",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = JuegoResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Texto ausente o invalido", content = @Content)
    })
    @GetMapping("/busquedas/nombre")
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Fragmento del nombre, hasta 120 caracteres y no en blanco")
            @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        return aRespuestas(service.buscarPorNombre(texto));
    }

    @Operation(summary = "Buscar juegos por categoria y duracion maxima",
            description = "Devuelve los juegos de la categoria exacta con duracion menor o igual que el maximo, "
                    + "ordenados por duracion y despues por ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos que coinciden, lista vacia si no hay ninguno",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = JuegoResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Falta un filtro o es invalido", content = @Content)
    })
    @GetMapping("/busquedas/categoria-y-duracion")
    public List<JuegoResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoria exacta, hasta 60 caracteres y no en blanco")
            @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duracion maxima en minutos, de 1 a 600")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return aRespuestas(service.buscarPorCategoriaYDuracion(categoria, maxMinutos));
    }

    @Operation(summary = "Buscar el juego mas barato para un grupo",
            description = "Entre los juegos que admiten al grupo y duran como maximo maxMinutos, devuelve el de "
                    + "menor precio; si hay empate, el de menor ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego elegido",
                    content = @Content(schema = @Schema(implementation = JuegoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Falta un filtro o es invalido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ningun juego cumple los filtros",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/busquedas/mas-barato-para-grupo")
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @Parameter(description = "Numero de jugadores del grupo, de 1 a 20")
            @RequestParam("jugadores") @Min(1) @Max(20) int jugadores,
            @Parameter(description = "Duracion maxima en minutos, de 1 a 600")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        Optional<Juego> juego = service.buscarMasBaratoParaGrupo(jugadores, maxMinutos);
        if (juego.isEmpty()) {
            return noEncontrado("Ningun juego admite " + jugadores + " jugadores en " + maxMinutos + " minutos");
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    private List<JuegoResponse> aRespuestas(List<Juego> juegos) {
        List<JuegoResponse> respuestas = new ArrayList<>();
        for (Juego juego : juegos) {
            respuestas.add(JuegoApiMapper.toApi(juego));
        }
        return respuestas;
    }

    private boolean jugadoresValidos(JuegoRequest request) {
        return request.minJugadores() <= request.maxJugadores();
    }

    private ResponseEntity<ProblemDetail> jugadoresInvalidos() {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "minJugadores no puede ser mayor que maxJugadores");
        return ResponseEntity.badRequest().body(problema);
    }

    private ResponseEntity<ProblemDetail> noEncontrado(String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problema);
    }
}
