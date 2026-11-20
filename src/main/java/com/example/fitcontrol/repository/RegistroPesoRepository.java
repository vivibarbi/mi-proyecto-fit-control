package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.RegistroPeso;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
public class RegistroPesoRepository {

    private static final String FILE = "registros_peso.json";

    private final JsonFileStorage storage;

    public RegistroPesoRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<RegistroPeso> findAll() {
        return new ArrayList<>(
            storage.readList(FILE, RegistroPeso.class)
        );
    }

    public synchronized Optional<RegistroPeso> findById(Long id) {
        return findAll().stream()
                .filter(r -> id != null && id.equals(r.getId()))
                .findFirst();
    }

    public synchronized RegistroPeso save(RegistroPeso registro) {
        List<RegistroPeso> registros = findAll();

        if (registro.getId() == null) {
            long nextId = registros.stream()
                    .map(RegistroPeso::getId)
                    .filter(id -> id != null)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            registro.setId(nextId);
        }

        registros.removeIf(r ->
                registro.getId().equals(r.getId())
        );

        registros.add(registro);
        storage.writeList(FILE, registros);

        return registro;
    }

    public synchronized List<RegistroPeso> findByUsuarioIdOrderByFechaAsc(
            Long usuarioId) {

        return findAll().stream()
                .filter(r -> usuarioId != null
                        && usuarioId.equals(r.getUsuarioId()))
                .sorted(Comparator.comparing(
                        RegistroPeso::getFecha,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .toList();
    }

    public synchronized Optional<RegistroPeso> findByUsuarioIdAndFecha(
            Long usuarioId, LocalDate fecha) {

        return findAll().stream()
                .filter(r -> usuarioId != null
                        && usuarioId.equals(r.getUsuarioId()))
                .filter(r -> fecha != null && fecha.equals(r.getFecha()))
                .findFirst();
    }

    public synchronized boolean existsByUsuarioIdAndFecha(
            Long usuarioId, LocalDate fecha) {

        return findByUsuarioIdAndFecha(usuarioId, fecha).isPresent();
    }

    public synchronized List<RegistroPeso> findByUsuario_IdOrderByFechaAsc(
            Long usuarioId) {

        return findByUsuarioIdOrderByFechaAsc(usuarioId);
    }

    public synchronized Optional<RegistroPeso> findByUsuario_IdAndFecha(
            Long usuarioId, LocalDate fecha) {

        return findByUsuarioIdAndFecha(usuarioId, fecha);
    }

    public synchronized boolean existsByUsuario_IdAndFecha(
            Long usuarioId, LocalDate fecha) {

        return existsByUsuarioIdAndFecha(usuarioId, fecha);
    }

    public synchronized void deleteById(Long id) {
        List<RegistroPeso> registros = findAll();

        registros.removeIf(r ->
                id != null && id.equals(r.getId())
        );

        storage.writeList(FILE, registros);
    }
}
