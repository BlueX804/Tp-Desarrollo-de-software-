package com.capitalhumano.reporte.dto;

/** Opción del dropdown "Puesto". {@code idEmpresa} permite filtrar el dropdown según la empresa elegida. */
public record PuestoFiltroDTO(Long id, String codigo, String nombre, Long idEmpresa) {
}
