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
@RequestMapping("/api/competencias")
public class CompetenciaController {

    private final ServicioCompetencia servicioCompetencia;

    public CompetenciaController(ServicioCompetencia servicioCompetencia) {
        this.servicioCompetencia = servicioCompetencia;
    }

    @GetMapping
    public List<CompetenciaResumenDTO> listar(@RequestParam(required = false) String nombre) {
        return servicioCompetencia.listarCompetencias(nombre);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompetenciaResumenDTO alta(@Valid @RequestBody AltaCompetenciaDTO datos) {
        return servicioCompetencia.darDeAltaCompetencia(datos);
    }
}
