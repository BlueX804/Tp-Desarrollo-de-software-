package com.capitalhumano.catalogo.service;

import com.capitalhumano.catalogo.Opcion;
import com.capitalhumano.catalogo.dao.OpcionDao;
import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import com.capitalhumano.catalogo.dto.OpcionResponse;
import com.capitalhumano.catalogo.exception.OrdenOpcionDuplicadoException;
import com.capitalhumano.catalogo.exception.PreguntaNoDisponibleException;
import java.util.List;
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

    @Transactional
    public OpcionResponse crear(Long idPregunta, AltaOpcionRequest request) {
        exigirPreguntaActiva(idPregunta);
        if (opcionDao.existeOrdenVisualizacion(idPregunta, request.ordenVisualizacion())) {
            throw new OrdenOpcionDuplicadoException(idPregunta, request.ordenVisualizacion());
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
