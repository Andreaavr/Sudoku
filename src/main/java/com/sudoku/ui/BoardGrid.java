package com.sudoku.ui;

import com.sudoku.game.GameObserver;
import com.sudoku.game.SudokuGame;
import com.sudoku.model.Position;
import com.sudoku.model.ReadableBoard;
import com.sudoku.model.SudokuBoard;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

import java.util.Set;

/**
 * Cuadrícula 9x9 formada por 9 cajas de 3x3. Las líneas gruesas y finas salen
 * del espacio entre cajas y entre celdas, así todas las celdas miden lo mismo.
 *
 * Observa el juego y se redibuja cuando cambia. Solo muestra y captura la
 * entrada (SRP); la lógica la resuelve la fachada SudokuGame.
 */
public final class BoardGrid extends GridPane implements GameObserver {
    private static final int N = SudokuBoard.SIZE;
    private static final int B = SudokuBoard.BOX;

    private final SudokuGame game;
    private final Button[][] cells = new Button[N][N];
    private Position selected = new Position(0, 0);

    public BoardGrid(SudokuGame game) {
        this.game = game;
        getStyleClass().add("board");
        setHgap(3);
        setVgap(3);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        buildBoxes();
        addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
        game.addObserver(this);
        onGameChanged();
    }

    /** Escribe un número en la celda seleccionada (lo usa también el teclado numérico). */
    public void enterValue(int value) {
        game.placeNumber(selected, value);
        focusSelected();
    }

    /** Selecciona la primera celda vacía y le da el foco (al empezar partida). */
    public void focusFirstEmpty() {
        ReadableBoard board = game.board();
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (board.isEmpty(r, c)) {
                    selected = new Position(r, c);
                    focusSelected();
                    onGameChanged();
                    return;
                }
            }
        }
    }

    private void focusSelected() {
        cells[selected.row()][selected.col()].requestFocus();
    }

    private void buildBoxes() {
        for (int br = 0; br < B; br++) {
            for (int bc = 0; bc < B; bc++) {
                GridPane box = new GridPane();
                box.getStyleClass().add("box");
                box.setHgap(1);
                box.setVgap(1);
                for (int i = 0; i < B; i++) {
                    for (int j = 0; j < B; j++) {
                        int r = br * B + i;
                        int c = bc * B + j;
                        box.add(createCell(r, c), j, i);
                    }
                }
                add(box, bc, br);
            }
        }
    }

    private Button createCell(int r, int c) {
        Button cell = new Button();
        cell.getStyleClass().add("cell");
        Position pos = new Position(r, c);
        cell.setOnAction(e -> select(pos));
        cell.focusedProperty().addListener((obs, was, is) -> {
            if (is) select(pos);
        });
        cells[r][c] = cell;
        return cell;
    }

    private void select(Position pos) {
        if (!pos.equals(selected)) {
            selected = pos;
            onGameChanged();
        }
    }

    private void handleKey(KeyEvent e) {
        KeyCode code = e.getCode();
        int r = selected.row();
        int c = selected.col();
        switch (code) {
            case UP -> moveTo(r - 1, c);
            case DOWN -> moveTo(r + 1, c);
            case LEFT -> moveTo(r, c - 1);
            case RIGHT -> moveTo(r, c + 1);
            case BACK_SPACE, DELETE, DIGIT0, NUMPAD0 -> enterValue(ReadableBoard.EMPTY);
            default -> {
                if (!code.isDigitKey()) {
                    return;
                }
                // getName() devuelve "5" o "Numpad 5": funciona con cualquier distribución de teclado
                String name = code.getName();
                enterValue(Character.digit(name.charAt(name.length() - 1), 10));
            }
        }
        e.consume();
    }

    private void moveTo(int r, int c) {
        selected = new Position(Math.floorMod(r, N), Math.floorMod(c, N));
        focusSelected();
        onGameChanged();
    }

    @Override
    public void onGameChanged() {
        ReadableBoard board = game.board();
        Set<Position> conflicts = game.conflicts();
        int selectedValue = board.get(selected.row(), selected.col());

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                Button cell = cells[r][c];
                int v = board.get(r, c);
                boolean fixed = board.isFixed(r, c);
                cell.setText(v == ReadableBoard.EMPTY ? "" : String.valueOf(v));
                cell.setAccessibleText(describe(r, c, v, fixed));

                Position p = new Position(r, c);
                boolean isSelected = p.equals(selected);
                toggle(cell, "fixed", fixed);
                toggle(cell, "conflict", conflicts.contains(p));
                toggle(cell, "selected", isSelected);
                toggle(cell, "related", !isSelected && isRelated(p));
                toggle(cell, "same-value", !isSelected && v != 0 && v == selectedValue);
            }
        }
    }

    private boolean isRelated(Position p) {
        return p.row() == selected.row() || p.col() == selected.col()
                || (p.row() / B == selected.row() / B && p.col() / B == selected.col() / B);
    }

    private static void toggle(Button b, String styleClass, boolean on) {
        b.getStyleClass().remove(styleClass);
        if (on) b.getStyleClass().add(styleClass);
    }

    private static String describe(int r, int c, int v, boolean fixed) {
        String where = "Fila " + (r + 1) + ", columna " + (c + 1);
        if (v == 0) return where + ", vacía";
        return where + ", " + v + (fixed ? ", pista fija" : "");
    }
}
