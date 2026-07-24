module tsiupackages.logistics {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires mysql.connector.j;


    opens tsiupackages.logistics to javafx.fxml;
    exports tsiupackages.logistics;
}