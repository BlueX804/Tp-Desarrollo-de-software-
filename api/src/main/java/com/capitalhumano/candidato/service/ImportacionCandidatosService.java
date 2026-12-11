package com.capitalhumano.candidato.service;

import com.capitalhumano.candidato.csv.FilaCandidato;
import com.capitalhumano.candidato.csv.LectorCandidatos;
import com.capitalhumano.candidato.dao.CandidatoDao;
import com.capitalhumano.candidato.dto.ErrorFilaImportacion;
import com.capitalhumano.candidato.dto.CandidatoResumenDTO;
import com.capitalhumano.candidato.dto.ResumenImportacion;
import com.capitalhumano.common.Genero;
import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ImportacionCandidatosService {
    private static final DateTimeFormatter FECHA_DIA_MES_ANIO =
            DateTimeFormatter.ofPattern("d/M/uuuu", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
    private final CandidatoDao candidatoDao;
    private final LectorCandidatos lector;

    public ImportacionCandidatosService(CandidatoDao candidatoDao, LectorCandidatos lector) {
        this.candidatoDao = candidatoDao;
        this.lector = lector;
    }

    /** Importa parcialmente: guarda filas válidas y devuelve los errores de cada fila rechazada. */
    @Transactional
    public ResumenImportacion importar(InputStream archivoCSV) {
        List<FilaCandidato> filas = lector.leer(archivoCSV);
        List<ErrorFilaImportacion> rechazadas = new ArrayList<>();
        Set<Long> numerosCandidato = new HashSet<>();
        Set<String> documentos = new HashSet<>();
        int importados = 0;

        for (FilaCandidato fila : filas) {
            List<String> motivos = new ArrayList<>();
            exigir(fila.nroCandidato(), "nroCandidato", motivos);
            exigir(fila.tipoDocumento(), "tipoDocumento", motivos);
            exigir(fila.nroDocumento(), "nroDocumento", motivos);
            exigir(fila.nombre(), "nombre", motivos);
            exigir(fila.apellido(), "apellido", motivos);

            Long nroCandidato = parsearLong(fila.nroCandidato(), motivos);
            TipoDocumento tipoDocumento = parsearEnum(TipoDocumento.class, fila.tipoDocumento(), "tipoDocumento", motivos);
            Genero genero = noVacio(fila.genero())
                    ? parsearEnum(Genero.class, fila.genero(), "genero", motivos) : null;
            LocalDate fechaNacimiento = parsearFecha(fila.fechaNacimiento(), motivos);
            validarLongitud(fila.nroDocumento(), 20, "nroDocumento", motivos);
            validarLongitud(fila.nombre(), 100, "nombre", motivos);
            validarLongitud(fila.apellido(), 100, "apellido", motivos);
            validarLongitud(fila.email(), 150, "email", motivos);
            validarLongitud(fila.escolaridad(), 100, "escolaridad", motivos);
            validarLongitud(fila.nacionalidad(), 100, "nacionalidad", motivos);

            if (!motivos.isEmpty()) {
                rechazar(fila, motivos, rechazadas);
                continue;
            }

            if (!numerosCandidato.add(nroCandidato)) {
                motivos.add("nroCandidato duplicado en el archivo");
            } else if (candidatoDao.existePorNroCandidato(nroCandidato)) {
                motivos.add("nroCandidato ya existe en la base de datos");
            }

            String nroDocumento = fila.nroDocumento().trim();
            String claveDocumento = tipoDocumento.name() + "|" + nroDocumento;
            if (!documentos.add(claveDocumento)) {
                motivos.add("documento duplicado en el archivo");
            } else if (candidatoDao.existePorDocumento(tipoDocumento, nroDocumento)) {
                motivos.add("documento ya existe en la base de datos");
            }

            if (!motivos.isEmpty()) {
                rechazar(fila, motivos, rechazadas);
                continue;
            }

            Candidato candidato = new Candidato();
            candidato.setNroCandidato(nroCandidato);
            candidato.setTipoDocumento(tipoDocumento);
            candidato.setNroDocumento(nroDocumento);
            candidato.setNombre(fila.nombre().trim());
            candidato.setApellido(fila.apellido().trim());
            candidato.setFechaNacimiento(fechaNacimiento);
            candidato.setGenero(genero);
            candidato.setEmail(opcional(fila.email()));
            candidato.setEscolaridad(opcional(fila.escolaridad()));
            candidato.setNacionalidad(opcional(fila.nacionalidad()));
            candidatoDao.guardar(candidato);
            importados++;
        }

        return new ResumenImportacion(importados, rechazadas);
    }

    @Transactional(readOnly = true)
    public Page<CandidatoResumenDTO> listarCandidatos(String nombre, String apellido,
                                                       Long nroCandidato, @NonNull Pageable pageable) {
        return candidatoDao.buscarFiltrado(nombre, apellido, nroCandidato, pageable)
                .map(CandidatoResumenDTO::desde);
    }

    private void rechazar(FilaCandidato fila, List<String> motivos, List<ErrorFilaImportacion> rechazadas) {
        rechazadas.add(new ErrorFilaImportacion(fila.numeroFila(), String.join("; ", motivos)));
    }

    private void exigir(String valor, String campo, List<String> motivos) {
        if (!noVacio(valor)) motivos.add(campo + " es obligatorio");
    }

    private void validarLongitud(String valor, int maximo, String campo, List<String> motivos) {
        if (noVacio(valor) && valor.trim().length() > maximo) {
            motivos.add(campo + " supera el máximo de " + maximo + " caracteres");
        }
    }

    private boolean noVacio(String valor) { return valor != null && !valor.isBlank(); }
    private String opcional(String valor) { return noVacio(valor) ? valor.trim() : null; }

    private Long parsearLong(String valor, List<String> motivos) {
        if (!noVacio(valor)) return null;
        try { return Long.valueOf(valor.trim()); }
        catch (NumberFormatException ex) { motivos.add("nroCandidato debe ser un entero válido"); return null; }
    }

    private <E extends Enum<E>> E parsearEnum(Class<E> tipo, String valor, String campo, List<String> motivos) {
        if (!noVacio(valor)) return null;
        try { return Enum.valueOf(tipo, valor.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException ex) { motivos.add(campo + " inválido: " + valor); return null; }
    }

    private LocalDate parsearFecha(String valor, List<String> motivos) {
        if (!noVacio(valor)) return null;
        String fecha = valor.trim();
        try { return LocalDate.parse(fecha, DateTimeFormatter.ISO_LOCAL_DATE); }
        catch (DateTimeParseException ex) {
            try { return LocalDate.parse(fecha, FECHA_DIA_MES_ANIO); }
            catch (DateTimeParseException ignored) {
                motivos.add("fechaNacimiento debe usar yyyy-MM-dd o dd/MM/yyyy");
                return null;
            }
        }
    }
}
