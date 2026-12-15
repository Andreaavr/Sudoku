package com.sudoku;

import com.sudoku.game.DefaultSudokuGame;
import com.sudoku.game.SudokuGame;
import com.sudoku.generation.Difficulties;
import com.sudoku.generation.PuzzleSource;
import com.sudoku.generation.RandomPuzzleGenerator;
import com.sudoku.generation.SudokuSolver;
import com.sudoku.model.Grids;
import com.sudoku.model.Position;
import com.sudoku.model.Puzzle;
import com.sudoku.model.ReadableBoard;
import com.sudoku.persistence.FileSaveGameRepository;
import com.sudoku.rules.ClassicSudokuRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SudokuGameTest {

    /** Puzzle con una sola celda vacía, para probar el final de partida. */
    private static PuzzleSource almostSolved(int[][] solution) {
        return difficulty -> {
            int[][] givens = Grids.copy(solution);
            givens[0][0] = 0;
            return new Puzzle(givens, solution);
        };
    }

    private static int[][] solvedGrid() {
        int[][] g = new int[9][9];
        new SudokuSolver().fill(g, new Random(42));
        return g;
    }

    private static SudokuGame gameWith(PuzzleSource source) {
        return DefaultSudokuGame.builder()
                .puzzleSource(source)
                .rules(new ClassicSudokuRules())
                .repository(new FileSaveGameRepository())
                .build();
    }

    @Test
    void generatedPuzzleHasUniqueSolution() {
        Puzzle p = new RandomPuzzleGenerator(new SudokuSolver(), new Random(1))
                .nextPuzzle(Difficulties.MEDIUM);
        assertEquals(1, new SudokuSolver().countSolutions(p.givens(), 2));
    }

    @Test
    void solvedBoardBlocksInputUntilUndo() {
        int[][] solution = solvedGrid();
        SudokuGame game = gameWith(almostSolved(solution));
        game.newGame(Difficulties.EASY);
        assertFalse(game.isSolved());

        assertTrue(game.placeNumber(new Position(0, 0), solution[0][0]));
        assertTrue(game.isSolved());
        assertFalse(game.placeNumber(new Position(0, 0), ReadableBoard.EMPTY));

        game.undo();
        assertFalse(game.isSolved());
        assertEquals(0, game.board().get(0, 0));
    }

    @Test
    void fixedCellsCannotChange() {
        SudokuGame game = gameWith(almostSolved(solvedGrid()));
        game.newGame(Difficulties.EASY);
        assertFalse(game.placeNumber(new Position(8, 8), 1));
        assertFalse(game.canUndo());
    }

    @Test
    void conflictsAreDetected() {
        int[][] solution = solvedGrid();
        SudokuGame game = gameWith(almostSolved(solution));
        game.newGame(Difficulties.EASY);
        game.placeNumber(new Position(0, 0), solution[0][1]); // repite el de su vecina de fila
        assertTrue(game.conflicts().contains(new Position(0, 0)));
    }

    @Test
    void observersAreNotified() {
        SudokuGame game = gameWith(almostSolved(solvedGrid()));
        int[] calls = {0};
        game.addObserver(() -> calls[0]++);
        game.newGame(Difficulties.EASY);
        game.placeNumber(new Position(0, 0), 1);
        game.undo();
        assertEquals(3, calls[0]);
    }

    @Test
    void saveAndLoadRoundTrip(@TempDir Path dir) throws Exception {
        int[][] solution = solvedGrid();
        SudokuGame game = gameWith(almostSolved(solution));
        game.newGame(Difficulties.EASY);
        Path file = dir.resolve("partida.sudoku");
        game.saveTo(file);
        assertTrue(Files.readString(file).startsWith("SUDOKU-MEMENTO v1"));

        game.placeNumber(new Position(0, 0), solution[0][0]);
        game.loadFrom(file);

        assertEquals(0, game.board().get(0, 0));
        assertTrue(game.board().isFixed(0, 1));
        assertFalse(game.canUndo());
    }

    @Test
    void loadingCorruptFileFails(@TempDir Path dir) throws Exception {
        SudokuGame game = gameWith(almostSolved(solvedGrid()));
        Path file = dir.resolve("mala.sudoku");
        Files.writeString(file, "esto no es una partida");
        assertThrows(IllegalArgumentException.class, () -> game.loadFrom(file));
    }
}
