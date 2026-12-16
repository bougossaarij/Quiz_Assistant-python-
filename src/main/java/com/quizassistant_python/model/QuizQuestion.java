package com.quizassistant_python.model;
import java.util.Arrays;
import java.util.List;

public class QuizQuestion {

    // ── Champs BD ──────────────────────────────────────────
    private int    id;
    private String question;
    private String choixA;
    private String choixB;
    private String choixC;
    private String choixD;
    private int    correctIndex;
    private String explication;
    private String chapitre;
    private String difficulte;

    // ── Constructeur vide (pour JDBC) ──────────────────────
    public QuizQuestion() {}

    // ── Constructeur compatibilité avec ton ancien code ────
    public QuizQuestion(String question, List<String> options,
                        int correctIndex, String explication, String chapitre) {
        this.question     = question;
        this.choixA       = options.size() > 0 ? options.get(0) : "";
        this.choixB       = options.size() > 1 ? options.get(1) : "";
        this.choixC       = options.size() > 2 ? options.get(2) : "";
        this.choixD       = options.size() > 3 ? options.get(3) : "";
        this.correctIndex = correctIndex;
        this.explication  = explication;
        this.chapitre     = chapitre;
        this.difficulte   = "Moyen";
    }

    // ── Constructeur complet BD ────────────────────────────
    public QuizQuestion(int id, String question, String choixA, String choixB,
                        String choixC, String choixD, int correctIndex,
                        String explication, String chapitre, String difficulte) {
        this.id           = id;
        this.question     = question;
        this.choixA       = choixA;
        this.choixB       = choixB;
        this.choixC       = choixC;
        this.choixD       = choixD;
        this.correctIndex = correctIndex;
        this.explication  = explication;
        this.chapitre     = chapitre;
        this.difficulte   = difficulte;
    }

    // ── Compatibilité avec ton ancien code ─────────────────
    public List<String> getOptions() {
        return Arrays.asList(choixA, choixB, choixC, choixD);
    }

    // ── Getters / Setters ──────────────────────────────────
    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public String getQuestion()              { return question; }
    public void   setQuestion(String q)      { this.question = q; }

    public String getChoixA()                { return choixA; }
    public void   setChoixA(String a)        { this.choixA = a; }

    public String getChoixB()                { return choixB; }
    public void   setChoixB(String b)        { this.choixB = b; }

    public String getChoixC()                { return choixC; }
    public void   setChoixC(String c)        { this.choixC = c; }

    public String getChoixD()                { return choixD; }
    public void   setChoixD(String d)        { this.choixD = d; }

    public int    getCorrectIndex()          { return correctIndex; }
    public void   setCorrectIndex(int i)     { this.correctIndex = i; }

    public String getExplication()           { return explication; }
    public void   setExplication(String e)   { this.explication = e; }

    public String getChapitre()              { return chapitre; }
    public void   setChapitre(String c)      { this.chapitre = c; }

    public String getDifficulte()            { return difficulte; }
    public void   setDifficulte(String d)    { this.difficulte = d; }
}