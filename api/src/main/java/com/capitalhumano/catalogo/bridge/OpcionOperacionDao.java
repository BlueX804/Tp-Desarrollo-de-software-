package com.capitalhumano.catalogo.bridge;

import com.capitalhumano.catalogo.Opcion;
import com.capitalhumano.catalogo.dao.OpcionDao;
import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OpcionOperacionDao implements OpcionOperacion {
    private final OpcionDao opcionDao;

    public OpcionOperacionDao(OpcionDao opcionDao) {
        this.opcionDao = opcionDao;
    }

    @Override
    public List<Opcion> listarPorPregunta(Long idPregunta) {
        return opcionDao.buscarPorPregunta(idPregunta);
    }

    @Override
    public Opcion alta(Long idPregunta, AltaOpcionRequest request) {
        Opcion opcion = Opcion.builder()
                .idPregunta(idPregunta)
                .ordenVisualizacion(request.ordenVisualizacion())
                .ponderacion(request.ponderacion())
                .texto(request.texto().trim())
                .build();
        return opcionDao.guardar(opcion);
    }

    @Override
    public Opcion modificar(Long idPregunta, Long idOpcion, AltaOpcionRequest request) {
        Opcion opcion = opcionDao.buscarPorId(idOpcion);
        if (opcion == null || !idPregunta.equals(opcion.getIdPregunta())) return null;
        opcion.actualizar(request.ordenVisualizacion(), request.ponderacion(), request.texto().trim());
        return opcionDao.guardar(opcion);
    }

    @Override
    public void baja(Long idPregunta, Long idOpcion) {
        Opcion opcion = opcionDao.buscarPorId(idOpcion);
        if (opcion != null && idPregunta.equals(opcion.getIdPregunta())) opcionDao.eliminar(idOpcion);
    }
}
