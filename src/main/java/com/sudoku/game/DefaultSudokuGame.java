package com.sudoku.game;

import com.sudoku.generation.Difficulty;
import com.sudoku.generation.PuzzleSource;
import com.sudoku.memento.History;
import com.sudoku.model.Position;
import com.sudoku.model.ReadableBoard;
import com.sudoku.model.SudokuBoard;
import com.sudoku.persistence.SaveGameRepository;
import com.sudoku.rules.SudokuRules;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementación de la fachada. Coordina el tablero (Originator), el historial
 * (Caretaker), las reglas y la persistencia, y avisa a los observadores.
 * Todas sus dependencias llegan desde el BUILDER.
 */
public final class DefaultSudokuGame implements SudokuGame {
    private final SudokuBoard board;
    private final History history;
    private final PuzzleSource puzzleSource;
    private final SudokuRules rules;
    private final SaveGameRepository repository;
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();

    private DefaultSudokuGame(Builder b) {
        this.board = b.board;
        this.history = new History(board, b.historyLimit);
        this.puzzleSource = b.puzzleSource;
        this.rules = b.rules;
        this.repository = b.repository;
    }

    public static Builder builder() {
        return new Builder();
    }

    // ------------------------------------------------------------ Acciones

    @Override
    public void newGame(Difficulty difficulty) {
        board.load(puzzleSource.nextPuzzle(difficulty));
        history.clear();
        notifyObservers();
    }

    @Override
    public boolean placeNumber(Position p, int value) {
        boolean allowed = !isSolved()
                && !board.isFixed(p.row(), p.col())
                && board.get(p.row(), p.col()) != value;
        if (!allowed) {
            return false;
        }
        history.backup(); // Memento: el Caretaker guarda el estado ANTES del cambio
        board.set(p, value);
        notifyObservers();
        return true;
    }

    @Override
    public void undo() {
        if (history.undo()) {
            notifyObservers();
        }
    }

    @Override
    public void redo() {
        if (history.redo()) {
            notifyObservers();
        }
    }

    @Override
    public void saveTo(Path file) {
        repository.save(board.encode(board.save()), file);
    }

    @Override
    public void loadFrom(Path file) {
        board.restore(board.decode(repository.load(file)));
        history.clear();
        notifyObservers();
    }

    // ------------------------------------------------------------ Consultas

    @Override
    public ReadableBoard board() {
        return board;
    }

    @Override
    public Set<Position> conflicts() {
        return rules.findConflicts(board);
    }

    @Override
    public boolean isSolved() {
        return rules.isSolved(board);
    }

    @Override
    public boolean canUndo() {
        return history.canUndo();
    }

    @Override
    public boolean canRedo() {
        return history.canRedo();
    }

    // ------------------------------------------------------------ Observador

    @Override
    public void addObserver(GameObserver observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    @Override
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        observers.forEach(GameObserver::onGameChanged);
    }

    // ------------------------------------------------------------ Builder

    /** BUILDER: configura el juego paso a paso y valida que no falte nada. */
    public static final class Builder {
        private SudokuBoard board = new SudokuBoard();
        private PuzzleSource puzzleSource;
        private SudokuRules rules;
        private SaveGameRepository repository;
        private int historyLimit = 500;

        private Builder() {
        }

        public Builder board(SudokuBoard board) {
            this.board = board;
            return this;
        }

        public Builder puzzleSource(PuzzleSource source) {
            this.puzzleSource = source;
            return this;
        }

        public Builder rules(SudokuRules rules) {
            this.rules = rules;
            return this;
        }

        public Builder repository(SaveGameRepository repository) {
            this.repository = repository;
            return this;
        }

        public Builder historyLimit(int limit) {
            this.historyLimit = limit;
            return this;
        }

        public SudokuGame build() {
            Objects.requireNonNull(board, "Falta el tablero");
            Objects.requireNonNull(puzzleSource, "Falta el origen de puzzles");
            Objects.requireNonNull(rules, "Faltan las reglas");
            Objects.requireNonNull(repository, "Falta el repositorio de partidas");
            return new DefaultSudokuGame(this);
        }
    }
}
