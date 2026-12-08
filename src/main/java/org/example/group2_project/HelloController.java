package org.example.group2_project;

import bizlogic.Facade;
import VO.Customer;
import VO.User;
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
    protected void onLoginClick() throws IOException {
        if (username.getText().isEmpty() || password.getText().isEmpty()) {
            welcomeText.setText("Enter your username and password");
            return;
        }

        Stage stage = (Stage) welcomeText.getScene().getWindow();
        try {
            boolean loginSucceeded = facade.login(username.getText().trim(), password.getText());
            if (!loginSucceeded) {
                welcomeText.setText("Invalid username or password");
                return;
            }

            User user = facade.getCurrentUser();
            if (user == null) {
                welcomeText.setText("Unable to load the signed-in account.");
                return;
            }
            if (facade.isAdmin()) {
                FXMLLoader loader = new FXMLLoader(HelloController.class.getResource("admin-view.fxml"));
                Scene scene = new Scene(loader.load());
                AdminController controller = loader.getController();
                controller.setCurrentUser(user);
                stage.setTitle("Admin Dashboard");
                stage.setScene(scene);
            } else {
                FXMLLoader loader = new FXMLLoader(HelloController.class.getResource("customer-view.fxml"));
                Scene scene = new Scene(loader.load());
                CustomerDashboardController controller = loader.getController();
                stage.setTitle("Customer Dashboard");
                stage.setScene(scene);
                controller.setCustomer((Customer) user);
            }
        } catch (Exception e) {
            welcomeText.setText(e.getMessage());
        }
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

    @FXML
    private void onForgotPasswordClick() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("forgot-password-view.fxml"));
            Scene scene = new Scene(loader.load());
            ForgotPasswordController controller = loader.getController();
            controller.setUsername(username.getText().trim());
            Stage stage = (Stage) username.getScene().getWindow();
            stage.setTitle("Forgot Password");
            stage.setScene(scene);
        } catch (IOException e) {
            welcomeText.setText("Unable to open the password recovery page.");
        }
    }
}
