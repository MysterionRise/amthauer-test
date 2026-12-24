package org.mystic.amthauer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Leads the participant through the sections. Each one starts with an instruction screen, which the participant leaves
 * with the "next" button, and continues with a task screen, which only the timer ends.
 */
public class Controller implements Closeable {

    private static final double LEFT = 50;
    private static final double ROW_HEIGHT = 100;
    private static final double LABEL_WIDTH = 700;
    private static final double FIELD_WIDTH = 300;
    private static final double FIGURE_LEFT = 14;
    private static final double FIGURE_WIDTH = 1000;
    private static final double INSTRUCTION_HEIGHT = 600;
    private static final double INSTRUCTION_HEIGHT_WITH_EXAMPLE = 100;

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private Pane content;
    @FXML
    private TextField userName;
    @FXML
    private Button startTestButton;
    @FXML
    private Button nextStep;
    @FXML
    private Label testName;
    @FXML
    private TextArea instructionText;
    @FXML
    private TextArea instructionText2;

    private final List<Section> sections;
    private final Path resultsDirectory;
    private final Runnable onFinish;

    /** Nodes that belong to the current screen only. */
    private final List<Node> screenNodes = new ArrayList<>();
    private final Map<Integer, TextField> answerFields = new LinkedHashMap<>();

    private int currentSection;
    private Timeline timer;
    private ResultWriter results;

    public Controller() {
        this(TestContent.SECTIONS, Path.of(""), Platform::exit);
    }

    Controller(List<Section> sections, Path resultsDirectory, Runnable onFinish) {
        this.sections = sections;
        this.resultsDirectory = resultsDirectory;
        this.onFinish = onFinish;
    }

    @FXML
    private void closeWindow() {
        onFinish.run();
    }

    @FXML
    private void startTest() {
        String name = userName.getText();
        if (name.isBlank()) {
            return;
        }
        try {
            results = ResultWriter.create(resultsDirectory, name, LocalDateTime.now());
        } catch (IOException e) {
            showError("Не удалось создать файл с результатами", e, () -> { });
            return;
        }
        userName.setVisible(false);
        startTestButton.setDisable(true);
        showInstructions();
    }

    @FXML
    private void nextStep() {
        showTasks();
    }

    private void showInstructions() {
        clearScreen();
        Section.Instructions instructions = sections.get(currentSection).instructions();
        testName.setVisible(false);
        nextStep.setVisible(true);
        instructionText.setText(instructions.text());
        instructionText.setVisible(true);
        if (instructions.hasExample()) {
            instructionText.setPrefHeight(INSTRUCTION_HEIGHT_WITH_EXAMPLE);
            addFigure(instructions.example());
            instructionText2.setText(instructions.details());
            instructionText2.setVisible(true);
        } else {
            instructionText.setPrefHeight(INSTRUCTION_HEIGHT);
        }
    }

    private void showTasks() {
        clearScreen();
        Section section = sections.get(currentSection);
        nextStep.setVisible(false);
        instructionText.setVisible(false);
        instructionText2.setVisible(false);
        testName.setText(section.title());
        testName.setVisible(true);
        section.figures().forEach(this::addFigure);
        section.blocks().forEach(this::addTasks);

        timer = new Timeline(new KeyFrame(section.duration(), event -> finishSection()));
        timer.play();
    }

    private void finishSection() {
        currentSection++;
        Runnable next = currentSection < sections.size() ? this::showInstructions : onFinish;
        try {
            for (Map.Entry<Integer, TextField> answer : answerFields.entrySet()) {
                results.write(answer.getKey(), answer.getValue().getText());
            }
            results.flush();
        } catch (IOException e) {
            showError("Не удалось сохранить ответы", e, next);
            return;
        }
        next.run();
    }

    private void clearScreen() {
        content.getChildren().removeAll(screenNodes);
        screenNodes.clear();
        answerFields.clear();
        scrollPane.setVvalue(0);
    }

    private void addFigure(Section.Figure figure) {
        String url = Objects.requireNonNull(getClass().getResource(figure.resource()), figure.resource()).toExternalForm();
        ImageView view = new ImageView(new Image(url));
        view.setLayoutX(FIGURE_LEFT);
        view.setLayoutY(figure.y());
        view.setFitWidth(FIGURE_WIDTH);
        view.setFitHeight(figure.maxHeight());
        view.setPreserveRatio(true);
        view.setSmooth(true);
        addToScreen(view);
    }

    private void addTasks(Section.TaskBlock block) {
        for (int i = 0; i < block.labels().size(); i++) {
            double y = block.y() + ROW_HEIGHT * (i + 1);

            Label label = new Label(block.labels().get(i));
            label.setPrefWidth(LABEL_WIDTH);
            label.setLayoutX(LEFT);
            label.setLayoutY(y);
            addToScreen(label);

            TextField field = new TextField();
            field.setTextFormatter(new TextFormatter<>(Controller::digitsOnly));
            field.setPrefWidth(FIELD_WIDTH);
            field.setLayoutX(LEFT);
            field.setLayoutY(y + block.fieldOffset());
            addToScreen(field);
            answerFields.put(block.firstTask() + i, field);
        }
    }

    private void addToScreen(Node node) {
        screenNodes.add(node);
        content.getChildren().add(node);
    }

    private static TextFormatter.Change digitsOnly(TextFormatter.Change change) {
        return change.getControlNewText().chars().allMatch(Character::isDigit) ? change : null;
    }

    /** Does not block, because a timer event is not allowed to wait for a dialog. */
    private void showError(String message, IOException cause, Runnable afterClose) {
        Alert alert = new Alert(Alert.AlertType.ERROR, cause.toString());
        alert.setHeaderText(message);
        alert.initOwner(content.getScene().getWindow());
        alert.setOnHidden(event -> afterClose.run());
        alert.show();
    }

    @Override
    public void close() throws IOException {
        if (timer != null) {
            timer.stop();
        }
        if (results != null) {
            results.close();
        }
    }
}
