module com.example.smartfit {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.smartfit to javafx.fxml;
    opens com.example.smartfit.controller to javafx.fxml;
    opens com.example.smartfit.model to javafx.base;

    exports com.example.smartfit;
    exports com.example.smartfit.repository;
    opens com.example.smartfit.repository to javafx.fxml;

}