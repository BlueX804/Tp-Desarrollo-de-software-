package com.capitalhumano.candidato.dto;

import java.util.List;

public record ResumenImportacion(int cantidadImportados, List<ErrorFilaImportacion> filasRechazadas) {
    public ResumenImportacion {
        filasRechazadas = List.copyOf(filasRechazadas);
    }

    public int cantidadRechazados() {
        return filasRechazadas.size();
    }
}
