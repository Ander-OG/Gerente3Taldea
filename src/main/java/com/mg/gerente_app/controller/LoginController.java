package com.mg.gerente_app.controller;

import com.mg.gerente_app.PantailaAldatzailea;
import com.mg.gerente_app.model.Langilea;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.net.ConnectException;

public class LoginController {
    @FXML private TextField txtErabiltzailea;
    @FXML private PasswordField txtPasahitza;

    @FXML private Label lblErabiltzaileaErrorea;
    @FXML private Label lblPasahitzaErrorea;
    @FXML private Label lblErrorea;

    @FXML
    private void onSartuClick(ActionEvent event) throws IOException {
        String erabiltzailea = txtErabiltzailea.getText().trim();
        String pasahitza = txtPasahitza.getText();

        ezkutatu(lblErabiltzaileaErrorea, txtErabiltzailea);
        ezkutatu(lblPasahitzaErrorea, txtPasahitza);
        ezkutatu(lblErrorea, null);

        boolean zuzena = true;
        if (erabiltzailea.isEmpty()) {
            erakutsi(lblErabiltzaileaErrorea, txtErabiltzailea, "Idatzi zure erabiltzailea.");
            zuzena = false;
        }
        if (pasahitza.isEmpty()) {
            erakutsi(lblPasahitzaErrorea, txtPasahitza, "Idatzi zure pasahitza.");
            zuzena = false;
        }
        if (!erabiltzailea.isEmpty() && !Langilea.erabiltzaileaZuzena(erabiltzailea)) {
            erakutsi(lblErabiltzaileaErrorea, txtErabiltzailea, "Erabiltzaileak 3-20 letra edo zenbaki izan behar ditu.");
            zuzena = false;
        }
        if (!pasahitza.isEmpty() && pasahitza.length() > 50) {
            erakutsi(lblPasahitzaErrorea, txtPasahitza, "Pasahitza luzeegia da.");
            zuzena = false;
        }
        if (!zuzena) {
            return;
        }

        try {
            Langilea langilea = Langilea.login(erabiltzailea, pasahitza);

            if (!langilea.getRola().equalsIgnoreCase("administratzailea")) {
                erakutsi(lblErrorea, null, "App hau gerentearentzat bakarrik da. Sartu zure gerente-kontuarekin.");
                return;
            }

            Langilea.saiokoLangilea = langilea;
            Node botoia = (Node) event.getSource();
            PantailaAldatzailea.aldatu(botoia, "hasiera-view.fxml");

        } catch (ConnectException e) {
            erakutsi(lblErrorea, null, "Ezin izan dugu zerbitzariarekin konektatu. Begiratu APIa piztuta dagoen eta saiatu berriro.");
        } catch (IOException | InterruptedException e) {
            erakutsi(lblErrorea, null, e.getMessage());
        }
    }

    private void erakutsi(Label label, TextField eremua, String mezua) {
        label.setText(mezua);
        label.setVisible(true);
        label.setManaged(true);
        if (eremua != null) {
            eremua.getStyleClass().add("errorea");
        }
    }

    private void ezkutatu(Label label, TextField eremua) {
        label.setVisible(false);
        label.setManaged(false);
        if (eremua != null) {
            eremua.getStyleClass().remove("errorea");
        }
    }
}
