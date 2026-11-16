module smart_pharmacy_management {
	requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires jakarta.mail;
    requires mysql.connector.j;
    requires java.desktop;
    requires java.prefs;
    requires com.google.zxing;


    opens application to javafx.graphics, javafx.fxml;
    exports application;
    opens application.controller to javafx.graphics, javafx.fxml;
    opens application.dao to javafx.graphics, javafx.fxml;
    opens application.model to javafx.base;
    opens application.util to javafx.graphics, javafx.fxml;
}
