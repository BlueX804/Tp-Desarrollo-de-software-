package com.capitalhumano.catalogo.controller;

import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import com.capitalhumano.catalogo.dto.OpcionResponse;
import com.capitalhumano.catalogo.service.OpcionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/preguntas/{idPregunta}/opciones")
@Tag(name = "Opciones", description = "Consulta y alta de opciones de respuesta")
public class OpcionController {
    private final OpcionService opcionService;

    public OpcionController(OpcionService opcionService) {
        this.opcionService = opcionService;
    }

    @GetMapping
    @Operation(summary = "Listar opciones de una pregunta")
    @ApiResponse(responseCode = "200", description = "Opciones ordenadas por orden de visualización")
    @ApiResponse(responseCode = "404", description = "Pregunta inexistente o dada de baja")
    public List<OpcionResponse> listar(
            @Parameter(description = "Identificador de la pregunta") @PathVariable Long idPregunta,
            @RequestParam(required = false, defaultValue = "asc") String direccion) {
        return opcionService.listar(idPregunta, "desc".equalsIgnoreCase(direccion));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar una opción a una pregunta")
    @ApiResponse(responseCode = "201", description = "Opción creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Pregunta inexistente o dada de baja")
    @ApiResponse(responseCode = "409", description = "Orden ya utilizado para esa pregunta")
    public OpcionResponse crear(
            @Parameter(description = "Identificador de la pregunta") @PathVariable Long idPregunta,
            @Valid @RequestBody AltaOpcionRequest request) {
        return opcionService.crear(idPregunta, request);
    }

    @PutMapping("/{idOpcion}")
    @Operation(summary = "Modificar una opción de respuesta")
    public OpcionResponse modificar(
            @PathVariable Long idPregunta,
            @PathVariable Long idOpcion,
            @Valid @RequestBody AltaOpcionRequest request) {
        return opcionService.modificar(idPregunta, idOpcion, request);
    }

    @DeleteMapping("/{idOpcion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una opción de respuesta")
    public void eliminar(@PathVariable Long idPregunta, @PathVariable Long idOpcion) {
        opcionService.eliminar(idPregunta, idOpcion);
    }
}
