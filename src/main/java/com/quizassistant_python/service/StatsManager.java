package com.quizassistant_python.service;

import java.util.HashMap;
import java.util.Map;

public class StatsManager {

    // Singleton
    private static StatsManager instance;
    public static StatsManager getInstance() {
        if (instance == null) instance = new StatsManager();
        return instance;
    }

    // Stats globales
    private int totalQuizzes    = 0;
    private int totalScore      = 0;
    private int totalQuestions  = 0;

    // Stats par chapitre : chapitre → [bonnes réponses, total questions]
    private final Map<String, int[]> chapitreStats = new HashMap<>();

    private StatsManager() {
        chapitreStats.put("Variables & Types", new int[]{0, 0});
        chapitreStats.put("Conditions",        new int[]{0, 0});
        chapitreStats.put("Boucles",           new int[]{0, 0});
        chapitreStats.put("Fonctions",         new int[]{0, 0});
        chapitreStats.put("Listes & Dicts",    new int[]{0, 0});
    }

    // ── Enregistrer un quiz terminé ──────────────────────────────────────
    public void recordQuizResult(int score, int total,
                                 Map<String, int[]> parChapitre) {
        totalQuizzes++;
        totalScore     += score;
        totalQuestions += total;

        // Fusionner les stats par chapitre
        for (Map.Entry<String, int[]> e : parChapitre.entrySet()) {
            chapitreStats.merge(e.getKey(), e.getValue(),
                    (old, nov) -> new int[]{old[0] + nov[0], old[1] + nov[1]});
        }
    }

    // ── Getters ──────────────────────────────────────────────────────────
    public int    getTotalQuizzes()   { return totalQuizzes; }
    public int    getTotalScore()     { return totalScore; }
    public int    getTotalQuestions() { return totalQuestions; }

    public double getGlobalSuccessRate() {
        if (totalQuestions == 0) return 0;
        return (double) totalScore / totalQuestions * 100;
    }

    public Map<String, int[]> getChapitreStats() { return chapitreStats; }

    public double getChapitreRate(String chapitre) {
        int[] s = chapitreStats.get(chapitre);
        if (s == null || s[1] == 0) return 0;
        return (double) s[0] / s[1] * 100;
    }

    public void reset() {
        totalQuizzes   = 0;
        totalScore     = 0;
        totalQuestions = 0;
        chapitreStats.replaceAll((k, v) -> new int[]{0, 0});
    }
}