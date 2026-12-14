package com.capitalhumano.catalogo;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/factores")
public class FactorController {

    private final ServicioFactor servicioFactor;

    public FactorController(ServicioFactor servicioFactor) {
        this.servicioFactor = servicioFactor;
    }

    @GetMapping
    public List<FactorResumenDTO> listar(@RequestParam(required = false) Long idCompetencia) {
        return servicioFactor.listarFactores(idCompetencia);
    }

    @GetMapping("/ordenes-disponibles")
    public List<Integer> ordenesDisponibles(@RequestParam Long idCompetencia) {
        return servicioFactor.ordenesDisponibles(idCompetencia);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FactorResumenDTO alta(@Valid @RequestBody AltaFactorDTO datos) {
        return servicioFactor.darDeAltaFactor(datos);
    }
}
