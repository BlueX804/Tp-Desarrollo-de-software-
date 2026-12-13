package com.capitalhumano.puesto;

/** Empresa para el combo de la pantalla de puestos. */
public record EmpresaDTO(Long id, String nombre) {

    public static EmpresaDTO desde(Empresa e) {
        return new EmpresaDTO(e.getId(), e.getNombre());
    }
}
