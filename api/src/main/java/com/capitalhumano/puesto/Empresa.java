package com.capitalhumano.puesto;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.capitalhumano.common.Auditable;
import java.time.LocalDate;

@Entity
@Table(name = "empresa")
@Getter
@Setter
@NoArgsConstructor
public class Empresa implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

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
