package guiFeedbackInbox;

import java.util.List;

import database.Database;
import entityClasses.Feedback;
import entityClasses.User;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewFeedbackInbox Class. </p>
 *
 * <p> Description: Displays private feedback for the current user. For students,
 * shows only received feedback. For staff, shows both sent and received feedback
 * in two clearly labeled sections, supporting coaching and mentorship tracking. </p>
 *
 * @author Venkata Koppolu
 */
public class ViewFeedbackInbox {

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static ViewFeedbackInbox theView;
    private static Scene theScene;
    private static Pane theRootPane;
    protected static Stage theStage;
    protected static User theUser;
    private static Database theDatabase = applicationMain.FoundationsMain.database;

    private static Label label_Title = new Label();
    private static Button button_BackToHome = new Button();
    private static ScrollPane scroll = new ScrollPane();
    private static VBox feedbackList = new VBox(10);

    /**********
     * <p> Method: displayFeedbackInbox(Stage ps, User user) </p>
     *
     * <p> Description: Entry point to view private feedback. Staff users see both
     * sent and received sections; students see received feedback only. The back
     * button label and destination are set dynamically based on the user's role. </p>
     *
     * @param ps   the JavaFX Stage to display on
     * @param user the currently logged-in user
     */
    public static void displayFeedbackInbox(Stage ps, User user) {
        theStage = ps;
        theUser = user;
        if (theView == null) theView = new ViewFeedbackInbox();

        // Dynamic title and back button label based on role
        label_Title.setText(user.getStaff() ? "Feedback (Sent & Received)" : "Private Feedback Inbox");
        button_BackToHome.setText(user.getStaff() ? "Back to Staff Home" : "Back to Home");

        refreshFeedback();
        theStage.setTitle("Feedback Inbox");
        theStage.setScene(theScene);
        theStage.show();
    }

    private ViewFeedbackInbox() {
        theRootPane = new Pane();
        theScene = new Scene(theRootPane, width, height);

        label_Title.setFont(Font.font("Noto Sans", 26));
        label_Title.setMinWidth(width);
        label_Title.setAlignment(Pos.CENTER);
        label_Title.setLayoutX(0);
        label_Title.setLayoutY(10);

        button_BackToHome.setFont(Font.font("Montserrat", 18));
        button_BackToHome.setMinWidth(250);
        button_BackToHome.setAlignment(Pos.CENTER);
        button_BackToHome.setLayoutX(20);
        button_BackToHome.setLayoutY(height - 60);
        button_BackToHome.setOnAction((_) -> {
            if (theUser.getStaff()) {
                guiStaff.ViewStaffHome.displayStaffHome(theStage, theUser);
            } else {
                guiStudent.ViewStudentHome.displayStudentHome(theStage, theUser);
            }
        });

        scroll.setLayoutX(20);
        scroll.setLayoutY(60);
        scroll.setPrefWidth(width - 40);
        scroll.setPrefHeight(height - 140);
        scroll.setContent(feedbackList);

        feedbackList.setPadding(new Insets(10));

        theRootPane.getChildren().addAll(label_Title, scroll, button_BackToHome);
    }

    /**********
     * <p> Method: refreshFeedback() </p>
     *
     * <p> Description: Rebuilds the feedback display. For staff, renders a "Received"
     * section and a "Sent" section. For students, renders received feedback only. </p>
     */
    protected static void refreshFeedback() {
        feedbackList.getChildren().clear();

        if (theUser.getStaff()) {
            // --- Received section ---
            addSectionHeader("Received");
            List<Feedback> received = theDatabase.getFeedbackForUser(theUser.getUserName());
            if (received.isEmpty()) {
                addEmptyNote("No feedback received yet.");
            } else {
                for (Feedback fb : received) addFeedbackCard(fb, false);
            }

            feedbackList.getChildren().add(new Separator());

            // --- Sent section ---
            addSectionHeader("Sent");
            List<Feedback> sent = theDatabase.getFeedbackSentBy(theUser.getUserName());
            if (sent.isEmpty()) {
                addEmptyNote("No feedback sent yet.");
            } else {
                for (Feedback fb : sent) addFeedbackCard(fb, true);
            }

        } else {
            // Students see received only
            List<Feedback> received = theDatabase.getFeedbackForUser(theUser.getUserName());
            if (received.isEmpty()) {
                addEmptyNote("No private feedback yet.");
            } else {
                for (Feedback fb : received) addFeedbackCard(fb, false);
            }
        }
    }

    /**********
     * <p> Method: addSectionHeader(String title) </p>
     *
     * <p> Description: Adds a bold section heading label to the feedback list. </p>
     *
     * @param title the heading text to display
     */
    private static void addSectionHeader(String title) {
        Label header = new Label(title);
        header.setFont(Font.font("Noto Sans", FontWeight.BOLD, 18));
        feedbackList.getChildren().add(header);
    }

    /**********
     * <p> Method: addEmptyNote(String message) </p>
     *
     * <p> Description: Adds a placeholder label when a section has no feedback. </p>
     *
     * @param message the placeholder text to display
     */
    private static void addEmptyNote(String message) {
        Label none = new Label(message);
        none.setFont(Font.font("Noto Sans", 14));
        feedbackList.getChildren().add(none);
    }

    /**********
     * <p> Method: addFeedbackCard(Feedback fb, boolean isSent) </p>
     *
     * <p> Description: Builds and adds a read-only TextArea card for a single feedback
     * entry. The isSent flag controls whether the card shows the recipient (sent view)
     * or the sender (received view). </p>
     *
     * @param fb     the Feedback object to render
     * @param isSent true if this card is in the Sent section, false if Received
     */
    private static void addFeedbackCard(Feedback fb, boolean isSent) {
        TextArea box = new TextArea();
        box.setEditable(false);
        box.setWrapText(true);
        StringBuilder sb = new StringBuilder();
        if (isSent) {
            sb.append("To: ").append(fb.getRecipient()).append("\n");
        } else {
            sb.append("From: ").append(fb.getSender()).append("\n");
        }
        sb.append("Date: ").append(fb.getCreatedAt()).append("\n");
        if (fb.getPostTitle() != null) {
            sb.append("Post: ").append(fb.getPostTitle()).append("\n");
        }
        if (fb.getReplyDescription() != null && !fb.getReplyDescription().isEmpty()) {
            sb.append("Reply: ").append(fb.getReplyDescription()).append("\n");
        }
        sb.append("\n").append(fb.getMessage());
        box.setText(sb.toString());
        feedbackList.getChildren().add(box);
    }
}