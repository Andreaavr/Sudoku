package com.sudoku.generation;

import java.util.List;

/**
 * Niveles disponibles. Las claves coinciden con las categorías del
 * Sudoku Exchange Puzzle Bank (clasificadas con Sukaku Explainer).
 */
public final class Difficulties {
    private Difficulties() {
    }

    public static final Difficulty EASY = new Difficulty("Fácil", "easy", "Solo técnicas básicas", 45);
    public static final Difficulty MEDIUM = new Difficulty("Media", "medium", "Requiere algo más de lógica", 50);
    public static final Difficulty HARD = new Difficulty("Difícil", "hard", "Para jugadores con experiencia", 54);
    public static final Difficulty EXPERT = new Difficulty("Experto", "diabolical", "Los más difíciles del banco", 56);

    public static List<Difficulty> all() {
        return List.of(EASY, MEDIUM, HARD, EXPERT);
    }
}
