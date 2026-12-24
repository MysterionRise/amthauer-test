package org.mystic.amthauer;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Drives the real window through the whole test, with the time limits cut to a fraction of a second. */
@Timeout(30)
class UiFlowTest {

    private static final Duration SHORT = Duration.millis(200);

    @TempDir
    private Path directory;

    private final CountDownLatch finished = new CountDownLatch(1);
    private FXMLLoader loader;
    private Stage stage;

    @BeforeAll
    static void startJavaFx() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        assertTrue(started.await(20, TimeUnit.SECONDS), "JavaFX did not start");
        Platform.setImplicitExit(false);
    }

    @AfterEach
    void closeWindow() throws Exception {
        onFxThread(() -> {
            loader.<Controller>getController().close();
            stage.close();
            return null;
        });
    }

    @Test
    void runsThroughAllSectionsOnTimersAlone() throws Exception {
        List<String> titles = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        onFxThread(() -> {
            open(directory);
            Button next = find("nextStep");
            Label title = find("testName");
            title.visibleProperty().addListener((property, before, tasksShown) -> {
                if (tasksShown) {
                    titles.add(title.getText());
                    if (next.isVisible()) {
                        problems.add("next button is visible during " + title.getText());
                    }
                    Platform.runLater(() -> answerFirstTask("5"));
                }
            });
            next.visibleProperty().addListener((property, before, instructionsShown) -> {
                if (instructionsShown) {
                    Platform.runLater(() -> click(next));
                }
            });
            this.<TextField>find("userName").setText("Анна");
            click(find("startTestButton"));
            return null;
        });

        assertTrue(finished.await(20, TimeUnit.SECONDS), "the test did not finish");
        // A leftover timer would still fire within this time.
        Thread.sleep((long) SHORT.toMillis() * 2);

        assertEquals(TestContent.SECTIONS.stream().map(Section::title).toList(), titles);
        assertEquals(List.of(), problems);

        List<String> lines = Files.readAllLines(onlyFile());
        assertEquals(101, lines.size(), "header and 100 answers");
        assertEquals("1,5,true", lines.get(1));
        assertEquals("2,,false", lines.get(2));
        assertEquals("121,5,false", lines.get(61));
        assertEquals("160,,false", lines.get(100));
    }

    @Test
    void doesNotStartWithoutAName() throws Exception {
        onFxThread(() -> {
            open(directory);
            this.<TextField>find("userName").setText("  ");
            click(find("startTestButton"));
            assertFalse(find("nextStep").isVisible());
            return null;
        });
        try (var files = Files.list(directory)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void reportsWhenResultsCannotBeSaved() throws Exception {
        onFxThread(() -> {
            open(directory.resolve("missing"));
            this.<TextField>find("userName").setText("Анна");
            click(find("startTestButton"));
            assertFalse(find("nextStep").isVisible());
            List<Window> dialogs = Window.getWindows().stream().filter(window -> window != stage).toList();
            assertEquals(1, dialogs.size());
            dialogs.getFirst().hide();
            return null;
        });
    }

    private void open(Path resultsDirectory) throws IOException {
        List<Section> sections = TestContent.SECTIONS.stream()
                .map(section -> new Section(section.instructions(), SHORT, section.figures(), section.blocks()))
                .toList();
        loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        loader.setControllerFactory(type -> new Controller(sections, resultsDirectory, finished::countDown));
        stage = new Stage();
        stage.setScene(new Scene(loader.<Parent>load(), 1100, 900));
        stage.show();
    }

    private void answerFirstTask(String answer) {
        TextField field = this.<Pane>find("content").getChildren().stream()
                .filter(node -> node instanceof TextField && node.isVisible())
                .map(TextField.class::cast)
                .findFirst().orElseThrow();
        field.setText("abc");
        field.setText(field.getText() + answer);
    }

    @SuppressWarnings("unchecked")
    private <T extends Node> T find(String id) {
        return (T) loader.getNamespace().get(id);
    }

    private static void click(Node node) {
        Event.fireEvent(node, new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, true, false, true, null));
    }

    private Path onlyFile() throws IOException {
        try (var files = Files.list(directory)) {
            List<Path> all = files.toList();
            assertEquals(1, all.size());
            return all.getFirst();
        }
    }

    private static <T> T onFxThread(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }
}
