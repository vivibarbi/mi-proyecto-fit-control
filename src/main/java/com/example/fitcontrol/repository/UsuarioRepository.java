package com.example.fitcontrol.repository;

import com.example.fitcontrol.model.Usuario;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepository {

    private static final String FILE = "usuarios.json";

    private final JsonFileStorage storage;

    public UsuarioRepository(JsonFileStorage storage) {
        this.storage = storage;
    }

    public synchronized List<Usuario> findAll() {
        return new ArrayList<>(
            storage.readList(FILE, Usuario.class)
        );
    }

    public synchronized Optional<Usuario> findById(Long id) {
        return findAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    public synchronized Optional<Usuario> findByEmail(String email) {
        return findAll().stream()
                .filter(u -> email.equalsIgnoreCase(u.getEmail()))
                .findFirst();
    }

    public synchronized boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    public synchronized Usuario save(Usuario usuario) {
        List<Usuario> usuarios = findAll();

        if (usuario.getId() == null) {
            long nextId = usuarios.stream()
                    .map(Usuario::getId)
                    .filter(id -> id != null)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1;

            usuario.setId(nextId);
        }

        usuarios.removeIf(u ->
                usuario.getId().equals(u.getId())
        );

        usuarios.add(usuario);
        storage.writeList(FILE, usuarios);

        return usuario;
    }

    public synchronized void deleteById(Long id) {
        List<Usuario> usuarios = findAll();

        usuarios.removeIf(u ->
                id != null && id.equals(u.getId())
        );

        storage.writeList(FILE, usuarios);
    }
}
