module com.trackinglab {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.trackinglab to javafx.fxml;
    exports com.trackinglab;
}
