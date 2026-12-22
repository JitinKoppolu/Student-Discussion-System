package guiCreateThread;

import database.Database;
import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewCreateThread Class. </p>
 *
 * <p> Description: Where a staff member creates a discussion
 * thread. Students can then label and sort their posts by the created
 * threads. </p>
 *
 * @author Annie Payne
 *
 */
public class ViewCreateThread {

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    // Area 1
    protected static Label label_PageTitle = new Label();
    protected static Label label_UserDetails = new Label();
    protected static Button button_UpdateThisUser = new Button("Account Update");
    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

    // Area 2
    protected static Label label_ThreadName = new Label("Thread Name");
    protected static TextField text_ThreadName = new TextField();
    protected static Label label_ThreadDescription = new Label("Thread Description");
    protected static TextArea text_ThreadDescription = new TextArea();
    protected static Button button_Create = new Button("Create Thread");
    protected static Line line_Separator2 = new Line(20, 525, width - 20, 525);

    // Area 3
    protected static Button button_Return = new Button("Return");
    protected static Button button_Logout = new Button("Logout");
    protected static Button button_Quit = new Button("Quit");

    protected static Alert alert_threadCreated = new Alert(AlertType.INFORMATION);
    protected static Alert alert_threadFailed = new Alert(AlertType.INFORMATION);

    private static ViewCreateThread theView;
    protected static Database theDatabase = applicationMain.FoundationsMain.database;
    protected static Stage theStage;
    protected static Pane theRootPane;
    protected static User theUser;
    public static Scene theCreateThreadScene = null;

    /**********
     * Single entry point from outside the package to display the Create Thread page.
     *
     * @param ps   the active JavaFX Stage
     * @param user the staff User creating the thread
     */
    public static void displayCreateThread(Stage ps, User user) {
        theStage = ps;
        theUser = user;

        if (theView == null) theView = new ViewCreateThread();

        label_UserDetails.setText("User: " + theUser.getUserName());
        label_PageTitle.setText("Create Discussion Thread");

        text_ThreadName.setText("");
        text_ThreadDescription.setText("");

        button_Create.setOnAction((_) -> {
            String error = ControllerCreateThread.createThread(
                    theUser,
                    text_ThreadName.getText(),
                    text_ThreadDescription.getText());
            if (error.isEmpty()) {
                alert_threadCreated.showAndWait();
                guiStaff.ViewStaffHome.displayStaffHome(theStage, theUser);
            } else {
                alert_threadFailed.setHeaderText(error);
                alert_threadFailed.showAndWait();
            }
        });

        button_Return.setOnAction((_) -> ControllerCreateThread.performReturn());
        button_Logout.setOnAction((_) -> ControllerCreateThread.performLogout());
        button_Quit.setOnAction((_) -> ControllerCreateThread.performQuit());

        theStage.setTitle("CSE 360 Foundations: Create Discussion Thread");
        theStage.setScene(theCreateThreadScene);
        theStage.show();
    }

    public ViewCreateThread() {
        theRootPane = new Pane();
        theCreateThreadScene = new Scene(theRootPane, width, height);

        // Area 1
        setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);
        setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);

        setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
        button_UpdateThisUser.setOnAction((_) ->
                guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser));

        // Area 2
        setupLabelUI(label_ThreadName, "Noto Sans", 16, 250, Pos.BASELINE_LEFT, 20, 105);
        setupTextUI(text_ThreadName, "Noto Sans", 18, 350, Pos.BASELINE_LEFT, 20, 130, true);

        setupLabelUI(label_ThreadDescription, "Noto Sans", 16, 350, Pos.BASELINE_LEFT, 20, 175);
        setupTextAreaUI(text_ThreadDescription, "Noto Sans", 14, 350, 20, 200, true);
        text_ThreadDescription.setMinHeight(240);
        text_ThreadDescription.setWrapText(true);

        setupButtonUI(button_Create, "Montserrat", 18, 210, Pos.CENTER, 280, 465);

        alert_threadCreated.setTitle("Thread Created");
        alert_threadCreated.setHeaderText("Your discussion thread has been created.");
        alert_threadCreated.setContentText("Students can now label and sort posts with it.");

        alert_threadFailed.setTitle("Thread Creation Failed");
        alert_threadFailed.setContentText("Correct the fields and try again.");

        // Area 3
        setupButtonUI(button_Return, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
        setupButtonUI(button_Logout, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
        setupButtonUI(button_Quit, "Montserrat", 18, 210, Pos.CENTER, 570, 540);

        theRootPane.getChildren().addAll(
                label_PageTitle, label_UserDetails, button_UpdateThisUser, line_Separator1,
                label_ThreadName, text_ThreadName,
                label_ThreadDescription, text_ThreadDescription,
                button_Create,
                line_Separator2,
                button_Return, button_Logout, button_Quit);
    }

    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    protected static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }

    private void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x, double y, boolean e) {
        t.setFont(Font.font(ff, f));
        t.setMinWidth(w);
        t.setMaxWidth(w);
        t.setAlignment(p);
        t.setLayoutX(x);
        t.setLayoutY(y);
        t.setEditable(e);
    }

    private void setupTextAreaUI(TextArea t, String ff, double f, double w, double x, double y, boolean e) {
        t.setFont(Font.font(ff, f));
        t.setMinWidth(w);
        t.setMaxWidth(w);
        t.setLayoutX(x);
        t.setLayoutY(y);
        t.setEditable(e);
    }
}
