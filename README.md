# 🐍 Quiz Assistant Python — Édition Premium Soft Light

Une application desktop JavaFX moderne, premium et hautement interactive, conçue pour vous accompagner dans votre apprentissage de la programmation Python. Grâce à son intégration intelligente (Chatbot IA, Quiz sur-mesure) et son interface inspirée du **Glassmorphism**, apprenez, testez-vous et progressez à votre propre rythme !

---

## 🎨 Système de Design & Identité Visuelle

L'application arbore une charte graphique **Soft Light / Glassmorphism** soignée, apportant une esthétique premium et épurée :

*   **Couleur Principale (Accent) :** **Bleu Céruléen (`#0EA5E9`)** dynamique, symbole d'innovation et d'apprentissage.
*   **Palette Complémentaire :** Vert Émeraude (`#10B981`) pour les validations, Ambre (`#F59E0B`) pour l'assistant et les avertissements, et des teintes sombres Slate Grey (`#0F172A`) pour une lisibilité parfaite des textes.
*   **Effet de Verre (Glassmorphism) :** Utilisation subtile d'arrière-plans translucides (`rgba(255, 255, 255, 0.85)`) et d'ombres portées très douces (`dropshadow`) pour une structure en couches élégantes.
*   **Interactivité & Micro-animations :**
    *   **Lévitation (Hover Lift) :** Les cartes interactives de l'accueil et du tableau de bord se soulèvent de 8 pixels (`-fx-translate-y: -8`) et zooment légèrement au survol.
    *   **Glissement (Slide Navigation) :** Les boutons de la barre latérale glissent vers la droite au survol.
    *   **Pills Switcher :** Les onglets de connexion sont conçus sous forme de capsules segmentées modernes à la place des soulignements classiques.
    *   **Contour de Focus Masqué :** Suppression globale des bordures de focus JavaFX par défaut pour une finition soignée.

---

## 🖥️ Les Différentes Interfaces de l'Application

### 1. 🚪 Écran de Connexion & Inscription (`Login.fxml`)
Une porte d'entrée double-panneau esthétique et accueillante :
*   **Panneau Gauche (Marque) :** Un dégradé vibrant et profond allant du bleu ardoise au bleu céruléen électrique, mettant en valeur un imposant logo 🐍 avec effet de lévitation et la description de l'application.
*   **Panneau Droit (Formulaires) :** Un fond blanc pur avec un sélecteur d'onglets (capsules) ultra-fluide pour basculer instantanément entre la **Connexion** et l'**Inscription**. Les champs de texte se parent d'une bordure céruléenne et d'une douce lueur bleue lorsqu'ils sont sélectionnés.

### 2. 🏠 Page d'Accueil (`Accueil.fxml`)
Le point de départ de l'apprentissage :
*   Un titre accrocheur de grande taille et un sous-titre de bienvenue.
*   **Trois cartes d'action interactives** (Cours, Quiz, Chatbot) avec des icônes colorées distinctives. Chaque carte réagit dynamiquement au survol de la souris (effet de zoom et de lévitation) pour inviter au clic.
*   Indication claire des verrous d'accès ("Connexion requise") pour guider l'utilisateur.

### 3. 📊 Tableau de Bord & Statistiques (`Dashboard.fxml`)
Une vue globale de votre progression :
*   **KPI Cards (Indicateurs clés) :** Cartes résumant le nombre de quiz effectués, la moyenne générale et les badges de niveau obtenus (Débutant 🟢, Intermédiaire 🟡, Avancé 🔴).
*   **Progression par Chapitre :** Visualisation dynamique via des barres de progression thématiques avec changement de couleur dynamique (Vert pour réussite élevée, Orange pour moyenne, Rouge pour faible).

### 4. 📚 Espace de Cours (`Cours.fxml`)
Un espace de lecture aéré conçu pour retenir l'essentiel :
*   **Barre Latérale de Navigation :** Liste des chapitres fluide avec indicateur d'état actif.
*   **Blocs d'Informations Typés :** Les contenus sont mis en valeur par des boîtes de style "Alerte" colorées (Bleu pour les **Définitions**, Violet avec police monospace pour les **Formules**, Vert pour les **Exemples de code**).

### 5. ✏️ Module de Quiz Interactifs (`Quiz.fxml`)
Une interface dynamique d'évaluation des compétences :
*   Choix de thématiques et de niveaux de difficulté.
*   Affichage fluide des questions avec des options de réponses stylisées en forme de boutons interactifs (réagissent au survol).
*   **Retour Visuel Immédiat :** Les boutons de réponse se colorent instantanément en Vert Émeraude (correct) ou Rouge/Rose (incorrect) après validation.
*   **Boîte d'Explication :** Apparition d'une explication détaillée (fond ambre doux) pour comprendre la logique de la réponse.

### 6. 🤖 Compagnon Chatbot IA (`ChatBot.fxml`)
Votre tuteur Python disponible 24h/24 :
*   Fenêtre de discussion style messagerie moderne (bulles bleues pour l'utilisateur, grises/blanches pour l'IA).
*   **Puces de suggestions rapides (Chips) :** Boutons cliquables en bas de l'écran pour poser des questions courantes en un clic ("Qu'est-ce qu'une liste ?", "Explique-moi les boucles for", etc.) qui s'animent élégamment au survol.

---

## 🛠️ Stack Technique

*   **Langage :** Java (JDK 17+)
*   **Framework UI :** JavaFX 17+ (FXML pour la structure, CSS pour le style visuel)
*   **Build tool :** Maven (`pom.xml`)
*   **Moteur d'IA :** Intégration d'un assistant intelligent (Python Assistant) pour la génération de quiz et les conversations du Chatbot.

---

## 🚀 Installation et Lancement

1.  **Prérequis :** Assurez-vous d'avoir installé le **JDK 17+** et **Maven**.
2.  **Configurer la clé Groq :** définissez la variable d'environnement `GROQ_API_KEY` avec une clé valide. Sous PowerShell :
    ```powershell
    $env:GROQ_API_KEY = "votre-cle-groq"
    ```
    Gardez cette clé privée et ne la commitez jamais.
3.  **Compilation du projet :**
    ```bash
    mvn clean compile
    ```
4.  **Lancement de l'application :**
    ```bash
    mvn javafx:run
    ```
