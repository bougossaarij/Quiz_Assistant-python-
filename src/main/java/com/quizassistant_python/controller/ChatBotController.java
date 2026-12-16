package com.quizassistant_python.controller;
import com.quizassistant_python.model.ChatMessage;
import com.quizassistant_python.model.ChatMessage.Sender;
import com.quizassistant_python.service.ChatService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class ChatBotController implements Initializable {

    @FXML private ListView<HBox> messagesListView;
    @FXML private TextField      inputField;
    @FXML private Label          labelTyping;

    private final ChatService          chatService = new ChatService();
    private final List<ChatMessage>    messages    = new ArrayList<>();
    private final List<Map<String, String>> history = new ArrayList<>();

    private static final String SUBJECT =
            "Python : variables, types, conditions, boucles, fonctions, listes et dictionnaires";
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Message de bienvenue
        addBotMessage("Bonjour ! 👋 Je suis ton assistant IA Python.\n" +
                "Pose-moi n'importe quelle question sur Python : " +
                "variables, conditions, boucles, fonctions ou collections !");}

    // ── Envoyer un message ───────────────────────────────────────────────
    @FXML
    private void onEnvoyer() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        // Afficher message utilisateur
        addUserMessage(text);
        inputField.clear();

        // Ajouter à l'historique
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role",    "user");
        userMsg.put("content", text);
        history.add(userMsg);

        // Indicateur de chargement
        labelTyping.setVisible(true);
        labelTyping.setManaged(true);
        inputField.setDisable(true);

        // Appel API en arrière-plan
        Thread thread = new Thread(() -> {
            try {
                String response = chatService.sendMessage(history, SUBJECT);

                // Ajouter réponse à l'historique
                Map<String, String> botMsg = new HashMap<>();
                botMsg.put("role",    "assistant");
                botMsg.put("content", response);
                history.add(botMsg);

                Platform.runLater(() -> {
                    addBotMessage(response);
                    labelTyping.setVisible(false);
                    labelTyping.setManaged(false);
                    inputField.setDisable(false);
                    inputField.requestFocus();
                });

            } catch (Exception e) {
                e.printStackTrace(); // ← affiche l'erreur dans la console IntelliJ
                String errMsg = e.getMessage();
                Platform.runLater(() -> {
                    addBotMessage("❌ Erreur : " + errMsg);
                    labelTyping.setVisible(false);
                    labelTyping.setManaged(false);
                    inputField.setDisable(false);
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // ── Vider le chat ────────────────────────────────────────────────────
    @FXML
    private void onClear() {
        messagesListView.getItems().clear();
        messages.clear();
        history.clear();
        addBotMessage("Chat réinitialisé. Comment puis-je vous aider ? 😊");
    }

    // ── Bulle utilisateur ────────────────────────────────────────────────
    private void addUserMessage(String text) {
        messages.add(new ChatMessage(text, Sender.USER));
        HBox bubble = createBubble(text, Sender.USER);
        messagesListView.getItems().add(bubble);
        scrollToBottom();
    }

    // ── Bulle bot ────────────────────────────────────────────────────────
    private void addBotMessage(String text) {
        messages.add(new ChatMessage(text, Sender.BOT));
        HBox bubble = createBubble(text, Sender.BOT);
        messagesListView.getItems().add(bubble);
        scrollToBottom();
    }

    // ── Créer une bulle ──────────────────────────────────────────────────
    private HBox createBubble(String text, Sender sender) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(420);

        if (sender == Sender.USER) {
            label.getStyleClass().add("chat-bubble-user");
        } else {
            label.getStyleClass().add("chat-bubble-bot");
        }

        HBox box = new HBox(label);
        box.setPadding(new Insets(4, 8, 4, 8));
        box.setAlignment(sender == Sender.USER ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return box;
    }

    private void scrollToBottom() {
        messagesListView.scrollTo(messagesListView.getItems().size() - 1);
    }
}