package org.example.group2_project;

import VO.Customer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Logger;

public class SignInController {
    private static final Logger LOGGER = Logger.getLogger(SignInController.class.getName());

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    @FXML
    private PasswordField ssn;

    @FXML
    private TextField email;

    @FXML
    private TextField firstName;

    @FXML
    private TextField lastName;

    @FXML
    private TextField address;

    @FXML
    private TextField zip;

    @FXML
    private TextField state;

    @FXML
    private Label status;

    @FXML
    private void onBackToLoginClick() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) username.getScene().getWindow();
            stage.setTitle("Log In");
            stage.setScene(scene);
        } catch (IOException e) {
            status.setText("Not able to return to login page");
        }
    }

    @FXML
    private void onCreateAccountClick() {
        if (username.getText().trim().isEmpty()
                || password.getText().isEmpty()
                || ssn.getText().trim().isEmpty()
                || email.getText().trim().isEmpty()
                || firstName.getText().trim().isEmpty()
                || lastName.getText().trim().isEmpty()
                || address.getText().trim().isEmpty()
                || zip.getText().trim().isEmpty()
                || state.getText().trim().isEmpty()) {
            status.setText("Please complete all fields.");
            return;
        }
        if (!ssn.getText().trim().matches("(?:\\d{9}|\\d{3}-\\d{2}-\\d{4})")) {
            status.setText("Enter a 9-digit SSN, optionally formatted as XXX-XX-XXXX.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("security-view.fxml"));
            Scene scene = new Scene(loader.load());
            Customer registration = new Customer();
            registration.setUsername(username.getText().trim());
            registration.setPassword(password.getText());
            registration.setSsn(ssn.getText().trim());
            registration.setEmail(email.getText().trim());
            registration.setFirstName(firstName.getText().trim());
            registration.setLastName(lastName.getText().trim());
            registration.setAddress(address.getText().trim());
            registration.setZip(zip.getText().trim());
            registration.setState(state.getText().trim());
            loader.<SecurityController>getController().setRegistrationData(registration);
            Stage stage = (Stage) username.getScene().getWindow();
            stage.setTitle("Create Account");
            stage.setScene(scene);
        } catch (IOException e) {
            status.setText("Not able to continue");
        }

    }
}
