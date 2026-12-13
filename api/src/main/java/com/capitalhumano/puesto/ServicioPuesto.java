package com.capitalhumano.puesto;

import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.CompetenciaDAO;
import com.capitalhumano.common.NegocioException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de puestos. */
@Service
public class ServicioPuesto {

    private final PuestoDAO puestoDAO;
    private final EmpresaDAO empresaDAO;
    private final CompetenciaDAO competenciaDAO;

    public ServicioPuesto(PuestoDAO puestoDAO, EmpresaDAO empresaDAO, CompetenciaDAO competenciaDAO) {
        this.puestoDAO = puestoDAO;
        this.empresaDAO = empresaDAO;
        this.competenciaDAO = competenciaDAO;
    }

    /** Empresas activas para el combo. No hay CU de alta de empresas: se cargan por seed. */
    @Transactional(readOnly = true)
    public List<EmpresaDTO> listarEmpresas() {
        return empresaDAO.findByFechaBajaIsNullOrderByNombreAsc().stream().map(EmpresaDTO::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<PuestoDetalleDTO> listarPuestos() {
        return puestoDAO.findAll().stream()
                .filter(puesto -> puesto.getFechaBaja() == null)
                .sorted((primero, segundo) -> primero.getNombre().compareToIgnoreCase(segundo.getNombre()))
                .map(PuestoDetalleDTO::desde)
                .toList();
    }

    /** CU 09: alta de puesto con sus características (competencias + ponderación deseada). */
    @Transactional
    public PuestoDetalleDTO darDeAltaPuesto(AltaPuestoDTO datos) {
        String codigo = normalizar(datos.codigo());
        String nombre = normalizar(datos.nombre());

        // Flujo 2.B: código y/o nombre ya existen (entre los puestos activos).
        List<String> duplicados = new ArrayList<>();
        if (puestoDAO.existsByCodigoIgnoreCaseAndFechaBajaIsNull(codigo)) {
            duplicados.add("el código " + codigo);
        }
        if (puestoDAO.existsByNombreIgnoreCaseAndFechaBajaIsNull(nombre)) {
            duplicados.add("el nombre " + nombre);
        }
        if (!duplicados.isEmpty()) {
            throw new NegocioException(HttpStatus.CONFLICT, "PUESTO_DUPLICADO",
                    "Ya existe un puesto con " + String.join(" y con ", duplicados));
        }

        Empresa empresa = empresaDAO.findById(datos.idEmpresa())
                .filter(e -> e.getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "EMPRESA_INEXISTENTE",
                        "La empresa seleccionada no existe o fue dada de baja"));

        Map<Long, Competencia> competencias = validarPonderaciones(datos.caracteristicas());

        Puesto puesto = new Puesto();
        puesto.setCodigo(codigo);
        puesto.setNombre(nombre);
        puesto.setDescripcion(normalizar(datos.descripcion()));
        puesto.setEmpresa(empresa);
        for (CompetenciaPuestoDTO c : datos.caracteristicas()) {
            CompetenciaPuesto cp = new CompetenciaPuesto();
            cp.setPuesto(puesto);
            cp.setCompetencia(competencias.get(c.idCompetencia()));
            cp.setPonderacionRequerida(c.ponderacionRequerida());
            puesto.getCompetencias().add(cp);
        }
        // Composición Puesto *-- CompetenciaPuesto: cascade = ALL guarda también las características.
        puestoDAO.save(puesto);

        return PuestoDetalleDTO.desde(puesto);
    }

    /**
     * Reglas de las características (Observaciones del CU 09 y diagrama):
     * al menos una, cada competencia una sola vez, ponderación entre 0 y 10,
     * y todas las competencias deben existir y estar activas.
     * Devuelve las competencias encontradas, indexadas por id, para armar el puesto.
     */
    private Map<Long, Competencia> validarPonderaciones(List<CompetenciaPuestoDTO> caracteristicas) {
        if (caracteristicas == null || caracteristicas.isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CARACTERISTICAS_INVALIDAS",
                    "El puesto debe tener al menos una competencia");
        }
        Set<Long> vistas = new HashSet<>();
        for (CompetenciaPuestoDTO c : caracteristicas) {
            if (!vistas.add(c.idCompetencia())) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "CARACTERISTICAS_INVALIDAS",
                        "Cada competencia puede estar una sola vez en el puesto");
            }
            Integer p = c.ponderacionRequerida();
            if (p == null || p < 0 || p > 10) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "CARACTERISTICAS_INVALIDAS",
                        "Todas las competencias deben estar ponderadas con un valor entre 0 y 10");
            }
        }
        Map<Long, Competencia> encontradas = new HashMap<>();
        for (Competencia competencia : competenciaDAO.findAllById(vistas)) {
            if (competencia.getFechaBaja() == null) {
                Long id = competencia.getId();
                if (id != null) {
                    encontradas.put(id, competencia);
                }
            }
        }
        if (encontradas.size() != vistas.size()) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "COMPETENCIA_INEXISTENTE",
                    "Alguna de las competencias seleccionadas no existe o fue dada de baja");
        }
        return encontradas;
    }

    /** Requerimiento especial del CU: los datos literales se guardan siempre en mayúsculas. */
    private static String normalizar(String texto) {
        return texto == null ? null : texto.trim().toUpperCase();
    }
}
