package com.capitalhumano.candidato.service;

import com.capitalhumano.candidato.csv.FilaCandidato;
import com.capitalhumano.candidato.csv.LectorCandidatos;
import com.capitalhumano.candidato.dao.CandidatoDao;
import com.capitalhumano.candidato.dto.ResumenImportacion;
import com.capitalhumano.candidato.exception.ArchivoCandidatosVacioException;
import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImportacionCandidatosServiceTest {
    @Mock CandidatoDao candidatoDao;
    @Mock LectorCandidatos lector;
    @InjectMocks ImportacionCandidatosService service;

    @Test
    void importaFilaValida() {
        when(lector.leer(any())).thenReturn(List.of(fila(2, "H", "123")));
        when(candidatoDao.existePorNroCandidato(100L)).thenReturn(false);
        when(candidatoDao.existePorDocumento(TipoDocumento.DNI, "123")).thenReturn(false);
        when(candidatoDao.guardar(any(Candidato.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResumenImportacion resumen = service.importar(new ByteArrayInputStream(new byte[0]));

        assertThat(resumen.cantidadImportados()).isEqualTo(1);
        assertThat(resumen.filasRechazadas()).isEmpty();
        verify(candidatoDao).guardar(any(Candidato.class));
    }

    @Test
    void aceptaFechaConFormatoDiaMesAnioDelArchivoDeEjemplo() {
        when(lector.leer(any())).thenReturn(List.of(new FilaCandidato(2, "100", "DNI", "123", "Ana", "Paz",
                "15/03/1985", "M", "ana@example.com", "Universitario", "Argentina")));
        when(candidatoDao.existePorNroCandidato(100L)).thenReturn(false);
        when(candidatoDao.existePorDocumento(TipoDocumento.DNI, "123")).thenReturn(false);

        service.importar(new ByteArrayInputStream(new byte[0]));

        ArgumentCaptor<Candidato> candidato = forClass(Candidato.class);
        verify(candidatoDao).guardar(candidato.capture());
        assertThat(candidato.getValue().getFechaNacimiento()).isEqualTo(LocalDate.of(1985, 3, 15));
    }

    @Test
    void rechazaDocumentoDuplicadoEnBase() {
        when(lector.leer(any())).thenReturn(List.of(fila(2, "M", "123")));
        when(candidatoDao.existePorNroCandidato(100L)).thenReturn(false);
        when(candidatoDao.existePorDocumento(TipoDocumento.DNI, "123")).thenReturn(true);

        ResumenImportacion resumen = service.importar(new ByteArrayInputStream(new byte[0]));

        assertThat(resumen.cantidadImportados()).isZero();
        assertThat(resumen.filasRechazadas()).singleElement()
                .satisfies(error -> {
                    assertThat(error.fila()).isEqualTo(2);
                    assertThat(error.motivo()).contains("documento ya existe");
                });
        verify(candidatoDao, never()).guardar(any(Candidato.class));
    }

    @Test
    void rechazaGeneroInvalido() {
        when(lector.leer(any())).thenReturn(List.of(fila(2, "X", "123")));

        ResumenImportacion resumen = service.importar(new ByteArrayInputStream(new byte[0]));

        assertThat(resumen.cantidadImportados()).isZero();
        assertThat(resumen.filasRechazadas()).singleElement()
                .satisfies(error -> assertThat(error.motivo()).contains("genero inválido"));
        verifyNoInteractions(candidatoDao);
    }

    @Test
    void rechazaArchivoVacio() {
        when(lector.leer(any())).thenThrow(new ArchivoCandidatosVacioException());

        org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> service.importar(new ByteArrayInputStream(new byte[0])))
                .isInstanceOf(ArchivoCandidatosVacioException.class);
        verifyNoInteractions(candidatoDao);
    }

    @Test
    void importaFilasValidasAunqueOtrasSeanRechazadas() {
        when(lector.leer(any())).thenReturn(List.of(fila(2, "M", "123"), fila(3, "X", "456")));
        when(candidatoDao.existePorNroCandidato(100L)).thenReturn(false);
        when(candidatoDao.existePorDocumento(TipoDocumento.DNI, "123")).thenReturn(false);
        when(candidatoDao.guardar(any(Candidato.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResumenImportacion resumen = service.importar(new ByteArrayInputStream(new byte[0]));

        assertThat(resumen.cantidadImportados()).isEqualTo(1);
        assertThat(resumen.cantidadRechazados()).isEqualTo(1);
        assertThat(resumen.filasRechazadas().getFirst().fila()).isEqualTo(3);
    }

    private FilaCandidato fila(long numeroFila, String genero, String documento) {
        return new FilaCandidato(numeroFila, "100", "DNI", documento, "Ana", "Paz",
                "1990-01-02", genero, "ana@example.com", "Universitario", "Argentina");
    }
}
