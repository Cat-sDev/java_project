module smart_pharmacy_management {
	requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires mysql.connector.j;
    requires java.desktop;


    opens application to javafx.graphics, javafx.fxml;
    exports application;
    opens application.controller to javafx.graphics, javafx.fxml;
    opens application.dao to javafx.graphics, javafx.fxml;
    opens application.model to javafx.base;
    opens application.util to javafx.graphics, javafx.fxml;
    opens ressources to javafx.graphics, javafx.fxml;
}
