package com.sudoku.ui;

import com.sudoku.generation.Difficulty;
import javafx.scene.Scene;
import javafx.stage.Window;

/**
 * Navegación entre la pantalla de inicio y la de juego (SRP: SudokuApp solo
 * monta las piezas; esta clase decide qué pantalla se ve).
 */
final class Navigator {
    private final Scene scene;
    private final Window owner;
    private StartView startView;
    private GameView gameView;

    Navigator(Scene scene, Window owner) {
        this.scene = scene;
        this.owner = owner;
    }

    void register(StartView startView, GameView gameView) {
        this.startView = startView;
        this.gameView = gameView;
    }

    void showStart() {
        gameView.leave();
        scene.setRoot(startView);
    }

    void play(Difficulty difficulty) {
        scene.setRoot(gameView);
        gameView.startNew(difficulty);
    }

    void loadSaved() {
        FileDialogs.chooseOpen(owner).ifPresent(path -> {
            if (gameView.startLoaded(path)) {
                scene.setRoot(gameView);
            }
        });
    }

    boolean isInGame() {
        return scene.getRoot() == gameView;
    }
}
