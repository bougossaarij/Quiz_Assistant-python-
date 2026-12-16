package com.quizassistant_python.controller;

import com.quizassistant_python.model.Lesson;
import com.quizassistant_python.model.Lesson.Block;
import com.quizassistant_python.model.Lesson.BlockType;
import com.quizassistant_python.service.LessonDAO;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class CoursController implements Initializable {

    @FXML private ListView<String> chapitresList;
    @FXML private Label            lessonTitle;
    @FXML private Label            lessonSubtitle;
    @FXML private VBox             lessonBody;

    private final Map<String, Lesson> lecons = new LinkedHashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (LessonDAO.estVide()) {
            System.out.println("📦 BD vide → insertion des leçons par défaut...");
            insererLeconsParDefaut();
        }

        chargerDepuisBD();

        chapitresList.getItems().addAll(lecons.keySet());
        chapitresList.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, newVal) -> { if (newVal != null) loadLesson(newVal); }
        );
        chapitresList.getSelectionModel().selectFirst();
    }

    // ── Charger depuis MySQL ───────────────────────────────
    private void chargerDepuisBD() {
        lecons.clear();
        List<Lesson> lessons = LessonDAO.getToutesLessons();
        for (Lesson lesson : lessons) {
            lecons.put(lesson.getTitre(), lesson);
        }
        System.out.println("✅ " + lessons.size() + " leçons chargées depuis la BD");
    }

    // ── Insérer les leçons par défaut si BD vide ──────────
    private void insererLeconsParDefaut() {

        // Variables & Types
        Lesson variables = new Lesson("🐍 Variables & Types", "Types de base en Python");
        variables.setCategorie("Bases");
        variables.addBlock(BlockType.DEFINITION,
                "En Python, une variable est créée par simple affectation.\nPas besoin de déclarer le type — Python est dynamiquement typé.");
        variables.addBlock(BlockType.FORMULES_TITLE, "Types principaux");
        variables.addBlock(BlockType.FORMULE, "int     → entier          ex: x = 42");
        variables.addBlock(BlockType.FORMULE, "float   → décimal         ex: pi = 3.14");
        variables.addBlock(BlockType.FORMULE, "str     → chaîne          ex: nom = 'Ali'");
        variables.addBlock(BlockType.FORMULE, "bool    → booléen         ex: ok = True");
        variables.addBlock(BlockType.FORMULE, "list    → liste           ex: l = [1,2,3]");
        variables.addBlock(BlockType.FORMULE, "dict    → dictionnaire    ex: d = {'a':1}");
        variables.addBlock(BlockType.EXAMPLE_TITLE, "Exemple");
        variables.addBlock(BlockType.EXAMPLE,
                "x = 10\nnom = 'Python'\npi = 3.14\nactif = True\nprint(type(x))  # <class 'int'>");
        LessonDAO.ajouterLesson(variables);

        // Conditions
        Lesson conditions = new Lesson("🔀 Conditions", "if, elif, else en Python");
        conditions.setCategorie("Bases");
        conditions.addBlock(BlockType.DEFINITION,
                "Les structures conditionnelles permettent d'exécuter du code selon une condition.\nPython utilise l'indentation pour délimiter les blocs.");
        conditions.addBlock(BlockType.FORMULES_TITLE, "Syntaxe");
        conditions.addBlock(BlockType.FORMULE, "if condition:");
        conditions.addBlock(BlockType.FORMULE, "elif autre_condition:");
        conditions.addBlock(BlockType.FORMULE, "else:");
        conditions.addBlock(BlockType.FORMULE, "Opérateurs : ==, !=, <, >, <=, >=, and, or, not");
        conditions.addBlock(BlockType.EXAMPLE_TITLE, "Exemple");
        conditions.addBlock(BlockType.EXAMPLE,
                "note = 15\nif note >= 16:\n    print('Très bien')\nelif note >= 12:\n    print('Bien')\nelse:\n    print('Passable')");
        LessonDAO.ajouterLesson(conditions);

        // Boucles
        Lesson boucles = new Lesson("🔁 Boucles", "for et while en Python");
        boucles.setCategorie("Bases");
        boucles.addBlock(BlockType.DEFINITION,
                "Les boucles répètent un bloc d'instructions.\nPython propose for (itération) et while (condition).");
        boucles.addBlock(BlockType.FORMULES_TITLE, "Syntaxe");
        boucles.addBlock(BlockType.FORMULE, "for var in iterable:   → parcourt une séquence");
        boucles.addBlock(BlockType.FORMULE, "while condition:       → répète tant que vrai");
        boucles.addBlock(BlockType.FORMULE, "range(n)               → génère 0, 1, ..., n-1");
        boucles.addBlock(BlockType.FORMULE, "break                  → sort de la boucle");
        boucles.addBlock(BlockType.FORMULE, "continue               → passe à l'itération suivante");
        boucles.addBlock(BlockType.EXAMPLE_TITLE, "Exemple");
        boucles.addBlock(BlockType.EXAMPLE,
                "for i in range(5):\n    print(i)  # 0 1 2 3 4\n\nx = 0\nwhile x < 3:\n    x += 1\nprint(x)  # 3");
        LessonDAO.ajouterLesson(boucles);

        // Fonctions
        Lesson fonctions = new Lesson("⚡ Fonctions", "Définir et appeler des fonctions");
        fonctions.setCategorie("Intermédiaire");
        fonctions.addBlock(BlockType.DEFINITION,
                "Une fonction est un bloc de code réutilisable défini avec def.\nElle peut recevoir des paramètres et retourner une valeur.");
        fonctions.addBlock(BlockType.FORMULES_TITLE, "Syntaxe");
        fonctions.addBlock(BlockType.FORMULE, "def nom_fonction(param1, param2):");
        fonctions.addBlock(BlockType.FORMULE, "    return valeur");
        fonctions.addBlock(BlockType.FORMULE, "lambda x: x*2   → fonction anonyme");
        fonctions.addBlock(BlockType.EXAMPLE_TITLE, "Exemple");
        fonctions.addBlock(BlockType.EXAMPLE,
                "def addition(a, b):\n    return a + b\n\nresultat = addition(3, 5)\nprint(resultat)  # 8\n\ncarre = lambda x: x**2\nprint(carre(4))  # 16");
        LessonDAO.ajouterLesson(fonctions);

        // Listes & Dictionnaires
        Lesson collections = new Lesson("📦 Listes & Dictionnaires", "Collections en Python");
        collections.setCategorie("Intermédiaire");
        collections.addBlock(BlockType.DEFINITION,
                "Les listes stockent des séquences ordonnées.\nLes dictionnaires stockent des paires clé-valeur.");
        collections.addBlock(BlockType.FORMULES_TITLE, "Opérations sur les listes");
        collections.addBlock(BlockType.FORMULE, "lst.append(x)    → ajouter en fin");
        collections.addBlock(BlockType.FORMULE, "lst.remove(x)    → supprimer x");
        collections.addBlock(BlockType.FORMULE, "lst[i]           → accès par index");
        collections.addBlock(BlockType.FORMULES_TITLE, "Opérations sur les dictionnaires");
        collections.addBlock(BlockType.FORMULE, "d['clé']         → accès à une valeur");
        collections.addBlock(BlockType.FORMULE, "d['clé'] = val   → ajouter/modifier");
        collections.addBlock(BlockType.FORMULE, "d.keys()         → liste des clés");
        collections.addBlock(BlockType.EXAMPLE_TITLE, "Exemple");
        collections.addBlock(BlockType.EXAMPLE,
                "lst = [1, 2, 3]\nlst.append(4)     # [1,2,3,4]\n\nd = {'nom': 'Ali', 'age': 20}\nprint(d['nom'])   # Ali");
        LessonDAO.ajouterLesson(collections);

        System.out.println("✅ 5 leçons insérées en BD !");
    }

    // ── Afficher une leçon ─────────────────────────────────
    private void loadLesson(String chapitre) {
        Lesson lesson = lecons.get(chapitre);
        if (lesson == null) return;

        lessonTitle.setText(lesson.getTitle());
        lessonSubtitle.setText(lesson.getSubtitle());
        lessonBody.getChildren().clear();

        for (Block block : lesson.getBlocks()) {
            switch (block.getType()) {
                case FORMULES_TITLE, EXAMPLE_TITLE -> addSectionTitle(block.getContent());
                case DEFINITION -> addBlock("definition", block.getContent());
                case FORMULE    -> addBlock("formule",    block.getContent());
                case EXAMPLE    -> addBlock("example",    block.getContent());
                default         -> addBlock("text",       block.getContent());
            }
        }
    }

    private void addSectionTitle(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("lesson-section-title");
        lbl.setWrapText(true);
        VBox.setMargin(lbl, new Insets(8, 0, 0, 0));
        lessonBody.getChildren().add(lbl);
    }

    private void addBlock(String type, String text) {
        TextFlow tf = new TextFlow();
        Text t = new Text(text);
        switch (type) {
            case "definition" -> { tf.getStyleClass().add("block-definition"); t.getStyleClass().add("text-definition"); }
            case "formule"    -> { tf.getStyleClass().add("block-formule");    t.getStyleClass().add("text-formule"); }
            case "example"    -> { tf.getStyleClass().add("block-example");    t.getStyleClass().add("text-example"); }
            default           -> { tf.getStyleClass().add("block-text");       t.getStyleClass().add("text-body"); }
        }
        tf.getChildren().add(t);
        lessonBody.getChildren().add(tf);
    }
}