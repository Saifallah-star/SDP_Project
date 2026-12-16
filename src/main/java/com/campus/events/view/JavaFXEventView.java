package com.campus.events.view;

import com.campus.events.controller.EventController;
import com.campus.events.Model.Entity.Event;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class JavaFXEventView extends HBox implements IEventView {
    private final TableView<Event> eventTable = new TableView<>();
    private final TextField titleField = new TextField();
    private final DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(3));
    private final Spinner<Integer> capacitySpinner = new Spinner<>(1, 500, 2);
    private final CheckBox waitlistCheckBox = new CheckBox("Allow waiting list when full");
    private final ComboBox<String> policyComboBox = new ComboBox<>();

    private EventController controller;
    private Consumer<List<Event>> onEventsChanged;
    private boolean updatingPolicy;

    public JavaFXEventView() {
        setSpacing(16);
        setPadding(new Insets(6, 0, 0, 0));

        configurePolicy();
        VBox tableCard = buildTableCard();
        HBox.setHgrow(tableCard, Priority.ALWAYS);
        getChildren().add(tableCard);
    }

    public void setController(EventController controller) {
        this.controller = controller;
    }

    public void setOnEventsChanged(Consumer<List<Event>> onEventsChanged) {
        this.onEventsChanged = onEventsChanged;
    }

    public void selectPolicyLabel(String policyName) {
        updatingPolicy = true;
        try {
            policyComboBox.getSelectionModel().select(policyName);
        } finally {
            updatingPolicy = false;
        }
    }

    private void configurePolicy() {
        policyComboBox.getItems().addAll("Open (All Roles)", "Staff Priority Only");
        policyComboBox.getSelectionModel().selectFirst();
        policyComboBox.setOnAction(e -> {
            if (!updatingPolicy && controller != null) {
                controller.handlePolicyChange(policyComboBox.getValue());
            }
        });
    }

    VBox buildForm() {
        titleField.setPromptText("e.g. Tech Career Fair");
        capacitySpinner.setEditable(true);
        waitlistCheckBox.setSelected(true);
        return new VBox(12,
                GlassUI.field("Event title", titleField),
                GlassUI.field("Event date", datePicker),
                GlassUI.field("Seat capacity", capacitySpinner),
                waitlistCheckBox);
    }

    private VBox buildTableCard() {
        configureColumns();
        eventTable.setPlaceholder(GlassUI.placeholder(GlassUI.CALENDAR, "No events yet. Select Create to add one."));
        VBox.setVgrow(eventTable, Priority.ALWAYS);
        Label policyLabel = new Label("Registration policy");
        policyLabel.getStyleClass().add("muted");
        HBox policyRow = new HBox(10, policyLabel, policyComboBox);
        policyRow.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        return GlassUI.card(GlassUI.CALENDAR, "Campus events", policyRow, eventTable);
    }

    private void configureColumns() {
        TableColumn<Event, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<Event, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setPrefWidth(210);

        TableColumn<Event, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDate() != null ? c.getValue().getDate().toString() : ""));
        dateCol.setPrefWidth(110);

        TableColumn<Event, String> seatsCol = new TableColumn<>("Available");
        seatsCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAvailableSeats() + " / " + c.getValue().getCapacity()));
        seatsCol.setPrefWidth(95);

        TableColumn<Event, String> waitlistCol = new TableColumn<>("Waitlist");
        waitlistCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isWaitlistAllowed() ? String.valueOf(c.getValue().getWaitlist().size()) : "Off"));
        waitlistCol.setPrefWidth(80);

        TableColumn<Event, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setPrefWidth(80);

        seatsCol.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            private final javafx.scene.control.ProgressBar bar = new javafx.scene.control.ProgressBar();

            {
                bar.setPrefSize(50, 8);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(null);
                setGraphic(null);
                if (empty || value == null) {
                    return;
                }
                String[] parts = value.split(" / ");
                double progress = 0;
                if (parts.length == 2) {
                    try {
                        double available = Double.parseDouble(parts[0]);
                        double total = Double.parseDouble(parts[1]);
                        if (total > 0) {
                            progress = available / total;
                        }
                    } catch (NumberFormatException ignored) {
                        progress = 0;
                    }
                }
                bar.setProgress(progress);
                setText(value);
                setGraphic(bar);
            }
        });
        statusCol.setCellFactory(col -> new PillCell<>(v -> v.equals("Open") ? "pill-ok" : "pill-bad"));

        eventTable.getColumns().setAll(java.util.List.of(idCol, titleCol, dateCol, seatsCol, waitlistCol, statusCol));
        eventTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    boolean submitCreateEvent() {
        if (controller == null) {
            return false;
        }
        Integer previous = capacitySpinner.getValue();
        int fallback = previous != null ? previous : 2;
        String editorText = capacitySpinner.getEditor().getText();
        if (editorText != null && !editorText.isBlank()) {
            try {
                capacitySpinner.commitValue();
            } catch (Exception ignored) {
                // Keep last valid spinner value if text input is invalid
            }
        }
        Integer current = capacitySpinner.getValue();
        if (current == null || editorText == null || editorText.isBlank()) {
            if (capacitySpinner.getValueFactory() != null) {
                capacitySpinner.getValueFactory().setValue(fallback);
            }
            capacitySpinner.getEditor().setText(String.valueOf(fallback));
            current = fallback;
        } else {
            capacitySpinner.getEditor().setText(String.valueOf(current));
        }
        Event created = controller.handleCreateEvent(
                titleField.getText(),
                datePicker.getValue(),
                current,
                waitlistCheckBox.isSelected());

        if (created != null) {
            titleField.clear();
        }
        return created != null;
    }

    @Override
    public void showEvents(List<Event> events) {
        List<Event> safeEvents = events != null ? events : List.of();
        eventTable.setItems(FXCollections.observableArrayList(safeEvents));
        eventTable.refresh();
        if (onEventsChanged != null) {
            onEventsChanged.accept(safeEvents);
        }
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
