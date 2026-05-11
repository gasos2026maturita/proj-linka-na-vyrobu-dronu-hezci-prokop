module linka.gui {
    requires javafx.controls;
    requires javafx.fxml;


    opens linka.gui to javafx.fxml;
    exports linka.gui;
}