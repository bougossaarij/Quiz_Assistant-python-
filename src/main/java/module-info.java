module com.quizassistant_python {
        requires javafx.controls;
        requires javafx.fxml;
        requires okhttp3;
        requires com.google.gson;
    requires java.sql;

    opens com.quizassistant_python to javafx.fxml;
        opens com.quizassistant_python.controller to javafx.fxml;

        exports com.quizassistant_python;
        exports com.quizassistant_python.controller;
        }