package com.capitalhumano.evaluacion;

import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionController {
    private final ServicioEvaluacion servicioEvaluacion;

    public EvaluacionController(ServicioEvaluacion servicioEvaluacion) {
        this.servicioEvaluacion = servicioEvaluacion;
    }

    @PostMapping
    public AccesoCuestionarioDTO evaluar(@Valid @RequestBody AltaEvaluacionDTO datos, Principal principal) {
        return servicioEvaluacion.evaluar(datos, principal);
    }
}
