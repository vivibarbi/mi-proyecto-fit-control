package com.example.fitcontrol.repository;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Component
public class JsonFileStorage {

    private final ObjectMapper objectMapper;
    private final Path dataDirectory;

    public JsonFileStorage(
            ObjectMapper objectMapper,
            @Value("${fitcontrol.data-dir:./data}") String directory) {

        this.objectMapper = objectMapper;
        this.dataDirectory = Path.of(directory)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException e) {
            throw new IllegalStateException(
                "No se pudo crear la carpeta de datos JSON", e
            );
        }
    }

    // Leer una lista de objetos desde un archivo JSON    
    public synchronized <T> List<T> readList(String fileName, Class<T> type) {
        Path file = resolveFile(fileName);

        try {
            if (!Files.exists(file) || Files.size(file) == 0) {
                Files.writeString(file, "[]");
            }

            String contenido = Files.readString(file);

            if (contenido.isBlank()) {
                Files.writeString(file, "[]");
                contenido = "[]";
            }

            JavaType listType = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, type);

            List<T> result = objectMapper.readValue(contenido, listType);

            return result != null ? result : new ArrayList<>();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error al leer el archivo: " + fileName, e);
        }
    }

    // Guardar una lista completa en un archivo JSON
    public synchronized <T> void writeList(
            String fileName,
            List<T> data) {

        Path file = resolveFile(fileName);
        Path temporaryFile = null;

        try {
            temporaryFile = Files.createTempFile(
                    dataDirectory, "fitcontrol-", ".tmp"
            );

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(temporaryFile.toFile(), data);

            try {
                Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                "Error al guardar el archivo: " + fileName, e
            );
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // No interrumpir la operación principal
                }
            }
        }
    }

    // Evitar nombres de archivo o rutas no permitidos
    private Path resolveFile(String fileName) {

        if (fileName == null ||
                !fileName.matches("[a-zA-Z0-9_-]+\\.json")) {
            throw new IllegalArgumentException(
                "Nombre de archivo JSON no válido"
            );
        }

        return dataDirectory.resolve(fileName);
    }
}
