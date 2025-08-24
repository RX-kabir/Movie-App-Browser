module org.example.movieappbrowser {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;  // For image handling

    opens org.example.movieappbrowser.controller to javafx.fxml;
    opens org.example.movieappbrowser.model to javafx.base;
    opens org.example.movieappbrowser.util to javafx.base;

    exports org.example.movieappbrowser;
    exports org.example.movieappbrowser.controller;
    exports org.example.movieappbrowser.model;
    exports org.example.movieappbrowser.util;
}