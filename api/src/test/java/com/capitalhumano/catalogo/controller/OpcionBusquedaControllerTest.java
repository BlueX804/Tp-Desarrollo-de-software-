package com.capitalhumano.catalogo.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.capitalhumano.catalogo.dto.OpcionResponse;
import com.capitalhumano.catalogo.service.OpcionService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class OpcionBusquedaControllerTest {
    @Mock private OpcionService opcionService;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OpcionBusquedaController(opcionService)).build();
    }

    @Test
    void devuelveBusquedaEnLoteDeCinco() throws Exception {
        when(opcionService.buscar(eq("siempre"), eq(0))).thenReturn(new PageImpl<>(
                List.of(new OpcionResponse(1L, 15L, 1, 5, "Siempre")),
                PageRequest.of(0, 5), 6));

        mockMvc.perform(get("/api/opciones").param("texto", "siempre").param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].texto").value("Siempre"))
                .andExpect(jsonPath("$.size").value(5));
    }
}
