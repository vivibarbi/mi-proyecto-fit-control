package com.example.fitcontrol.controller;

import com.example.fitcontrol.model.Entrenamiento;
import com.example.fitcontrol.service.EntrenamientoService;
import com.example.fitcontrol.service.UsuarioSesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@RestController
@RequestMapping("/api/entrenamientos")
public class EntrenamientoController {

    private final EntrenamientoService entrenamientoService;
    private final UsuarioSesionService usuarioSesionService;

    public EntrenamientoController(
            EntrenamientoService entrenamientoService,
            UsuarioSesionService usuarioSesionService) {

        this.entrenamientoService = entrenamientoService;
        this.usuarioSesionService = usuarioSesionService;
    }

    @GetMapping
    public ResponseEntity<?> listar(Authentication authentication) {
        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    entrenamientoService.listar(email)
            );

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
                    entrenamientoService.buscarPorId(id, email)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<?> listarPorFecha(
            @PathVariable String fecha,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);
            LocalDate fechaConsulta = LocalDate.parse(fecha);

            return ResponseEntity.ok(
                    entrenamientoService.listarPorFecha(fechaConsulta, email)
            );

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "La fecha debe tener formato yyyy-MM-dd."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> registrar(
            @RequestBody Entrenamiento entrenamiento,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            Entrenamiento guardado =
                    entrenamientoService.registrar(entrenamiento, email);

            return ResponseEntity.status(HttpStatus.CREATED).body(guardado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
