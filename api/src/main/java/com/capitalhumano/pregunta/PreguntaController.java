package com.capitalhumano.pregunta;

import java.util.List;
import jakarta.validation.Valid;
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

@RestController
@RequestMapping("/api/preguntas")
public class PreguntaController {
    private final ServicioPregunta servicioPregunta;

    public PreguntaController(ServicioPregunta servicioPregunta) {
        this.servicioPregunta = servicioPregunta;
    }

    @GetMapping
    public List<PreguntaResumenDTO> listar(@RequestParam(required=false) String nombre) {
        return servicioPregunta.listar(nombre);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreguntaResumenDTO crear(@Valid @RequestBody AltaPreguntaDTO datos) {
        return servicioPregunta.crear(datos);
    }

    @PutMapping("/{id}")
    public PreguntaResumenDTO modificar(@PathVariable Long id, @Valid @RequestBody AltaPreguntaDTO datos) {
        return servicioPregunta.modificar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void darDeBaja(@PathVariable Long id) {
        servicioPregunta.darDeBaja(id);
    }
}
