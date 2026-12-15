module org.example.trimestral1interfaces {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.trimestral1interfaces to javafx.fxml;
    exports org.example.trimestral1interfaces;
}