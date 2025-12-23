module com.example.carrentalsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.naming;
    requires java.desktop;
    requires opencv;
    requires mysql.connector.j;
    requires jBCrypt;

    opens Controller to javafx.fxml;
    opens Model to javafx.fxml;
    opens Views to javafx.fxml;

    exports Controller;
    exports Model;
    exports Views;
}
