package com.example.test_student_management.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class StudentApplication extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Student Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        switchScene("login-view.fxml", "Login");
        stage.show();
    }

    public static void switchScene(String fxmlFile, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                StudentApplication.class.getResource(
                        "/com/example/test_student_management/" + fxmlFile));
        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("Student Management System – " + title);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
