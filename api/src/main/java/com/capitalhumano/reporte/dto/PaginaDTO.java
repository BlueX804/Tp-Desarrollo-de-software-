package com.capitalhumano.reporte.dto;

import java.util.List;

/** Página de resultados del servidor. {@code pagina} es base 0. */
public record PaginaDTO<T>(List<T> contenido, int pagina, int tamanio, long totalElementos, int totalPaginas) {

    public static <T> PaginaDTO<T> de(List<T> contenido, int pagina, int tamanio, long totalElementos) {
        int totalPaginas = tamanio <= 0 ? 0 : (int) Math.ceil((double) totalElementos / tamanio);
        return new PaginaDTO<>(contenido, pagina, tamanio, totalElementos, totalPaginas);
    }
}
