package com.campus.events.view;

import com.campus.events.controller.NotificationController;
import javafx.geometry.Insets;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class JavaFXNotificationView extends HBox implements INotificationView {
    private final ListView<String> noticeListView = new ListView<>();
    private final ListView<String> auditListView = new ListView<>();
    private NotificationController controller;

    public JavaFXNotificationView() {
        setSpacing(16);
        setPadding(new Insets(6, 0, 0, 0));

        noticeListView.setPlaceholder(GlassUI.placeholder(GlassUI.BELL, "No participant notices yet."));
        auditListView.setPlaceholder(GlassUI.placeholder(GlassUI.LIST, "No activity log entries yet."));

        for (ListView<String> list : java.util.List.of(noticeListView, auditListView)) {
            list.setCellFactory(v -> new javafx.scene.control.ListCell<>() {
                {
                    setWrapText(true);
                    setPrefWidth(0);
                }

                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText((empty || item == null) ? null : item);
                }
            });
        }

        VBox.setVgrow(noticeListView, Priority.ALWAYS);
        VBox.setVgrow(auditListView, Priority.ALWAYS);

        VBox noticeCard = GlassUI.card(GlassUI.BELL, "Participant notices", noticeListView);
        VBox auditCard = GlassUI.card(GlassUI.LIST, "Activity and audit log", auditListView);

        HBox.setHgrow(noticeCard, Priority.ALWAYS);
        HBox.setHgrow(auditCard, Priority.ALWAYS);
        noticeCard.setMaxWidth(Double.MAX_VALUE);
        auditCard.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(noticeCard, auditCard);
    }

    public void setController(NotificationController controller) {
        this.controller = controller;
    }

    public NotificationController getController() {
        return controller;
    }

    @Override
    public void appendNotice(String text) {
        if (text != null) {
            noticeListView.getItems().add(0, text);
        }
    }

    @Override
    public void appendAudit(String text) {
        if (text != null) {
            auditListView.getItems().add(0, text);
        }
    }
}
