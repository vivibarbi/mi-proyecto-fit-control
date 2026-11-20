package com.example.fitcontrol.service;

import com.example.fitcontrol.model.Usuario;
import com.example.fitcontrol.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrarUsuario(
            String nombre,
            String email,
            String password) {

        // Validar datos
        if (nombre == null || nombre.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Datos inválidos. La contraseña debe tener al menos 8 caracteres."
            );
        }

        // Normalizar datos
        nombre = nombre.trim();
        email = email.trim().toLowerCase();

        // Comprobar si el correo ya existe
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                "Este correo ya está registrado."
            );
        }

        // Crear usuario
        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setEmail(email);

        // Guardar la contraseña cifrada (hash BCrypt)
        usuario.setPassword(
            passwordEncoder.encode(password)
        );

        usuario.setProveedor("LOCAL");

        // Guardar en el archivo JSON
        return usuarioRepository.save(usuario);
    }
}
