package com.capitalhumano.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.capitalhumano.common.Auditable;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicioAuditoriaTest {

    @Mock
    private AuditoriaDAO auditoriaDAO;

    @InjectMocks
    private ServicioAuditoria servicio;

    @Test
    void registrarBajaGuardaEntidadConsultorYFechaHora() {
        Consultor consultor = new Consultor();
        consultor.setNombreUsuario("consultor");
        Auditable pregunta = new Auditable() {
            @Override
            public Long getIdentificadorAuditoria() {
                return 5L;
            }

            @Override
            public String getTipoEntidad() {
                return "Pregunta";
            }
        };
        LocalDateTime antes = LocalDateTime.now();

        servicio.registrarBaja(pregunta, consultor);

        ArgumentCaptor<RegistroAuditoria> guardado = ArgumentCaptor.forClass(RegistroAuditoria.class);
        verify(auditoriaDAO).save(guardado.capture());
        RegistroAuditoria registro = guardado.getValue();
        assertThat(registro.getTipoEntidad()).isEqualTo("Pregunta");
        assertThat(registro.getIdEntidadEliminada()).isEqualTo(5L);
        assertThat(registro.getConsultor()).isSameAs(consultor);
        assertThat(registro.getFechaHora()).isAfterOrEqualTo(antes);
        assertThat(registro.getDescripcion()).contains("Pregunta 5").contains("consultor");
    }
}
