package com.capitalhumano.evaluacion;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** CU 25 — Evaluar a candidatos. */
@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionController {

    private final EvaluacionService evaluacionService;
    private final ServicioEvaluacion servicioEvaluacion;

    public EvaluacionController(EvaluacionService evaluacionService,
                                ServicioEvaluacion servicioEvaluacion) {
        this.evaluacionService = evaluacionService;
        this.servicioEvaluacion = servicioEvaluacion;
    }

    @GetMapping("/candidatos")
    public PaginaCandidatosDTO buscarCandidatos(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) Long nroCandidato,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return evaluacionService.buscarCandidatos(nombre, apellido, nroCandidato, page, size);
    }

    @PostMapping("/validar-candidatos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void validarCandidatos(@RequestBody List<Long> idsCandidatos) {
        evaluacionService.validarCandidatosDisponibles(idsCandidatos);
    }

    @GetMapping("/puestos")
    public List<PuestoEvaluacionDTO> listarPuestos() {
        return evaluacionService.listarPuestosDisponibles();
    }

    @GetMapping("/puestos/{idPuesto}/validar")
    public PuestoEvaluacionDTO validarPuesto(@PathVariable Long idPuesto) {
        return evaluacionService.validarPuestoParaEvaluar(idPuesto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluacionCreadaDTO crearEvaluacion(@Valid @RequestBody CrearEvaluacionDTO dto, Principal principal) {
        return evaluacionService.crearEvaluacion(dto, principal.getName());
    }

    @PostMapping("/alta")
    public AccesoCuestionarioDTO evaluar(@Valid @RequestBody AltaEvaluacionDTO datos, Principal principal) {
        return servicioEvaluacion.evaluar(datos, principal);
    }

    @GetMapping("/{id}/exportar")
    public ResponseEntity<byte[]> exportarClaves(@PathVariable Long id) {
        EvaluacionService.ArchivoExportado archivo = evaluacionService.exportarClavesExcel(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archivo.nombreArchivo() + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel; charset=UTF-8"))
                .body(archivo.contenido());
    }
}