package com.quizassistant_python.controller;
import com.quizassistant_python.MainApp;
import com.quizassistant_python.service.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Button    btnAccueil;
    @FXML private Button    btnCours;
    @FXML private Button    btnQuiz;
    @FXML private Button    btnDashboard;
    @FXML private Button    btnChatbot;
    @FXML private Label     labelEtudiant;

    private Button activeBtn;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Afficher le nom de l'étudiant connecté
        if (SessionManager.getInstance().estConnecte()) {
            labelEtudiant.setText("👤 " + SessionManager.getInstance().getNomComplet());
        }

        activeBtn = btnDashboard;
        btnDashboard.getStyleClass().add("nav-btn-active");
        loadPage("Dashboard");
    }

    @FXML public void showAccueil()   { navigate("Accueil",   btnAccueil); }
    @FXML public void showCours()     { navigate("Cours",     btnCours); }
    @FXML public void showQuiz()      { navigate("Quiz",      btnQuiz); }
    @FXML public void showDashboard() { navigate("Dashboard", btnDashboard); }
    @FXML public void showChatbot()   { navigate("Chatbot",   btnChatbot); }

    // ── Déconnexion ────────────────────────────────────────
    @FXML
    private void onDeconnecter() {
        SessionManager.getInstance().deconnecter();
        MainApp.retourAccueil();
    }

    private void navigate(String page, Button btn) {
        if (activeBtn != null)
            activeBtn.getStyleClass().remove("nav-btn-active");
        btn.getStyleClass().add("nav-btn-active");
        activeBtn = btn;
        loadPage(page);
    }

    private void loadPage(String page) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/quizassistant_python/fxml/" + page + ".fxml")
            );
            Node node = loader.load();
            contentArea.getChildren().setAll(node);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}