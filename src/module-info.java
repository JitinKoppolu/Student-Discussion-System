module HW3 {
    requires javafx.controls;
    requires java.sql;
    requires org.junit.jupiter.api;

    opens applicationMain to javafx.graphics, javafx.fxml;
    opens passwordEvaluationTestbedMain to javafx.graphics, javafx.fxml;
    opens testAutomations;
}