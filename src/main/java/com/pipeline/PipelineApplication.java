package com.pipeline;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class PipelineApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(PipelineApplication.class.getResource("/com/pipeline/view/dashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1180, 760);
        scene.getStylesheets().add(PipelineApplication.class.getResource("/com/pipeline/view/css/app.css").toExternalForm());
        stage.setTitle("Visualiseur pédagogique JavaFX");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
