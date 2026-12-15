package com.sudoku.generation;

import com.sudoku.model.Puzzle;

/**
 * Origen de los puzzles (DIP): el juego depende de esta abstracción,
 * no de si los puzzles vienen de un banco real, de un CSV o de un generador.
 */
public interface PuzzleSource {

    Puzzle nextPuzzle(Difficulty difficulty);

    /** Texto breve para mostrar al usuario de dónde salen los puzzles. */
    default String description() {
        return "Puzzles de origen personalizado";
    }
}
