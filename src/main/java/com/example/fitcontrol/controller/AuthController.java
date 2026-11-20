package com.example.fitcontrol.controller;

import com.example.fitcontrol.model.Usuario;
import com.example.fitcontrol.repository.UsuarioRepository;
import com.example.fitcontrol.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(
            UsuarioService usuarioService,
            UsuarioRepository usuarioRepository) {

        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    // REGISTRAR USUARIO
    @PostMapping("/registro")
    public ResponseEntity<?> registrar(
            @RequestBody Map<String, String> datos) {

        try {

            Usuario usuario = usuarioService.registrarUsuario(
                datos.get("nombre"),
                datos.get("email"),
                datos.get("password")
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "mensaje", "Usuario registrado correctamente",
                    "nombre", usuario.getNombre(),
                    "email", usuario.getEmail()
                ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    // OBTENER TOKEN CSRF
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
            "token", token.getToken(),
            "headerName", token.getHeaderName()
        );
    }

    // OBTENER USUARIO AUTENTICADO
    @GetMapping("/me")
    public ResponseEntity<?> obtenerUsuario(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Sesión no autenticada"));
        }

        String email;
        Object principal = authentication.getPrincipal();

        // LOGIN CON GOOGLE O OIDC
        if (principal instanceof OidcUser) {

            email = ((OidcUser) principal).getEmail();

        }
        // LOGIN CON OAUTH2
        else if (principal instanceof OAuth2User) {

            email = ((OAuth2User) principal).getAttribute("email");

        }
        // LOGIN TRADICIONAL
        else if (principal instanceof UserDetails) {

            email = ((UserDetails) principal).getUsername();

        } else {

            email = authentication.getName();
        }

        if (email == null || email.isBlank()) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "No se pudo obtener el correo"));
        }

        email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElse(null);

        if (usuario == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                    "error", "Usuario no encontrado",
                    "email", email
                ));
        }

        String nombre = usuario.getNombre();

        if (nombre == null || nombre.isBlank()) {
            nombre = usuario.getEmail();
        }

        return ResponseEntity.ok(Map.of(
            "id", usuario.getId(),
            "nombre", nombre,
            "email", usuario.getEmail()
        ));
    }
}
