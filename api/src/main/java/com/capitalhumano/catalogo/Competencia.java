package com.capitalhumano.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.common.Auditable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competencia")
@Getter
@Setter
@NoArgsConstructor
public class Competencia implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCompetencia tipo;

    @Column(name = "fecha_baja")
    private LocalDate fechaBaja;

    @OneToMany(mappedBy = "competencia", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nroOrden")
    private List<Factor> factores = new ArrayList<>();

    @Override
    public Long getIdentificadorAuditoria() {
        return id;
    }

    @Override
    public String getTipoEntidad() {
        return getClass().getSimpleName();
    }
}
