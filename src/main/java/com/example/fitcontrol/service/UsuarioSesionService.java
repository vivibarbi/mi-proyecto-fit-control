package com.example.fitcontrol.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class UsuarioSesionService {

    public String obtenerEmail(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException(
                    "Debes iniciar sesión para realizar esta operación."
            );
        }

        Object principal = authentication.getPrincipal();
        String email = null;

        if (principal instanceof OidcUser oidcUser) {
            email = oidcUser.getEmail();

        } else if (principal instanceof OAuth2User oauth2User) {
            email = oauth2User.getAttribute("email");

        } else if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();

        } else if (principal instanceof String principalString
                && !"anonymousUser".equals(principalString)) {
            email = principalString;
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "No se pudo obtener el correo de tu cuenta de Google."
            );
        }

        return email.trim().toLowerCase();
    }
}
