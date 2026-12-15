package com.sudoku.memento;

/**
 * ORIGINATOR: objeto capaz de guardar su estado en un memento y de volver a él.
 * El Caretaker depende de esta abstracción, no del tablero concreto (DIP).
 */
public interface Originator {

    /** Crea una instantánea inmutable del estado actual. */
    Memento save();

    /**
     * Vuelve al estado del memento.
     *
     * @throws IllegalArgumentException si el memento no lo creó este tipo de Originator
     */
    void restore(Memento memento);
}
