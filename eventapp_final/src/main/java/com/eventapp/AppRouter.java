package com.eventapp;

import com.eventapp.model.User;
import com.eventapp.view.DashboardView;
import com.eventapp.view.LoginView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppRouter {

    private static Stage stage;
    public static User currentUser;

    public static void setStage(Stage s) { stage = s; }

    public static void showLogin() {
        stage.setScene(createScene(new LoginView(), 780, 660));
        stage.setTitle("Event Management System — Login");
        stage.show();
    }

    public static void showDashboard() {
        stage.setScene(createScene(new DashboardView(currentUser), 1200, 780));
        stage.setTitle("Dashboard — " + currentUser.role.toUpperCase());
    }

    public static void logout() {
        currentUser = null;
        showLogin();
    }

    private static Scene createScene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        String css = AppRouter.class.getResource("/style.css").toExternalForm();
        scene.getStylesheets().add(css);
        return scene;
    }
}
