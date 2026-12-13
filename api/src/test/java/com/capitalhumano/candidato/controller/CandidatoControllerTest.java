package com.capitalhumano.candidato.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.capitalhumano.candidato.dto.ResumenImportacion;
import com.capitalhumano.candidato.service.ImportacionCandidatosService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CandidatoControllerTest {
    @Mock private ImportacionCandidatosService servicio;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CandidatoController(servicio)).build();
    }

    @Test
    void cu06ImportaCsvYDevuelveResumen() throws Exception {
        when(servicio.importar(any())).thenReturn(new ResumenImportacion(1, List.of()));
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "candidatos.csv", "text/csv",
                "nroCandidato,tipoDocumento,nroDocumento,nombre,apellido,fechaNacimiento,genero,email,escolaridad,nacionalidad\n"
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/candidatos/importar").file(archivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadImportados").value(1));
    }
}
