package com.capitalhumano.catalogo;

import com.capitalhumano.common.NegocioException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de competencias. */
@Service
public class ServicioCompetencia {

    private final CompetenciaDAO competenciaDAO;

    public ServicioCompetencia(CompetenciaDAO competenciaDAO) {
        this.competenciaDAO = competenciaDAO;
    }

    /** CU 12 (búsqueda): competencias activas cuyo nombre contiene el texto. Sin texto, devuelve todas. */
    @Transactional(readOnly = true)
    public List<CompetenciaResumenDTO> listarCompetencias(String nombre) {
        String filtro = nombre == null ? "" : nombre.trim();
        return competenciaDAO.findByNombreContainingIgnoreCaseAndFechaBajaIsNullOrderByNombreAsc(filtro)
                .stream()
                .map(CompetenciaResumenDTO::desde)
                .toList();
    }

    /** CU 13: da de alta una competencia. Flujo alternativo 2.B: código y/o nombre ya existentes. */
    @Transactional
    public CompetenciaResumenDTO darDeAltaCompetencia(AltaCompetenciaDTO datos) {
        String codigo = normalizar(datos.codigo());
        String nombre = normalizar(datos.nombre());

        List<String> duplicados = new ArrayList<>();
        if (competenciaDAO.existsByCodigoIgnoreCase(codigo)) {
            duplicados.add("el código " + codigo);
        }
        if (competenciaDAO.existsByNombreIgnoreCaseAndFechaBajaIsNull(nombre)) {
            duplicados.add("el nombre " + nombre);
        }
        if (!duplicados.isEmpty()) {
            throw new NegocioException(HttpStatus.CONFLICT, "COMPETENCIA_DUPLICADA",
                    "Ya existe una competencia con " + String.join(" y con ", duplicados));
        }

        Competencia competencia = new Competencia();
        competencia.setCodigo(codigo);
        competencia.setNombre(nombre);
        competencia.setDescripcion(normalizar(datos.descripcion()));
        competencia.setTipo(datos.tipo());
        competenciaDAO.save(competencia);

        return CompetenciaResumenDTO.desde(competencia);
    }

    /** Requerimiento especial del CU: los datos literales se guardan siempre en mayúsculas. */
    private static String normalizar(String texto) {
        return texto == null ? null : texto.trim().toUpperCase();
    }
}
