package com.capitalhumano.candidato.csv;


import com.capitalhumano.candidato.exception.ArchivoCandidatosVacioException;
import com.capitalhumano.candidato.exception.FormatoCandidatosInvalidoException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.nio.charset.StandardCharsets;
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
            validarColumnas(parser.getHeaderMap().keySet());
            List<FilaCandidato> filas = StreamSupport.stream(parser.spliterator(), false)
                    .map(this::convertir)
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

    private void validarColumnas(Set<String> recibidas) {
        if (!recibidas.containsAll(COLUMNAS)) {
            Set<String> faltantes = new java.util.TreeSet<>(COLUMNAS);
            faltantes.removeAll(recibidas);
            throw new FormatoCandidatosInvalidoException("Faltan columnas requeridas: " + faltantes);
        }
    }

    private FilaCandidato convertir(CSVRecord fila) {
        long numeroFila = fila.getRecordNumber() + 1;
        return new FilaCandidato(numeroFila,
                valor(fila, "nroCandidato"), valor(fila, "tipoDocumento"), valor(fila, "nroDocumento"),
                valor(fila, "nombre"), valor(fila, "apellido"), valor(fila, "fechaNacimiento"),
                valor(fila, "genero"), valor(fila, "email"), valor(fila, "escolaridad"), valor(fila, "nacionalidad"));
    }

    private String valor(CSVRecord fila, String columna) {
        return fila.isMapped(columna) && fila.isSet(columna) ? fila.get(columna).trim() : "";
    }
}
