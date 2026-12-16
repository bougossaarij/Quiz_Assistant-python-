package com.quizassistant_python.service;

import com.quizassistant_python.model.Etudiant;

import java.sql.*;

public class EtudiantDAO {

    // ── INSCRIPTION ────────────────────────────────────────
    public static boolean inscrire(Etudiant etudiant) {
        String sql = "INSERT INTO etudiant (nom, prenom, email, mot_de_passe) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, etudiant.getNom());
            stmt.setString(2, etudiant.getPrenom());
            stmt.setString(3, etudiant.getEmail());
            stmt.setString(4, etudiant.getMotDePasse());
            stmt.executeUpdate();
            System.out.println("✅ Étudiant inscrit : " + etudiant.getNomComplet());
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("⚠️ Email déjà utilisé !");
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── LOGIN ──────────────────────────────────────────────
    public static Etudiant login(String email, String motDePasse) {
        String sql = "SELECT * FROM etudiant WHERE email = ? AND mot_de_passe = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, motDePasse);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Etudiant e = new Etudiant(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("mot_de_passe")
                );
                System.out.println("✅ Connexion réussie : " + e.getNomComplet());
                return e;
            } else {
                System.out.println("❌ Email ou mot de passe incorrect");
                return null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ── EMAIL EXISTE ? ─────────────────────────────────────
    public static boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM etudiant WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}