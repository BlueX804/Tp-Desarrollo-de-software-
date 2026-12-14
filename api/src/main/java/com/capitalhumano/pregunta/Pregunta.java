package com.capitalhumano.pregunta;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.common.Auditable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pregunta")
@Getter
@Setter
@NoArgsConstructor
public class Pregunta implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_factor")
    private Factor factor;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String texto;

    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPregunta tipo;

    @Column(name = "fecha_modificacion", nullable = false)
    private LocalDateTime fechaModificacion;

    @Column(name = "fecha_baja")
    private LocalDate fechaBaja;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordenVisualizacion")
    private List<Opcion> opciones = new ArrayList<>();

    @Override
    public Long getIdentificadorAuditoria() {
        return id;
    }

    @Override
    public String getTipoEntidad() {
        return getClass().getSimpleName();
    }
}
