package com.sudoku.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Guarda la partida en un archivo de texto (.sudoku). */
public final class FileSaveGameRepository implements SaveGameRepository {

    @Override
    public void save(String data, Path file) {
        try {
            Files.writeString(file, data, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la partida", e);
        }
    }

    @Override
    public String load(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer la partida", e);
        }
    }
}
