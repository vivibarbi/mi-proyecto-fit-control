package com.example.fitcontrol.controller;

import com.example.fitcontrol.service.ProgresoEntrenamientoService;
import com.example.fitcontrol.service.UsuarioSesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@RestController
@RequestMapping("/api/progreso-entrenamiento")
public class ProgresoEntrenamientoController {

    private final ProgresoEntrenamientoService progresoService;
    private final UsuarioSesionService usuarioSesionService;

    public ProgresoEntrenamientoController(
            ProgresoEntrenamientoService progresoService,
            UsuarioSesionService usuarioSesionService) {

        this.progresoService = progresoService;
        this.usuarioSesionService = usuarioSesionService;
    }

    @GetMapping
    public ResponseEntity<?> historial(Authentication authentication) {
        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            return ResponseEntity.ok(
                    progresoService.obtenerHistorial(email)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<?> obtenerPorFecha(
            @PathVariable String fecha,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);
            LocalDate fechaConsulta = LocalDate.parse(fecha);

            return ResponseEntity.ok(
                    progresoService.obtenerPorFecha(email, fechaConsulta)
            );

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "La fecha debe tener formato yyyy-MM-dd."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/semanal")
    public ResponseEntity<?> obtenerSemanal(
            @RequestParam(required = false) String fecha,
            Authentication authentication) {

        try {
            String email = usuarioSesionService.obtenerEmail(authentication);

            LocalDate fechaConsulta = fecha == null || fecha.isBlank()
                    ? LocalDate.now()
                    : LocalDate.parse(fecha);

            return ResponseEntity.ok(
                    progresoService.obtenerProgresoSemanal(email, fechaConsulta)
            );

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "La fecha debe tener formato yyyy-MM-dd."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}
