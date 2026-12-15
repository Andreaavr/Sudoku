package com.sudoku.generation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * FACTORY: centraliza cómo se crea cada origen de puzzles, para que el resto
 * del programa no use "new" con clases concretas.
 */
public final class PuzzleSourceFactory {
    private static final String BANK_FOLDER = "/com/sudoku/puzzles/";

    private PuzzleSourceFactory() {
    }

    /** Puzzles reales incluidos en el programa (Sudoku Exchange Puzzle Bank). */
    public static PuzzleSource puzzleBank() {
        return new PuzzleBankAdapter(new SudokuExchangeReader(BANK_FOLDER), new SudokuSolver(), new Random());
    }

    /** Puzzles de un CSV de Kaggle descargado por el usuario. */
    public static PuzzleSource fromKaggleCsv(Path csv) {
        return new KaggleCsvPuzzleAdapter(new KaggleCsvReader(csv), new Random());
    }

    /** Puzzles generados por el programa (no necesitan datos). */
    public static PuzzleSource random() {
        return new RandomPuzzleGenerator(new SudokuSolver(), new Random());
    }

    /**
     * Origen por defecto: un CSV de Kaggle si el usuario lo ha puesto en esa ruta;
     * si no, el banco de puzzles reales; y, si faltara, el generador.
     */
    public static PuzzleSource defaultSource(Path optionalKaggleCsv) {
        if (Files.isRegularFile(optionalKaggleCsv)) {
            return fromKaggleCsv(optionalKaggleCsv);
        }
        if (new SudokuExchangeReader(BANK_FOLDER).hasCategory(Difficulties.EASY.key())) {
            return puzzleBank();
        }
        return random();
    }
}
