package org.mystic.amthauer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class AmthauerTest extends Application {

    private Controller controller;

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        Parent root = loader.load();
        controller = loader.getController();

        primaryStage.initStyle(StageStyle.UNDECORATED);
        primaryStage.setTitle("Amthauer Test");
        primaryStage.setScene(new Scene(root, 1100, 900));
        primaryStage.show();
    }

    @Override
    public void stop() throws IOException {
        if (controller != null) {
            controller.close();
        }
    }
}
