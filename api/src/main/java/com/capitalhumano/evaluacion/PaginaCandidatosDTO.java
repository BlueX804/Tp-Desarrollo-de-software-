package com.capitalhumano.evaluacion;

import java.util.List;

public record PaginaCandidatosDTO(
        List<CandidatoResumenDTO> contenido,
        int pagina,
        int tamanio,
        long totalElementos,
        int totalPaginas
) {}
