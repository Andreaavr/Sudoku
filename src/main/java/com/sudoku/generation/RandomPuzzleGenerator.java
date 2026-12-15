package com.sudoku.generation;

import com.sudoku.model.Grids;
import com.sudoku.model.Puzzle;
import com.sudoku.model.SudokuBoard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Genera puzzles al vuelo, sin necesidad de datos externos.
 * 1) Crea un tablero completo aleatorio.
 * 2) Va vaciando celdas mientras la solución siga siendo única.
 */
public final class RandomPuzzleGenerator implements PuzzleSource {
    private final SudokuSolver solver;
    private final Random random;

    public RandomPuzzleGenerator(SudokuSolver solver, Random random) {
        this.solver = solver;
        this.random = random;
    }

    @Override
    public Puzzle nextPuzzle(Difficulty difficulty) {
        int n = SudokuBoard.SIZE;
        int[][] solution = new int[n][n];
        solver.fill(solution, random);

        int[][] givens = Grids.copy(solution);
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < n * n; i++) {
            cells.add(i);
        }
        Collections.shuffle(cells, random);

        int removed = 0;
        for (int idx : cells) {
            if (removed >= difficulty.targetEmptyCells()) {
                break;
            }
            int r = idx / n;
            int c = idx % n;
            int backup = givens[r][c];
            givens[r][c] = 0;
            if (solver.countSolutions(Grids.copy(givens), 2) == 1) {
                removed++;
            } else {
                givens[r][c] = backup; // si deja de ser única, se devuelve el número
            }
        }
        return new Puzzle(givens, solution);
    }

    @Override
    public String description() {
        return "Puzzles generados por el programa";
    }
}
