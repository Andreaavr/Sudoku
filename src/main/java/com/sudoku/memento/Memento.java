package com.sudoku.memento;

/**
 * MEMENTO: interfaz "estrecha" y opaca, sin métodos.
 *
 * Es lo único que ven el Caretaker (History) y el resto del programa, así que
 * nadie fuera del Originator puede leer ni modificar el estado guardado.
 * Cada Originator la implementa con una clase privada (su interfaz "amplia").
 */
public interface Memento {
}
