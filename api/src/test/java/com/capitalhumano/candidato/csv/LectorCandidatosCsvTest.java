package com.capitalhumano.candidato.csv;


import com.capitalhumano.candidato.exception.ArchivoCandidatosVacioException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class LectorCandidatosCsvTest {
    private final LectorCandidatosCsv lector = new LectorCandidatosCsv();

    @Test
    void leeCabeceraYFilaCsv() {
        String csv = "nroCandidato,tipoDocumento,nroDocumento,nombre,apellido,fechaNacimiento,genero,email,escolaridad,nacionalidad\n"
                + "12,DNI,123,Ana,Paz,1990-01-02,M,a@b.com,Terciario,Argentina\n";

        var filas = lector.leer(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        assertThat(filas).hasSize(1);
        assertThat(filas.getFirst().numeroFila()).isEqualTo(2);
        assertThat(filas.getFirst().nroDocumento()).isEqualTo("123");
    }

    @Test
    void aceptaEncabezadosSnakeCaseDelCsvDeEjemplo() {
        String csv = "nro_candidato,tipo_documento,nro_documento,nombre,apellido,fecha_nacimiento,genero,email,escolaridad,nacionalidad\n"
                + "12,DNI,123,Ana,Paz,15/03/1985,M,a@b.com,Terciario,Argentina\n";

        var filas = lector.leer(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        assertThat(filas).hasSize(1);
        assertThat(filas.getFirst().nroCandidato()).isEqualTo("12");
        assertThat(filas.getFirst().fechaNacimiento()).isEqualTo("15/03/1985");
    }

    @Test
    void rechazaCsvSinFilas() {
        String csv = "nroCandidato,tipoDocumento,nroDocumento,nombre,apellido,fechaNacimiento,genero,email,escolaridad,nacionalidad\n";
        assertThatThrownBy(() -> lector.leer(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(ArchivoCandidatosVacioException.class);
    }

    @Test
    void rechazaArchivoCompletamenteVacio() {
        assertThatThrownBy(() -> lector.leer(new ByteArrayInputStream(new byte[0])))
                .isInstanceOf(ArchivoCandidatosVacioException.class);
    }
}
