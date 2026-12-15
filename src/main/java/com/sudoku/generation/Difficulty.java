package com.sudoku.generation;

/**
 * Nivel de dificultad. Es un dato, no un comportamiento, así que basta con un record.
 *
 * @param displayName      nombre que se muestra al usuario
 * @param key              identificador del nivel (coincide con la categoría del banco de puzzles)
 * @param description      explicación breve para el usuario
 * @param targetEmptyCells celdas vacías aproximadas (lo usan el generador y el CSV de Kaggle)
 */
public record Difficulty(String displayName, String key, String description, int targetEmptyCells) {
    public Difficulty {
        if (targetEmptyCells < 0 || targetEmptyCells > 81) {
            throw new IllegalArgumentException("Celdas vacías fuera de rango: " + targetEmptyCells);
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
