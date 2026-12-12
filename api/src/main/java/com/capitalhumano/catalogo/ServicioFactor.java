package com.capitalhumano.catalogo;

import com.capitalhumano.common.NegocioException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de factores. */
@Service
public class ServicioFactor {

    private final FactorDAO factorDAO;
    private final CompetenciaDAO competenciaDAO;

    public ServicioFactor(FactorDAO factorDAO, CompetenciaDAO competenciaDAO) {
        this.factorDAO = factorDAO;
        this.competenciaDAO = competenciaDAO;
    }

    /** Factores activos. Con competencia: los de esa competencia por nro de orden; sin ella: todos por nombre. */
    @Transactional(readOnly = true)
    public List<FactorResumenDTO> listarFactores(Long idCompetencia) {
        List<Factor> factores = idCompetencia == null
                ? factorDAO.findByFechaBajaIsNullOrderByNombreAsc()
                : factorDAO.findByCompetenciaIdAndFechaBajaIsNullOrderByNroOrdenAsc(idCompetencia);
        return factores.stream().map(FactorResumenDTO::desde).toList();
    }

    /**
     * Requerimiento especial del CU 17: "mecanismo que facilite gestionar el orden".
     * Devuelve los números libres entre 1 y (mayor usado + 1): los huecos que dejó
     * algún factor y el siguiente al último. Los dados de baja también ocupan su número
     * porque la base no permite repetirlo.
     */
    @Transactional(readOnly = true)
    public List<Integer> ordenesDisponibles(Long idCompetencia) {
        buscarCompetenciaActiva(idCompetencia);
        Set<Integer> usados = new java.util.HashSet<>();
        int siguiente = 1;
        for (Factor factor : factorDAO.findByCompetenciaIdOrderByNroOrdenAsc(idCompetencia)) {
            Integer numero = factor.getNroOrden();
            if (numero != null) {
                usados.add(numero);
                siguiente = Math.max(siguiente, numero + 1);
            }
        }
        return IntStream.rangeClosed(1, siguiente)
                .filter(n -> !usados.contains(n))
                .boxed()
                .toList();
    }

    /** CU 17: alta de factor. Flujos 2.B (código y/o nombre existen) y 2.C (nro de orden ocupado). */
    @Transactional
    public FactorResumenDTO darDeAltaFactor(AltaFactorDTO datos) {
        Competencia competencia = buscarCompetenciaActiva(datos.idCompetencia());
        String codigo = normalizar(datos.codigo());
        String nombre = normalizar(datos.nombre());

        List<String> conflictos = new ArrayList<>();
        if (factorDAO.existsByCodigoIgnoreCase(codigo)) {
            conflictos.add("Ya existe un factor con el código " + codigo);
        }
        if (factorDAO.existsByCompetenciaIdAndNombreIgnoreCaseAndFechaBajaIsNull(competencia.getId(), nombre)) {
            conflictos.add("Ya existe un factor con el nombre " + nombre + " en la competencia " + competencia.getNombre());
        }
        if (factorDAO.existsByCompetenciaIdAndNroOrden(competencia.getId(), datos.nroOrden())) {
            conflictos.add("El nro de orden " + datos.nroOrden() + " ya existe para la competencia " + competencia.getNombre());
        }
        if (!conflictos.isEmpty()) {
            throw new NegocioException(HttpStatus.CONFLICT, "FACTOR_DUPLICADO", String.join(". ", conflictos));
        }

        Factor factor = new Factor();
        factor.setCompetencia(competencia);
        factor.setCodigo(codigo);
        factor.setNombre(nombre);
        factor.setDescripcion(normalizar(datos.descripcion()));
        factor.setNroOrden(datos.nroOrden());
        factorDAO.save(factor);

        return FactorResumenDTO.desde(factor);
    }

    private Competencia buscarCompetenciaActiva(Long idCompetencia) {
        return competenciaDAO.findById(idCompetencia)
                .filter(c -> c.getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "COMPETENCIA_INEXISTENTE",
                        "La competencia seleccionada no existe o fue dada de baja"));
    }

    /** Requerimiento especial del CU: los datos literales se guardan siempre en mayúsculas. */
    private static String normalizar(String texto) {
        return texto == null ? null : texto.trim().toUpperCase();
    }
}
