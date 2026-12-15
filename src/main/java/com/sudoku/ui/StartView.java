package com.sudoku.ui;

import com.sudoku.generation.Difficulty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Pantalla de inicio: elegir nivel o cargar una partida guardada.
 * No conoce el juego: avisa de la elección con callbacks.
 */
public final class StartView extends VBox {

    public StartView(List<Difficulty> levels, String sourceInfo, Consumer<Difficulty> onPlay, Runnable onLoad) {
        getStyleClass().add("start-view");

        Label title = new Label("Sudoku");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Elige un nivel para empezar");
        subtitle.getStyleClass().add("subtitle");

        VBox cards = new VBox(12);
        cards.setMaxWidth(360);
        for (int i = 0; i < levels.size(); i++) {
            cards.getChildren().add(levelCard(levels.get(i), i, levels.size(), onPlay));
        }

        Button load = new Button("Cargar partida guardada");
        load.getStyleClass().add("link-button");
        load.setOnAction(e -> onLoad.run());

        Label footer = new Label(sourceInfo);
        footer.getStyleClass().add("footer");

        getChildren().addAll(logo(), title, subtitle, cards, load, footer);
    }

    private Button levelCard(Difficulty level, int index, int total, Consumer<Difficulty> onPlay) {
        Label name = new Label(level.displayName());
        name.getStyleClass().add("level-name");
        Label detail = new Label(level.description());
        detail.getStyleClass().add("level-detail");
        VBox text = new VBox(2, name, detail);

        Label dots = new Label("●".repeat(index + 1) + "○".repeat(total - index - 1));
        dots.getStyleClass().add("level-dots");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox content = new HBox(text, spacer, dots);
        content.setAlignment(Pos.CENTER_LEFT);

        Button card = new Button();
        card.setGraphic(content);
        card.getStyleClass().addAll("level-card", "level-" + index);
        card.setMaxWidth(Double.MAX_VALUE);
        content.prefWidthProperty().bind(card.widthProperty().subtract(44));
        card.setAccessibleText("Jugar en nivel " + level.displayName());
        card.setOnAction(e -> onPlay.accept(level));
        return card;
    }

    /** Pequeño logotipo: una caja de 3x3 con algunos números. */
    private GridPane logo() {
        String[] digits = {"5", "", "3", "", "7", "", "1", "", "9"};
        GridPane grid = new GridPane();
        grid.getStyleClass().add("logo");
        grid.setHgap(3);
        grid.setVgap(3);
        grid.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        for (int i = 0; i < 9; i++) {
            Label d = new Label(digits[i]);
            StackPane tile = new StackPane(d);
            tile.getStyleClass().add(digits[i].isEmpty() ? "logo-tile" : "logo-tile-filled");
            grid.add(tile, i % 3, i / 3);
        }
        return grid;
    }
}
