package com.capitalhumano.common;

import java.util.List;

/** Formato único de error de la API (ver docs/api.md). */
public record ErrorDTO(String codigo, String mensaje, List<String> detalles) {

    public ErrorDTO(String codigo, String mensaje) {
        this(codigo, mensaje, List.of());
    }
}
