package org.example.group2_project;

import common.Action;
import common.VO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {
    @FXML
    private Label welcomeText;

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    private final Facade facade = new Facade();


    @FXML
    protected void onLoginClick() {
        if (username.getText().isEmpty() || password.getText().isEmpty()) {
            welcomeText.setText("Enter your username and password");
            return;
        }

        VO vo = new VO();
        vo.setUsername(username.getText());
        vo.setPassword(password.getText());
        vo.setAction(Action.LOGIN);
        facade.process(vo);
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    @FXML
    protected void onSignInClick() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("sign-in-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) username.getScene().getWindow();
            stage.setTitle("Create Account");
            stage.setScene(scene);
        } catch (IOException e) {
            welcomeText.setText("Unable to open the sign-up page.");
        }
    }
}
