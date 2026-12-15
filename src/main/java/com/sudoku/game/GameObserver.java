package com.sudoku.game;

/**
 * OBSERVADOR: la interfaz gráfica se suscribe al juego y se redibuja cuando
 * algo cambia. El modelo no conoce JavaFX (DIP).
 */
@FunctionalInterface
public interface GameObserver {
    void onGameChanged();
}
