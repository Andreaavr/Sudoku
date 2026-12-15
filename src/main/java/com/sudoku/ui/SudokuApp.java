package com.sudoku.ui;

import com.sudoku.game.DefaultSudokuGame;
import com.sudoku.game.SudokuGame;
import com.sudoku.generation.Difficulties;
import com.sudoku.generation.PuzzleSource;
import com.sudoku.generation.PuzzleSourceFactory;
import com.sudoku.persistence.FileSaveGameRepository;
import com.sudoku.rules.ClassicSudokuRules;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.nio.file.Path;

/**
 * Raíz de composición: el único sitio donde se eligen las clases concretas
 * y se conectan entre sí. No contiene lógica de juego ni de navegación.
 */
public final class SudokuApp extends Application {

    /** CSV de Kaggle opcional. Si no existe, se usan los puzzles reales incluidos en el programa. */
    private static final Path PUZZLES_CSV = Path.of("data", "sudoku.csv");

    @Override
    public void start(Stage stage) {
        PuzzleSource puzzles = PuzzleSourceFactory.defaultSource(PUZZLES_CSV);
        SudokuGame game = DefaultSudokuGame.builder()
                .puzzleSource(puzzles)
                .rules(new ClassicSudokuRules())
                .repository(new FileSaveGameRepository())
                .historyLimit(500)
                .build();

        Scene scene = new Scene(new Pane(), 540, 760);
        scene.getStylesheets().add(getClass().getResource("sudoku.css").toExternalForm());

        Navigator nav = new Navigator(scene, stage);
        StartView startView = new StartView(Difficulties.all(), puzzles.description(), nav::play, nav::loadSaved);
        GameView gameView = new GameView(game, nav::showStart, () -> stage);
        nav.register(startView, gameView);

        addShortcut(scene, KeyCode.Z, () -> { if (nav.isInGame()) game.undo(); });
        addShortcut(scene, KeyCode.Y, () -> { if (nav.isInGame()) game.redo(); });

        nav.showStart();
        stage.setTitle("Sudoku");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /** Ctrl+tecla (Cmd en macOS). */
    private static void addShortcut(Scene scene, KeyCode key, Runnable action) {
        scene.getAccelerators().put(new KeyCodeCombination(key, KeyCombination.SHORTCUT_DOWN), action);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
