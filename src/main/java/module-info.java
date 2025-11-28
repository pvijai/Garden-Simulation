module com.example.garden_simulation {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.logging.log4j;
    requires javafx.graphics;
    requires java.logging;
    requires org.apache.logging.log4j.core;
    requires java.desktop;
    opens com.example.garden_simulation to javafx.fxml;
    exports com.example.garden_simulation;
    opens com.example.garden_simulation.ui to javafx.fxml;
    exports com.example.garden_simulation.ui;
    exports com.example.garden_simulation.ui.utilities;
    opens com.example.garden_simulation.ui.utilities to javafx.fxml;
}