package com.quizassistant_python;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        // Démarrer sur la page Accueil sans sidebar
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/quizassistant_python/fxml/Accueil.fxml")
        );
        Scene scene = new Scene(loader.load(), 1100, 720);
        scene.getStylesheets().add(
                getClass().getResource("/com/quizassistant_python/css/style.css").toExternalForm()
        );
        stage.setTitle("Quiz Assistant — Python");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    // ── Naviguer vers le MainLayout (après login) ──────────
    public static void ouvrirAppPrincipale() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/com/quizassistant_python/fxml/MainLayout.fxml")
            );
            Scene scene = new Scene(loader.load(), 1100, 1000);
            scene.getStylesheets().add(
                    MainApp.class.getResource("/com/quizassistant_python/css/style.css").toExternalForm()
            );
            primaryStage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ── Retour à l'accueil (après déconnexion) ─────────────
    public static void retourAccueil() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/com/quizassistant_python/fxml/Accueil.fxml")
            );
            Scene scene = new Scene(loader.load(), 1100, 720);
            scene.getStylesheets().add(
                    MainApp.class.getResource("/com/quizassistant_python/css/style.css").toExternalForm()
            );
            primaryStage.setScene(scene);
            primaryStage.setTitle("Quiz Assistant — Python");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}