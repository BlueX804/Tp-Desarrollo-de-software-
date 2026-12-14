package com.capitalhumano.auth;

import com.capitalhumano.common.Auditable;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro de auditoría de las bajas lógicas. Requerimiento especial de los CU de baja
 * (por ejemplo CU 23): "un registro indicando el usuario que eliminó y la fecha y hora".
 */
@Service
public class ServicioAuditoria {

    private final AuditoriaDAO auditoriaDAO;

    public ServicioAuditoria(AuditoriaDAO auditoriaDAO) {
        this.auditoriaDAO = auditoriaDAO;
    }

    /** Guarda quién dio de baja la entidad y cuándo. Se suma a la transacción de la baja. */
    @Transactional
    public void registrarBaja(Auditable entidad, Consultor consultor) {
        RegistroAuditoria registro = new RegistroAuditoria();
        registro.setFechaHora(LocalDateTime.now());
        registro.setTipoEntidad(entidad.getTipoEntidad());
        registro.setIdEntidadEliminada(entidad.getIdentificadorAuditoria());
        registro.setDescripcion("Baja lógica de " + entidad.getTipoEntidad() + " " + entidad.getIdentificadorAuditoria()
                + " realizada por " + consultor.getNombreUsuario());
        registro.setConsultor(consultor);
        auditoriaDAO.save(registro);
    }
}
