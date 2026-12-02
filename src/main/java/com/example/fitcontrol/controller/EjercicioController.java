package com.example.fitcontrol.controller;

import com.example.fitcontrol.model.EjercicioCatalogo;
import com.example.fitcontrol.service.EjercicioService;
import com.example.fitcontrol.service.UsuarioSesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ejercicios")
public class EjercicioController {

    private final EjercicioService ejercicioService;
    private final UsuarioSesionService usuarioSesionService;

    public EjercicioController(
            EjercicioService ejercicioService,
            UsuarioSesionService usuarioSesionService) {

        this.ejercicioService = ejercicioService;
        this.usuarioSesionService = usuarioSesionService;
    }

    @GetMapping
    public ResponseEntity<?> listar(Authentication authentication) {
        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    ejercicioService.listarVisibles(email)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/mis-ejercicios")
    public ResponseEntity<?> listarMisEjercicios(
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    ejercicioService.listarPersonalizados(email)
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
                    ejercicioService.buscarPorId(id, email)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(
            @RequestBody EjercicioCatalogo ejercicio,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            EjercicioCatalogo creado =
                    ejercicioService.crear(ejercicio, email);

            return ResponseEntity.status(HttpStatus.CREATED).body(creado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody EjercicioCatalogo ejercicio,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    ejercicioService.actualizar(id, ejercicio, email)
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

            ejercicioService.eliminar(id, email);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Ejercicio desactivado correctamente.")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
