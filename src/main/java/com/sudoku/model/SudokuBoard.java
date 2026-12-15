package com.sudoku.model;

import com.sudoku.memento.Memento;
import com.sudoku.memento.MementoCodec;
import com.sudoku.memento.Originator;

/**
 * ORIGINATOR del patrón Memento.
 *
 * Guarda los valores de las celdas y qué celdas son pistas fijas. Es el único
 * que sabe crear un memento, restaurarse a partir de él y convertirlo a texto.
 * Las reglas del Sudoku viven en el paquete "rules" (SRP).
 */
public final class SudokuBoard implements ReadableBoard, Originator, MementoCodec {
    public static final int SIZE = 9;
    public static final int BOX = 3;
    private static final int CELLS = SIZE * SIZE;
    private static final String FORMAT_VERSION = "SUDOKU-MEMENTO v1";

    private int[][] values = new int[SIZE][SIZE];
    private boolean[][] fixed = new boolean[SIZE][SIZE];

    /** Carga un puzzle nuevo: las celdas con valor quedan fijas. */
    public void load(Puzzle puzzle) {
        int[][] givens = puzzle.givens();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                values[r][c] = givens[r][c];
                fixed[r][c] = givens[r][c] != EMPTY;
            }
        }
    }

    @Override
    public int get(int row, int col) {
        return values[row][col];
    }

    @Override
    public boolean isFixed(int row, int col) {
        return fixed[row][col];
    }

    /** Escribe un valor (0 = borrar). Las celdas fijas no se pueden cambiar. */
    public void set(Position p, int value) {
        if (value < EMPTY || value > SIZE) {
            throw new IllegalArgumentException("Valor fuera de rango: " + value);
        }
        if (fixed[p.row()][p.col()]) {
            throw new IllegalStateException("La celda " + p + " es una pista fija");
        }
        values[p.row()][p.col()] = value;
    }

    // ---------------------------------------------------------------- Originator

    @Override
    public Memento save() {
        return new Snapshot(Grids.copy(values), Grids.copy(fixed));
    }

    @Override
    public void restore(Memento memento) {
        Snapshot s = asSnapshot(memento);
        this.values = Grids.copy(s.values);
        this.fixed = Grids.copy(s.fixed);
    }

    // ---------------------------------------------------------------- MementoCodec

    /** Formato: versión + 81 dígitos con los valores + 81 marcas (1 = pista fija). */
    @Override
    public String encode(Memento memento) {
        Snapshot s = asSnapshot(memento);
        StringBuilder vals = new StringBuilder(CELLS);
        StringBuilder fix = new StringBuilder(CELLS);
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                vals.append(s.values[r][c]);
                fix.append(s.fixed[r][c] ? '1' : '0');
            }
        }
        return FORMAT_VERSION + "\n" + vals + "\n" + fix + "\n";
    }

    @Override
    public Memento decode(String text) {
        String[] lines = text.strip().split("\\R");
        if (lines.length != 3 || !lines[0].equals(FORMAT_VERSION)
                || !lines[1].matches("[0-9]{" + CELLS + "}") || !lines[2].matches("[01]{" + CELLS + "}")) {
            throw new IllegalArgumentException("El archivo no es una partida de Sudoku válida");
        }
        int[][] vals = new int[SIZE][SIZE];
        boolean[][] fix = new boolean[SIZE][SIZE];
        for (int i = 0; i < CELLS; i++) {
            vals[i / SIZE][i % SIZE] = lines[1].charAt(i) - '0';
            fix[i / SIZE][i % SIZE] = lines[2].charAt(i) == '1';
            if (fix[i / SIZE][i % SIZE] && vals[i / SIZE][i % SIZE] == EMPTY) {
                throw new IllegalArgumentException("Partida corrupta: hay una pista fija vacía");
            }
        }
        return new Snapshot(vals, fix);
    }

    private static Snapshot asSnapshot(Memento memento) {
        if (memento instanceof Snapshot s) {
            return s;
        }
        throw new IllegalArgumentException("Este memento no pertenece a SudokuBoard");
    }

    /**
     * Implementación del memento (interfaz "amplia"). Es privada: solo
     * SudokuBoard puede crearla y leer sus campos. Es inmutable porque nadie
     * más tiene acceso a sus arrays y el tablero los copia al crear y al restaurar.
     */
    private static final class Snapshot implements Memento {
        private final int[][] values;
        private final boolean[][] fixed;

        private Snapshot(int[][] values, boolean[][] fixed) {
            this.values = values;
            this.fixed = fixed;
        }
    }
}
