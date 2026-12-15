package com.sudoku.ui;

/**
 * Lanzador para ejecutar desde IntelliJ con el botón ▶ normal.
 *
 * Si la clase con el main extiende de Application, Java exige que JavaFX
 * esté en el module-path y muestra "JavaFX runtime components are missing".
 * Esta clase no extiende de Application, así que JavaFX se carga desde el
 * classpath que IntelliJ monta con las dependencias de Maven.
 */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        SudokuApp.main(args);
    }
}
