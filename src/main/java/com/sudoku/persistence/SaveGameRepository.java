package com.sudoku.persistence;

import java.nio.file.Path;

/**
 * Abstracción de persistencia (DIP). Solo guarda y lee texto: no sabe qué
 * contiene, porque el memento lo codifica el propio Originator.
 */
public interface SaveGameRepository {
    void save(String data, Path file);

    String load(Path file);
}
