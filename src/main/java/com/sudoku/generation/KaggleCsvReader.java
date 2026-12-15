package com.sudoku.generation;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ADAPTADO (adaptee): lector de los CSV públicos de Sudoku de Kaggle.
 *
 * Busca las columnas por el nombre de la cabecera, así que admite varios datasets:
 *  - "1 Million Sudoku Games" (bryanpark):          quizzes,solutions
 *  - "3 million Sudoku puzzles with ratings":       id,puzzle,solution,clues,difficulty
 * Cada puzzle son 81 caracteres (0 o '.' = vacío). Esta clase no sabe nada de
 * Puzzle ni de dificultades; solo devuelve pares de cadenas.
 */
public final class KaggleCsvReader {
    private static final List<String> PUZZLE_HEADERS = List.of("quizzes", "quiz", "puzzle", "puzzles");
    private static final List<String> SOLUTION_HEADERS = List.of("solutions", "solution");

    private final Path file;

    public KaggleCsvReader(Path file) {
        this.file = file;
    }

    /** Devuelve cada fila como {puzzle, solución}. */
    public List<String[]> readRows() {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + file, e);
        }
        if (lines.isEmpty()) {
            return List.of();
        }

        String[] header = lines.get(0).trim().toLowerCase(Locale.ROOT).split(",");
        int puzzleCol = indexOf(header, PUZZLE_HEADERS, 0);
        int solutionCol = indexOf(header, SOLUTION_HEADERS, 1);

        List<String[]> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).trim().split(",");
            if (parts.length <= Math.max(puzzleCol, solutionCol)) {
                continue;
            }
            String puzzle = parts[puzzleCol].trim();
            String solution = parts[solutionCol].trim();
            if (puzzle.length() == 81 && solution.length() == 81) {
                rows.add(new String[]{puzzle, solution});
            }
        }
        return rows;
    }

    private static int indexOf(String[] header, List<String> names, int fallback) {
        for (int i = 0; i < header.length; i++) {
            if (names.contains(header[i].trim())) {
                return i;
            }
        }
        return fallback;
    }
}
