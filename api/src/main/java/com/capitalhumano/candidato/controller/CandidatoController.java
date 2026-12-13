package com.capitalhumano.candidato.controller;


import com.capitalhumano.candidato.dto.CandidatoResumenDTO;
import com.capitalhumano.candidato.dto.ResumenImportacion;
import com.capitalhumano.candidato.exception.ArchivoCandidatosVacioException;
import com.capitalhumano.candidato.exception.FormatoCandidatosInvalidoException;
import com.capitalhumano.candidato.service.ImportacionCandidatosService;
import java.io.IOException;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.jspecify.annotations.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Candidatos", description = "Importación y consulta de candidatos")
public class CandidatoController {
    private final ImportacionCandidatosService servicio;

    public CandidatoController(ImportacionCandidatosService servicio) { this.servicio = servicio; }

    @PostMapping(path = "/api/candidatos/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar candidatos desde un archivo CSV")
    public ResponseEntity<ResumenImportacion> importar(@RequestPart("archivo") MultipartFile archivo) {
        String nombre = archivo.getOriginalFilename();
        if (archivo.isEmpty()) throw new ArchivoCandidatosVacioException();
        if (nombre == null || !nombre.toLowerCase(java.util.Locale.ROOT).endsWith(".csv")) {
            throw new FormatoCandidatosInvalidoException("El archivo debe tener extensión .csv");
        }
        try {
            return ResponseEntity.ok(servicio.importar(archivo.getInputStream()));
        } catch (IOException ex) {
            throw new FormatoCandidatosInvalidoException("No se pudo leer el archivo enviado", ex);
        }
    }

    @GetMapping("/api/candidatos")
    @Operation(summary = "Buscar candidatos con filtros y paginación")
    public Page<CandidatoResumenDTO> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) Long nroCandidato,
            @ParameterObject @NonNull Pageable pageable) {
        return servicio.listarCandidatos(nombre, apellido, nroCandidato, pageable);
    }
}
