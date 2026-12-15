package com.sudoku.generation;

import com.sudoku.model.Puzzle;
import com.sudoku.model.SudokuBoard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * ADAPTADOR: convierte las filas de texto de KaggleCsvReader en la interfaz
 * PuzzleSource que espera el juego.
 *
 * Los datasets no indican dificultad, así que el adaptador la aproxima: si el
 * puzzle tiene más huecos de los que pide la dificultad, rellena algunos con
 * la solución (añadir pistas nunca rompe la unicidad).
 */
public final class KaggleCsvPuzzleAdapter implements PuzzleSource {
    private static final int N = SudokuBoard.SIZE;

    private final List<String[]> rows;
    private final Random random;

    public KaggleCsvPuzzleAdapter(KaggleCsvReader reader, Random random) {
        this.rows = reader.readRows();
        this.random = random;
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("El CSV no contiene puzzles válidos");
        }
    }

    @Override
    public Puzzle nextPuzzle(Difficulty difficulty) {
        String[] row = rows.get(random.nextInt(rows.size()));
        int[][] givens = parse(row[0]);
        int[][] solution = parse(row[1]);
        addHintsUntil(givens, solution, difficulty.targetEmptyCells());
        return new Puzzle(givens, solution);
    }

    @Override
    public String description() {
        return "Puzzles reales de un dataset de Kaggle";
    }

    private void addHintsUntil(int[][] givens, int[][] solution, int targetEmpty) {
        List<int[]> empty = new ArrayList<>();
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (givens[r][c] == 0) {
                    empty.add(new int[]{r, c});
                }
            }
        }
        Collections.shuffle(empty, random);
        for (int i = 0; i < empty.size() - targetEmpty; i++) {
            int[] cell = empty.get(i);
            givens[cell[0]][cell[1]] = solution[cell[0]][cell[1]];
        }
    }

    private int[][] parse(String digits) {
        int[][] grid = new int[N][N];
        for (int i = 0; i < N * N; i++) {
            char ch = digits.charAt(i);
            grid[i / N][i % N] = (ch == '.') ? 0 : Character.digit(ch, 10);
        }
        return grid;
    }
}
