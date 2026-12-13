package com.capitalhumano.pregunta;

import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.catalogo.FactorDAO;
import com.capitalhumano.common.NegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioPregunta {
    private final PreguntaRepository preguntaRepository;
    private final FactorDAO factorDAO;

    public ServicioPregunta(PreguntaRepository preguntaRepository, FactorDAO factorDAO) {
        this.preguntaRepository = preguntaRepository;
        this.factorDAO = factorDAO;
    }

    @Transactional(readOnly = true)
    public List<PreguntaResumenDTO> listar(String nombre) {
        String filtro = nombre == null ? "" : nombre.trim();
        if (filtro.isEmpty()) {
            return preguntaRepository.findByFechaBajaIsNullOrderByNombreAsc().stream()
                    .map(PreguntaResumenDTO::desde).toList();
        }
        return preguntaRepository.findByFechaBajaIsNullAndNombreContainingIgnoreCaseOrderByNombreAsc(filtro).stream()
                .map(PreguntaResumenDTO::desde).toList();
    }

    @Transactional
    public PreguntaResumenDTO crear(AltaPreguntaDTO datos) {
        Factor factor = factorDAO.findById(datos.idFactor())
                .filter(f -> f.getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "FACTOR_INEXISTENTE",
                        "No se pudo crear la pregunta porque el factor seleccionado no existe o fue dado de baja."));
        String nombre = datos.nombre().trim();
        String texto = datos.texto().trim();
        if (preguntaRepository.existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNull(factor.getId(), nombre)) {
            throw conflicto("Ya existe una pregunta con ese nombre en el factor seleccionado. Ajustá el campo «Nombre».");
        }
        if (preguntaRepository.existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNull(factor.getId(), texto)) {
            throw conflicto("Ya existe una pregunta con ese texto en el factor seleccionado. Revisá el campo «Texto».");
        }

        Pregunta pregunta = new Pregunta();
        pregunta.setFactor(factor);
        pregunta.setNombre(nombre);
        pregunta.setTexto(texto);
        pregunta.setDescripcion(datos.descripcion() == null ? null : datos.descripcion().trim());
        pregunta.setTipo(datos.tipo());
        pregunta.setVersion(datos.version() == null ? 1 : datos.version());
        pregunta.setFechaModificacion(LocalDateTime.now());
        return PreguntaResumenDTO.desde(preguntaRepository.save(pregunta));
    }

    @Transactional
    public PreguntaResumenDTO modificar(Long id, AltaPreguntaDTO datos) {
        Pregunta pregunta = buscarActiva(id);
        if (datos.nombre() == null || datos.nombre().isBlank()
                || datos.texto() == null || datos.texto().isBlank()
                || datos.tipo() == null || datos.idFactor() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS",
                    "No se pudo modificar la pregunta. Completá factor, nombre, texto y tipo.");
        }
        Factor factor = factorDAO.findById(datos.idFactor())
                .filter(f -> f.getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "FACTOR_INEXISTENTE",
                        "No se pudo modificar la pregunta porque el factor seleccionado no está disponible."));
        String nombre = datos.nombre().trim();
        String texto = datos.texto().trim();
        if (!nombre.equalsIgnoreCase(pregunta.getNombre())
                && preguntaRepository.existsByFactorIdAndNombreIgnoreCaseAndFechaBajaIsNull(factor.getId(), nombre)) {
            throw conflicto("El nombre informado ya está registrado en ese factor. Revisá el campo «Nombre».");
        }
        if (!texto.equalsIgnoreCase(pregunta.getTexto())
                && preguntaRepository.existsByFactorIdAndTextoIgnoreCaseAndFechaBajaIsNull(factor.getId(), texto)) {
            throw conflicto("El texto informado ya está registrado en ese factor. Revisá el campo «Texto». ");
        }
        pregunta.setFactor(factor);
        pregunta.setNombre(nombre);
        pregunta.setTexto(texto);
        pregunta.setDescripcion(datos.descripcion() == null ? null : datos.descripcion().trim());
        pregunta.setTipo(datos.tipo());
        pregunta.setVersion(datos.version() == null ? pregunta.getVersion() + 1 : datos.version());
        pregunta.setFechaModificacion(LocalDateTime.now());
        return PreguntaResumenDTO.desde(preguntaRepository.save(pregunta));
    }

    @Transactional
    public void darDeBaja(Long id) {
        Pregunta pregunta = buscarActiva(id);
        pregunta.setFechaBaja(LocalDate.now());
        preguntaRepository.save(pregunta);
    }

    private Pregunta buscarActiva(Long id) {
        if (id == null) throw new NegocioException(HttpStatus.NOT_FOUND, "PREGUNTA_INEXISTENTE",
                "No se pudo identificar la pregunta. Volvé a la lista y seleccioná una pregunta disponible.");
        return preguntaRepository.findById(id)
                .filter(p -> p.getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PREGUNTA_INEXISTENTE",
                        "La pregunta seleccionada no existe o fue dada de baja."));
    }

    private NegocioException conflicto(String mensaje) {
        return new NegocioException(HttpStatus.CONFLICT, "PREGUNTA_DUPLICADA", mensaje);
    }
}
