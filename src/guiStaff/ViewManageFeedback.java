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
import entityClasses.Post;
import entityClasses.User;

import java.util.ArrayList;

/*******
 * <p> Title: ViewManageFeedback Class. </p>
 *
 * <p> Description: The Java/FX-based Staff page for managing private feedback on student posts.
 * The staff member selects a post from the combo box, views and edits its feedback in a TextArea,
 * then either saves the updated feedback or deletes it after confirming a dialog prompt.
 * This page satisfies User Stories US-S2 (Update Feedback) and US-S3 (Delete Feedback). </p>
 *
 * <p> Copyright: CSE 360 Team © 2025 </p>
 *
 * @author Venkata Koppolu
 *
 * @version 1.00    2025-04-20 Initial version for TP3
 */
public class ViewManageFeedback {

    /*-*******************************************************************************************
    Attributes
     */

    private static double width  = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    // GUI Area 1: Page title and logged-in user identity
    protected static Label label_PageTitle   = new Label();
    protected static Label label_UserDetails = new Label();

    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

    // GUI Area 2: Post selection, feedback editing, and action buttons
    protected static Label            label_SelectPost     = new Label("Select Post:");
    protected static ComboBox<String> combo_Posts          = new ComboBox<>();
    protected static Label            label_FeedbackHeader = new Label("Private Feedback:");
    protected static TextArea         area_Feedback        = new TextArea();
    protected static Button           button_SaveFeedback   = new Button("Save Feedback");
    protected static Button           button_DeleteFeedback = new Button("Delete Feedback");
    protected static Label            label_StatusMessage  = new Label();

    protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);

    // GUI Area 3: Navigation
    protected static Button button_Back = new Button("Back");
    protected static Button button_Quit = new Button("Quit");

    private static ViewManageFeedback theView;
    protected static Database theDatabase = applicationMain.FoundationsMain.database;
    protected static Stage theStage;
    protected static Pane  theRootPane;
    protected static User  theUser;
    private  static Scene  theManageFeedbackScene;

    /*-*******************************************************************************************
    Public entry point
     */

    /**********
     * <p> Method: displayManageFeedback(Stage ps, User user) </p>
     *
     * <p> Description: Single entry point from outside this package. Sets shared attributes,
     * instantiates the singleton if needed, repopulates the post combo box with all post titles
     * currently in the database, clears the feedback area and status message, then shows the page.
     * Validated by TestManageFeedback. </p>
     *
     * @param ps   specifies the JavaFX Stage to be used for this GUI
     * @param user specifies the currently logged-in staff User
     */
    public static void displayManageFeedback(Stage ps, User user) {
        theStage = ps;
        theUser  = user;

        if (theView == null) theView = new ViewManageFeedback();

        combo_Posts.getItems().clear();
        ArrayList<Post> posts = theDatabase.getPosts();
        for (Post p : posts) {
            combo_Posts.getItems().add(p.getTitle());
        }

        label_UserDetails.setText("User: " + theUser.getUserName());
        area_Feedback.clear();
        label_StatusMessage.setText("");

        theStage.setTitle("CSE 360 Foundations: Manage Feedback");
        theStage.setScene(theManageFeedbackScene);
        theStage.show();
    }

    /*-*******************************************************************************************
    Constructor (singleton)
     */

    /**********
     * <p> Method: ViewManageFeedback() </p>
     *
     * <p> Description: Initialises all GUI widget properties. Called once; subsequent visits
     * to the page re-use the same Scene and only refresh dynamic content via
     * displayManageFeedback. </p>
     */
    private ViewManageFeedback() {
        theRootPane = new Pane();
        theManageFeedbackScene = new Scene(theRootPane, width, height);

        // GUI Area 1
        label_PageTitle.setText("Manage Feedback");
        setupLabelUI(label_PageTitle,   "Noto Sans", 28, width,  Pos.CENTER,         0,  5);
        setupLabelUI(label_UserDetails, "Noto Sans", 20, width,  Pos.BASELINE_LEFT, 20, 55);

        // GUI Area 2
        setupLabelUI(label_SelectPost, "Noto Sans", 16, 130, Pos.BASELINE_LEFT, 20, 110);

        combo_Posts.setLayoutX(160);
        combo_Posts.setLayoutY(108);
        combo_Posts.setMinWidth(560);
        combo_Posts.setOnAction((_) -> { ControllerManageFeedback.loadPostFeedback(); });

        setupLabelUI(label_FeedbackHeader, "Noto Sans", 16, width - 40, Pos.BASELINE_LEFT, 20, 150);

        area_Feedback.setLayoutX(20);
        area_Feedback.setLayoutY(175);
        area_Feedback.setMinWidth(width - 40);
        area_Feedback.setMinHeight(230);
        area_Feedback.setWrapText(true);
        area_Feedback.setPromptText("No feedback yet. Type here to add feedback for this post.");

        setupButtonUI(button_SaveFeedback,   "Montserrat", 14, 200, Pos.CENTER,  20, 418);
        button_SaveFeedback.setOnAction((_) -> { ControllerManageFeedback.saveFeedback(); });

        setupButtonUI(button_DeleteFeedback, "Montserrat", 14, 200, Pos.CENTER, 240, 418);
        button_DeleteFeedback.setOnAction((_) -> { ControllerManageFeedback.deleteFeedback(); });

        setupLabelUI(label_StatusMessage, "Noto Sans", 14, width - 40, Pos.BASELINE_LEFT, 20, 455);

        // GUI Area 3
        setupButtonUI(button_Back, "Montserrat", 18, 250, Pos.CENTER,  20, 540);
        button_Back.setOnAction((_) -> { ControllerManageFeedback.performBack(); });

        setupButtonUI(button_Quit, "Montserrat", 18, 250, Pos.CENTER, 300, 540);
        button_Quit.setOnAction((_) -> { ControllerManageFeedback.performQuit(); });

        theRootPane.getChildren().addAll(
            label_PageTitle, label_UserDetails, line_Separator1,
            label_SelectPost, combo_Posts,
            label_FeedbackHeader, area_Feedback,
            button_SaveFeedback, button_DeleteFeedback,
            label_StatusMessage, line_Separator4,
            button_Back, button_Quit);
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