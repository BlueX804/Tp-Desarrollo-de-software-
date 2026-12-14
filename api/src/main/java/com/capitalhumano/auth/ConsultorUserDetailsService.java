package com.capitalhumano.auth;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Le indica a Spring Security cómo obtener un consultor de la base durante el login. */
@Service
public class ConsultorUserDetailsService implements UserDetailsService {

    private final ConsultorDAO consultorDAO;

    public ConsultorUserDetailsService(ConsultorDAO consultorDAO) {
        this.consultorDAO = consultorDAO;
    }

    @Override
    public UserDetails loadUserByUsername(String usuario) {
        Consultor consultor = consultorDAO.findByNombreUsuario(usuario)
                .orElseThrow(() -> new UsernameNotFoundException(usuario));
        return User.withUsername(consultor.getNombreUsuario())
                .password(consultor.getContrasenia())
                .roles(normalizarRol(consultor.getRol()))
                .build();
    }

    private String normalizarRol(String rol) {
        if ("ADMIN".equalsIgnoreCase(rol)) return "ADMIN";
        if ("CANDIDATO".equalsIgnoreCase(rol)) return "CANDIDATO";
        return "CONSULTOR";
    }
}
