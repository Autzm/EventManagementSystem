package com.eventapp;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        AppRouter.setStage(primaryStage);
        AppRouter.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
