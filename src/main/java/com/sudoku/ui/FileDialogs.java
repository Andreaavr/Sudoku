package com.sudoku.ui;

import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;

/** Diálogos de archivo y de error compartidos por las pantallas. */
final class FileDialogs {
    private FileDialogs() {
    }

    static Optional<Path> chooseSave(Window owner) {
        File file = chooser("Guardar partida").showSaveDialog(owner);
        if (file == null) return Optional.empty();
        String name = file.getName();
        return Optional.of(name.endsWith(".sudoku") ? file.toPath() : Path.of(file.getPath() + ".sudoku"));
    }

    static Optional<Path> chooseOpen(Window owner) {
        File file = chooser("Cargar partida").showOpenDialog(owner);
        return Optional.ofNullable(file).map(File::toPath);
    }

    static void showError(Window owner, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Algo ha fallado");
        alert.initOwner(owner);
        alert.showAndWait();
    }

    private static FileChooser chooser(String title) {
        FileChooser fc = new FileChooser();
        fc.setTitle(title);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Partida de Sudoku", "*.sudoku"));
        return fc;
    }
}
