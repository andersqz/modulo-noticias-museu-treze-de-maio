module inf.carvalho.museutrezedemaio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;
    requires java.desktop;


    opens inf.carvalho.museutrezedemaio to javafx.fxml;
    exports inf.carvalho.museutrezedemaio;

    opens inf.carvalho.museutrezedemaio.controller to javafx.fxml;
}