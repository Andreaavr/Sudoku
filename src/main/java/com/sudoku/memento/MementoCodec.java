package com.sudoku.memento;

/**
 * Convierte un memento a texto y viceversa para poder guardarlo en disco.
 *
 * Lo implementa el propio Originator, porque es el único que conoce el
 * contenido del memento. Así se puede persistir sin romper el encapsulamiento
 * y sin usar la serialización de Java (que es frágil e insegura con archivos ajenos).
 */
public interface MementoCodec {

    String encode(Memento memento);

    /** @throws IllegalArgumentException si el texto no es un memento válido */
    Memento decode(String text);
}
