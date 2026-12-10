package com.capitalhumano.candidato.csv;


import com.capitalhumano.candidato.exception.ArchivoCandidatosVacioException;
import com.capitalhumano.candidato.exception.FormatoCandidatosInvalidoException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class LectorCandidatosCsv implements LectorCandidatos {

    private static final Set<String> COLUMNAS = Set.of(
            "nroCandidato", "tipoDocumento", "nroDocumento", "nombre", "apellido",
            "fechaNacimiento", "genero", "email", "escolaridad", "nacionalidad");

    @Override
    public List<FilaCandidato> leer(InputStream archivo) {
        try (var reader = quitarBOM(archivo);
             var parser = CSVParser.parse(reader, CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .setIgnoreEmptyLines(true)
                     .get())) {
            Map<String, String> columnas = validarColumnas(parser.getHeaderMap().keySet());
            List<FilaCandidato> filas = StreamSupport.stream(parser.spliterator(), false)
                    .map(fila -> convertir(fila, columnas))
                    .toList();
            if (filas.isEmpty()) {
                throw new ArchivoCandidatosVacioException();
            }
            return filas;
        } catch (ArchivoCandidatosVacioException | FormatoCandidatosInvalidoException ex) {
            throw ex;
        } catch (IOException | IllegalArgumentException ex) {
            throw new FormatoCandidatosInvalidoException("No se pudo leer el CSV: " + ex.getMessage(), ex);
        }
    }

    private PushbackReader quitarBOM(InputStream input) throws IOException {
        PushbackReader reader = new PushbackReader(new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8)), 1);
        int first = reader.read();
        if (first == -1) {
            reader.close();
            throw new ArchivoCandidatosVacioException();
        }
        if (first == 0xFEFF) {
            int next = reader.read();
            if (next == -1) {
                reader.close();
                throw new ArchivoCandidatosVacioException();
            }
            reader.unread(next);
        } else {
            reader.unread(first);
        }
        return reader;
    }

    private Map<String, String> validarColumnas(Set<String> recibidas) {
        Map<String, String> normalizadas = new HashMap<>();
        for (String recibida : recibidas) {
            String clave = normalizar(recibida);
            if (normalizadas.putIfAbsent(clave, recibida) != null) {
                throw new FormatoCandidatosInvalidoException("Hay columnas duplicadas en el encabezado: " + recibida);
            }
        }
        Set<String> requeridas = COLUMNAS.stream().map(this::normalizar).collect(java.util.stream.Collectors.toSet());
        if (!normalizadas.keySet().containsAll(requeridas)) {
            Set<String> faltantes = new java.util.TreeSet<>(requeridas);
            faltantes.removeAll(normalizadas.keySet());
            throw new FormatoCandidatosInvalidoException("Faltan columnas requeridas: " + faltantes);
        }
        return normalizadas;
    }

    private String normalizar(String columna) {
        return columna.replaceAll("[^\\p{Alnum}]", "").toLowerCase(Locale.ROOT);
    }

    private FilaCandidato convertir(CSVRecord fila, Map<String, String> columnas) {
        long numeroFila = fila.getRecordNumber() + 1;
        return new FilaCandidato(numeroFila,
                valor(fila, columnas, "nroCandidato"), valor(fila, columnas, "tipoDocumento"),
                valor(fila, columnas, "nroDocumento"), valor(fila, columnas, "nombre"),
                valor(fila, columnas, "apellido"), valor(fila, columnas, "fechaNacimiento"),
                valor(fila, columnas, "genero"), valor(fila, columnas, "email"),
                valor(fila, columnas, "escolaridad"), valor(fila, columnas, "nacionalidad"));
    }

    private String valor(CSVRecord fila, Map<String, String> columnas, String columna) {
        String encabezado = columnas.get(normalizar(columna));
        return encabezado != null && fila.isSet(encabezado) ? fila.get(encabezado).trim() : "";
    }
}
