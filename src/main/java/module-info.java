module inf.carvalho.museutrezedemaio {
    requires javafx.controls;
    requires javafx.fxml;


    opens inf.carvalho.museutrezedemaio to javafx.fxml;
    exports inf.carvalho.museutrezedemaio;
}