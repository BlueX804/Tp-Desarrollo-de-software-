package com.capitalhumano.catalogo.service;

import com.capitalhumano.catalogo.Opcion;
import com.capitalhumano.catalogo.dao.OpcionDao;
import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import com.capitalhumano.catalogo.dto.OpcionResponse;
import com.capitalhumano.catalogo.exception.OrdenOpcionDuplicadoException;
import com.capitalhumano.catalogo.exception.PreguntaNoDisponibleException;
import com.capitalhumano.common.NegocioException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpcionService {
    private final OpcionDao opcionDao;

    public OpcionService(OpcionDao opcionDao) {
        this.opcionDao = opcionDao;
    }

    @Transactional(readOnly = true)
    public List<OpcionResponse> listar(Long idPregunta) {
        exigirPreguntaActiva(idPregunta);
        return opcionDao.buscarPorPregunta(idPregunta).stream()
                .map(OpcionResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OpcionResponse> listar(Long idPregunta, boolean descendente) {
        exigirPreguntaActiva(idPregunta);
        List<OpcionResponse> resultado = new java.util.ArrayList<>();
        for (Opcion opcion : opcionDao.buscarPorPregunta(idPregunta)) {
            resultado.add(OpcionResponse.desde(opcion));
        }
        resultado.sort((primera, segunda) -> {
            Integer ordenPrimero = primera.ordenVisualizacion();
            Integer ordenSegundo = segunda.ordenVisualizacion();
            int izquierda = ordenPrimero != null ? ordenPrimero.intValue() : 0;
            int derecha = ordenSegundo != null ? ordenSegundo.intValue() : 0;
            return descendente ? Integer.compare(derecha, izquierda) : Integer.compare(izquierda, derecha);
        });
        return resultado;
    }

    @Transactional(readOnly = true)
    public Page<OpcionResponse> buscar(String texto, int pagina) {
        PageRequest lote = PageRequest.of(Math.max(pagina, 0), 5, Sort.by("texto").ascending());
        return opcionDao.buscarPorTexto(texto, lote).map(OpcionResponse::desde);
    }

    @Transactional
    public OpcionResponse crear(Long idPregunta, AltaOpcionRequest request) {
        exigirPreguntaActiva(idPregunta);
        if (opcionDao.existeOrdenVisualizacion(idPregunta, request.ordenVisualizacion())) {
            throw new OrdenOpcionDuplicadoException(idPregunta, request.ordenVisualizacion());
        }

        List<Opcion> existentes = opcionDao.buscarPorPregunta(idPregunta);
        int siguienteOrden = 1;
        for (Opcion opcion : existentes) {
            Integer orden = opcion.getOrdenVisualizacion();
            if (orden != null && orden >= siguienteOrden) {
                siguienteOrden = orden + 1;
            }
        }
        if (request.ordenVisualizacion() == null || siguienteOrden != request.ordenVisualizacion()) {
            throw new NegocioException(org.springframework.http.HttpStatus.CONFLICT,
                    "ORDEN_OPCION_INCONSISTENTE",
                    "El siguiente orden disponible es " + siguienteOrden + ". Ajustá el campo «Orden de visualización» antes de continuar.");
        }
        if (request.ponderacion() == null) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_INVALIDA",
                    "La ponderación es obligatoria. Indicá un valor entero entre 0 y 10.");
        }

        int totalActual = 0;
        for (Opcion opcion : existentes) {
            Integer ponderacion = opcion.getPonderacion();
            if (ponderacion != null) {
                totalActual += ponderacion;
            }
        }
        int ponderacionNueva = request.ponderacion().intValue();
        int totalNuevo = totalActual + ponderacionNueva;
        if (totalNuevo > 10) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_SUPERA_TOTAL",
                    "La ponderación actual suma " + totalActual + " de 10. Ajustá este valor para que el total no supere 10; quedan " +
                            (10 - totalActual) + " puntos disponibles.");
        }

        Opcion nueva = new Opcion(idPregunta, request.ordenVisualizacion(), request.ponderacion(), request.texto().trim());
        try {
            return OpcionResponse.desde(opcionDao.guardar(nueva));
        } catch (DataIntegrityViolationException ex) {
            // La restricción UNIQUE de la base también protege altas concurrentes.
            throw new OrdenOpcionDuplicadoException(idPregunta, request.ordenVisualizacion());
        }
    }

    private void exigirPreguntaActiva(Long idPregunta) {
        if (idPregunta == null || !opcionDao.existePreguntaActiva(idPregunta)) {
            throw new PreguntaNoDisponibleException(idPregunta);
        }
    }
}
