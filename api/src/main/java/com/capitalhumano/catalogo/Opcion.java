package com.capitalhumano.catalogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Opción posible para una pregunta. idPregunta se mapea como FK escalar hasta
 * que el módulo pregunta incorpore su entidad JPA.
 */
@Entity(name = "OpcionCatalogo")
@Table(name = "opcion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Opcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_pregunta", nullable = false)
    private Long idPregunta;

    @Column(name = "orden_visualizacion", nullable = false)
    private Integer ordenVisualizacion;

    @Column(nullable = false)
    private Integer ponderacion;

    @Column(nullable = false, length = 500)
    private String texto;

    public Opcion(Long idPregunta, Integer ordenVisualizacion, Integer ponderacion, String texto) {
        this.idPregunta = idPregunta;
        this.ordenVisualizacion = ordenVisualizacion;
        this.ponderacion = ponderacion;
        this.texto = texto;
    }

    public void actualizar(Integer ordenVisualizacion, Integer ponderacion, String texto) {
        this.ordenVisualizacion = ordenVisualizacion;
        this.ponderacion = ponderacion;
        this.texto = texto;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Long idPregunta;
        private Integer ordenVisualizacion;
        private Integer ponderacion;
        private String texto;

        public Builder idPregunta(Long idPregunta) { this.idPregunta = idPregunta; return this; }
        public Builder ordenVisualizacion(Integer ordenVisualizacion) { this.ordenVisualizacion = ordenVisualizacion; return this; }
        public Builder ponderacion(Integer ponderacion) { this.ponderacion = ponderacion; return this; }
        public Builder texto(String texto) { this.texto = texto; return this; }
        public Opcion build() { return new Opcion(idPregunta, ordenVisualizacion, ponderacion, texto); }
    }
}
