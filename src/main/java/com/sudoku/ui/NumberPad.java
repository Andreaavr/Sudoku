package com.sudoku.ui;

import com.sudoku.model.ReadableBoard;
import com.sudoku.model.SudokuBoard;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.util.function.IntConsumer;

/**
 * Teclado numérico para jugar con el ratón. No conoce la cuadrícula ni el
 * juego: avisa del número pulsado con un callback (bajo acoplamiento) y
 * desactiva los números que ya están colocados 9 veces.
 */
public final class NumberPad extends HBox {
    private final Button[] numbers = new Button[SudokuBoard.SIZE + 1];

    public NumberPad(IntConsumer onNumber) {
        getStyleClass().add("number-pad");
        for (int n = 1; n <= SudokuBoard.SIZE; n++) {
            final int value = n;
            Button b = new Button(String.valueOf(n));
            b.getStyleClass().add("pad-button");
            b.setFocusTraversable(false);
            b.setOnAction(e -> onNumber.accept(value));
            numbers[n] = b;
            getChildren().add(b);
        }
        Button erase = new Button("Borrar");
        erase.getStyleClass().addAll("pad-button", "pad-erase");
        erase.setAccessibleText("Borrar");
        erase.setFocusTraversable(false);
        erase.setOnAction(e -> onNumber.accept(ReadableBoard.EMPTY));
        getChildren().add(erase);
    }

    /** counts[n] = cuántas veces aparece el número n en el tablero. */
    public void update(int[] counts) {
        for (int n = 1; n <= SudokuBoard.SIZE; n++) {
            numbers[n].setDisable(counts[n] >= SudokuBoard.SIZE);
        }
    }
}
