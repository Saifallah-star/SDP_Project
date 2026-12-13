package com.campus.events.view;

import java.util.function.Function;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;

final class PillCell<S> extends TableCell<S, String> {
    private final Function<String, String> style;
    private final Label pill = new Label();

    PillCell(Function<String, String> style) {
        this.style = style;
    }

    @Override
    protected void updateItem(String value, boolean empty) {
        super.updateItem(value, empty);
        setText(null);
        if (empty || value == null) {
            setGraphic(null);
            return;
        }
        pill.setText(value);
        String styleClass = style.apply(value);
        if (styleClass != null && !styleClass.isBlank()) {
            pill.getStyleClass().setAll("pill", styleClass);
        } else {
            pill.getStyleClass().setAll("pill");
        }
        setGraphic(pill);
    }
}
