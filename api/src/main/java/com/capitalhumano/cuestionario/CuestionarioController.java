package com.capitalhumano.cuestionario;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cuestionarios")
public class CuestionarioController {
    private final CuestionarioService cuestionarioService;

    public CuestionarioController(CuestionarioService cuestionarioService) {
        this.cuestionarioService = cuestionarioService;
    }

    @GetMapping("/acceso/{clave}")
    public CuestionarioAccesoDTO consultar(@PathVariable String clave) {
        return cuestionarioService.consultar(clave);
    }

    @PostMapping("/{clave}/iniciar")
    public CuestionarioAccesoDTO iniciar(@PathVariable String clave) {
        return cuestionarioService.iniciar(clave);
    }

    @PostMapping("/{clave}/completar")
    public CuestionarioAccesoDTO completar(@PathVariable String clave,
                                           @Valid @RequestBody CompletarCuestionarioDTO datos) {
        return cuestionarioService.completar(clave, datos);
    }
}
