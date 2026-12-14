package com.capitalhumano.cuestionario;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** CU 26 — Completar cuestionario (actor: Candidato). */
@RestController
@RequestMapping("/api/cuestionarios")
public class CuestionarioController {

    private final CuestionarioService cuestionarioService;

    public CuestionarioController(CuestionarioService cuestionarioService) {
        this.cuestionarioService = cuestionarioService;
    }

    @PostMapping("/ingresar")
    public EstadoIngresoCuestionarioDTO ingresar(@Valid @RequestBody IngresoCuestionarioDTO dto) {
        return cuestionarioService.ingresarCuestionario(dto);
    }

    @PostMapping("/{id}/comenzar")
    public BloqueCuestionarioDTO iniciar(@PathVariable Long id) {
        return cuestionarioService.iniciarCuestionario(id);
    }

    @PostMapping("/{id}/bloques/{nroBloque}/responder")
    public Object responderBloque(@PathVariable Long id,
                                  @PathVariable Integer nroBloque,
                                  @Valid @RequestBody ResponderBloqueDTO dto) {
        return cuestionarioService.responderBloque(id, nroBloque, dto);
    }

    @GetMapping("/{id}/resultado")
    public ResultadoCuestionarioDTO obtenerResultado(@PathVariable Long id) {
        return cuestionarioService.obtenerResultado(id);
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