package com.example.fitcontrol.service;

import com.example.fitcontrol.model.EjercicioRealizado;
import com.example.fitcontrol.model.Entrenamiento;
import com.example.fitcontrol.model.ProgresoEntrenamiento;
import com.example.fitcontrol.repository.EntrenamientoRepository;
import com.example.fitcontrol.repository.ProgresoEntrenamientoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ProgresoEntrenamientoService {

    private final ProgresoEntrenamientoRepository progresoRepository;
    private final EntrenamientoRepository entrenamientoRepository;

    public ProgresoEntrenamientoService(
            ProgresoEntrenamientoRepository progresoRepository,
            EntrenamientoRepository entrenamientoRepository) {

        this.progresoRepository = progresoRepository;
        this.entrenamientoRepository = entrenamientoRepository;
    }

    /**
     * Obtiene el historial actualizado del usuario.
     */
    public List<ProgresoEntrenamiento> obtenerHistorial(String email) {
        validarUsuario(email);
        recalcularProgreso(email);

        return progresoRepository
                .findByUsuarioOrderByFechaAsc(email);
    }

    /**
     * Obtiene el resumen de un día concreto.
     */
    public ProgresoEntrenamiento obtenerPorFecha(
            String email, LocalDate fecha) {

        validarUsuario(email);

        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }

        recalcularProgreso(email);

        return progresoRepository
                .findByUsuarioAndFecha(email, fecha)
                .orElse(null);
    }

    /**
     * Obtiene los registros de una semana.
     * La semana comienza el lunes y termina el domingo.
     */
    public List<ProgresoEntrenamiento> obtenerProgresoSemanal(
            String email, LocalDate fecha) {

        validarUsuario(email);

        if (fecha == null) {
            fecha = LocalDate.now();
        }

        recalcularProgreso(email);

        LocalDate lunes = fecha.with(
                java.time.temporal.TemporalAdjusters.previousOrSame(
                        java.time.DayOfWeek.MONDAY
                )
        );

        LocalDate domingo = lunes.plusDays(6);

        return progresoRepository
                .findByUsuarioOrderByFechaAsc(email)
                .stream()
                .filter(p -> !p.getFecha().isBefore(lunes))
                .filter(p -> !p.getFecha().isAfter(domingo))
                .toList();
    }

    /**
     * Recalcula y guarda los resúmenes diarios.
     * Los días sin entrenamiento no se guardan:
     * se interpretan como días de descanso al consultar el calendario.
     */
    public void recalcularProgreso(String email) {

        validarUsuario(email);

        List<Entrenamiento> entrenamientos =
                entrenamientoRepository
                        .findByUsuarioOrderByFechaDesc(email);

        Map<LocalDate, List<Entrenamiento>> agrupados =
                new HashMap<>();

        for (Entrenamiento entrenamiento : entrenamientos) {

            if (!entrenamiento.isCompletado()
                    || entrenamiento.getFecha() == null) {
                continue;
            }

            agrupados.computeIfAbsent(
                    entrenamiento.getFecha(),
                    fecha -> new ArrayList<>()
            ).add(entrenamiento);
        }

        List<ProgresoEntrenamiento> anteriores =
                progresoRepository
                        .findByUsuarioOrderByFechaAsc(email);

        Map<LocalDate, ProgresoEntrenamiento> existentes =
                new HashMap<>();

        for (ProgresoEntrenamiento progreso : anteriores) {
            existentes.put(progreso.getFecha(), progreso);
        }

        // Elimina resúmenes de días que ya no tienen entrenamientos completados.
        for (ProgresoEntrenamiento anterior : anteriores) {
            if (!agrupados.containsKey(anterior.getFecha())) {
                progresoRepository.deleteById(anterior.getId());
            }
        }

        // Genera un resumen actualizado por cada día entrenado.
        for (Map.Entry<LocalDate, List<Entrenamiento>> entrada
                : agrupados.entrySet()) {

            LocalDate fecha = entrada.getKey();
            List<Entrenamiento> sesiones = entrada.getValue();

            ProgresoEntrenamiento progreso =
                    existentes.getOrDefault(
                            fecha,
                            new ProgresoEntrenamiento()
                    );

            int cantidadEjercicios = 0;
            int cantidadSeries = 0;
            int duracionMinutos = 0;
            double volumenTotal = 0;

            for (Entrenamiento sesion : sesiones) {

                duracionMinutos += Math.max(
                        0,
                        sesion.getDuracionMinutos()
                );

                if (sesion.getEjerciciosRealizados() == null) {
                    continue;
                }

                for (EjercicioRealizado ejercicio
                        : sesion.getEjerciciosRealizados()) {

                    if (ejercicio == null || !ejercicio.isCompletado()) {
                        continue;
                    }

                    cantidadEjercicios++;

                    int series = ejercicio.getSeriesRealizadas();
                    int repeticiones = ejercicio.getRepeticionesRealizadas();
                    double peso = ejercicio.getPesoUtilizado();

                    cantidadSeries += series;

                    volumenTotal +=
                            (double) series * repeticiones * peso;
                }
            }

            progreso.setUsuario(normalizar(email));
            progreso.setFecha(fecha);
            progreso.setEstado("ENTRENADO");
            progreso.setCantidadEntrenamientos(sesiones.size());
            progreso.setCantidadEjercicios(cantidadEjercicios);
            progreso.setCantidadSeries(cantidadSeries);
            progreso.setVolumenTotal(volumenTotal);
            progreso.setDuracionMinutos(duracionMinutos);

            progresoRepository.save(progreso);
        }
    }

    /**
     * Calcula el volumen de una sesión individual.
     */
    public double calcularVolumen(Entrenamiento entrenamiento) {

        if (entrenamiento == null
                || entrenamiento.getEjerciciosRealizados() == null) {
            return 0;
        }

        double volumen = 0;

        for (EjercicioRealizado ejercicio
                : entrenamiento.getEjerciciosRealizados()) {

            if (ejercicio == null || !ejercicio.isCompletado()) {
                continue;
            }

            volumen +=
                    (double) ejercicio.getSeriesRealizadas()
                    * ejercicio.getRepeticionesRealizadas()
                    * ejercicio.getPesoUtilizado();
        }

        return volumen;
    }

    private void validarUsuario(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El usuario no está autenticado."
            );
        }
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
