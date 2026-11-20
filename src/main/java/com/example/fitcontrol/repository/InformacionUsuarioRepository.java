
package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.InformacionUsuario;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InformacionUsuarioRepository {

    private static final String FILE = "informacion_usuarios.json";

    private final JsonFileStorage storage;

    public InformacionUsuarioRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<InformacionUsuario> findAll() {
        return new ArrayList<>(
            storage.readList(FILE, InformacionUsuario.class)
        );
    }

    public synchronized Optional<InformacionUsuario> findById(Long id) {
        return findAll().stream()
                .filter(i -> id != null && id.equals(i.getId()))
                .findFirst();
    }

    public synchronized Optional<InformacionUsuario> findByUsuarioId(
            Long usuarioId) {

        return findAll().stream()
                .filter(i -> usuarioId != null
                        && usuarioId.equals(i.getUsuarioId()))
                .findFirst();
    }

    public synchronized InformacionUsuario save(
            InformacionUsuario informacion) {

        List<InformacionUsuario> lista = findAll();

        Optional<InformacionUsuario> existente =
                findByUsuarioId(informacion.getUsuarioId());

        if (informacion.getId() == null && existente.isPresent()) {
            informacion.setId(existente.get().getId());
        }

        if (informacion.getId() == null) {
            long nextId = lista.stream()
                    .map(InformacionUsuario::getId)
                    .filter(id -> id != null)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            informacion.setId(nextId);
        }

        lista.removeIf(i ->
                informacion.getId().equals(i.getId())
                || (informacion.getUsuarioId() != null
                    && informacion.getUsuarioId().equals(i.getUsuarioId()))
        );

        lista.add(informacion);

        storage.writeList(FILE, lista);

        return informacion;
    }

    public synchronized void deleteById(Long id) {
        List<InformacionUsuario> lista = findAll();

        lista.removeIf(i ->
                id != null && id.equals(i.getId())
        );

        storage.writeList(FILE, lista);
    }
}
