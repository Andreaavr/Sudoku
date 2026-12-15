package com.sudoku.model;

/** Coordenada inmutable de una celda (fila y columna de 0 a 8). */
public record Position(int row, int col) {
    public Position {
        if (row < 0 || row >= SudokuBoard.SIZE || col < 0 || col >= SudokuBoard.SIZE) {
            throw new IllegalArgumentException("Posición fuera del tablero: " + row + "," + col);
        }
    }
}
