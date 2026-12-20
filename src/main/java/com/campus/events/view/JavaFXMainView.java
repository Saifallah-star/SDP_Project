package com.campus.events.view;

import com.campus.events.controller.EventController;
import com.campus.events.controller.NotificationController;
import com.campus.events.controller.RegistrationController;
import com.campus.events.model.command.CommandInvoker;
import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import com.campus.events.model.facade.EventRegistrationFacade;
import com.campus.events.model.repository.CampusDataRepository;
import com.campus.events.model.repository.CsvCampusDataStore;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import javafx.application.Application;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class JavaFXMainView extends Application {
    private static final String LIGHT_CSS = "/styles/glass-light.css";
    private static final String DARK_CSS = "/styles/glass-dark.css";

    private Stage primaryStage;
    private Scene scene;
    private final TabPane tabPane = new TabPane();
    private final Button demoButton = new Button("Run demo");
    private final Button createButton = new Button("Create");
    private final Button themeButton = new Button("Dark");

    private final JavaFXEventView eventView = new JavaFXEventView();
    private final JavaFXRegistrationView registrationView = new JavaFXRegistrationView();
    private final JavaFXNotificationView notificationView = new JavaFXNotificationView();

    private EventController eventController;
    private RegistrationController registrationController;
    private boolean darkMode = false;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(18));
        layout.setTop(buildHeader());
        BorderPane.setMargin(tabPane, new Insets(14, 0, 0, 0));
        layout.setCenter(buildTabs());

        StackPane root = new StackPane(layout);
        StackPane overlay = buildCreateModal();
        javafx.scene.control.Label toast = GlassUI.toastNode();
        StackPane.setAlignment(toast, Pos.BOTTOM_CENTER);
        StackPane.setMargin(toast, new Insets(0, 0, 24, 0));
        root.getChildren().addAll(overlay, toast);

        wireMvc();

        scene = new Scene(root, 1020, 680);
        applyTheme();

        primaryStage.setTitle("Campus Event Management");
        primaryStage.setMinWidth(840);
        primaryStage.setMinHeight(560);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void wireMvc() {
        EventRegistrationFacade facade = new EventRegistrationFacade();
        CommandInvoker invoker = new CommandInvoker();
        CampusDataRepository repository = new CsvCampusDataStore();

        eventController = new EventController(eventView, facade, repository);
        registrationController = new RegistrationController(
                registrationView, eventController, invoker, facade, repository);
        List<Participant> loadedParticipants = registrationController.loadStoredParticipants();
        eventController.loadStoredEvents(loadedParticipants);
        new NotificationController(notificationView, eventController);

        eventView.setController(eventController);
        eventView.setOnEventsChanged(registrationView::updateEvents);
        registrationView.setController(registrationController);

        eventController.refreshEvents();
        registrationController.refreshParticipants();
    }

    private HBox buildHeader() {
        Label title = new Label("Campus Event Management");
        title.getStyleClass().add("app-title");

        VBox titleBlock = new VBox(1, title);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        themeButton.setOnAction(e -> {
            darkMode = !darkMode;
            applyTheme();
        });

        demoButton.getStyleClass().add("info-btn");
        demoButton.setOnAction(e -> runMinimumDemo());
        demoButton.setGraphic(GlassUI.icon(GlassUI.PLAY));
        createButton.getStyleClass().add("primary-btn");
        createButton.setGraphic(GlassUI.icon(GlassUI.PLUS));

        HBox header = new HBox(12, GlassUI.icon(GlassUI.CALENDAR), titleBlock, spacer, themeButton, demoButton, createButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 18, 14, 18));
        header.getStyleClass().add("header");
        return header;
    }

    private TabPane buildTabs() {
        Tab eventsTab = new Tab("Events", eventView);
        Tab registrationTab = new Tab("Registrations", registrationView);
        Tab noticesTab = new Tab("Notices & Audit", notificationView);

        eventsTab.setClosable(false);
        registrationTab.setClosable(false);
        noticesTab.setClosable(false);

        eventsTab.setGraphic(GlassUI.icon(GlassUI.CALENDAR));
        registrationTab.setGraphic(GlassUI.icon(GlassUI.PEOPLE));
        noticesTab.setGraphic(GlassUI.icon(GlassUI.BELL));

        tabPane.getTabs().addAll(eventsTab, registrationTab, noticesTab);
        return tabPane;
    }

    private StackPane buildCreateModal() {
        VBox eventForm = eventView.buildForm();
        VBox participantForm = registrationView.buildForm();

        ToggleButton eventChoice = new ToggleButton("Event", GlassUI.icon(GlassUI.CALENDAR));
        ToggleButton personChoice = new ToggleButton("Participant", GlassUI.icon(GlassUI.PEOPLE));
        ToggleGroup group = new ToggleGroup();
        for (ToggleButton choice : java.util.List.of(eventChoice, personChoice)) {
            choice.setToggleGroup(group);
            choice.getStyleClass().setAll("segment");
            choice.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(choice, Priority.ALWAYS);
        }

        StackPane forms = new StackPane(eventForm, participantForm);
        Button cancel = new Button("Close");
        Button submit = new Button("Create event", GlassUI.icon(GlassUI.PLUS));
        submit.getStyleClass().add("primary-btn");
        HBox actions = new HBox(10, cancel, submit);
        actions.setAlignment(Pos.CENTER_RIGHT);

        group.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) {
                group.selectToggle(old);
                return;
            }
            boolean isEvent = now == eventChoice;
            eventForm.setVisible(isEvent);
            eventForm.setManaged(isEvent);
            participantForm.setVisible(!isEvent);
            participantForm.setManaged(!isEvent);
            submit.setText(isEvent ? "Create event" : "Add participant");
        });
        group.selectToggle(eventChoice);

        javafx.scene.control.Label heading = new javafx.scene.control.Label("Create new");
        heading.getStyleClass().add("app-title");
        VBox modal = new VBox(16, heading, new HBox(6, eventChoice, personChoice), forms, actions);
        modal.setStyle("-fx-padding: 24;");
        modal.getStyleClass().add("modal");
        modal.setMaxSize(400, Region.USE_PREF_SIZE);

        StackPane overlay = new StackPane(modal);
        overlay.getStyleClass().add("scrim");
        overlay.setVisible(false);
        Runnable close = () -> {
            overlay.setVisible(false);
            submit.setDefaultButton(false);
            createButton.requestFocus();
        };
        createButton.setOnAction(e -> {
            group.selectToggle(tabPane.getSelectionModel().getSelectedIndex() == 1 ? personChoice : eventChoice);
            overlay.setVisible(true);
            submit.setDefaultButton(true);
            modal.requestFocus();
        });
        cancel.setOnAction(e -> close.run());
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                close.run();
            }
        });
        submit.setOnAction(e -> {
            boolean isEvent = group.getSelectedToggle() == eventChoice;
            if (isEvent ? eventView.submitCreateEvent() : registrationView.submitAddParticipant()) {
                close.run();
                tabPane.getSelectionModel().select(isEvent ? 0 : 1);
            }
        });
        return overlay;
    }

    private void applyTheme() {
        String cssPath = darkMode ? DARK_CSS : LIGHT_CSS;
        scene.getStylesheets().setAll(
                Objects.requireNonNull(getClass().getResource(cssPath), "Missing stylesheet: " + cssPath)
                        .toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/styles/app.css"), "Missing stylesheet: /styles/app.css")
                        .toExternalForm());
        themeButton.setText(darkMode ? "Light" : "Dark");
        themeButton.setGraphic(GlassUI.icon(darkMode ? GlassUI.SUN : GlassUI.MOON));
    }

    public void runMinimumDemo() {
        Event demoEvent = eventController.handleCreateEvent(
                "Design Patterns Workshop", LocalDate.now().plusDays(5), 2, true);

        Participant alice = registrationController.handleAddParticipant("Alice Hassan", "Student");
        Participant omar = registrationController.handleAddParticipant("Omar Adel", "Student");
        Participant nadia = registrationController.handleAddParticipant("Nadia Tarek", "Staff");
        Participant karim = registrationController.handleAddParticipant("Karim Nabil", "Student");

        eventController.handlePolicyChange("Open (All Roles)");
        eventView.selectPolicyLabel("Open (All Roles)");
        registrationController.handleRegister(alice, demoEvent);
        registrationController.handleRegister(omar, demoEvent);
        registrationController.handleRegister(nadia, demoEvent);

        eventController.handlePolicyChange("Staff Priority Only");
        eventView.selectPolicyLabel("Staff Priority Only");
        registrationController.handleRegister(karim, demoEvent);

        eventController.handlePolicyChange("Open (All Roles)");
        eventView.selectPolicyLabel("Open (All Roles)");
        registrationController.handleCancel(alice, demoEvent);

        demoButton.setDisable(true);
        tabPane.getSelectionModel().select(1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
