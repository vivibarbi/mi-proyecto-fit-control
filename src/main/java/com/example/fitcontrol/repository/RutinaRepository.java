package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.Rutina;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class RutinaRepository {

    private static final String FILE = "rutinas.json";

    private final JsonFileStorage storage;

    public RutinaRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<Rutina> findAll() {
        return storage.readList(FILE, Rutina.class);
    }

    public synchronized Optional<Rutina> findById(Long id) {
        return findAll().stream()
                .filter(r -> Objects.equals(r.getId(), id))
                .findFirst();
    }

    public synchronized List<Rutina> findByPropietario(String email) {
        return findAll().stream()
                .filter(r -> Objects.equals(
                        normalizar(r.getPropietario()),
                        normalizar(email)
                ))
                .toList();
    }

    public synchronized List<Rutina> findActivasByPropietario(String email) {
        return findByPropietario(email).stream()
                .filter(Rutina::isActivo)
                .toList();
    }

    public synchronized Rutina save(Rutina rutina) {
        List<Rutina> rutinas = findAll();

        if (rutina.getId() == null) {
            long nuevoId = rutinas.stream()
                    .map(Rutina::getId)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            rutina.setId(nuevoId);
        }

        rutinas.removeIf(r ->
                Objects.equals(r.getId(), rutina.getId())
        );

        rutinas.add(rutina);
        storage.writeList(FILE, rutinas);

        return rutina;
    }

    public synchronized boolean deleteById(Long id) {
        List<Rutina> rutinas = findAll();

        boolean eliminado = rutinas.removeIf(r ->
                Objects.equals(r.getId(), id)
        );

        if (eliminado) {
            storage.writeList(FILE, rutinas);
        }

        return eliminado;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
