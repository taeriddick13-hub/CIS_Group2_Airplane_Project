package org.example.group2_project;

import VO.Customer;
import bizlogic.Facade;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
public class SecurityController {
    @FXML
    private TextField securityAnswer;

    @FXML
    private Label status;

    private Customer registrationData;
    private final Facade facade = new Facade();

    void setRegistrationData(Customer registrationData) {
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
        try {
            boolean created = facade.registerCustomer(
                    registrationData.getFirstName(),
                    registrationData.getLastName(),
                    registrationData.getAddress(),
                    registrationData.getZip(),
                    registrationData.getState(),
                    registrationData.getUsername(),
                    registrationData.getPassword(),
                    registrationData.getEmail(),
                    registrationData.getSsn(),
                    "What was the name of your favorite teacher?",
                    answer
            );
            if (created) {
                status.setText("Account created successfully.");
            } else {
                status.setText("Could not create account. The username may already exist.");
            }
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
