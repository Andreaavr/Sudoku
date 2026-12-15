package com.sudoku.generation;

import com.sudoku.model.SudokuBoard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Resolvedor por backtracking. Solo resuelve y cuenta soluciones (SRP).
 *
 * En cada paso elige la casilla vacía con MENOS candidatos (heurística MRV),
 * lo que lo hace rápido incluso con los puzzles más difíciles.
 */
public final class SudokuSolver {
    private static final int N = SudokuBoard.SIZE;
    private static final int B = SudokuBoard.BOX;
    private static final int ALL = 0b1111111110; // bits 1..9

    /** Rellena la matriz con una solución válida; el orden aleatorio genera tableros distintos. */
    public boolean fill(int[][] grid, Random random) {
        int[] cell = bestEmptyCell(grid);
        if (cell == null) {
            return true;
        }
        List<Integer> candidates = new ArrayList<>();
        for (int v = 1; v <= N; v++) {
            if ((cell[2] & (1 << v)) != 0) {
                candidates.add(v);
            }
        }
        Collections.shuffle(candidates, random);
        for (int v : candidates) {
            grid[cell[0]][cell[1]] = v;
            if (fill(grid, random)) {
                return true;
            }
        }
        grid[cell[0]][cell[1]] = 0;
        return false;
    }

    /** Resuelve la matriz en el sitio. Devuelve false si no tiene solución. */
    public boolean solve(int[][] grid) {
        return fill(grid, new Random(0));
    }

    /** Cuenta soluciones hasta "limit" (con 2 basta para saber si es única). */
    public int countSolutions(int[][] grid, int limit) {
        int[] cell = bestEmptyCell(grid);
        if (cell == null) {
            return 1;
        }
        int count = 0;
        for (int v = 1; v <= N && count < limit; v++) {
            if ((cell[2] & (1 << v)) != 0) {
                grid[cell[0]][cell[1]] = v;
                count += countSolutions(grid, limit - count);
            }
        }
        grid[cell[0]][cell[1]] = 0;
        return count;
    }

    /**
     * Casilla vacía con menos candidatos: {fila, columna, máscara de candidatos}.
     * Devuelve null si no quedan vacías. Si alguna no tiene candidatos, la
     * devuelve con máscara 0 para que el backtracking retroceda enseguida.
     */
    private int[] bestEmptyCell(int[][] g) {
        int[] best = null;
        int bestCount = Integer.MAX_VALUE;
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (g[r][c] != 0) {
                    continue;
                }
                int mask = candidates(g, r, c);
                int count = Integer.bitCount(mask);
                if (count < bestCount) {
                    best = new int[]{r, c, mask};
                    bestCount = count;
                    if (count <= 1) {
                        return best;
                    }
                }
            }
        }
        return best;
    }

    private int candidates(int[][] g, int row, int col) {
        int used = 0;
        for (int i = 0; i < N; i++) {
            used |= 1 << g[row][i];
            used |= 1 << g[i][col];
        }
        int br = row - row % B;
        int bc = col - col % B;
        for (int r = br; r < br + B; r++) {
            for (int c = bc; c < bc + B; c++) {
                used |= 1 << g[r][c];
            }
        }
        return ALL & ~used;
    }
}
