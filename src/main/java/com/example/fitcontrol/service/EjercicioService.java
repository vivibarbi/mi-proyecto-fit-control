package com.example.fitcontrol.service;

import com.example.fitcontrol.model.EjercicioCatalogo;
import com.example.fitcontrol.repository.EjercicioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class EjercicioService {

    private final EjercicioRepository ejercicioRepository;

    public EjercicioService(EjercicioRepository ejercicioRepository) {
        this.ejercicioRepository = ejercicioRepository;
    }

    public List<EjercicioCatalogo> listarVisibles(String email) {
        validarUsuario(email);
        return ejercicioRepository.findActivosVisiblesPara(email);
    }

    public List<EjercicioCatalogo> listarPersonalizados(String email) {
        validarUsuario(email);
        return ejercicioRepository.findByPropietario(email);
    }

    public EjercicioCatalogo buscarPorId(Long id, String email) {
        validarUsuario(email);

        EjercicioCatalogo ejercicio = ejercicioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ejercicio no encontrado."));

        comprobarAcceso(ejercicio, email);

        return ejercicio;
    }

    public EjercicioCatalogo crear(EjercicioCatalogo datos, String email) {
        validarUsuario(email);
        validarDatos(datos);

        datos.setId(null);
        datos.setCodigo(null);
        datos.setEsPersonalizado(true);
        datos.setPropietario(normalizar(email));
        datos.setActivo(true);
        datos.setFechaCreacion(LocalDateTime.now());

        EjercicioCatalogo guardado = ejercicioRepository.save(datos);

        guardado.setCodigo(String.format("USR-%03d", guardado.getId()));

        return ejercicioRepository.save(guardado);
    }

    public EjercicioCatalogo actualizar(Long id, EjercicioCatalogo datos, String email) {
        validarUsuario(email);
        validarDatos(datos);

        EjercicioCatalogo existente = ejercicioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ejercicio no encontrado."));

        comprobarPropiedadPersonalizada(existente, email);

        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setGrupoMuscular(datos.getGrupoMuscular());
        existente.setMusculoPrincipal(datos.getMusculoPrincipal());
        existente.setMusculosSecundarios(datos.getMusculosSecundarios());
        existente.setEquipamiento(datos.getEquipamiento());
        existente.setTipoEjercicio(datos.getTipoEjercicio());
        existente.setNivelDificultad(datos.getNivelDificultad());
        existente.setInstrucciones(datos.getInstrucciones());
        existente.setUrlImagen(datos.getUrlImagen());

        return ejercicioRepository.save(existente);
    }

    public void eliminar(Long id, String email) {
        validarUsuario(email);

        EjercicioCatalogo existente = ejercicioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Ejercicio no encontrado."));

        comprobarPropiedadPersonalizada(existente, email);

        // Desactivación lógica para conservar el historial.
        existente.setActivo(false);
        ejercicioRepository.save(existente);
    }

    private void validarDatos(EjercicioCatalogo ejercicio) {
        if (ejercicio == null) {
            throw new IllegalArgumentException("Los datos del ejercicio son obligatorios.");
        }

        if (vacio(ejercicio.getNombre())) {
            throw new IllegalArgumentException("El nombre del ejercicio es obligatorio.");
        }

        if (vacio(ejercicio.getGrupoMuscular())) {
            throw new IllegalArgumentException("El grupo muscular es obligatorio.");
        }

        if (vacio(ejercicio.getTipoEjercicio())) {
            throw new IllegalArgumentException("El tipo de ejercicio es obligatorio.");
        }
    }

    private void comprobarAcceso(EjercicioCatalogo ejercicio, String email) {
        if (!ejercicio.isActivo()) {
            throw new IllegalArgumentException("El ejercicio está desactivado.");
        }

        if (ejercicio.isEsPersonalizado()
                && !Objects.equals(
                        normalizar(ejercicio.getPropietario()),
                        normalizar(email))) {
            throw new IllegalArgumentException("No tienes acceso a este ejercicio.");
        }
    }

    private void comprobarPropiedadPersonalizada(
            EjercicioCatalogo ejercicio, String email) {

        if (!ejercicio.isEsPersonalizado()) {
            throw new IllegalArgumentException(
                    "Los ejercicios generales no se pueden modificar ni eliminar.");
        }

        if (!Objects.equals(
                normalizar(ejercicio.getPropietario()),
                normalizar(email))) {
            throw new IllegalArgumentException(
                    "No puedes modificar ejercicios de otro usuario.");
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
