package com.quizassistant_python.service;
import com.quizassistant_python.model.QuizQuestion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizDAO {

    // ── CREATE ─────────────────────────────────────────────
    public static boolean ajouterQuestion(QuizQuestion q) {
        String sql = """
            INSERT INTO quiz_questions 
            (enonce, choix_a, choix_b, choix_c, choix_d, bonne_reponse, explication, categorie, difficulte)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, q.getQuestion());
            stmt.setString(2, q.getChoixA());
            stmt.setString(3, q.getChoixB());
            stmt.setString(4, q.getChoixC());
            stmt.setString(5, q.getChoixD());
            stmt.setInt   (6, q.getCorrectIndex());
            stmt.setString(7, q.getExplication());
            stmt.setString(8, q.getChapitre());
            stmt.setString(9, q.getDifficulte());
            stmt.executeUpdate();
            System.out.println("✅ Question ajoutée : " + q.getQuestion());
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── READ ALL ───────────────────────────────────────────
    public static List<QuizQuestion> getToutesQuestions() {
        List<QuizQuestion> questions = new ArrayList<>();
        String sql = "SELECT * FROM quiz_questions ORDER BY categorie";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                questions.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questions;
    }

    // ── READ BY CATEGORIE ──────────────────────────────────
    public static List<QuizQuestion> getQuestionsByCategorie(String categorie) {
        List<QuizQuestion> questions = new ArrayList<>();
        String sql = "SELECT * FROM quiz_questions WHERE categorie = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categorie);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                questions.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questions;
    }

    // ── UPDATE ─────────────────────────────────────────────
    public static boolean modifierQuestion(QuizQuestion q) {
        String sql = """
            UPDATE quiz_questions 
            SET enonce=?, choix_a=?, choix_b=?, choix_c=?, choix_d=?,
                bonne_reponse=?, explication=?, categorie=?, difficulte=?
            WHERE id=?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, q.getQuestion());
            stmt.setString(2, q.getChoixA());
            stmt.setString(3, q.getChoixB());
            stmt.setString(4, q.getChoixC());
            stmt.setString(5, q.getChoixD());
            stmt.setInt   (6, q.getCorrectIndex());
            stmt.setString(7, q.getExplication());
            stmt.setString(8, q.getChapitre());
            stmt.setString(9, q.getDifficulte());
            stmt.setInt   (10, q.getId());
            stmt.executeUpdate();
            System.out.println("✅ Question modifiée id=" + q.getId());
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── DELETE ─────────────────────────────────────────────
    public static boolean supprimerQuestion(int id) {
        String sql = "DELETE FROM quiz_questions WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("✅ Question supprimée id=" + id);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── SAUVEGARDER RESULTAT ───────────────────────────────
    public static boolean sauvegarderResultat(String categorie, int score, int total, int etudiantId) {
        String sql = "INSERT INTO quiz_resultats (categorie, score, total, etudiant_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categorie);
            stmt.setInt   (2, score);
            stmt.setInt   (3, total);
            stmt.setInt   (4, etudiantId);
            stmt.executeUpdate();
            System.out.println("✅ Résultat sauvegardé pour étudiant id=" + etudiantId);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── MAPPER ResultSet → QuizQuestion ───────────────────
    private static QuizQuestion mapResultSet(ResultSet rs) throws SQLException {
        return new QuizQuestion(
                rs.getInt   ("id"),
                rs.getString("enonce"),
                rs.getString("choix_a"),
                rs.getString("choix_b"),
                rs.getString("choix_c"),
                rs.getString("choix_d"),
                rs.getInt   ("bonne_reponse"),
                rs.getString("explication"),
                rs.getString("categorie"),
                rs.getString("difficulte")
        );
    }
    // ── Total quizzes joués ────────────────────────────
    public static int getTotalQuizzes(int etudiantId) {
        String sql = "SELECT COUNT(*) FROM quiz_resultats WHERE etudiant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, etudiantId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public static int getTotalScore(int etudiantId) {
        String sql = "SELECT SUM(score) FROM quiz_resultats WHERE etudiant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, etudiantId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public static int getTotalQuestions(int etudiantId) {
        String sql = "SELECT SUM(total) FROM quiz_resultats WHERE etudiant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, etudiantId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public static double getTauxReussiteParCategorie(String categorie, int etudiantId) {
        String sql = "SELECT SUM(score), SUM(total) FROM quiz_resultats WHERE categorie = ? AND etudiant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categorie);
            stmt.setInt(2, etudiantId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int s = rs.getInt(1);
                int t = rs.getInt(2);
                if (t > 0) return (s * 100.0) / t;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ── Supprimer tous les résultats ───────────────────
    public static boolean supprimerTousResultats() {
        String sql = "DELETE FROM quiz_resultats";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("✅ Résultats supprimés");
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}
