package com.capitalhumano.reporte.dto;

import java.util.List;

/** Opciones de los dropdowns de la pantalla "Orden de mérito". */
public record FiltrosOrdenMeritoDTO(List<EmpresaFiltroDTO> empresas, List<PuestoFiltroDTO> puestos) {
}
