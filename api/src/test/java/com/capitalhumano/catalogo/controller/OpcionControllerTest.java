package com.capitalhumano.catalogo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.capitalhumano.catalogo.dto.AltaOpcionRequest;
import com.capitalhumano.catalogo.dto.OpcionResponse;
import com.capitalhumano.catalogo.service.OpcionService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class OpcionControllerTest {
    private static final Long ID_PREGUNTA = 15L;
    @Mock private OpcionService opcionService;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OpcionController(opcionService)).build();
    }

    @Test
    void cu24ListaOpciones() throws Exception {
        when(opcionService.listar(ID_PREGUNTA, false)).thenReturn(List.of(
                new OpcionResponse(1L, ID_PREGUNTA, 1, 3, "Nunca"),
                new OpcionResponse(2L, ID_PREGUNTA, 2, 7, "Siempre")));

        mockMvc.perform(get("/api/preguntas/{id}/opciones", ID_PREGUNTA).param("direccion", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texto").value("Nunca"))
                .andExpect(jsonPath("$[1].ordenVisualizacion").value(2));
    }

    @Test
    void cu29DaDeAltaUnaOpcion() throws Exception {
        OpcionResponse creada = new OpcionResponse(3L, ID_PREGUNTA, 3, 5, "A veces");
        when(opcionService.crear(eq(ID_PREGUNTA), any(AltaOpcionRequest.class))).thenReturn(creada);

        mockMvc.perform(post("/api/preguntas/{id}/opciones", ID_PREGUNTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ordenVisualizacion\":3,\"ponderacion\":5,\"texto\":\"A veces\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.texto").value("A veces"))
                .andExpect(jsonPath("$.ponderacion").value(5));
    }
}
