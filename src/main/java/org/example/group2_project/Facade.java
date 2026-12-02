package org.example.group2_project;

import common.VO;
import javafx.scene.control.Alert;

public class Facade {
    public void process(VO vo) {
        try {

        } catch (Exception e) {
            showErrorAlert("Error", "An error occurred during the login process: " + e.getMessage());
        }
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
