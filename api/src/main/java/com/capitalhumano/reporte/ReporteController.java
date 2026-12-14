package com.capitalhumano.reporte;

import com.capitalhumano.reporte.dto.PaginaDTO;
import com.capitalhumano.reporte.dto.EvaluacionOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.FiltrosOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.PuestoOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.ReporteOrdenMeritoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/** Endpoints del CU 28 — Emitir orden de mérito. Sin lógica: delega en {@link ServicioReporte}. */
@RestController
@RequestMapping("/api/reportes/orden-merito")
@Tag(name = "Orden de mérito (CU 28)")
public class ReporteController {

    private final ServicioReporte servicioReporte;

    public ReporteController(ServicioReporte servicioReporte) {
        this.servicioReporte = servicioReporte;
    }

    @Operation(summary = "Opciones de los filtros",
            description = "Empresas y puestos vigentes para completar los dropdowns de la pantalla.")
    @GetMapping("/filtros")
    public FiltrosOrdenMeritoDTO filtros() {
        return servicioReporte.obtenerOpcionesDeFiltro();
    }

    @Operation(summary = "Buscar puestos",
            description = "Grilla de puestos con cantidad de candidatos y evaluaciones completadas. "
                    + "Requiere al menos un filtro (idEmpresa, idPuesto o codigo); si no, responde 400. "
                    + "'pagina' es base 0.")
    @GetMapping("/puestos")
    public PaginaDTO<PuestoOrdenMeritoDTO> buscarPuestos(
            @RequestParam(required = false) Long idEmpresa,
            @RequestParam(required = false) Long idPuesto,
            @RequestParam(required = false) String codigo,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanio) {
        return servicioReporte.listarPuestos(new FiltroPuestoOrdenMerito(idEmpresa, idPuesto, codigo), pagina, tamanio);
    }

    @Operation(summary = "Evaluaciones del puesto",
            description = "Evaluaciones entre las que se elige para emitir el orden de mérito. Responde 422 si el "
                    + "puesto no tiene evaluaciones asignadas o si ninguna fue completada.")
    @GetMapping("/puestos/{idPuesto}/evaluaciones")
    public List<EvaluacionOrdenMeritoDTO> evaluaciones(@PathVariable Long idPuesto) {
        return servicioReporte.listarEvaluacionesParaOrdenMerito(idPuesto);
    }

    @Operation(summary = "Emitir orden de mérito",
            description = "Genera el reporte de un puesto. Sin 'idEvaluacion' incluye todas sus evaluaciones. "
                    + "'emitidoPor' es el usuario autenticado.")
    @GetMapping("/puestos/{idPuesto}/reporte")
    public ReporteOrdenMeritoDTO emitir(@PathVariable Long idPuesto,
                                        @RequestParam(required = false) Long idEvaluacion,
                                        Principal principal) {
        return servicioReporte.generarOrdenMerito(idPuesto, idEvaluacion, principal.getName());
    }
}
