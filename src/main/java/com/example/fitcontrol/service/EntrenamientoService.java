package com.example.fitcontrol.service;

import com.example.fitcontrol.model.EjercicioCatalogo;
import com.example.fitcontrol.model.EjercicioRealizado;
import com.example.fitcontrol.model.Entrenamiento;
import com.example.fitcontrol.model.Rutina;
import com.example.fitcontrol.repository.EjercicioRepository;
import com.example.fitcontrol.repository.EntrenamientoRepository;
import com.example.fitcontrol.repository.RutinaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.example.fitcontrol.model.SerieRealizada;

@Service
public class EntrenamientoService {

    private final EntrenamientoRepository entrenamientoRepository;
    private final RutinaRepository rutinaRepository;
    private final EjercicioRepository ejercicioRepository;

    public EntrenamientoService(
            EntrenamientoRepository entrenamientoRepository,
            RutinaRepository rutinaRepository,
            EjercicioRepository ejercicioRepository) {

        this.entrenamientoRepository = entrenamientoRepository;
        this.rutinaRepository = rutinaRepository;
        this.ejercicioRepository = ejercicioRepository;
    }

    public List<Entrenamiento> listar(String email) {
        validarUsuario(email);
        return entrenamientoRepository
                .findByUsuarioOrderByFechaDesc(email);
    }

    public Entrenamiento buscarPorId(Long id, String email) {
        validarUsuario(email);

        Entrenamiento entrenamiento = entrenamientoRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Entrenamiento no encontrado."));

        comprobarPropiedad(entrenamiento, email);

        return entrenamiento;
    }

    public List<Entrenamiento> listarPorFecha(
            LocalDate fecha, String email) {

        validarUsuario(email);

        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }

        return entrenamientoRepository.findByUsuarioAndFecha(email, fecha);
    }

    public Entrenamiento registrar(Entrenamiento datos, String email) {
        validarUsuario(email);

        if (datos == null) {
            throw new IllegalArgumentException(
                    "Los datos del entrenamiento son obligatorios.");
        }

        if (datos.getEjerciciosRealizados() == null
                || datos.getEjerciciosRealizados().isEmpty()) {
            throw new IllegalArgumentException(
                    "El entrenamiento debe contener ejercicios realizados.");
        }

        datos.setId(null);
        datos.setUsuario(normalizar(email));

        if (datos.getFecha() == null) {
            datos.setFecha(LocalDate.now());
        }

        // Si se ha indicado una rutina, debe pertenecer al usuario.
        if (datos.getRutinaId() != null) {
            Rutina rutina = rutinaRepository.findById(datos.getRutinaId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Rutina no encontrada."));

            if (!Objects.equals(
                    normalizar(rutina.getPropietario()),
                    normalizar(email))) {
                throw new IllegalArgumentException(
                        "No puedes registrar una rutina de otro usuario.");
            }

            datos.setNombreRutina(rutina.getNombre());
        } else {
            datos.setNombreRutina("Entrenamiento libre");
        }

        validarEjerciciosRealizados(datos.getEjerciciosRealizados(), email);

        if (datos.getHoraInicio() != null && datos.getHoraFin() != null) {
            long minutos = ChronoUnit.MINUTES.between(
                    datos.getHoraInicio(),
                    datos.getHoraFin()
            );

            if (minutos < 0) {
                throw new IllegalArgumentException(
                        "La hora de finalización no puede ser anterior a la de inicio.");
            }

            datos.setDuracionMinutos((int) minutos);
        } else if (datos.getDuracionMinutos() < 0) {
            throw new IllegalArgumentException(
                    "La duración no puede ser negativa.");
        }

        datos.setCompletado(true);

        return entrenamientoRepository.save(datos);
    }

    private void validarEjerciciosRealizados(
            List<EjercicioRealizado> ejercicios,
            String email) {

        List<EjercicioRealizado> validados = new ArrayList<>();

        for (EjercicioRealizado realizado : ejercicios) {
            if (realizado == null || realizado.getEjercicioId() == null) {
                throw new IllegalArgumentException(
                        "Cada ejercicio realizado debe tener un ID.");
            }

            if (realizado.getSeriesRealizadas() < 0
                    || realizado.getRepeticionesRealizadas() < 0
                    || realizado.getPesoUtilizado() < 0) {
                throw new IllegalArgumentException(
                        "Las series, repeticiones y peso no pueden ser negativos.");
            }

            EjercicioCatalogo ejercicio = ejercicioRepository
                    .findById(realizado.getEjercicioId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Uno de los ejercicios no existe."));

            if (ejercicio.isEsPersonalizado()
                    && !Objects.equals(
                            normalizar(ejercicio.getPropietario()),
                            normalizar(email))) {
                throw new IllegalArgumentException(
                        "No puedes registrar ejercicios privados de otro usuario.");
            }

            // El nombre se obtiene del catálogo para mantenerlo consistente.
            realizado.setNombreEjercicio(ejercicio.getNombre());


            // Validar las series individuales, si existen.
            if (realizado.getSeries() != null && !realizado.getSeries().isEmpty()) {

                for (SerieRealizada serie : realizado.getSeries()) {

                    if (serie == null) {
                        throw new IllegalArgumentException(
                                "No puede haber series vacías.");
                    }

                    if (serie.getNumeroSerie() < 1
                            || serie.getRepeticiones() < 0
                            || serie.getPeso() < 0) {
                        throw new IllegalArgumentException(
                                "Los datos de las series no son válidos.");
                    }
                }

                // Actualizar los datos generales a partir de las series.
                int seriesCompletadas = 0;
                int repeticionesTotales = 0;
                double pesoTotal = 0;

                for (SerieRealizada serie : realizado.getSeries()) {
                    if (serie.isCompletada()) {
                        seriesCompletadas++;
                        repeticionesTotales += serie.getRepeticiones();
                        pesoTotal += serie.getPeso();
                    }
                }

                realizado.setSeriesRealizadas(seriesCompletadas);
                realizado.setRepeticionesRealizadas(repeticionesTotales);

                realizado.setPesoUtilizado(
                        seriesCompletadas > 0
                                ? pesoTotal / seriesCompletadas
                                : 0
                );
                realizado.setCompletado(
                        seriesCompletadas == realizado.getSeries().size()
                );
            }


            validados.add(realizado);
        }

        ejercicios.clear();
        ejercicios.addAll(validados);
    }

    private void comprobarPropiedad(
            Entrenamiento entrenamiento, String email) {

        if (!Objects.equals(
                normalizar(entrenamiento.getUsuario()),
                normalizar(email))) {
            throw new IllegalArgumentException(
                    "No tienes permiso para acceder a este entrenamiento.");
        }
    }

    private void validarUsuario(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no está autenticado.");
        }
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
