package com.quizassistant_python.controller;
import com.quizassistant_python.model.QuizQuestion;
import com.quizassistant_python.service.LessonDAO;
import com.quizassistant_python.service.QuizDAO;
import com.quizassistant_python.service.SessionManager;
import com.quizassistant_python.service.QuizService;
import com.quizassistant_python.service.StatsManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.util.*;

public class QuizController implements Initializable {

    // ── Page démarrage ───────────────────────────────────────────────────
    @FXML private VBox              startBox;
    @FXML private ComboBox<String>  chapitreCombo;
    @FXML private RadioButton       rb5, rb10, rb15;

    // CORRECTION : Séparation du conteneur HBox et du composant textuel Label
    @FXML private HBox              progressBox;
    @FXML private Label             labelLoading;

    // ── Page quiz ────────────────────────────────────────────────────────
    @FXML private VBox              quizBox;
    @FXML private Label             labelChapitre;
    @FXML private Label             labelProgress;
    @FXML private Label             labelScore;
    @FXML private Label             labelQuestion;
    @FXML private Label             labelExplication;
    @FXML private Label             labelResultat;
    @FXML private Label             labelMessage;
    @FXML private ProgressBar       progressBar;
    @FXML private Button            btnOpt0, btnOpt1, btnOpt2, btnOpt3;
    @FXML private Button            btnSuivant;
    @FXML private VBox              explicationBox;
    @FXML private VBox              resultBox;
    @FXML private VBox              optionsBox;

    private List<QuizQuestion>      questions    = new ArrayList<>();
    private Map<String, int[]>      statsSession = new HashMap<>();
    private int                     currentIndex = 0;
    private int                     score        = 0;

    private final QuizService       quizService  = new QuizService();
    private final StatsManager      stats        = StatsManager.getInstance();
    private ObservableList<String>  chapitresList;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Charge dynamiquement les titres des leçons depuis la BD
        chapitresList = FXCollections.observableArrayList(LessonDAO.getAllLessonTitles());
        chapitreCombo.setItems(chapitresList);

        if (!chapitresList.isEmpty()) {
            chapitreCombo.getSelectionModel().selectFirst();
        }
        rb10.setSelected(true); // 10 questions par défaut
    }

    // ── Démarrer le quiz ─────────────────────────────────────────────────
    @FXML
    private void onDemarrer() {
        String chapitre = chapitreCombo.getValue();
        int nombre = rb5.isSelected() ? 5 : rb15.isSelected() ? 15 : 10;

        // CORRECTION : On affiche tout le conteneur de progression (icône + texte)
        if (progressBox != null) {
            progressBox.setVisible(true);
            progressBox.setManaged(true);
        }
        labelLoading.setText("Génération des questions par l'IA...");

        // Générer questions en arrière-plan
        Thread thread = new Thread(() -> {
            try {
                List<QuizQuestion> generated = quizService.generateQuestions(chapitre, nombre);

                Platform.runLater(() -> {
                    questions    = generated;
                    currentIndex = 0;
                    score        = 0;
                    initSessionStats();

                    // CORRECTION : On masque le conteneur global
                    if (progressBox != null) {
                        progressBox.setVisible(false);
                        progressBox.setManaged(false);
                    }

                    // Passer à la page quiz
                    startBox.setVisible(false);
                    startBox.setManaged(false);
                    quizBox.setVisible(true);
                    quizBox.setManaged(true);

                    // Nettoyage textuel : Plus besoin de l'émoji brut "🐍 "
                    labelChapitre.setText(chapitre);
                    showQuestion();
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    labelLoading.setText("Erreur : " + e.getMessage());
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // ── Init stats session ───────────────────────────────────────────────
    private void initSessionStats() {
        statsSession.clear();
        for (String chap : chapitresList) {
            statsSession.put(chap, new int[]{0, 0});
        }
    }

    // ── Afficher question ────────────────────────────────────────────────
    private void showQuestion() {
        if (currentIndex >= questions.size()) {
            showResult();
            return;
        }

        QuizQuestion q = questions.get(currentIndex);

        labelProgress.setText((currentIndex + 1) + " / " + questions.size());
        progressBar.setProgress((double) currentIndex / questions.size());
        labelScore.setText("Score : " + score);
        labelQuestion.setText(q.getQuestion());

        List<Button> btns = List.of(btnOpt0, btnOpt1, btnOpt2, btnOpt3);
        for (int i = 0; i < btns.size(); i++) {
            btns.get(i).setText(q.getOptions().get(i));
            btns.get(i).setDisable(false);
            btns.get(i).getStyleClass().removeAll("quiz-option-correct", "quiz-option-wrong");
            if (!btns.get(i).getStyleClass().contains("quiz-option"))
                btns.get(i).getStyleClass().add("quiz-option");
        }

        explicationBox.setVisible(false);
        explicationBox.setManaged(false);
        btnSuivant.setVisible(false);
        btnSuivant.setManaged(false);
        resultBox.setVisible(false);
        resultBox.setManaged(false);
        optionsBox.setVisible(true);
        optionsBox.setManaged(true);
    }

    // ── Recharge les chapitres depuis la BD ──────────────────────────────
    private void refreshChapitres() {
        String selected = chapitreCombo.getValue();
        chapitresList.setAll(LessonDAO.getAllLessonTitles());

        // Resélectionne le précédent si toujours disponible
        if (selected != null && chapitresList.contains(selected)) {
            chapitreCombo.setValue(selected);
        } else if (!chapitresList.isEmpty()) {
            chapitreCombo.getSelectionModel().selectFirst();
        }
    }

    // ── Sélection option ─────────────────────────────────────────────────
    @FXML
    private void onOptionSelected(javafx.event.ActionEvent event) {
        Button clicked = (Button) event.getSource();
        int selected   = Integer.parseInt(clicked.getUserData().toString());
        int correct    = questions.get(currentIndex).getCorrectIndex();
        String chap    = questions.get(currentIndex).getChapitre();

        List<Button> btns = List.of(btnOpt0, btnOpt1, btnOpt2, btnOpt3);
        btns.forEach(b -> b.setDisable(true));

        btns.get(correct).getStyleClass().add("quiz-option-correct");

        statsSession.computeIfAbsent(chap, k -> new int[]{0, 0});
        statsSession.get(chap)[1]++;

        if (selected == correct) {
            statsSession.get(chap)[0]++;
            score++;
            labelScore.setText("Score : " + score);
        } else {
            clicked.getStyleClass().add("quiz-option-wrong");
        }

        labelExplication.setText(questions.get(currentIndex).getExplication());
        explicationBox.setVisible(true);
        explicationBox.setManaged(true);
        btnSuivant.setVisible(true);
        btnSuivant.setManaged(true);
    }

    // ── Suivant ──────────────────────────────────────────────────────────
    @FXML
    private void onSuivant() {
        currentIndex++;
        showQuestion();
    }

    // ── Résultat ─────────────────────────────────────────────────────────
    private void showResult() {
        stats.recordQuizResult(score, questions.size(), statsSession);

        // Sauvegarder le résultat en BD pour TOUS les utilisateurs connectés
        if (SessionManager.getInstance().estConnecte()) {
            int etudiantId = SessionManager.getInstance().getEtudiant().getId();
            QuizDAO.sauvegarderResultat(
                    chapitreCombo.getValue(),
                    score,
                    questions.size(),
                    etudiantId
            );
        }
        optionsBox.setVisible(false);
        optionsBox.setManaged(false);
        explicationBox.setVisible(false);
        explicationBox.setManaged(false);
        btnSuivant.setVisible(false);
        btnSuivant.setManaged(false);
        resultBox.setVisible(true);
        resultBox.setManaged(true);

        labelResultat.setText("Score final : " + score + " / " + questions.size());

        double ratio = (double) score / questions.size();
        if      (ratio >= 0.8) labelMessage.setText("Excellent ! Très bonne maîtrise de Python !");
        else if (ratio >= 0.6) labelMessage.setText("Bien ! Revoyez quelques notions.");
        else if (ratio >= 0.4) labelMessage.setText("Moyen. Relisez le cours et réessayez !");
        else                   labelMessage.setText("Courage ! Revenez sur les leçons Python.");
    }

    // ── Recommencer même quiz ────────────────────────────────────────────
    @FXML
    private void onRestart() {
        currentIndex = 0;
        score        = 0;
        initSessionStats();
        Collections.shuffle(questions);
        showQuestion();
    }

    // ── Nouveau quiz (retour accueil quiz) ───────────────────────────────
    @FXML
    private void onNouveauQuiz() {
        refreshChapitres();
        quizBox.setVisible(false);
        quizBox.setManaged(false);
        startBox.setVisible(true);
        startBox.setManaged(true);

        // CORRECTION : Réinitialisation propre à l'état d'origine
        labelLoading.setText("Génération des questions par l'IA...");
        if (progressBox != null) {
            progressBox.setVisible(false);
            progressBox.setManaged(false);
        }
    }
}