package com.capitalhumano.catalogo.bridge;

import com.capitalhumano.catalogo.Opcion;
import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import java.util.List;

/** Implementor Bridge: operaciones de dominio desacopladas de la persistencia concreta. */
public interface OpcionOperacion {
    List<Opcion> listarPorPregunta(Long idPregunta);
    Opcion alta(Long idPregunta, AltaOpcionRequest request);
    Opcion modificar(Long idPregunta, Long idOpcion, AltaOpcionRequest request);
    void baja(Long idPregunta, Long idOpcion);
}
