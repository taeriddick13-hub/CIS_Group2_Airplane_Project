package org.example.group2_project;

import bizlogic.Facade;
import VO.Customer;
import VO.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class ForgotPasswordController {
    @FXML
    private TextField username;

    @FXML
    private TextField securityAnswer;

    @FXML
    private Label question;

    @FXML
    private Label status;

    @FXML
    private Button verifyButton;

    private final Facade facade = new Facade();
    private boolean questionLoaded;
    private String questionUsername;

    @FXML
    private void initialize() {
        securityAnswer.setDisable(true);
        verifyButton.setDisable(true);
    }

    void setUsername(String value) {
        username.setText(value);
    }

    @FXML
    private void onShowQuestionClick() {
        String accountName = username.getText().trim();
        if (accountName.isEmpty()) {
            status.setText("Enter your username to find your security question.");
            return;
        }

        try {
            questionLoaded = false;
            questionUsername = null;
            question.setText("");
            securityAnswer.clear();
            securityAnswer.setDisable(true);
            verifyButton.setDisable(true);
            String accountQuestion = facade.getSecurityQuestion(accountName);
            if (accountQuestion == null || accountQuestion.isBlank()) {
                status.setText("No security question was found for that username.");
                return;
            }

            question.setText(accountQuestion);
            questionLoaded = true;
            questionUsername = accountName;
            securityAnswer.setDisable(false);
            verifyButton.setDisable(false);
            status.setText("");
        } catch (Exception e) {
            status.setText("Unable to load your security question: " + e.getMessage());
        }
    }

    @FXML
    private void onVerifyAnswerClick() {
        if (!questionLoaded) {
            status.setText("Load your security question first.");
            return;
        }
        String accountName = username.getText().trim();
        if (!accountName.equals(questionUsername)) {
            status.setText("Show the security question for this username before verifying.");
            return;
        }
        String answer = securityAnswer.getText().trim();
        if (answer.isEmpty()) {
            status.setText("Enter an answer to your security question.");
            return;
        }

        try {
            String recoveredPassword = facade.recoverPassword(accountName, answer);
            if (recoveredPassword == null || !facade.login(accountName, recoveredPassword)) {
                status.setText("The username or security answer is incorrect.");
                return;
            }
            User loggedInUser = facade.getCurrentUser();
            if (!(loggedInUser instanceof Customer customer)) {
                status.setText("Password recovery is only available for customer accounts.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("customer-view.fxml"));
            Scene scene = new Scene(loader.load());
            CustomerDashboardController controller = loader.getController();
            controller.setCustomer(customer);
            Stage stage = (Stage) username.getScene().getWindow();
            stage.setTitle("Customer Dashboard");
            stage.setScene(scene);
        } catch (IOException e) {
            status.setText("Unable to open the customer page.");
        } catch (Exception e) {
            status.setText("Unable to verify your answer: " + e.getMessage());
        }
    }

    @FXML
    private void onBackToLoginClick() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) username.getScene().getWindow();
            stage.setTitle("Log In");
            stage.setScene(scene);
        } catch (IOException e) {
            status.setText("Unable to return to the login page.");
        }
    }
}
