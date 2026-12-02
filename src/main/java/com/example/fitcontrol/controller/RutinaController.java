package com.example.fitcontrol.controller;

import com.example.fitcontrol.model.Rutina;
import com.example.fitcontrol.service.RutinaService;
import com.example.fitcontrol.service.UsuarioSesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rutinas")
public class RutinaController {

    private final RutinaService rutinaService;
    private final UsuarioSesionService usuarioSesionService;

    public RutinaController(
            RutinaService rutinaService,
            UsuarioSesionService usuarioSesionService) {

        this.rutinaService = rutinaService;
        this.usuarioSesionService = usuarioSesionService;
    }

    @GetMapping
    public ResponseEntity<?> listar(Authentication authentication) {
        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(rutinaService.listarActivas(email));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/activas")
    public ResponseEntity<?> listarActivas(Authentication authentication) {
        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(rutinaService.listarActivas(email));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(
            @PathVariable Long id,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    rutinaService.buscarPorId(id, email)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(
            @RequestBody Rutina rutina,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            Rutina creada = rutinaService.crear(rutina, email);

            return ResponseEntity.status(HttpStatus.CREATED).body(creada);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody Rutina rutina,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    rutinaService.actualizar(id, rutina, email)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @PathVariable Long id,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            rutinaService.eliminar(id, email);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Rutina desactivada correctamente.")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
