package com.sudoku.memento;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * CARETAKER del patrón Memento.
 *
 * Decide CUÁNDO se guarda y se restaura el estado: pide los mementos al
 * Originator, los guarda en dos pilas (deshacer / rehacer) y se los devuelve,
 * sin mirar nunca dentro de ellos. Es genérico: sirve para cualquier Originator.
 */
public final class History {
    private final Originator originator;
    private final Deque<Memento> undoStack = new ArrayDeque<>();
    private final Deque<Memento> redoStack = new ArrayDeque<>();
    private final int limit;

    public History(Originator originator, int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("El límite debe ser positivo");
        }
        this.originator = originator;
        this.limit = limit;
    }

    /** Guarda el estado actual antes de un cambio. Un cambio nuevo invalida el "rehacer". */
    public void backup() {
        undoStack.push(originator.save());
        if (undoStack.size() > limit) {
            undoStack.removeLast(); // descarta el más antiguo para limitar la memoria
        }
        redoStack.clear();
    }

    /** Vuelve al estado anterior. Devuelve false si no hay nada que deshacer. */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        redoStack.push(originator.save());
        originator.restore(undoStack.pop());
        return true;
    }

    /** Repite el último cambio deshecho. Devuelve false si no hay nada que rehacer. */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        undoStack.push(originator.save());
        originator.restore(redoStack.pop());
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
