package com.campus.events.view;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

final class Fx {
    static Rectangle grain(Region owner) {
        WritableImage noise = new WritableImage(180, 180);
        java.util.Random random = new java.util.Random(7);
        for (int x = 0; x < 180; x++) {
            for (int y = 0; y < 180; y++) {
                noise.getPixelWriter().setColor(x, y, Color.gray(random.nextDouble()));
            }
        }
        Rectangle layer = new Rectangle();
        layer.setFill(new ImagePattern(noise, 0, 0, 180, 180, false));
        layer.widthProperty().bind(owner.widthProperty());
        layer.heightProperty().bind(owner.heightProperty());
        layer.setOpacity(0.35);
        layer.setBlendMode(BlendMode.OVERLAY);
        layer.setMouseTransparent(true);
        layer.setManaged(false);
        return layer;
    }

    static Circle blob(String color, double x, double y) {
        Circle blob = new Circle(x, y, 190, Color.web(color, 0.6));
        blob.setEffect(new GaussianBlur(63));
        blob.setManaged(false);
        TranslateTransition drift = new TranslateTransition(Duration.seconds(3), blob);
        drift.setFromY(-10);
        drift.setToY(10);
        drift.setAutoReverse(true);
        drift.setCycleCount(Animation.INDEFINITE);
        drift.play();
        return blob;
    }

    static void reveal(Node node) {
        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), node);
        fade.setToValue(1);
        TranslateTransition rise = new TranslateTransition(Duration.seconds(0.8), node);
        rise.setFromY(30);
        rise.setToY(0);
        new ParallelTransition(fade, rise).play();
    }
}
