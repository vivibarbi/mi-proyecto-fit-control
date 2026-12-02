package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.Entrenamiento;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class EntrenamientoRepository {

    private static final String FILE = "entrenamiento.json";

    private final JsonFileStorage storage;

    public EntrenamientoRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<Entrenamiento> findAll() {
        return storage.readList(FILE, Entrenamiento.class);
    }

    public synchronized Optional<Entrenamiento> findById(Long id) {
        return findAll().stream()
                .filter(e -> Objects.equals(e.getId(), id))
                .findFirst();
    }

    public synchronized List<Entrenamiento> findByUsuarioOrderByFechaDesc(
            String usuario) {

        return findAll().stream()
                .filter(e -> Objects.equals(
                        normalizar(e.getUsuario()),
                        normalizar(usuario)
                ))
                .sorted(
                        Comparator.comparing(
                                Entrenamiento::getFecha,
                                Comparator.nullsLast(Comparator.reverseOrder())
                        )
                )
                .toList();
    }

    public synchronized List<Entrenamiento> findByUsuarioAndFecha(
            String usuario,
            java.time.LocalDate fecha) {

        return findAll().stream()
                .filter(e -> Objects.equals(
                        normalizar(e.getUsuario()),
                        normalizar(usuario)
                ))
                .filter(e -> Objects.equals(e.getFecha(), fecha))
                .toList();
    }

    public synchronized Entrenamiento save(Entrenamiento entrenamiento) {
        List<Entrenamiento> entrenamientos = findAll();

        if (entrenamiento.getId() == null) {
            long nuevoId = entrenamientos.stream()
                    .map(Entrenamiento::getId)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            entrenamiento.setId(nuevoId);
        }

        entrenamientos.removeIf(e ->
                Objects.equals(e.getId(), entrenamiento.getId())
        );

        entrenamientos.add(entrenamiento);
        storage.writeList(FILE, entrenamientos);

        return entrenamiento;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
