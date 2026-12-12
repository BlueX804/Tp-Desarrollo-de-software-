package com.capitalhumano.reporte;

/** Parámetros de búsqueda de la grilla del CU 28. Todos son opcionales, pero debe haber al menos uno. */
public record FiltroPuestoOrdenMerito(Long idEmpresa, Long idPuesto, String codigo) {

    /** @return el mismo filtro con el código recortado y {@code null} si quedó vacío. */
    public FiltroPuestoOrdenMerito normalizado() {
        String codigoLimpio = codigo == null || codigo.isBlank() ? null : codigo.trim();
        return new FiltroPuestoOrdenMerito(idEmpresa, idPuesto, codigoLimpio);
    }

    public boolean estaVacio() {
        return idEmpresa == null && idPuesto == null && (codigo == null || codigo.isBlank());
    }
}
