package com.quizassistant_python.controller;
import com.quizassistant_python.model.Etudiant;
import com.quizassistant_python.service.EtudiantDAO;
import com.quizassistant_python.service.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    // ── Tabs ───────────────────────────────────────────────
    @FXML private Button btnTabLogin;
    @FXML private Button btnTabInscription;

    // ── Login ──────────────────────────────────────────────
    @FXML private VBox          loginBox;
    @FXML private TextField     loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private Label         loginError;

    // ── Inscription ────────────────────────────────────────
    @FXML private VBox          inscriptionBox;
    @FXML private TextField     inscPrenom;
    @FXML private TextField     inscNom;
    @FXML private TextField     inscEmail;
    @FXML private PasswordField inscPassword;
    @FXML private PasswordField inscConfirm;
    @FXML private Label         inscError;
    @FXML private Label         inscSuccess;
    // ── Champs visibles (toggle) ───────────────────────────
    @FXML private TextField     loginPasswordVisible;
    @FXML private TextField     inscPasswordVisible;
    @FXML private TextField     inscConfirmVisible;
    @FXML private Button        btnToggleLogin;
    @FXML private Button        btnToggleInsc;
    @FXML private Button        btnToggleConfirm;

    // ── Toggle login password ──────────────────────────────
    @FXML
    private void toggleLoginPassword() {
        togglePassword(loginPassword, loginPasswordVisible, btnToggleLogin);
    }

    // ── Toggle inscription password ────────────────────────
    @FXML
    private void toggleInscPassword() {
        togglePassword(inscPassword, inscPasswordVisible, btnToggleInsc);
    }

    // ── Toggle confirm password ────────────────────────────
    @FXML
    private void toggleConfirmPassword() {
        togglePassword(inscConfirm, inscConfirmVisible, btnToggleConfirm);
    }

    // ── Méthode générique toggle ───────────────────────────
    private void togglePassword(PasswordField pf, TextField tf, Button btn) {
        if (pf.isVisible()) {
            // Afficher le texte
            tf.setText(pf.getText());
            pf.setVisible(false);  pf.setManaged(false);
            tf.setVisible(true);   tf.setManaged(true);
            btn.setText("🔒");
        } else {
            // Masquer le texte
            pf.setText(tf.getText());
            tf.setVisible(false);  tf.setManaged(false);
            pf.setVisible(true);   pf.setManaged(true);
            btn.setText("👁");
        }
    }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        showLogin();
    }

    // ── Switcher tabs ──────────────────────────────────────
    @FXML
    private void showLogin() {
        loginBox.setVisible(true);       loginBox.setManaged(true);
        inscriptionBox.setVisible(false); inscriptionBox.setManaged(false);
        btnTabLogin.getStyleClass().add("login-tab-active");
        btnTabInscription.getStyleClass().remove("login-tab-active");
        loginError.setText("");
    }

    @FXML
    private void showInscription() {
        inscriptionBox.setVisible(true);  inscriptionBox.setManaged(true);
        loginBox.setVisible(false);       loginBox.setManaged(false);
        btnTabInscription.getStyleClass().add("login-tab-active");
        btnTabLogin.getStyleClass().remove("login-tab-active");
        inscError.setText("");
        inscSuccess.setText("");
    }

    // ── Login ──────────────────────────────────────────────
    @FXML
    private void onLogin() {
        String email = loginEmail.getText().trim();
        String mdp = loginPassword.isVisible()
                ? loginPassword.getText().trim()
                : loginPasswordVisible.getText().trim();

        // Validation champs vides
        if (email.isEmpty() || mdp.isEmpty()) {
            loginError.setText("⚠️ Veuillez remplir tous les champs.");
            return;
        }

        // Tentative de connexion
        Etudiant etudiant = EtudiantDAO.login(email, mdp);
        if (etudiant != null) {
            SessionManager.getInstance().connecter(etudiant);
            ouvrirAppPrincipale();
        } else {
            loginError.setText("❌ Email ou mot de passe incorrect.");
        }
    }

    // ── Inscription ────────────────────────────────────────
    @FXML
    private void onInscrire() {
        String prenom  = inscPrenom.getText().trim();
        String nom     = inscNom.getText().trim();
        String email   = inscEmail.getText().trim();
        String mdp     = inscPassword.isVisible()
                ? inscPassword.getText().trim()
                : inscPasswordVisible.getText().trim();

        String confirm = inscConfirm.isVisible()
                ? inscConfirm.getText().trim()
                : inscConfirmVisible.getText().trim();

        inscError.setText("");
        inscSuccess.setText("");

        // Validations
        if (prenom.isEmpty() || nom.isEmpty() || email.isEmpty() || mdp.isEmpty()) {
            inscError.setText("⚠️ Veuillez remplir tous les champs.");
            return;
        }

        if (!mdp.equals(confirm)) {
            inscError.setText("❌ Les mots de passe ne correspondent pas.");
            return;
        }

        if (mdp.length() < 6) {
            inscError.setText("❌ Le mot de passe doit contenir au moins 6 caractères.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            inscError.setText("❌ Email invalide.");
            return;
        }

        if (EtudiantDAO.emailExiste(email)) {
            inscError.setText("❌ Cet email est déjà utilisé.");
            return;
        }

        // Inscription
        Etudiant etudiant = new Etudiant(nom, prenom, email, mdp);
        boolean ok = EtudiantDAO.inscrire(etudiant);
        if (ok) {
            // Connexion automatique après inscription réussie
            Etudiant etudiantConnecte = EtudiantDAO.login(email, mdp);
            if (etudiantConnecte != null) {
                SessionManager.getInstance().connecter(etudiantConnecte);
                ouvrirAppPrincipale();
            } else {
                inscSuccess.setText("✅ Compte créé ! Veuillez vous connecter.");
            }
        } else {
            inscError.setText("❌ Erreur lors de l'inscription.");
        }
    }

    // ── Ouvrir l'app principale après login ────────────────
    private void ouvrirAppPrincipale() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/quizassistant_python/fxml/MainLayout.fxml")
            );
            Scene scene = new Scene(loader.load(), 1100, 720);
            scene.getStylesheets().add(
                    getClass().getResource("/com/quizassistant_python/css/style.css").toExternalForm()
            );
            javafx.stage.Stage stage = (javafx.stage.Stage)
                    loginEmail.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quiz Assistant Python — " +
                    SessionManager.getInstance().getNomComplet());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // ── Retour à la page d'accueil ─────────────────────────────────
// À ajouter dans LoginController.java, avant la méthode ouvrirAppPrincipale()

    @FXML
    private void retourAccueil() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/quizassistant_python/fxml/Accueil.fxml")
            );
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                    getClass().getResource("/com/quizassistant_python/css/style.css").toExternalForm()
            );
            javafx.stage.Stage stage = (javafx.stage.Stage)
                    loginEmail.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quiz Assistant Python — Accueil");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}