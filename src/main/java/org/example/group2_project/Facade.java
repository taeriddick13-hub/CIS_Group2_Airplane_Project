package org.example.group2_project;

import DBPackage.DBUtil;
import bizlogic.Bizlogic;
import common.VO;
import javafx.scene.control.Alert;

public class Facade {
    private final Bizlogic.ReservationOperations bizlogic;
    private VO.User currentUser;

    public Facade() {
        DBUtil dbManager = new DBUtil();
        this.bizlogic = new Bizlogic.DefaultBizLogic(dbManager);
    }

    public void logout() {
        this.currentUser = null;
    }

    public VO.User getCurrentUser() {
        return this.currentUser;
    }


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
