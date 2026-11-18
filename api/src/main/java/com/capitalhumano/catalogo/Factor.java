package com.capitalhumano.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.common.Auditable;
import java.time.LocalDate;

@Entity
@Table(name = "factor")
@Getter
@Setter
@NoArgsConstructor
public class Factor implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competencia")
    private Competencia competencia;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Column(name = "nro_orden", nullable = false)
    private Integer nroOrden;

    @Column(name = "fecha_baja")
    private LocalDate fechaBaja;

    @Override
    public Long getIdentificadorAuditoria() {
        return id;
    }

    @Override
    public String getTipoEntidad() {
        return getClass().getSimpleName();
    }
}
