package com.sudoku.model;

/**
 * Puzzle inmutable: las pistas iniciales (0 = vacío) y su solución.
 * Copia los arrays al entrar y al salir para que nadie lo modifique desde fuera.
 */
public final class Puzzle {
    private final int[][] givens;
    private final int[][] solution;

    public Puzzle(int[][] givens, int[][] solution) {
        this.givens = Grids.copy(givens);
        this.solution = Grids.copy(solution);
    }

    public int[][] givens() {
        return Grids.copy(givens);
    }

    public int[][] solution() {
        return Grids.copy(solution);
    }
}
