package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.EjercicioCatalogo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class EjercicioRepository {

    private static final String FILE = "ejercicios.json";

    private final JsonFileStorage storage;

    public EjercicioRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<EjercicioCatalogo> findAll() {
        return storage.readList(FILE, EjercicioCatalogo.class);
    }

    public synchronized Optional<EjercicioCatalogo> findById(Long id) {
        return findAll().stream()
                .filter(e -> Objects.equals(e.getId(), id))
                .findFirst();
    }

    public synchronized List<EjercicioCatalogo> findActivosVisiblesPara(String email) {
        return findAll().stream()
                .filter(EjercicioCatalogo::isActivo)
                .filter(e ->
                        !e.isEsPersonalizado()
                        || Objects.equals(
                                normalizar(e.getPropietario()),
                                normalizar(email)
                        )
                )
                .toList();
    }

    public synchronized List<EjercicioCatalogo> findByPropietario(String email) {
        return findAll().stream()
                .filter(e -> e.isEsPersonalizado())
                .filter(e -> Objects.equals(
                        normalizar(e.getPropietario()),
                        normalizar(email)
                ))
                .toList();
    }

    public synchronized EjercicioCatalogo save(EjercicioCatalogo ejercicio) {
        List<EjercicioCatalogo> ejercicios = findAll();

        if (ejercicio.getId() == null) {
            long nuevoId = ejercicios.stream()
                    .map(EjercicioCatalogo::getId)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            ejercicio.setId(nuevoId);
        }

        ejercicios.removeIf(e ->
                Objects.equals(e.getId(), ejercicio.getId())
        );

        ejercicios.add(ejercicio);
        storage.writeList(FILE, ejercicios);

        return ejercicio;
    }

    public synchronized boolean deleteById(Long id) {
        List<EjercicioCatalogo> ejercicios = findAll();

        boolean eliminado = ejercicios.removeIf(e ->
                Objects.equals(e.getId(), id)
        );

        if (eliminado) {
            storage.writeList(FILE, ejercicios);
        }

        return eliminado;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}
