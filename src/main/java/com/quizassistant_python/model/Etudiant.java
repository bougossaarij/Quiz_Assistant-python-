package com.quizassistant_python.model;

public class Etudiant {

    private int    id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;

    // ── Constructeur vide (JDBC) ───────────────────────────
    public Etudiant() {}

    // ── Constructeur inscription ───────────────────────────
    public Etudiant(String nom, String prenom, String email, String motDePasse) {
        this.nom        = nom;
        this.prenom     = prenom;
        this.email      = email;
        this.motDePasse = motDePasse;
    }

    // ── Constructeur complet BD ────────────────────────────
    public Etudiant(int id, String nom, String prenom, String email, String motDePasse) {
        this.id         = id;
        this.nom        = nom;
        this.prenom     = prenom;
        this.email      = email;
        this.motDePasse = motDePasse;
    }

    // ── Getters / Setters ──────────────────────────────────
    public int    getId()                      { return id; }
    public void   setId(int id)                { this.id = id; }

    public String getNom()                     { return nom; }
    public void   setNom(String nom)           { this.nom = nom; }

    public String getPrenom()                  { return prenom; }
    public void   setPrenom(String prenom)     { this.prenom = prenom; }

    public String getEmail()                   { return email; }
    public void   setEmail(String email)       { this.email = email; }

    public String getMotDePasse()              { return motDePasse; }
    public void   setMotDePasse(String mdp)    { this.motDePasse = mdp; }

    // ── Nom complet ────────────────────────────────────────
    public String getNomComplet() {
        return prenom + " " + nom;
    }
}