package com.quizassistant_python.model;
import java.util.ArrayList;
import java.util.List;

public class Lesson {

    // ── Énumérations ───────────────────────────────────────
    public enum BlockType {
        DEFINITION, FORMULE, FORMULES_TITLE, EXAMPLE, EXAMPLE_TITLE, TEXT
    }

    // ── Classe interne Block ───────────────────────────────
    public static class Block {
        private final BlockType type;
        private final String content;

        public Block(BlockType type, String content) {
            this.type    = type;
            this.content = content;
        }

        public BlockType getType()  { return type; }
        public String getContent()  { return content; }
    }

    // ── Champs BD ──────────────────────────────────────────
    private int    id;
    private String titre;
    private String sousTitre;
    private String categorie;
    private String contenu;      // JSON ou texte brut sauvegardé en BD

    // ── Blocs en mémoire ───────────────────────────────────
    private final List<Block> blocks = new ArrayList<>();

    // ── Constructeur vide (pour JDBC) ──────────────────────
    public Lesson() {}

    // ── Constructeur avec titre/sous-titre ─────────────────
    public Lesson(String titre, String sousTitre) {
        this.titre    = titre;
        this.sousTitre = sousTitre;
    }

    // ── Constructeur complet ───────────────────────────────
    public Lesson(int id, String titre, String sousTitre, String categorie, String contenu) {
        this.id        = id;
        this.titre     = titre;
        this.sousTitre = sousTitre;
        this.categorie = categorie;
        this.contenu   = contenu;
    }

    // ── Gestion des blocs ──────────────────────────────────
    public void addBlock(BlockType type, String content) {
        blocks.add(new Block(type, content));
    }

    public List<Block> getBlocks() { return blocks; }

    // ── Getters / Setters BD ───────────────────────────────
    public int    getId()          { return id; }
    public void   setId(int id)    { this.id = id; }

    public String getTitre()             { return titre; }
    public void   setTitre(String t)     { this.titre = t; }

    public String getSousTitre()             { return sousTitre; }
    public void   setSousTitre(String s)     { this.sousTitre = s; }

    public String getCategorie()             { return categorie; }
    public void   setCategorie(String c)     { this.categorie = c; }

    public String getContenu()               { return contenu; }
    public void   setContenu(String c)       { this.contenu = c; }

    // Compatibilité avec ton ancien code
    public String getTitle()    { return titre; }
    public String getSubtitle() { return sousTitre; }
}