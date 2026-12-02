package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.ProgresoEntrenamiento;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ProgresoEntrenamientoRepository {

    private static final String FILE = "progreso_entrenamiento.json";

    private final JsonFileStorage storage;

    public ProgresoEntrenamientoRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<ProgresoEntrenamiento> findAll() {
        return storage.readList(FILE, ProgresoEntrenamiento.class);
    }

    public synchronized Optional<ProgresoEntrenamiento> findById(Long id) {
        return findAll().stream()
                .filter(p -> Objects.equals(p.getId(), id))
                .findFirst();
    }

    public synchronized List<ProgresoEntrenamiento> findByUsuarioOrderByFechaAsc(
            String usuario) {

        return findAll().stream()
                .filter(p -> Objects.equals(
                        normalizar(p.getUsuario()),
                        normalizar(usuario)
                ))
                .sorted(
                        Comparator.comparing(
                                ProgresoEntrenamiento::getFecha,
                                Comparator.nullsLast(Comparator.naturalOrder())
                        )
                )
                .toList();
    }

    public synchronized Optional<ProgresoEntrenamiento> findByUsuarioAndFecha(
            String usuario,
            java.time.LocalDate fecha) {

        return findAll().stream()
                .filter(p -> Objects.equals(
                        normalizar(p.getUsuario()),
                        normalizar(usuario)
                ))
                .filter(p -> Objects.equals(p.getFecha(), fecha))
                .findFirst();
    }

    public synchronized ProgresoEntrenamiento save(
            ProgresoEntrenamiento progreso) {

        List<ProgresoEntrenamiento> progresos = findAll();

        if (progreso.getId() == null) {
            long nuevoId = progresos.stream()
                    .map(ProgresoEntrenamiento::getId)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            progreso.setId(nuevoId);
        }

        progresos.removeIf(p ->
                Objects.equals(p.getId(), progreso.getId())
        );

        progresos.add(progreso);
        storage.writeList(FILE, progresos);

        return progreso;
    }

    public synchronized boolean deleteById(Long id) {
        List<ProgresoEntrenamiento> progresos = findAll();

        boolean eliminado = progresos.removeIf(p ->
                Objects.equals(p.getId(), id)
        );

        if (eliminado) {
            storage.writeList(FILE, progresos);
        }

        return eliminado;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
