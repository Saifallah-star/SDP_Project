package com.campus.events.view;

import com.campus.events.controller.RegistrationController;
import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import java.util.List;
import java.util.Queue;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class JavaFXRegistrationView extends HBox implements IRegistrationView {
    private final TableView<Participant> participantTable = new TableView<>();
    private final ListView<Participant> waitlistView = new ListView<>();
    private final ComboBox<Event> eventComboBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final ComboBox<String> roleComboBox = new ComboBox<>();

    private RegistrationController controller;
    private boolean updatingEvents;

    public JavaFXRegistrationView() {
        setSpacing(16);
        setPadding(new Insets(6, 0, 0, 0));

        VBox column = new VBox(14, buildActionBar(), buildTables());
        HBox.setHgrow(column, Priority.ALWAYS);
        getChildren().add(column);
    }

    public void setController(RegistrationController controller) {
        this.controller = controller;
    }

    public void updateEvents(List<Event> events) {
        List<Event> safeEvents = events != null ? events : List.of();
        Event selected = eventComboBox.getValue();
        Event nextSelected = null;
        updatingEvents = true;
        try {
            if (selected != null) {
                for (Event candidate : safeEvents) {
                    if (selected.equals(candidate)) {
                        nextSelected = candidate;
                        break;
                    }
                }
            }
            if (nextSelected == null && !safeEvents.isEmpty()) {
                nextSelected = safeEvents.get(0);
            }
            eventComboBox.setItems(FXCollections.observableArrayList(safeEvents));
            if (nextSelected != null) {
                eventComboBox.setValue(null);
                eventComboBox.setValue(nextSelected);
            } else {
                eventComboBox.getSelectionModel().clearSelection();
            }
        } finally {
            updatingEvents = false;
        }
        if (controller != null && nextSelected != selected) {
            controller.handleSelectEvent(nextSelected);
        }
    }

    VBox buildForm() {
        nameField.setPromptText("e.g. Sara Ali");
        roleComboBox.getItems().addAll("Student", "Staff");
        roleComboBox.getSelectionModel().selectFirst();
        return new VBox(12,
                GlassUI.field("Participant name", nameField),
                GlassUI.field("Role", roleComboBox));
    }

    private HBox buildActionBar() {
        eventComboBox.setPromptText("Choose an event");
        eventComboBox.setMaxWidth(Double.MAX_VALUE);
        eventComboBox.setCellFactory(lv -> createEventCell());
        eventComboBox.setButtonCell(createEventCell());
        eventComboBox.setOnAction(e -> {
            if (!updatingEvents && controller != null) {
                controller.handleSelectEvent(eventComboBox.getValue());
            }
        });

        Button registerButton = new Button("Register");
        registerButton.getStyleClass().add("success-btn");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setOnAction(e -> {
            if (controller != null) {
                controller.handleRegister(
                        participantTable.getSelectionModel().getSelectedItem(),
                        eventComboBox.getValue());
            }
        });

        Button cancelButton = new Button("Cancel registration");
        cancelButton.getStyleClass().add("danger-btn");
        cancelButton.setMaxWidth(Double.MAX_VALUE);
        cancelButton.setOnAction(e -> {
            if (controller != null) {
                controller.handleCancel(
                        participantTable.getSelectionModel().getSelectedItem(),
                        eventComboBox.getValue());
            }
        });

        registerButton.setGraphic(GlassUI.icon(GlassUI.CHECK));
        cancelButton.setGraphic(GlassUI.icon(GlassUI.CLOSE));
        cancelButton.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        registerButton.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        HBox.setHgrow(eventComboBox, Priority.ALWAYS);

        HBox bar = new HBox(10, eventComboBox, registerButton, cancelButton);
        bar.setStyle("-fx-padding: 12;");
        bar.getStyleClass().add("card");
        return bar;
    }

    private HBox buildTables() {
        configureParticipantColumns();
        participantTable.setPlaceholder(GlassUI.placeholder(GlassUI.PEOPLE, "No participants yet. Select Create to add one."));
        VBox.setVgrow(participantTable, Priority.ALWAYS);
        VBox participantsCard = GlassUI.card(GlassUI.PEOPLE, "Participants", participantTable);
        HBox.setHgrow(participantsCard, Priority.ALWAYS);

        waitlistView.setPlaceholder(GlassUI.placeholder(GlassUI.LIST, "Waitlist is empty."));
        VBox.setVgrow(waitlistView, Priority.ALWAYS);
        VBox waitlistCard = GlassUI.card(GlassUI.LIST, "Waitlist queue", waitlistView);
        waitlistCard.setPrefWidth(300);

        HBox row = new HBox(14, participantsCard, waitlistCard);
        VBox.setVgrow(row, Priority.ALWAYS);
        return row;
    }

    private void configureParticipantColumns() {
        TableColumn<Participant, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<Participant, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(220);

        TableColumn<Participant, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        roleCol.setPrefWidth(120);

        roleCol.setCellFactory(col -> new PillCell<>(v -> v.equals("Staff") ? "pill-ok" : "pill-info"));

        participantTable.getColumns().setAll(java.util.List.of(idCol, nameCol, roleCol));
        participantTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    boolean submitAddParticipant() {
        if (controller == null) {
            return false;
        }
        Participant added = controller.handleAddParticipant(nameField.getText(), roleComboBox.getValue());
        if (added != null) {
            nameField.clear();
            participantTable.getSelectionModel().select(added);
        }
        return added != null;
    }

    @Override
    public void showParticipants(List<Participant> list) {
        List<Participant> safeList = list != null ? list : List.of();
        Participant current = participantTable.getSelectionModel().getSelectedItem();
        participantTable.setItems(FXCollections.observableArrayList(safeList));
        if (current != null && safeList.contains(current)) {
            participantTable.getSelectionModel().select(current);
        }
    }

    private static ListCell<Event> createEventCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Event item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        };
    }

    @Override
    public void selectEvent(Event event) {
        updatingEvents = true;
        try {
            if (event == null) {
                eventComboBox.getSelectionModel().clearSelection();
                waitlistView.setItems(FXCollections.observableArrayList());
                return;
            }
            Event match = event;
            for (Event candidate : eventComboBox.getItems()) {
                if (event.equals(candidate)) {
                    match = candidate;
                    break;
                }
            }
            eventComboBox.setValue(null);
            eventComboBox.setValue(match);
        } finally {
            updatingEvents = false;
        }
    }

    @Override
    public void showWaitlist(Queue<Participant> queue) {
        waitlistView.setItems(queue == null
                ? FXCollections.observableArrayList()
                : FXCollections.observableArrayList(queue));
    }

    @Override
    public void showMessage(String msg) {
        GlassUI.toast(msg, false);
    }

    @Override
    public void showError(String msg) {
        GlassUI.toast(msg, true);
    }
}
