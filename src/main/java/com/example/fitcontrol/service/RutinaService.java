package com.example.fitcontrol.service;

import com.example.fitcontrol.model.EjercicioCatalogo;
import com.example.fitcontrol.model.Rutina;
import com.example.fitcontrol.model.RutinaEjercicio;
import com.example.fitcontrol.repository.EjercicioRepository;
import com.example.fitcontrol.repository.RutinaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class RutinaService {

    private final RutinaRepository rutinaRepository;
    private final EjercicioRepository ejercicioRepository;

    public RutinaService(
            RutinaRepository rutinaRepository,
            EjercicioRepository ejercicioRepository) {

        this.rutinaRepository = rutinaRepository;
        this.ejercicioRepository = ejercicioRepository;
    }

    public List<Rutina> listar(String email) {
        validarUsuario(email);
        return rutinaRepository.findByPropietario(email);
    }

    public List<Rutina> listarActivas(String email) {
        validarUsuario(email);
        return rutinaRepository.findActivasByPropietario(email);
    }

    public Rutina buscarPorId(Long id, String email) {
        validarUsuario(email);

        Rutina rutina = rutinaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rutina no encontrada."));

        comprobarPropiedad(rutina, email);

        return rutina;
    }

    public Rutina crear(Rutina datos, String email) {
        validarUsuario(email);
        validarRutina(datos, email);

        datos.setId(null);
        datos.setPropietario(normalizar(email));
        datos.setActivo(true);

        return rutinaRepository.save(datos);
    }

    public Rutina actualizar(Long id, Rutina datos, String email) {
        validarUsuario(email);
        validarRutina(datos, email);

        Rutina existente = rutinaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rutina no encontrada."));

        comprobarPropiedad(existente, email);

        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setDias(datos.getDias());
        existente.setEjercicios(datos.getEjercicios());

        return rutinaRepository.save(existente);
    }

    public void eliminar(Long id, String email) {
        validarUsuario(email);

        Rutina rutina = rutinaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rutina no encontrada."));

        comprobarPropiedad(rutina, email);

        // Se conserva la rutina para no perder referencias históricas.
        rutina.setActivo(false);
        rutinaRepository.save(rutina);
    }

    private void validarRutina(Rutina rutina, String email) {
        if (rutina == null) {
            throw new IllegalArgumentException("Los datos de la rutina son obligatorios.");
        }

        if (vacio(rutina.getNombre())) {
            throw new IllegalArgumentException("El nombre de la rutina es obligatorio.");
        }

        if (rutina.getEjercicios() == null || rutina.getEjercicios().isEmpty()) {
            throw new IllegalArgumentException(
                    "La rutina debe contener al menos un ejercicio.");
        }

        for (RutinaEjercicio item : rutina.getEjercicios()) {
            if (item == null || item.getEjercicioId() == null) {
                throw new IllegalArgumentException(
                        "Cada ejercicio debe tener un ID válido.");
            }

            if (item.getSeries() <= 0 || item.getRepeticiones() <= 0) {
                throw new IllegalArgumentException(
                        "Las series y repeticiones deben ser mayores que cero.");
            }

            if (item.getPeso() < 0 || item.getDescanso() < 0) {
                throw new IllegalArgumentException(
                        "El peso y el descanso no pueden ser negativos.");
            }

            EjercicioCatalogo ejercicio = ejercicioRepository
                    .findById(item.getEjercicioId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Uno de los ejercicios no existe."));

            if (!ejercicio.isActivo()) {
                throw new IllegalArgumentException(
                        "No puedes añadir ejercicios desactivados.");
            }

            if (ejercicio.isEsPersonalizado()
                    && !Objects.equals(
                            normalizar(ejercicio.getPropietario()),
                            normalizar(email))) {
                throw new IllegalArgumentException(
                        "La rutina contiene un ejercicio privado de otro usuario.");
            }
        }
    }

    private void comprobarPropiedad(Rutina rutina, String email) {
        if (!Objects.equals(
                normalizar(rutina.getPropietario()),
                normalizar(email))) {
            throw new IllegalArgumentException(
                    "No tienes permiso para acceder a esta rutina.");
        }
    }

    private void validarUsuario(String email) {
        if (vacio(email)) {
            throw new IllegalArgumentException("El usuario no está autenticado.");
        }
    }

    private boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
