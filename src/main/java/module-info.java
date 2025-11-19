module com.vefa.traffic {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.vefa.traffic to javafx.fxml;
    exports com.vefa.traffic;
}
