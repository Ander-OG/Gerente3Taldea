package com.mg.gerente_app.controller;

import com.mg.gerente_app.App;
import com.mg.gerente_app.PantailaAldatzailea;
import com.mg.gerente_app.model.Langilea;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

// Gerentearen hasiera-pantaila: langileak kudeatzea
public class HasieraController {
    @FXML private Label lblErabiltzailea;
    @FXML private Label lblErrorea;
    @FXML private VBox langileZerrenda;

    @FXML
    public void initialize() {
        Langilea ni = Langilea.saiokoLangilea;
        lblErabiltzailea.setText(ni.getIzena() + " " + ni.getAbizenak());
        zerrendaKargatu();
    }

    // APItik langileak ekarri eta lerro bat sortu bakoitzarentzat
    private void zerrendaKargatu() {
        erroreaEzkutatu();
        langileZerrenda.getChildren().clear();
        try {
            List<Langilea> langileak = Langilea.denakLortu();
            for (Langilea langilea : langileak) {
                langileZerrenda.getChildren().add(lerroaSortu(langilea));
            }
            if (langileak.isEmpty()) {
                langileZerrenda.getChildren().add(new Label("Oraindik ez dago langilerik."));
            }
        } catch (IOException | InterruptedException e) {
            erroreaErakutsi("Ezin izan dira langileak kargatu. Begiratu APIa piztuta dagoen eta saiatu berriro.");
        }
    }

    // Langile baten lerroa: izena | rola | egoera | TPV login | botoiak
    private HBox lerroaSortu(Langilea langilea) {
        Label izena = new Label(langilea.getIzena() + " " + langilea.getAbizenak()
                + " (@" + langilea.getErabiltzailea() + ")");
        izena.getStyleClass().add("etiketa");
        izena.setPrefWidth(240);

        Label rola = new Label(langilea.isAdministratzailea() ? "Administratzailea" : "Langilea");
        rola.setPrefWidth(170);

        Label egoera = new Label(langilea.isBlokeatuta() ? "Blokeatuta" : "Aktiboa");
        egoera.getStyleClass().add(langilea.isBlokeatuta() ? "txipa-errorea" : "txipa-ondo");

        Region hutsunea = new Region();
        HBox.setHgrow(hutsunea, Priority.ALWAYS);

        // TPV baimena: aldatzean berehala gordetzen da
        CheckBox chkTpv = new CheckBox("TPV login");
        chkTpv.setSelected(langilea.isTpvBaimena());
        chkTpv.setOnAction(e -> tpvBaimenaAldatu(langilea, chkTpv));

        Button btnDesblokeatu = new Button("Desblokeatu");
        btnDesblokeatu.getStyleClass().add("botoi-bigarrena");
        btnDesblokeatu.setOnAction(e -> desblokeatu(langilea));
        btnDesblokeatu.setVisible(langilea.isBlokeatuta());
        btnDesblokeatu.setManaged(langilea.isBlokeatuta());

        Button btnEditatu = new Button("Editatu");
        btnEditatu.getStyleClass().add("botoi-bigarrena");
        btnEditatu.setOnAction(e -> formularioaIreki(langilea));

        Button btnBaja = new Button("Baja eman");
        btnBaja.getStyleClass().add("botoi-arriskua");
        btnBaja.setOnAction(e -> bajaEman(langilea));
        // Ezin diozu zeure buruari baja eman
        btnBaja.setDisable(langilea.getId() == Langilea.saiokoLangilea.getId());

        HBox lerroa = new HBox(16, izena, rola, egoera, hutsunea, chkTpv, btnDesblokeatu, btnEditatu, btnBaja);
        lerroa.setAlignment(Pos.CENTER_LEFT);
        lerroa.getStyleClass().add("langile-lerroa");
        return lerroa;
    }

    private void tpvBaimenaAldatu(Langilea langilea, CheckBox chkTpv) {
        erroreaEzkutatu();
        langilea.setTpvBaimena(chkTpv.isSelected());
        try {
            langilea.gorde(null);
        } catch (IOException | InterruptedException e) {
            // Gorde ez bada, lehengo egoerara itzuli
            langilea.setTpvBaimena(!chkTpv.isSelected());
            chkTpv.setSelected(langilea.isTpvBaimena());
            erroreaErakutsi(e.getMessage());
        }
    }

    private void desblokeatu(Langilea langilea) {
        erroreaEzkutatu();
        langilea.setBlokeatuta(false);
        try {
            langilea.gorde(null);
            zerrendaKargatu();
        } catch (IOException | InterruptedException e) {
            langilea.setBlokeatuta(true);
            erroreaErakutsi(e.getMessage());
        }
    }

    private void bajaEman(Langilea langilea) {
        ButtonType bai = new ButtonType("Baja eman", ButtonBar.ButtonData.OK_DONE);
        ButtonType ez = new ButtonType("Utzi", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert galdera = new Alert(Alert.AlertType.CONFIRMATION, "", bai, ez);
        galdera.setTitle("Baja eman");
        galdera.setHeaderText(langilea.getIzena() + " " + langilea.getAbizenak() + "-(r)i baja eman?");
        galdera.setContentText("Ezin izango du saioa hasi. Bere datuak gorde egingo dira.");

        if (galdera.showAndWait().orElse(ez) != bai) {
            return;
        }
        try {
            langilea.bajaEman();
            zerrendaKargatu();
        } catch (IOException | InterruptedException e) {
            erroreaErakutsi(e.getMessage());
        }
    }

    @FXML
    private void onLangileBerriaClick() {
        formularioaIreki(null);
    }

    // Langilea sortzeko (null) edo editatzeko leihoa ireki. Itxi ondoren zerrenda freskatzen da.
    private void formularioaIreki(Langilea langilea) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("langilea-view.fxml"));
            Parent root = loader.load();
            LangileaController kontroladorea = loader.getController();
            kontroladorea.kargatu(langilea);

            Stage leihoa = new Stage();
            leihoa.setTitle(langilea == null ? "Langile berria" : "Langilea editatu");
            leihoa.initModality(Modality.APPLICATION_MODAL);
            leihoa.initOwner(langileZerrenda.getScene().getWindow());
            leihoa.setScene(new Scene(root));
            leihoa.showAndWait();

            zerrendaKargatu();
        } catch (IOException e) {
            erroreaErakutsi("Ezin izan da leihoa ireki.");
        }
    }

    @FXML
    private void onIrtenClick(ActionEvent event) throws IOException {
        Langilea.saiokoLangilea = null;
        Node botoia = (Node) event.getSource();
        PantailaAldatzailea.aldatu(botoia, "login-view.fxml");
    }

    private void erroreaErakutsi(String mezua) {
        lblErrorea.setText(mezua);
        lblErrorea.setVisible(true);
        lblErrorea.setManaged(true);
    }

    private void erroreaEzkutatu() {
        lblErrorea.setVisible(false);
        lblErrorea.setManaged(false);
    }
}
