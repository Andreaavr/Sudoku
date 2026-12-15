package com.sudoku.ui;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.util.Duration;

/** Cronómetro de la partida (SRP: solo cuenta el tiempo y lo formatea). */
final class GameTimer {
    private final Timeline timeline;
    private final ReadOnlyStringWrapper text = new ReadOnlyStringWrapper(format(0));
    private int seconds;

    GameTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            seconds++;
            text.set(format(seconds));
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
    }

    void reset() {
        timeline.stop();
        seconds = 0;
        text.set(format(0));
    }

    /** Arranca o reanuda (no hace nada si ya está en marcha). */
    void run() {
        if (timeline.getStatus() != Animation.Status.RUNNING) {
            timeline.play();
        }
    }

    void pause() {
        timeline.pause();
    }

    ReadOnlyStringProperty textProperty() {
        return text.getReadOnlyProperty();
    }

    String text() {
        return text.get();
    }

    private static String format(int totalSeconds) {
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
