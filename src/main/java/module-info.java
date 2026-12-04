module com.mg.gerente_app {
    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;

    // APIa (HTTP bezeroa + JSON)
    requires java.net.http;
    requires com.google.gson;

    // FXML-k kontroladoreak irakurri ahal izateko
    opens com.mg.gerente_app.controller to javafx.fxml;
    // Gson-ek JSON-a Langilea objektu bihurtzeko
    opens com.mg.gerente_app.model to com.google.gson;

    exports com.mg.gerente_app;
}
