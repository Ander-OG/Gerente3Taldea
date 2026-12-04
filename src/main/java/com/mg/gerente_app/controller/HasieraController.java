package com.mg.gerente_app.controller;

import com.mg.gerente_app.PantailaAldatzailea;
import com.mg.gerente_app.model.Langilea;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import java.io.IOException;

public class HasieraController {
    @FXML private Label lblKaixo;

    @FXML
    public void initialize() {
        lblKaixo.setText("Kaixo, " + Langilea.saiokoLangilea.getIzena() + "!");
    }

    @FXML
    private void onIrtenClick(ActionEvent event) throws IOException {
        Langilea.saiokoLangilea = null;
        Node botoia = (Node) event.getSource();
        PantailaAldatzailea.aldatu(botoia, "login-view.fxml");
    }
}
