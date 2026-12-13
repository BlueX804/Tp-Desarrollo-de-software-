package com.capitalhumano.pregunta;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** CU 20 a 23: gestionar, dar de alta, modificar y dar de baja preguntas. */
@RestController
@RequestMapping("/api/preguntas")
@Tag(name = "Preguntas", description = "Búsqueda, alta, modificación y baja de preguntas")
public class PreguntaController {

    private final ServicioPregunta servicioPregunta;

    public PreguntaController(ServicioPregunta servicioPregunta) {
        this.servicioPregunta = servicioPregunta;
    }

    /**
     * Sin criterios devuelve todas las activas (combo de la pantalla de opciones, CU 24/29).
     * Con al menos un criterio es la búsqueda del CU 20.
     */
    @GetMapping
    @Operation(summary = "Buscar preguntas activas por competencia, factor y/o nombre (contiene)")
    @ApiResponse(responseCode = "200", description = "Preguntas que coinciden con los criterios")
    public List<PreguntaResumenDTO> buscar(
            @Parameter(description = "Identificador de la competencia") @RequestParam(required = false) Long idCompetencia,
            @Parameter(description = "Identificador del factor") @RequestParam(required = false) Long idFactor,
            @Parameter(description = "Parte del nombre de la pregunta") @RequestParam(required = false) String nombre) {
        if (idCompetencia == null && idFactor == null && (nombre == null || nombre.isBlank())) {
            return servicioPregunta.listarActivas();
        }
        return servicioPregunta.buscarPreguntas(idCompetencia, idFactor, nombre);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una pregunta con sus opciones")
    @ApiResponse(responseCode = "200", description = "Pregunta encontrada")
    @ApiResponse(responseCode = "404", description = "Pregunta inexistente o dada de baja")
    public PreguntaDetalleDTO obtener(@Parameter(description = "Identificador de la pregunta") @PathVariable Long id) {
        return servicioPregunta.obtenerPreguntaPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dar de alta una pregunta con sus opciones (CU 21)")
    @ApiResponse(responseCode = "201", description = "Pregunta creada")
    @ApiResponse(responseCode = "400", description = "Datos faltantes, demasiado largos u opciones inválidas")
    @ApiResponse(responseCode = "404", description = "Factor inexistente o dado de baja")
    @ApiResponse(responseCode = "409", description = "Ya existe una pregunta con ese nombre o texto en el factor")
    public PreguntaDetalleDTO alta(@Valid @RequestBody AltaPreguntaDTO datos) {
        return servicioPregunta.darDeAltaPregunta(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modificar una pregunta y sus opciones (CU 22)")
    @ApiResponse(responseCode = "200", description = "Pregunta modificada")
    @ApiResponse(responseCode = "400", description = "Datos faltantes, demasiado largos u opciones inválidas")
    @ApiResponse(responseCode = "404", description = "Pregunta inexistente o dada de baja")
    @ApiResponse(responseCode = "409", description = "Nombre o texto repetido, u opción quitada que ya se usó en cuestionarios")
    public PreguntaDetalleDTO modificar(
            @Parameter(description = "Identificador de la pregunta") @PathVariable Long id,
            @Valid @RequestBody ModificarPreguntaDTO datos) {
        return servicioPregunta.modificarPregunta(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Dar de baja (lógica) una pregunta y registrar la auditoría (CU 23)")
    @ApiResponse(responseCode = "204", description = "Pregunta dada de baja")
    @ApiResponse(responseCode = "404", description = "Pregunta inexistente o ya dada de baja")
    public void baja(@Parameter(description = "Identificador de la pregunta") @PathVariable Long id, Principal principal) {
        servicioPregunta.darDeBajaPregunta(id, principal.getName());
    }
}
