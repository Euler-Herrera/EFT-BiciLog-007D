module bicilog {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens app to javafx.fxml;
    opens controller to javafx.fxml;
    opens model to javafx.base;

    exports app;
}