package com.campus.events.view;

import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

final class GlassUI {
    static final String CALENDAR = "M7 2h2v2h6V2h2v2h4v18H3V4h4zM5 10v10h14V10z";
    static final String PEOPLE = "M9 11a4 4 0 110-8 4 4 0 010 8zm-8 10c0-4 4-7 8-7s8 3 8 7zM17 11a4 4 0 000-8v2a2 2 0 010 4zm2 10h4c0-3-2-6-6-7 1 2 2 4 2 7z";
    static final String BELL = "M12 2a7 7 0 00-7 7v5l-2 3v1h18v-1l-2-3V9a7 7 0 00-7-7zm-3 18a3 3 0 006 0z";
    static final String LIST = "M3 5h3v3H3zm5 0h13v3H8zM3 11h3v3H3zm5 0h13v3H8zM3 17h3v3H3zm5 0h13v3H8z";
    static final String PLUS = "M10 4h4v6h6v4h-6v6h-4v-6H4v-4h6z";
    static final String CHECK = "M9 16l-4-4-3 3 7 7L22 9l-3-3z";
    static final String CLOSE = "M5 2l7 7 7-7 3 3-7 7 7 7-3 3-7-7-7 7-3-3 7-7-7-7z";
    static final String PLAY = "M6 3l15 9-15 9z";
    static final String MOON = "M12 3a9 9 0 109 9 7 7 0 01-9-9z";
    static final String SUN = "M12 7a5 5 0 110 10 5 5 0 010-10zM11 1h2v4h-2zm0 18h2v4h-2zM1 11h4v2H1zm18 0h4v2h-4z";

    private static final Label TOAST = new Label();
    private static final PauseTransition HIDE = new PauseTransition(Duration.seconds(3.5));

    private GlassUI() {
    }

    static SVGPath icon(String path) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setScaleX(0.68);
        icon.setScaleY(0.68);
        icon.getStyleClass().add("icon");
        return icon;
    }

    static VBox card(String path, String title, Node... content) {
        Label heading = new Label(title, icon(path));
        heading.setGraphicTextGap(8);
        heading.getStyleClass().add("section-title");
        VBox box = new VBox(12, heading);
        box.setStyle("-fx-padding: 16;");
        box.getStyleClass().add("card");
        box.getChildren().addAll(content);
        return box;
    }

    static VBox field(String text, Node control) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        if (control instanceof javafx.scene.layout.Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return new VBox(5, label, control);
    }

    static VBox placeholder(String path, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("muted");
        VBox box = new VBox(10, icon(path), label);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        return box;
    }

    static Label toastNode() {
        if (!TOAST.getStyleClass().contains("toast")) {
            TOAST.getStyleClass().add("toast");
        }
        TOAST.setWrapText(true);
        TOAST.setMaxWidth(520);
        TOAST.setMouseTransparent(true);
        TOAST.setVisible(false);
        HIDE.setOnFinished(e -> TOAST.setVisible(false));
        return TOAST;
    }

    static void toast(String text, boolean isError) {
        TOAST.getStyleClass().removeAll("pill-ok", "pill-bad");
        TOAST.getStyleClass().add(isError ? "pill-bad" : "pill-ok");
        TOAST.setText(text);
        TOAST.setVisible(true);
        HIDE.playFromStart();
    }
}
