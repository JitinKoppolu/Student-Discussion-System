package guiStaff;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import database.Database;
import entityClasses.User;

/*******
 * <p> Title: ViewStudentActivity Class. </p>
 *
 * <p> Description: The Java/FX-based Staff page for viewing student posts and replies.
 * The staff member selects a student from the combo box, and the page displays that student's
 * post count, reply count, and the full text of each post together with any replies it received.
 * This page satisfies User Story US-S1. </p>
 *
 * <p> Copyright: CSE 360 Team © 2025 </p>
 *
 * @author Nayana Nona Dinamoni
 *
 * @version 1.00    2025-04-20 Initial version for TP3
 */
public class ViewStudentActivity {

    /*-*******************************************************************************************
    Attributes
     */

    private static double width  = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    // GUI Area 1: Page title and logged-in user identity
    protected static Label label_PageTitle   = new Label();
    protected static Label label_UserDetails = new Label();

    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

    // GUI Area 2: Student selection, thread filter, and activity display
    protected static Label             label_SelectStudent = new Label("Select Student:");
    protected static ComboBox<String>  combo_Students      = new ComboBox<>();
    protected static Label             label_FilterThread  = new Label("Filter by Thread:");
    protected static ComboBox<String>  combo_Threads       = new ComboBox<>();
    protected static Label             label_ActivityStats = new Label();
    protected static TextArea          area_ActivityDisplay = new TextArea();

    protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);

    // GUI Area 3: Navigation
    protected static Button button_Back = new Button("Back");
    protected static Button button_Quit = new Button("Quit");

    private static ViewStudentActivity theView;
    protected static Database theDatabase = applicationMain.FoundationsMain.database;
    protected static Stage theStage;
    protected static Pane  theRootPane;
    protected static User  theUser;
    private  static Scene  theStudentActivityScene;

    /*-*******************************************************************************************
    Public entry point
     */

    /**********
     * <p> Method: displayStudentActivity(Stage ps, User user) </p>
     *
     * <p> Description: Single entry point from outside this package. Sets shared attributes,
     * instantiates the singleton if needed, repopulates the student combo box with all users
     * whose student flag is true, resets the stats label and display area, then shows the page.
     * Validated by TestStudentActivity. </p>
     *
     * @param ps   specifies the JavaFX Stage to be used for this GUI
     * @param user specifies the currently logged-in staff User
     */
    public static void displayStudentActivity(Stage ps, User user) {
        theStage = ps;
        theUser  = user;

        if (theView == null) theView = new ViewStudentActivity();

        combo_Students.getItems().clear();
        java.util.List<User> allUsers = theDatabase.getAllUsers();
        for (User u : allUsers) {
            if (u.getStudent()) {
                combo_Students.getItems().add(u.getUserName());
            }
        }

        combo_Threads.getItems().clear();
        combo_Threads.getItems().add("All Threads");
        for (String t : theDatabase.getThreads()) {
            combo_Threads.getItems().add(t);
        }
        combo_Threads.getSelectionModel().select("All Threads");

        label_UserDetails.setText("User: " + theUser.getUserName());
        label_ActivityStats.setText("Select a student to view their activity.");
        area_ActivityDisplay.clear();

        theStage.setTitle("CSE 360 Foundations: Student Activity");
        theStage.setScene(theStudentActivityScene);
        theStage.show();
    }

    /*-*******************************************************************************************
    Constructor (singleton)
     */

    /**********
     * <p> Method: ViewStudentActivity() </p>
     *
     * <p> Description: Initialises all GUI widget properties. Called once; subsequent visits
     * to the page re-use the same Scene and only refresh dynamic content via
     * displayStudentActivity. </p>
     */
    private ViewStudentActivity() {
        theRootPane = new Pane();
        theStudentActivityScene = new Scene(theRootPane, width, height);

        // GUI Area 1
        label_PageTitle.setText("Student Posts & Replies");
        setupLabelUI(label_PageTitle,   "Noto Sans",   28, width,       Pos.CENTER,          0,   5);
        setupLabelUI(label_UserDetails, "Noto Sans",   20, width,       Pos.BASELINE_LEFT,   20,  55);

        // GUI Area 2
        setupLabelUI(label_SelectStudent, "Noto Sans", 16, 160, Pos.BASELINE_LEFT, 20, 110);

        combo_Students.setLayoutX(190);
        combo_Students.setLayoutY(108);
        combo_Students.setMinWidth(250);
        combo_Students.setOnAction((_) -> { ControllerStudentActivity.loadStudentActivity(); });

        setupLabelUI(label_FilterThread, "Noto Sans", 16, 140, Pos.BASELINE_LEFT, 460, 110);
        combo_Threads.setLayoutX(600);
        combo_Threads.setLayoutY(108);
        combo_Threads.setMinWidth(170);
        combo_Threads.setOnAction((_) -> { ControllerStudentActivity.loadStudentActivity(); });

        setupLabelUI(label_ActivityStats, "Noto Sans", 14, width - 40, Pos.BASELINE_LEFT, 20, 145);

        area_ActivityDisplay.setLayoutX(20);
        area_ActivityDisplay.setLayoutY(175);
        area_ActivityDisplay.setMinWidth(width - 40);
        area_ActivityDisplay.setMinHeight(320);
        area_ActivityDisplay.setEditable(false);
        area_ActivityDisplay.setWrapText(true);

        // GUI Area 3
        setupButtonUI(button_Back, "Montserrat", 18, 250, Pos.CENTER,  20, 540);
        button_Back.setOnAction((_) -> { ControllerStudentActivity.performBack(); });

        setupButtonUI(button_Quit, "Montserrat", 18, 250, Pos.CENTER, 300, 540);
        button_Quit.setOnAction((_) -> { ControllerStudentActivity.performQuit(); });

        theRootPane.getChildren().addAll(
            label_PageTitle, label_UserDetails, line_Separator1,
            label_SelectStudent, combo_Students,
            label_FilterThread, combo_Threads,
            label_ActivityStats,
            area_ActivityDisplay, line_Separator4, button_Back, button_Quit);
    }

    /*-*******************************************************************************************
    Helper methods
     */

    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p,
            double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    private static void setupButtonUI(Button b, String ff, double f, double w, Pos p,
            double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }
}