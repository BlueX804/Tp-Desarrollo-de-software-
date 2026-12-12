package com.capitalhumano.pregunta;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/preguntas")
public class PreguntaController {
    private final PreguntaRepository preguntaRepository;

    public PreguntaController(PreguntaRepository preguntaRepository) {
        this.preguntaRepository = preguntaRepository;
    }

    @GetMapping
    public List<PreguntaResumenDTO> listarActivas() {
        return preguntaRepository.findByFechaBajaIsNullOrderByNombreAsc().stream()
                .map(PreguntaResumenDTO::desde)
                .toList();
    }
}
