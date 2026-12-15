package com.sudoku.generation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * ADAPTADO (adaptee): lector del formato del Sudoku Exchange Puzzle Bank
 * (https://github.com/grantm/sudoku-exchange-puzzle-bank, dominio público).
 *
 * Cada línea: hash de 12 caracteres, 81 dígitos (0 = vacío) y la valoración
 * de dificultad de Sukaku Explainer, separados por espacios. Los archivos van
 * dentro del programa (carpeta resources), uno por categoría: easy, medium,
 * hard y diabolical. Esta clase no sabe nada de Puzzle: solo devuelve texto.
 */
public final class SudokuExchangeReader {
    private final String resourceFolder;

    /** @param resourceFolder carpeta en el classpath, por ejemplo "/com/sudoku/puzzles/" */
    public SudokuExchangeReader(String resourceFolder) {
        this.resourceFolder = resourceFolder.endsWith("/") ? resourceFolder : resourceFolder + "/";
    }

    /** ¿Existe el archivo de esta categoría? */
    public boolean hasCategory(String category) {
        return getClass().getResource(path(category)) != null;
    }

    /** Devuelve las cadenas de 81 dígitos de la categoría indicada. */
    public List<String> readPuzzles(String category) {
        InputStream in = getClass().getResourceAsStream(path(category));
        if (in == null) {
            throw new IllegalArgumentException("No hay puzzles para la categoría: " + category);
        }
        List<String> puzzles = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.trim().split("\\s+");
                if (fields.length >= 2 && fields[1].matches("[0-9]{81}")) {
                    puzzles.add(fields[1]);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudieron leer los puzzles de " + category, e);
        }
        return puzzles;
    }

    private String path(String category) {
        return resourceFolder + category + ".txt";
    }
}
