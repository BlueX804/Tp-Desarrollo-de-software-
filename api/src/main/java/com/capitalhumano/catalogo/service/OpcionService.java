package com.capitalhumano.catalogo.service;

import com.capitalhumano.catalogo.Opcion;
import com.capitalhumano.catalogo.bridge.OpcionOperacion;
import com.capitalhumano.catalogo.bridge.OpcionOperacionDao;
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
    private final OpcionOperacion operacion;

    public OpcionService(OpcionDao opcionDao) {
        this.opcionDao = opcionDao;
        this.operacion = new OpcionOperacionDao(opcionDao);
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
        List<OpcionResponse> resultado = opcionDao.buscarPorPregunta(idPregunta).stream()
                .map(OpcionResponse::desde)
                .toList();
        if (descendente) {
            resultado = new java.util.ArrayList<>(resultado);
            java.util.Collections.reverse(resultado);
        }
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
        validarSolicitud(request);

        List<Opcion> existentes = opcionDao.buscarPorPregunta(idPregunta);
        int siguienteOrden = existentes.stream()
                .map(Opcion::getOrdenVisualizacion)
                .max(Integer::compareTo)
                .map(orden -> orden + 1)
                .orElse(1);
        if (siguienteOrden != request.ordenVisualizacion()) {
            throw new NegocioException(org.springframework.http.HttpStatus.CONFLICT,
                    "ORDEN_OPCION_INCONSISTENTE",
                    "El siguiente orden disponible es " + siguienteOrden + ". Ajustá el campo «Orden de visualización» antes de continuar.");
        }
        int totalActual = existentes.stream().mapToInt(Opcion::getPonderacion).sum();
        int ponderacionNueva = request.ponderacion();
        int totalNuevo = totalActual + ponderacionNueva;
        if (ponderacionNueva > 10 - totalActual) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_SUPERA_TOTAL",
                    "La ponderación solicitada superó el límite disponible. Ajustá la opción a ponderación 0 o a un valor disponible. Puntos disponibles: " +
                            (10 - totalActual) + ".");
        }
        if (totalNuevo != 10) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_INCOMPLETA",
                    "No se pudo agregar la opción. La suma final debe ser exactamente 10; ajustá la ponderación disponible (" +
                            (10 - totalActual) + " puntos).");
        }
        if (opcionDao.existeOrdenVisualizacion(idPregunta, request.ordenVisualizacion())) {
            throw new OrdenOpcionDuplicadoException(idPregunta, request.ordenVisualizacion());
        }

        try {
            return OpcionResponse.desde(operacion.alta(idPregunta, request));
        } catch (DataIntegrityViolationException ex) {
            // La restricción UNIQUE de la base también protege altas concurrentes.
            throw new OrdenOpcionDuplicadoException(idPregunta, request.ordenVisualizacion());
        }
    }

    @Transactional
    public OpcionResponse modificar(Long idPregunta, Long idOpcion, AltaOpcionRequest request) {
        exigirPreguntaActiva(idPregunta);
        validarSolicitud(request);
        Opcion opcion = opcionDao.buscarPorId(idOpcion);
        if (opcion == null || !idPregunta.equals(opcion.getIdPregunta())) {
            throw new NegocioException(org.springframework.http.HttpStatus.NOT_FOUND,
                    "OPCION_INEXISTENTE",
                    "No se pudo modificar la opción seleccionada. Volvé a la lista de respuestas y seleccioná una opción disponible.");
        }

        if (!opcion.getOrdenVisualizacion().equals(request.ordenVisualizacion())
                && opcionDao.existeOrdenVisualizacion(idPregunta, request.ordenVisualizacion())) {
            throw new OrdenOpcionDuplicadoException(idPregunta, request.ordenVisualizacion());
        }

        int totalSinOpcion = opcionDao.buscarPorPregunta(idPregunta).stream()
                .filter(actual -> actual.getId() != null && !actual.getId().equals(idOpcion))
                .mapToInt(Opcion::getPonderacion)
                .sum();
        int totalNuevo = totalSinOpcion + request.ponderacion();
        if (totalNuevo > 10) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_SUPERA_TOTAL",
                    "No se pudo modificar la opción porque la suma de ponderaciones superaría 10.");
        }
        if (totalNuevo != 10) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_INCOMPLETA",
                    "No se pudo modificar la opción. La suma final debe ser exactamente 10.");
        }

        Opcion modificada = operacion.modificar(idPregunta, idOpcion, request);
        if (modificada == null) {
            throw new NegocioException(org.springframework.http.HttpStatus.NOT_FOUND,
                    "OPCION_INEXISTENTE",
                    "No se pudo modificar la opción seleccionada. Volvé a la lista y seleccioná una opción disponible.");
        }
        return OpcionResponse.desde(modificada);
    }

    @Transactional
    public void eliminar(Long idPregunta, Long idOpcion) {
        exigirPreguntaActiva(idPregunta);
        Opcion opcion = opcionDao.buscarPorId(idOpcion);
        if (opcion == null || !idPregunta.equals(opcion.getIdPregunta())) {
            throw new NegocioException(org.springframework.http.HttpStatus.NOT_FOUND,
                    "OPCION_INEXISTENTE",
                    "No se pudo eliminar la opción seleccionada. Volvé a la lista de respuestas y seleccioná una opción disponible.");
        }
        int sumaRestante = opcionDao.buscarPorPregunta(idPregunta).stream()
                .filter(actual -> actual.getId() != null && !actual.getId().equals(idOpcion))
                .mapToInt(Opcion::getPonderacion)
                .sum();
        if (sumaRestante != 0 && sumaRestante != 10) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "PONDERACION_INCOMPLETA",
                    "No se pudo dar de baja la opción. Después de eliminarla, la suma sería " +
                            sumaRestante + "/10; primero modificá las ponderaciones para conservar el total.");
        }
        operacion.baja(idPregunta, idOpcion);
    }

    private void validarSolicitud(AltaOpcionRequest request) {
        if (request == null || request.ordenVisualizacion() == null || request.ordenVisualizacion() < 1
                || request.ponderacion() == null || request.ponderacion() < 0 || request.ponderacion() > 10
                || request.texto() == null || request.texto().isBlank()) {
            throw new NegocioException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "DATOS_OPCION_INVALIDOS",
                    "No se pudo guardar la opción. Completá el texto y la ponderación entre 0 y 10, y verificá el orden de visualización.");
        }
    }

    private void exigirPreguntaActiva(Long idPregunta) {
        if (idPregunta == null || !opcionDao.existePreguntaActiva(idPregunta)) {
            throw new PreguntaNoDisponibleException(idPregunta);
        }
    }
}
