package guiRubric;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import entityClasses.User;
import entityClasses.Rubric;

import java.util.ArrayList;

/*******
 * <p> Title: ViewCreateRubric Class </p>
 * 
 * <p> Description: This class provides the UI for creating and updating rubrics.
 * Staff users can enter rubric name and criteria, which will be saved to the database.
 * </p>
 * 
 */
public class ViewCreateRubric {

    protected static Stage theStage;
    protected static User theUser;
    protected static ControllerRubric controller;

    protected static int currentRubricID = -1;

    protected static TextField field_Name = new TextField();
    protected static TextArea field_Criteria = new TextArea();

    protected static Button button_Save = new Button("Save Rubric");
    protected static Button button_Return = new Button("Return");

    /*****
     * <p> Method: void displayCreateRubric(Stage stage, User user, Integer rubricID, ControllerRubric controller) </p>
     * 
     * <p> Description: This method displays the rubric creation or update screen.
     * If a rubricID is provided, the screen is populated with existing rubric data.
     * Otherwise, a new rubric is created.</p>
     * 
     * @param stage is the main application stage
     * @param user is the current user
     * @param rubricID is the rubric identifier (null for create)
     * @param controller handles rubric logic
     * 
     */
    public static void displayCreateRubric(Stage stage, User user, Integer rubricID, ControllerRubric controllerInput) {

        theStage = stage;
        theUser = user;
        controller = controllerInput;

        Pane root = new Pane();
        Scene scene = new Scene(root, 800, 600);

        Label title = new Label("Create / Update Rubric");
        title.setLayoutX(280);
        title.setLayoutY(20);

        field_Name.setLayoutX(100);
        field_Name.setLayoutY(100);
        field_Name.setPrefWidth(400);
        field_Name.setPromptText("Rubric Name");

        field_Criteria.setLayoutX(100);
        field_Criteria.setLayoutY(150);
        field_Criteria.setPrefSize(400, 200);
        field_Criteria.setPromptText("Enter criteria (one per line)");

        currentRubricID = -1;

        // 🔹 LOAD EXISTING RUBRIC IF UPDATING
        if (rubricID != null) {
            currentRubricID = rubricID;

            Rubric r = null;
            for (Rubric rub : controller.getAllRubrics()) {
                if (rub.getRubricID() == rubricID) {
                    r = rub;
                    break;
                }
            }

            if (r != null) {
                field_Name.setText(r.getName());

                StringBuilder sb = new StringBuilder();
                for (String c : r.getCriteria()) {
                    sb.append(c).append("\n");
                }
                field_Criteria.setText(sb.toString());
            }
        }

        button_Save.setLayoutX(300);
        button_Save.setLayoutY(380);

        button_Save.setOnAction(e -> {

            String name = field_Name.getText();

            String[] lines = field_Criteria.getText().split("\n");
            ArrayList<String> criteria = new ArrayList<>();

            for (String line : lines) {
                if (!line.isBlank()) {
                    criteria.add(line.trim());
                }
            }

            if (currentRubricID == -1) {
                controller.createRubric(name, criteria);
            } else {
                controller.updateRubric(currentRubricID, name, criteria);
            }

            ViewRubric.displayRubric(theStage, theUser, controller.getDatabase());
        });

        button_Return.setLayoutX(300);
        button_Return.setLayoutY(450);

        button_Return.setOnAction(e -> {
        	ViewRubric.displayRubric(theStage, theUser, controller.getDatabase());
        });

        root.getChildren().addAll(
            title, field_Name, field_Criteria,
            button_Save, button_Return
        );

        theStage.setScene(scene);
        theStage.show();
    }
}