package org.example.group2_project;

import common.Action;
import common.VO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Logger;

public class SecurityController {
    private static final Logger LOGGER = Logger.getLogger(SignInController.class.getName());

    @FXML
    private TextField securityAnswer;

    @FXML
    private Label status;

    private VO registrationData;

    void setRegistrationData(VO registrationData) {
        this.registrationData = registrationData;
    }

    @FXML
    private void onRegisterClick() {
        String answer = securityAnswer.getText().trim();
        if (answer.isEmpty()) {
            status.setText("Enter an answer to the security question.");
            return;
        }
        if (registrationData == null) {
            status.setText("Registration details are missing. Please return and try again.");
            return;
        }

        registrationData.setSecurityQuestion("What was the name of your favorite teacher?");
        registrationData.setSecurityAnswer(answer);
        registrationData.setAction(Action.REGISTER);
        try {
            new Facade().register(registrationData);
            status.setText("Account created successfully.");
        } catch (Exception e) {
            status.setText("Could not create account: " + e.getMessage());
        }
    }

    @FXML
    private void onBackToSignInClick() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("sign-in-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) securityAnswer.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            status.setText("Not able to go back");
        }
    }

    @FXML
    private void onBackToLoginClick() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) securityAnswer.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            status.setText("Not able to return to login page");
        }
    }

}
