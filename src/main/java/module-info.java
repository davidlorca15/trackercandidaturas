module com.example.tracker {
    requires java.sql;
    requires java.naming;
    requires javafx.controls;
    requires javafx.fxml;
    requires mysql.connector.j;

    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    opens com.example.tracker.ui to javafx.fxml;
    opens com.example.tracker.model to javafx.base, org.hibernate.orm.core;

    exports com.example.tracker;
    exports com.example.tracker.ui;
    exports com.example.tracker.model;
    exports com.example.tracker.business;
    exports com.example.tracker.data;
}