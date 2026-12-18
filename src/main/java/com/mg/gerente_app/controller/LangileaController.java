package com.mg.gerente_app.controller;

import com.mg.gerente_app.model.Langilea;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

// Langile berria sortzeko edo dagoen bat editatzeko leihoa
public class LangileaController {
    @FXML private Label lblIzenburua;
    @FXML private TextField txtErabiltzailea;
    @FXML private TextField txtIzena;
    @FXML private TextField txtAbizenak;
    @FXML private ComboBox<String> cmbRola;
    @FXML private PasswordField txtPasahitza;
    @FXML private Label lblPasahitzOharra;
    @FXML private CheckBox chkTpv;
    @FXML private Label lblErrorea;

    // null bada, langile berria sortzen ari gara
    private Langilea langilea;

    @FXML
    public void initialize() {
        cmbRola.getItems().addAll("Langilea", "Administratzailea");
        cmbRola.setValue("Langilea");
    }

    // HasieraController-ek deitzen du leihoa ireki baino lehen
    public void kargatu(Langilea langilea) {
        this.langilea = langilea;
        if (langilea == null) {
            return;
        }
        lblIzenburua.setText("Langilea editatu");
        txtErabiltzailea.setText(langilea.getErabiltzailea());
        txtIzena.setText(langilea.getIzena());
        txtAbizenak.setText(langilea.getAbizenak());
        cmbRola.setValue(langilea.isAdministratzailea() ? "Administratzailea" : "Langilea");
        chkTpv.setSelected(langilea.isTpvBaimena());
        lblPasahitzOharra.setText("Utzi hutsik pasahitza ez aldatzeko.");
    }

    @FXML
    private void onGordeClick() {
        String erabiltzailea = txtErabiltzailea.getText().trim();
        String izena = txtIzena.getText().trim();
        String abizenak = txtAbizenak.getText().trim();
        String pasahitza = txtPasahitza.getText();
        boolean administratzailea = cmbRola.getValue().equals("Administratzailea");

        // Front-eko balidazioa (APIak ere egiaztatzen du)
        if (erabiltzailea.isEmpty() || izena.isEmpty() || abizenak.isEmpty()) {
            erroreaErakutsi("Idatzi erabiltzailea, izena eta abizenak.");
            return;
        }
        if (!Langilea.erabiltzaileaZuzena(erabiltzailea)) {
            erroreaErakutsi("Erabiltzaileak 3-20 letra edo zenbaki izan behar ditu.");
            return;
        }
        boolean berria = (langilea == null);
        if (berria || !pasahitza.isEmpty()) {
            if (!pasahitzaZuzena(pasahitza)) {
                erroreaErakutsi("Pasahitzak gutxienez 8 karaktere behar ditu: maiuskula, minuskula, zenbakia eta ikurra.");
                return;
            }
        }

        try {
            if (berria) {
                Langilea.sortu(erabiltzailea, izena, abizenak, administratzailea ? 2 : 1, pasahitza, chkTpv.isSelected());
            } else {
                langilea.setErabiltzailea(erabiltzailea);
                langilea.setIzena(izena);
                langilea.setAbizenak(abizenak);
                langilea.setRola(administratzailea ? "administratzailea" : "langilea");
                langilea.setTpvBaimena(chkTpv.isSelected());
                langilea.gorde(pasahitza);
            }
            itxi();
        } catch (IOException | InterruptedException e) {
            erroreaErakutsi(e.getMessage());
        }
    }

    @FXML
    private void onUtziClick() {
        itxi();
    }

    // Talde-erabakia: pasahitz zaila (maiuskula, minuskula, zenbakia eta ikurra)
    private boolean pasahitzaZuzena(String p) {
        return p.length() >= 8
                && p.matches(".*[A-Z].*")
                && p.matches(".*[a-z].*")
                && p.matches(".*[0-9].*")
                && p.matches(".*[^a-zA-Z0-9].*");
    }

    private void erroreaErakutsi(String mezua) {
        lblErrorea.setText(mezua);
        lblErrorea.setVisible(true);
        lblErrorea.setManaged(true);
    }

    private void itxi() {
        Stage leihoa = (Stage) txtIzena.getScene().getWindow();
        leihoa.close();
    }
}
