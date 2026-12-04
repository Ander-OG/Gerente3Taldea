package com.mg.gerente_app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Estilo gidako letra-motak kargatu (Fraunces izenburuetarako, Inter beste guztirako)
        Font.loadFont(App.class.getResourceAsStream("fonts/Fraunces_700Bold.ttf"), 16);
        Font.loadFont(App.class.getResourceAsStream("fonts/Fraunces_600SemiBold.ttf"), 16);
        Font.loadFont(App.class.getResourceAsStream("fonts/Inter_400Regular.ttf"), 16);
        Font.loadFont(App.class.getResourceAsStream("fonts/Inter_600SemiBold.ttf"), 16);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("login-view.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Kikara · Gerentea");
        stage.setScene(scene);
        stage.show();
    }
}
