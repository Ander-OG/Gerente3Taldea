package com.mg.gerente_app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import java.io.IOException;

public class PantailaAldatzailea {
    public static void aldatu(Node edozeinNodo, String fxmlIzena) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlIzena));
        Parent root = loader.load();
        edozeinNodo.getScene().setRoot(root);
    }
}
