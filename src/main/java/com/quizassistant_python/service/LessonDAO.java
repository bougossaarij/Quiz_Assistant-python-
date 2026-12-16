package com.quizassistant_python.service;

import com.quizassistant_python.model.Lesson;
import com.quizassistant_python.util.LessonSerializer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LessonDAO {

    // ── CREATE ─────────────────────────────────────────────
    public static boolean ajouterLesson(Lesson lesson) {
        String sql = "INSERT INTO lessons (titre, sous_titre, categorie, contenu) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String contenuJson = LessonSerializer.blocksToJson(lesson.getBlocks());

            stmt.setString(1, lesson.getTitre());
            stmt.setString(2, lesson.getSousTitre());
            stmt.setString(3, lesson.getCategorie());
            stmt.setString(4, contenuJson);
            stmt.executeUpdate();
            System.out.println("✅ Leçon ajoutée : " + lesson.getTitre());
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── READ ALL ───────────────────────────────────────────
    public static List<Lesson> getToutesLessons() {
        List<Lesson> lessons = new ArrayList<>();
        String sql = "SELECT * FROM lessons ORDER BY date_creation ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lessons.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lessons;
    }

    // ── GET ALL TITRES (pour le ComboBox du quiz) ──────────
    public static List<String> getAllLessonTitles() {
        List<String> titres = new ArrayList<>();
        String sql = "SELECT titre FROM lessons ORDER BY date_creation ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                titres.add(rs.getString("titre"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return titres;
    }

    // ── READ BY CATEGORIE ──────────────────────────────────
    public static List<Lesson> getLessonsByCategorie(String categorie) {
        List<Lesson> lessons = new ArrayList<>();
        String sql = "SELECT * FROM lessons WHERE categorie = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categorie);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lessons.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lessons;
    }

    // ── UPDATE ─────────────────────────────────────────────
    public static boolean modifierLesson(Lesson lesson) {
        String sql = "UPDATE lessons SET titre=?, sous_titre=?, categorie=?, contenu=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String contenuJson = LessonSerializer.blocksToJson(lesson.getBlocks());

            stmt.setString(1, lesson.getTitre());
            stmt.setString(2, lesson.getSousTitre());
            stmt.setString(3, lesson.getCategorie());
            stmt.setString(4, contenuJson);
            stmt.setInt   (5, lesson.getId());
            stmt.executeUpdate();
            System.out.println("✅ Leçon modifiée : " + lesson.getTitre());
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── DELETE ─────────────────────────────────────────────
    public static boolean supprimerLesson(int id) {
        String sql = "DELETE FROM lessons WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("✅ Leçon supprimée id=" + id);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── VERIFIER si BD est vide ────────────────────────────
    public static boolean estVide() {
        String sql = "SELECT COUNT(*) FROM lessons";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1) == 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true;
    }

    // ── MAPPER ResultSet → Lesson ──────────────────────────
    private static Lesson mapResultSet(ResultSet rs) throws SQLException {
        Lesson lesson = new Lesson(
                rs.getString("titre"),
                rs.getString("sous_titre")
        );
        lesson.setId(rs.getInt("id"));
        lesson.setCategorie(rs.getString("categorie"));
        lesson.setContenu(rs.getString("contenu"));

        String contenuJson = rs.getString("contenu");
        if (contenuJson != null && !contenuJson.isEmpty()) {
            LessonSerializer.jsonToBlocks(contenuJson)
                    .forEach(b -> lesson.addBlock(b.getType(), b.getContent()));
        }
        return lesson;
    }
}