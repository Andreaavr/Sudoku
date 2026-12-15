package com.sudoku.ui;

import com.sudoku.game.GameObserver;
import com.sudoku.game.SudokuGame;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.util.function.Supplier;

/** Barra superior de la pantalla de juego: menú, deshacer, rehacer y guardar. */
public final class ControlBar extends HBox implements GameObserver {
    private final SudokuGame game;
    private final Button undo = new Button("↶  Deshacer");
    private final Button redo = new Button("↷  Rehacer");

    public ControlBar(SudokuGame game, Runnable onMenu, Supplier<Window> owner) {
        this.game = game;
        getStyleClass().add("toolbar");

        Button menu = new Button("←  Menú");
        Button save = new Button("Guardar");
        for (Button b : new Button[]{menu, undo, redo, save}) {
            b.getStyleClass().add("tool-button");
            b.setFocusTraversable(false);
        }

        menu.setOnAction(e -> onMenu.run());
        undo.setOnAction(e -> game.undo());
        redo.setOnAction(e -> game.redo());
        save.setOnAction(e -> FileDialogs.chooseSave(owner.get()).ifPresent(path -> {
            try {
                game.saveTo(path);
            } catch (RuntimeException ex) {
                FileDialogs.showError(owner.get(), ex.getMessage());
            }
        }));

        undo.setTooltip(new Tooltip("Ctrl+Z"));
        redo.setTooltip(new Tooltip("Ctrl+Y"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        getChildren().addAll(menu, spacer, undo, redo, save);

        game.addObserver(this);
        onGameChanged();
    }

    @Override
    public void onGameChanged() {
        undo.setDisable(!game.canUndo());
        redo.setDisable(!game.canRedo());
    }
}
