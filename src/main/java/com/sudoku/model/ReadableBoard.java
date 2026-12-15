package com.sudoku.model;

/**
 * Vista de solo lectura del tablero (ISP).
 * Las reglas y la interfaz gráfica solo necesitan leer, no modificar.
 */
public interface ReadableBoard {
    int EMPTY = 0;

    int get(int row, int col);

    boolean isFixed(int row, int col);

    default boolean isEmpty(int row, int col) {
        return get(row, col) == EMPTY;
    }
}
