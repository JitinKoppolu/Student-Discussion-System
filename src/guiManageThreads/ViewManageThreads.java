package guiManageThreads;

import java.util.ArrayList;

import database.Database;
import entityClasses.Post;
import entityClasses.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewManageThreads Class. </p>
 *
 * <p> Description: Staff-side page that lists every discussion thread and lets
 * the staff member click into a thread to see its description, the posts that
 * use it (read-only), and Rename / Delete actions. </p>
 *
 * @author Annie Payne
 */
public class ViewManageThreads {

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    // Area 1
    protected static Label label_PageTitle = new Label();
    protected static Label label_UserDetails = new Label();
    protected static Button button_UpdateThisUser = new Button("Account Update");
    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

    // Area 2 (shared scroll container, contents swap between list & detail)
    protected static VBox contentBox = new VBox(8);
    protected static ScrollPane contentPane = new ScrollPane(contentBox);
    protected static Line line_Separator2 = new Line(20, 525, width - 20, 525);

    // Area 3
    protected static Button button_Return = new Button("Return");
    protected static Button button_Logout = new Button("Logout");
    protected static Button button_Quit = new Button("Quit");

    private static ViewManageThreads theView;
    protected static Database theDatabase = applicationMain.FoundationsMain.database;
    protected static Stage theStage;
    protected static Pane theRootPane;
    protected static User theUser;
    public static Scene theScene = null;

    /**********
     * Single entry point — shows the list of all threads.
     */
    public static void displayManageThreads(Stage ps, User user) {
        theStage = ps;
        theUser = user;
        if (theView == null) theView = new ViewManageThreads();

        label_UserDetails.setText("User: " + theUser.getUserName());
        label_PageTitle.setText("Manage Discussion Threads");

        button_Return.setOnAction((_) -> ControllerManageThreads.performReturnToStaffHome());
        button_Return.setText("Return");

        contentBox.getChildren().clear();
        ArrayList<String> threads = theDatabase.getThreads();
        if (threads.isEmpty()) {
            Label none = new Label("No threads have been created yet.");
            none.setFont(Font.font("Noto Sans", 14));
            contentBox.getChildren().add(none);
        } else {
            Label header = new Label("Click a thread to view, rename, or delete it:");
            header.setFont(Font.font("Noto Sans", FontWeight.BOLD, 14));
            contentBox.getChildren().add(header);
            for (String name : threads) {
                Button row = new Button(name);
                row.setFont(Font.font("Noto Sans", 14));
                row.setMinWidth(width - 80);
                row.setAlignment(Pos.BASELINE_LEFT);
                row.setOnAction((_) -> ControllerManageThreads.openThread(name));
                contentBox.getChildren().add(row);
            }
        }

        theStage.setTitle("CSE 360 Foundations: Manage Threads");
        theStage.setScene(theScene);
        theStage.show();
    }

    /**********
     * Detail view for a single thread.
     */
    public static void displayThreadDetail(Stage ps, User user, String threadName) {
        theStage = ps;
        theUser = user;
        if (theView == null) theView = new ViewManageThreads();

        label_UserDetails.setText("User: " + theUser.getUserName());
        label_PageTitle.setText("Thread: " + threadName);

        button_Return.setText("Back to Threads");
        button_Return.setOnAction((_) -> ControllerManageThreads.performReturnToList());

        contentBox.getChildren().clear();

        // Description
        Label descHeader = new Label("Description");
        descHeader.setFont(Font.font("Noto Sans", FontWeight.BOLD, 14));
        String desc = theDatabase.getThreadDescription(threadName);
        Label descBody = new Label(desc.isEmpty() ? "(no description provided)" : desc);
        descBody.setWrapText(true);
        descBody.setFont(Font.font("Noto Sans", 13));
        descBody.setMaxWidth(width - 80);

        // Posts in this thread (read-only)
        ArrayList<Post> posts = theDatabase.getPostsByThread(threadName);
        Label postsHeader = new Label("Posts in this thread (" + posts.size() + ")");
        postsHeader.setFont(Font.font("Noto Sans", FontWeight.BOLD, 14));

        VBox postsBox = new VBox(4);
        if (posts.isEmpty()) {
            Label none = new Label("No posts use this thread yet.");
            none.setFont(Font.font("Noto Sans", 13));
            postsBox.getChildren().add(none);
        } else {
            for (Post p : posts) {
                String authorName = p.getAuthor() != null ? p.getAuthor().getUserName() : "(unknown)";
                Label row = new Label("• " + p.getTitle() + "  —  by " + authorName);
                row.setFont(Font.font("Noto Sans", 13));
                row.setWrapText(true);
                row.setMaxWidth(width - 80);
                postsBox.getChildren().add(row);
            }
        }
        postsBox.setPadding(new Insets(0, 0, 0, 8));

        // Actions
        Button btnRename = new Button("Rename Thread");
        btnRename.setFont(Font.font("Montserrat", 14));
        btnRename.setOnAction((_) -> ControllerManageThreads.performRename(threadName));

        Button btnDelete = new Button("Delete Thread");
        btnDelete.setFont(Font.font("Montserrat", 14));
        btnDelete.setStyle("-fx-text-fill: white; -fx-background-color: #c0392b;");
        btnDelete.setOnAction((_) -> ControllerManageThreads.performDelete(threadName, posts.size()));

        HBox actions = new HBox(12, btnRename, btnDelete);
        actions.setPadding(new Insets(8, 0, 0, 0));

        contentBox.getChildren().addAll(
                descHeader, descBody,
                postsHeader, postsBox,
                actions);

        theStage.setTitle("CSE 360 Foundations: Thread Detail");
        theStage.setScene(theScene);
        theStage.show();
    }

    public ViewManageThreads() {
        theRootPane = new Pane();
        theScene = new Scene(theRootPane, width, height);

        // Area 1
        setupLabelUI(label_PageTitle, "Noto Sans", 26, width, Pos.CENTER, 0, 5);
        setupLabelUI(label_UserDetails, "Noto Sans", 18, width, Pos.BASELINE_LEFT, 20, 55);
        setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
        button_UpdateThisUser.setOnAction((_) ->
                guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser));

        // Area 2 — scrollable content
        contentBox.setPadding(new Insets(10));
        contentPane.setLayoutX(20);
        contentPane.setLayoutY(105);
        contentPane.setPrefSize(width - 40, 410);
        contentPane.setFitToWidth(true);

        // Area 3
        setupButtonUI(button_Return, "Montserrat", 16, 210, Pos.CENTER, 20, 540);
        setupButtonUI(button_Logout, "Montserrat", 16, 210, Pos.CENTER, 300, 540);
        button_Logout.setOnAction((_) -> ControllerManageThreads.performLogout());
        setupButtonUI(button_Quit, "Montserrat", 16, 210, Pos.CENTER, 570, 540);
        button_Quit.setOnAction((_) -> ControllerManageThreads.performQuit());

        theRootPane.getChildren().addAll(
                label_PageTitle, label_UserDetails, button_UpdateThisUser, line_Separator1,
                contentPane,
                line_Separator2, button_Return, button_Logout, button_Quit);
    }

    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }
}
