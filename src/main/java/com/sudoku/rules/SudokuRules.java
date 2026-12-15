package com.sudoku.rules;

import com.sudoku.model.Position;
import com.sudoku.model.ReadableBoard;

import java.util.Set;

/**
 * ESTRATEGIA de reglas (OCP + DIP).
 * Para añadir una variante (por ejemplo, Sudoku con diagonales) se crea otra
 * implementación sin tocar el juego.
 */
public interface SudokuRules {

    /** Celdas que incumplen alguna regla (para resaltarlas en rojo). */
    Set<Position> findConflicts(ReadableBoard board);

    /** El tablero está completo y sin conflictos. */
    boolean isSolved(ReadableBoard board);
}
