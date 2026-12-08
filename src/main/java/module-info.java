module org.example.group2_project {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires com.azure.identity;
    requires com.azure.security.keyvault.secrets;
    requires com.azure.security.keyvault.keys;


    opens org.example.group2_project to javafx.fxml;
    exports org.example.group2_project;
    exports common;
    exports bizlogic;
    exports DAOPackage;
    exports VO;
}