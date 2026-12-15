package com.sudoku.generation;

import com.sudoku.model.Grids;
import com.sudoku.model.Puzzle;
import com.sudoku.model.SudokuBoard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * ADAPTADOR: convierte el texto de SudokuExchangeReader en la interfaz
 * PuzzleSource que espera el juego.
 *
 * Cada nivel usa la categoría real del banco (Difficulty.key), así que la
 * dificultad está medida con Sukaku Explainer, no estimada. El banco no
 * incluye soluciones, así que el adaptador las calcula con el resolvedor.
 */
public final class PuzzleBankAdapter implements PuzzleSource {
    private static final int N = SudokuBoard.SIZE;

    private final SudokuExchangeReader reader;
    private final SudokuSolver solver;
    private final Random random;
    private final Map<String, List<String>> cache = new HashMap<>();

    public PuzzleBankAdapter(SudokuExchangeReader reader, SudokuSolver solver, Random random) {
        this.reader = reader;
        this.solver = solver;
        this.random = random;
    }

    @Override
    public Puzzle nextPuzzle(Difficulty difficulty) {
        List<String> puzzles = cache.computeIfAbsent(difficulty.key(), reader::readPuzzles);
        if (puzzles.isEmpty()) {
            throw new IllegalStateException("No hay puzzles de nivel " + difficulty.displayName());
        }
        int[][] givens = parse(puzzles.get(random.nextInt(puzzles.size())));
        int[][] solution = Grids.copy(givens);
        if (!solver.solve(solution)) {
            throw new IllegalStateException("El banco contiene un puzzle sin solución");
        }
        return new Puzzle(givens, solution);
    }

    @Override
    public String description() {
        return "Puzzles reales del Sudoku Exchange Puzzle Bank";
    }

    private static int[][] parse(String digits) {
        int[][] grid = new int[N][N];
        for (int i = 0; i < N * N; i++) {
            grid[i / N][i % N] = digits.charAt(i) - '0';
        }
        return grid;
    }
}
