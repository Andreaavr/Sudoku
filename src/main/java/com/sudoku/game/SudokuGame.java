package com.sudoku.game;

import com.sudoku.generation.Difficulty;
import com.sudoku.model.Position;
import com.sudoku.model.ReadableBoard;

import java.nio.file.Path;
import java.util.Set;

/**
 * FACHADA del juego: todo lo que la interfaz gráfica puede hacer.
 * La interfaz depende de esta abstracción, no de la implementación (DIP).
 */
public interface SudokuGame {

    // Acciones
    void newGame(Difficulty difficulty);

    /** Escribe un valor (0 = borrar). Devuelve false si la jugada no está permitida. */
    boolean placeNumber(Position position, int value);

    void undo();

    void redo();

    void saveTo(Path file);

    void loadFrom(Path file);

    // Consultas
    ReadableBoard board();

    Set<Position> conflicts();

    boolean isSolved();

    boolean canUndo();

    boolean canRedo();

    // Observador
    void addObserver(GameObserver observer);

    void removeObserver(GameObserver observer);
}
