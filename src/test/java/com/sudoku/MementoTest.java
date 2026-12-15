package com.sudoku;

import com.sudoku.memento.History;
import com.sudoku.memento.Memento;
import com.sudoku.model.Position;
import com.sudoku.model.Puzzle;
import com.sudoku.model.SudokuBoard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas del patrón Memento: Originator (SudokuBoard) y Caretaker (History). */
class MementoTest {

    private static SudokuBoard emptyBoard() {
        SudokuBoard board = new SudokuBoard();
        board.load(new Puzzle(new int[9][9], new int[9][9]));
        return board;
    }

    @Test
    void restoreReturnsBoardToSavedState() {
        SudokuBoard board = emptyBoard();
        board.set(new Position(0, 0), 5);

        Memento snapshot = board.save();
        board.set(new Position(0, 0), 7);
        board.restore(snapshot);

        assertEquals(5, board.get(0, 0));
    }

    @Test
    void mementoIsNotAffectedByLaterChanges() {
        SudokuBoard board = emptyBoard();
        Memento empty = board.save();

        board.set(new Position(4, 4), 9);
        board.restore(empty);
        board.set(new Position(4, 4), 3); // modificar tras restaurar no debe alterar el memento
        board.restore(empty);

        assertEquals(0, board.get(4, 4));
    }

    @Test
    void foreignMementoIsRejected() {
        SudokuBoard board = emptyBoard();
        Memento foreign = new Memento() { };
        assertThrows(IllegalArgumentException.class, () -> board.restore(foreign));
    }

    @Test
    void historyUndoAndRedo() {
        SudokuBoard board = emptyBoard();
        History history = new History(board, 10);

        history.backup();
        board.set(new Position(1, 1), 3);

        assertTrue(history.undo());
        assertEquals(0, board.get(1, 1));
        assertTrue(history.canRedo());

        assertTrue(history.redo());
        assertEquals(3, board.get(1, 1));
    }

    @Test
    void undoWithEmptyHistoryDoesNothing() {
        History history = new History(emptyBoard(), 10);
        assertFalse(history.undo());
        assertFalse(history.redo());
    }

    @Test
    void newChangeClearsRedo() {
        SudokuBoard board = emptyBoard();
        History history = new History(board, 10);

        history.backup();
        board.set(new Position(0, 0), 1);
        history.undo();

        history.backup();
        assertFalse(history.canRedo());
    }

    @Test
    void historyRespectsLimit() {
        History history = new History(emptyBoard(), 2);
        for (int i = 0; i < 5; i++) {
            history.backup();
        }
        int undos = 0;
        while (history.undo()) {
            undos++;
        }
        assertEquals(2, undos);
    }

    @Test
    void codecRoundTripKeepsValuesAndFixedCells() {
        int[][] givens = new int[9][9];
        givens[0][1] = 4;
        SudokuBoard board = new SudokuBoard();
        board.load(new Puzzle(givens, new int[9][9]));
        board.set(new Position(2, 2), 8);

        String text = board.encode(board.save());
        SudokuBoard other = new SudokuBoard();
        other.restore(other.decode(text));

        assertEquals(4, other.get(0, 1));
        assertTrue(other.isFixed(0, 1));
        assertEquals(8, other.get(2, 2));
        assertFalse(other.isFixed(2, 2));
    }

    @Test
    void decodeRejectsInvalidText() {
        SudokuBoard board = emptyBoard();
        assertThrows(IllegalArgumentException.class, () -> board.decode("hola"));
    }
}
