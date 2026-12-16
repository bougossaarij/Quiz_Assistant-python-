package com.quizassistant_python.service;

import com.quizassistant_python.model.Etudiant;

public class SessionManager {

    private static SessionManager instance;
    private Etudiant etudiantConnecte = null;

    // ── Singleton ──────────────────────────────────────────
    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // ── Connexion ──────────────────────────────────────────
    public void connecter(Etudiant etudiant) {
        this.etudiantConnecte = etudiant;
        System.out.println("🔓 Session ouverte : " + etudiant.getNomComplet());
    }

    // ── Déconnexion ────────────────────────────────────────
    public void deconnecter() {
        System.out.println("🔒 Session fermée : " + etudiantConnecte.getNomComplet());
        this.etudiantConnecte = null;
    }

    // ── Vérifications ──────────────────────────────────────
    public boolean estConnecte() {
        return etudiantConnecte != null;
    }

    public Etudiant getEtudiant() {
        return etudiantConnecte;
    }

    public String getNomComplet() {
        return etudiantConnecte != null ? etudiantConnecte.getNomComplet() : "";
    }
}