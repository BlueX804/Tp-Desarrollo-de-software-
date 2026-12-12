package com.capitalhumano.catalogo.controller;

import com.capitalhumano.catalogo.dto.OpcionResponse;
import com.capitalhumano.catalogo.service.OpcionService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/opciones")
public class OpcionBusquedaController {
    private final OpcionService opcionService;

    public OpcionBusquedaController(OpcionService opcionService) {
        this.opcionService = opcionService;
    }

    @GetMapping
    public Page<OpcionResponse> buscar(
            @RequestParam(required = false, defaultValue = "") String texto,
            @RequestParam(required = false, defaultValue = "0") int page) {
        return opcionService.buscar(texto, page);
    }
}
