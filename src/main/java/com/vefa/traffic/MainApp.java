package com.vefa.traffic;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/com/vefa/traffic/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("Traffic Density Prediction");
        stage.setScene(scene);
        stage.setFullScreen(true); // Start in fullscreen
        // stage.setResizable(false); // Uncomment if you want to lock window size
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
