package com.sudoku.ui;

import com.sudoku.game.GameObserver;
import com.sudoku.game.SudokuGame;
import com.sudoku.generation.Difficulty;
import com.sudoku.model.ReadableBoard;
import com.sudoku.model.SudokuBoard;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Pantalla de juego: monta los componentes y refleja el estado del juego.
 * El tiempo lo lleva GameTimer y la navegación la decide quien la crea.
 */
public final class GameView extends BorderPane implements GameObserver {
    private final SudokuGame game;
    private final Supplier<Window> owner;
    private final BoardGrid board;
    private final NumberPad pad;
    private final GameTimer timer = new GameTimer();
    private final Label levelBadge = new Label();
    private final Label status = new Label();
    private final Label solvedText = new Label();
    private final HBox solvedBanner;

    private Difficulty lastDifficulty;
    private boolean active;

    public GameView(SudokuGame game, Runnable onMenu, Supplier<Window> owner) {
        this.game = game;
        this.owner = owner;
        getStyleClass().add("game-view");

        board = new BoardGrid(game);
        pad = new NumberPad(board::enterValue);
        levelBadge.getStyleClass().add("level-badge");
        status.getStyleClass().add("status");

        Label timerLabel = new Label();
        timerLabel.getStyleClass().add("timer");
        timerLabel.textProperty().bind(timer.textProperty());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox infoRow = new HBox(levelBadge, spacer, timerLabel);
        infoRow.getStyleClass().add("info-row");
        infoRow.maxWidthProperty().bind(board.widthProperty());

        solvedBanner = buildSolvedBanner(onMenu);

        VBox content = new VBox(infoRow, board, pad, status, solvedBanner);
        content.getStyleClass().add("game-content");

        setTop(new ControlBar(game, onMenu, owner));
        setCenter(content);
        game.addObserver(this);
    }

    /** Empieza una partida nueva del nivel elegido. */
    public void startNew(Difficulty difficulty) {
        lastDifficulty = difficulty;
        levelBadge.setText(difficulty.displayName());
        game.newGame(difficulty);
        begin();
    }

    /** Carga una partida guardada. Devuelve false si no se pudo leer. */
    public boolean startLoaded(Path file) {
        try {
            game.loadFrom(file);
        } catch (RuntimeException ex) {
            FileDialogs.showError(owner.get(), ex.getMessage());
            return false;
        }
        lastDifficulty = null;
        levelBadge.setText("Partida guardada");
        begin();
        return true;
    }

    /** Se llama al salir al menú: detiene el cronómetro. */
    public void leave() {
        active = false;
        timer.pause();
    }

    private void begin() {
        active = true;
        timer.reset();
        onGameChanged();
        Platform.runLater(board::focusFirstEmpty); // cuando la pantalla ya está visible
    }

    @Override
    public void onGameChanged() {
        ReadableBoard b = game.board();
        int[] counts = new int[SudokuBoard.SIZE + 1];
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                counts[b.get(r, c)]++;
            }
        }
        pad.update(counts);

        boolean solved = game.isSolved();
        if (solved) {
            timer.pause();
            solvedText.setText("¡Resuelto en " + timer.text() + "!");
        } else if (active) {
            timer.run();
        }
        solvedBanner.setVisible(solved);
        solvedBanner.setManaged(solved);
        status.setVisible(!solved);
        status.setManaged(!solved);
        status.setText(game.conflicts().isEmpty()
                ? "Quedan " + counts[ReadableBoard.EMPTY] + " casillas por rellenar"
                : "Hay números repetidos (marcados en rojo)");
    }

    private HBox buildSolvedBanner(Runnable onMenu) {
        solvedText.getStyleClass().add("solved-text");
        Button again = new Button("Jugar otra");
        again.getStyleClass().add("primary-button");
        again.setOnAction(e -> {
            if (lastDifficulty != null) startNew(lastDifficulty);
            else onMenu.run(); // partida cargada: no sabemos su nivel, se elige en el menú
        });
        Button menu = new Button("Menú");
        menu.getStyleClass().add("tool-button");
        menu.setOnAction(e -> onMenu.run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox banner = new HBox(solvedText, spacer, menu, again);
        banner.getStyleClass().add("solved-banner");
        banner.maxWidthProperty().bind(board.widthProperty());
        banner.setVisible(false);
        banner.setManaged(false);
        return banner;
    }
}
