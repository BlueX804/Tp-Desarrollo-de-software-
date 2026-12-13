package com.capitalhumano.puesto;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PuestoController {

    private final ServicioPuesto servicioPuesto;

    public PuestoController(ServicioPuesto servicioPuesto) {
        this.servicioPuesto = servicioPuesto;
    }

    @PostMapping("/api/puestos")
    @ResponseStatus(HttpStatus.CREATED)
    public PuestoDetalleDTO alta(@Valid @RequestBody AltaPuestoDTO datos) {
        return servicioPuesto.darDeAltaPuesto(datos);
    }

    /** Combo de empresas de la pantalla de alta. */
    @GetMapping("/api/empresas")
    public List<EmpresaDTO> listarEmpresas() {
        return servicioPuesto.listarEmpresas();
    }

    @GetMapping("/api/puestos")
    public List<PuestoDetalleDTO> listar() {
        return servicioPuesto.listarPuestos();
    }
}
