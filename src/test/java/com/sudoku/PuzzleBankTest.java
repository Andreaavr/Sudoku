package com.sudoku;

import com.sudoku.generation.Difficulties;
import com.sudoku.generation.Difficulty;
import com.sudoku.generation.PuzzleBankAdapter;
import com.sudoku.generation.PuzzleSource;
import com.sudoku.generation.PuzzleSourceFactory;
import com.sudoku.generation.SudokuExchangeReader;
import com.sudoku.generation.SudokuSolver;
import com.sudoku.model.Puzzle;
import com.sudoku.model.SudokuBoard;
import com.sudoku.rules.ClassicSudokuRules;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de los puzzles reales del Sudoku Exchange Puzzle Bank. */
class PuzzleBankTest {
    private static final String FOLDER = "/com/sudoku/puzzles/";

    @Test
    void everyLevelHasRealPuzzles() {
        SudokuExchangeReader reader = new SudokuExchangeReader(FOLDER);
        for (Difficulty d : Difficulties.all()) {
            List<String> puzzles = reader.readPuzzles(d.key());
            assertEquals(1000, puzzles.size());
        }
    }

    @Test
    void sampledPuzzlesHaveUniqueValidSolution() {
        SudokuExchangeReader reader = new SudokuExchangeReader(FOLDER);
        SudokuSolver solver = new SudokuSolver();
        for (Difficulty d : Difficulties.all()) {
            for (String digits : reader.readPuzzles(d.key()).subList(0, 50)) {
                int[][] grid = new int[9][9];
                for (int i = 0; i < 81; i++) grid[i / 9][i % 9] = digits.charAt(i) - '0';
                assertEquals(1, solver.countSolutions(grid, 2));
            }
        }
    }

    @Test
    void adapterReturnsPuzzleWithMatchingSolution() {
        PuzzleSource source = new PuzzleBankAdapter(new SudokuExchangeReader(FOLDER), new SudokuSolver(), new Random(3));
        for (Difficulty d : Difficulties.all()) {
            Puzzle p = source.nextPuzzle(d);
            int[][] givens = p.givens();
            int[][] solution = p.solution();

            SudokuBoard solved = new SudokuBoard();
            solved.load(new Puzzle(solution, solution));
            assertTrue(new ClassicSudokuRules().isSolved(solved));

            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    if (givens[r][c] != 0) assertEquals(givens[r][c], solution[r][c]);
                }
            }
        }
    }

    @Test
    void defaultSourceUsesRealBankWhenNoCsv() {
        PuzzleSource source = PuzzleSourceFactory.defaultSource(Path.of("no-existe.csv"));
        assertTrue(source instanceof PuzzleBankAdapter);
    }
}
