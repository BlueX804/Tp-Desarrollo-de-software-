package com.capitalhumano.auth;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de RegistroAuditoria (AuditoriaDAO del diagrama). */
public interface AuditoriaDAO extends JpaRepository<RegistroAuditoria, Long> {
}
