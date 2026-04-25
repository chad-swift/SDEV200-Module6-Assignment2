module org.example.sdev200module6assignment2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.sdev200module6assignment2 to javafx.fxml;
    exports org.example.sdev200module6assignment2;
}