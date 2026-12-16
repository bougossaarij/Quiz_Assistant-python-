package com.quizassistant_python.controller;

import com.quizassistant_python.MainApp;
import com.quizassistant_python.service.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class AccueilController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    // ── Bouton "Se connecter" navbar ───────────────────────
    @FXML
    private void onSeConnecter() {
        ouvrirLogin();
    }

    // ── Cards → redirige vers login si non connecté ────────
    @FXML
    private void onCours() {
        if (SessionManager.getInstance().estConnecte()) {
            MainApp.ouvrirAppPrincipale();
        } else {
            ouvrirLogin();
        }
    }

    @FXML
    private void onQuiz() {
        if (SessionManager.getInstance().estConnecte()) {
            MainApp.ouvrirAppPrincipale();
        } else {
            ouvrirLogin();
        }
    }

    @FXML
    private void onChatbot() {
        if (SessionManager.getInstance().estConnecte()) {
            MainApp.ouvrirAppPrincipale();
        } else {
            ouvrirLogin();
        }
    }

    // ── Ouvrir la page Login ───────────────────────────────
    private void ouvrirLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/quizassistant_python/fxml/Login.fxml")
            );
            Scene scene = new Scene(loader.load(), 1100, 720);
            scene.getStylesheets().add(
                    getClass().getResource("/com/quizassistant_python/css/style.css").toExternalForm()
            );
            MainApp.getPrimaryStage().setScene(scene);
            MainApp.getPrimaryStage().setTitle("Quiz Assistant — Connexion");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}