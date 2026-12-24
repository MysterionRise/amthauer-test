module amthauer {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.mystic.amthauer to javafx.fxml, javafx.graphics;
}
