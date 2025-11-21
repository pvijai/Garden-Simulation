module com.example.garden_simulation {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.logging.log4j;

    //requires com.example.garden_simulation;


    opens com.example.garden_simulation to javafx.fxml;
    exports com.example.garden_simulation;
}