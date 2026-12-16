package com.quizassistant_python.controller;
import com.quizassistant_python.service.QuizDAO;
import com.quizassistant_python.service.SessionManager;
import com.quizassistant_python.service.StatsManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import com.quizassistant_python.service.LessonDAO;
import java.util.List;
import javafx.scene.layout.HBox;
import java.net.URL;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {
    @FXML private VBox chapitresContainer;
    @FXML private Label kpiQuizzes;
    @FXML private Label kpiRate;
    @FXML private Label kpiScore;
    @FXML private Label kpiNiveau;

    private final StatsManager stats = StatsManager.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refreshStats();
    }

    private void refreshStats() {
        int etudiantId = SessionManager.getInstance().getEtudiant().getId();

        int    totalQuizzes   = QuizDAO.getTotalQuizzes(etudiantId);
        int    totalScore     = QuizDAO.getTotalScore(etudiantId);
        int    totalQuestions = QuizDAO.getTotalQuestions(etudiantId);
        double rate           = totalQuestions > 0 ? (totalScore * 100.0 / totalQuestions) : 0;

        kpiQuizzes.setText(String.valueOf(totalQuizzes));
        kpiScore.setText(totalScore + " / " + totalQuestions);
        kpiRate.setText(String.format("%.1f%%", rate));
        kpiNiveau.setText(getNiveau(rate));

        // ── Charger chapitres dynamiquement depuis la BD ───
        chapitresContainer.getChildren().clear();
        List<String> titres = LessonDAO.getAllLessonTitles();

        String[] colors = {"#10B981", "#3B82F6", "#8B5CF6", "#F97316", "#EF4444",
                "#06B6D4", "#EC4899", "#84CC16", "#F59E0B", "#6366F1"};
        int colorIndex = 0;

        for (String titre : titres) {
            double pct = QuizDAO.getTauxReussiteParCategorie(titre, etudiantId);
            String color = colors[colorIndex % colors.length];
            colorIndex++;

            // ── Créer la ligne de progression ─────────────
            VBox row = new VBox(8);
            row.getStyleClass().add("chapter-progress-row");

            // Header : nom + pourcentage
            HBox header = new HBox();
            header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            HBox left = new HBox(8);
            left.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            Label dot = new Label("●");
            dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
            Label name = new Label(titre);
            name.getStyleClass().add("chapter-title");
            left.getChildren().addAll(dot, name);

            javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

            Label pctLabel = new Label(String.format("%.0f%%", pct));
            pctLabel.getStyleClass().add("chapter-percentage");

            header.getChildren().addAll(left, spacer, pctLabel);

            // ProgressBar
            ProgressBar pb = new ProgressBar(pct / 100.0);
            pb.setMaxWidth(Double.MAX_VALUE);
            pb.getStyleClass().add("pb-custom");
            pb.getStyleClass().removeAll("pb-low", "pb-mid", "pb-high");
            if      (pct >= 75) pb.getStyleClass().add("pb-high");
            else if (pct >= 40) pb.getStyleClass().add("pb-mid");
            else                pb.getStyleClass().add("pb-low");

            row.getChildren().addAll(header, pb);
            chapitresContainer.getChildren().add(row);
        }
    }

    private void setChapitreUI(ProgressBar pb, Label lbl, String chapitre, int etudiantId) {
        double pct = QuizDAO.getTauxReussiteParCategorie(chapitre, etudiantId);
        System.out.println("📊 Chapitre: " + chapitre + " | etudiantId: " + etudiantId + " | pct: " + pct);
        pb.setProgress(pct / 100.0);
        lbl.setText(String.format("%.0f%%", pct));
        pb.getStyleClass().removeAll("pb-low", "pb-mid", "pb-high");
        if      (pct >= 75) pb.getStyleClass().add("pb-high");
        else if (pct >= 40) pb.getStyleClass().add("pb-mid");
        else                pb.getStyleClass().add("pb-low");
    }

    private String getNiveau(double rate) {
        if (rate >= 85) return "🌟 Expert";
        if (rate >= 70) return "🥇 Avancé";
        if (rate >= 50) return "📚 Intermédiaire";
        if (rate >= 30) return "🌱 Débutant";
        return "—";
    }

    @FXML
    private void onReset() {
        QuizDAO.supprimerTousResultats();
        stats.reset();
        refreshStats();
    }
}