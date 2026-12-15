module com.autoplus {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.autoplus.controller to javafx.fxml;
    opens com.autoplus.util to javafx.fxml;
    opens com.autoplus.model to javafx.base;

    exports com.autoplus;
}
