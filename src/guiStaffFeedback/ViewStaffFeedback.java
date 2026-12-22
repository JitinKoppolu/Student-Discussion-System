package guiStaffFeedback;

import java.util.ArrayList;
import java.util.List;

import database.Database;
import entityClasses.Post;
import entityClasses.Reply;
import entityClasses.User;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewStaffFeedback Class. </p>
 *
 * <p> Description: Allows staff to review posts/replies and send private feedback
 * to students or other staff members. The recipient is derived automatically from
 * the selected post or reply author. The reply selection is optional. </p>
 *
 * @author Venkata Koppolu
 */
public class ViewStaffFeedback {

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static ViewStaffFeedback theView;
    private static Scene theScene;
    private static Pane theRootPane;
    protected static Stage theStage;
    protected static User theUser;
    private static Database theDatabase = applicationMain.FoundationsMain.database;

    private static Label label_Title      = new Label("Private Feedback");
    private static Label label_Post       = new Label("Select Post:");
    private static Label label_Reply      = new Label("Select Reply (optional):");
    private static Label label_Recipient  = new Label("Recipient:");
    private static Label label_RecipientValue = new Label("—");   // auto-populated, read-only
    private static Label label_Message    = new Label("Feedback Message:");

    private static ComboBox<String> comboPost  = new ComboBox<>();
    private static ComboBox<String> comboReply = new ComboBox<>();
    private static TextArea areaPostDetails    = new TextArea();
    private static TextArea areaMessage        = new TextArea();
    private static Button button_Send          = new Button("Send Feedback");
    private static Button button_Back          = new Button("Back");

    private static Alert alertInfo  = new Alert(AlertType.INFORMATION);
    private static Alert alertError = new Alert(AlertType.ERROR);

    /**********
     * <p> Method: displayStaffFeedback(Stage ps, User staffUser) </p>
     *
     * <p> Description: Entry point for staff to send private feedback. </p>
     *
     * @param ps        the JavaFX Stage to display on
     * @param staffUser the currently logged-in staff user
     */
    public static void displayStaffFeedback(Stage ps, User staffUser) {
        theStage = ps;
        theUser = staffUser;
        if (theView == null) theView = new ViewStaffFeedback();
        refreshData();
        theStage.setTitle("Private Feedback");
        theStage.setScene(theScene);
        theStage.show();
    }

    private ViewStaffFeedback() {
        theRootPane = new Pane();
        theScene = new Scene(theRootPane, width, height);

        setupLabel(label_Title, "Noto Sans", 26, width, Pos.CENTER, 0, 15);

        // Left column
        setupLabel(label_Post, "Noto Sans", 16, 200, Pos.BASELINE_LEFT, 20, 70);
        setupCombo(comboPost, 20, 95, 350);
        comboPost.setOnAction((_) -> {
            refreshReplies();
            updateRecipientLabel(); // update recipient when post changes
        });

        setupLabel(label_Reply, "Noto Sans", 16, 200, Pos.BASELINE_LEFT, 20, 145);
        setupCombo(comboReply, 20, 168, 350);
        comboReply.setOnAction((_) -> updateRecipientLabel()); // update recipient when reply changes

        // Recipient — read-only display, no combo
        setupLabel(label_Recipient, "Noto Sans", 16, 200, Pos.BASELINE_LEFT, 20, 218);
        label_RecipientValue.setFont(Font.font("Noto Sans", 16));
        label_RecipientValue.setLayoutX(20);
        label_RecipientValue.setLayoutY(241);
        label_RecipientValue.setMinWidth(350);

        setupLabel(label_Message, "Noto Sans", 16, 200, Pos.BASELINE_LEFT, 20, 295);

        areaMessage.setFont(Font.font("Noto Sans", 14));
        areaMessage.setWrapText(true);
        areaMessage.setLayoutX(20);
        areaMessage.setLayoutY(320);
        areaMessage.setPrefWidth(width - 40);
        areaMessage.setPrefHeight(height - 460);

        // Right panel — post details
        areaPostDetails.setFont(Font.font("Noto Sans", 14));
        areaPostDetails.setEditable(false);
        areaPostDetails.setWrapText(true);
        areaPostDetails.setLayoutX(390);
        areaPostDetails.setLayoutY(70);
        areaPostDetails.setPrefWidth(width - 410);
        areaPostDetails.setPrefHeight(220);

        button_Send.setFont(Font.font("Montserrat", 16));
        button_Send.setMinWidth(200);
        button_Send.setLayoutX(20);
        button_Send.setLayoutY(height - 100);
        button_Send.setOnAction((_) -> ControllerStaffFeedback.sendFeedback());

        button_Back.setFont(Font.font("Montserrat", 16));
        button_Back.setMinWidth(200);
        button_Back.setLayoutX(240);
        button_Back.setLayoutY(height - 100);
        button_Back.setOnAction((_) -> ControllerStaffFeedback.goBack());

        theRootPane.getChildren().addAll(
                label_Title, label_Post, label_Reply, label_Recipient, label_RecipientValue,
                label_Message, comboPost, comboReply,
                areaPostDetails, areaMessage, button_Send, button_Back);
    }

    /**********
     * <p> Method: refreshData() </p>
     *
     * <p> Description: Populates the post combo and triggers reply/recipient refresh. </p>
     */
    protected static void refreshData() {
        List<Post> posts = theDatabase.getPosts();
        List<String> titles = new ArrayList<>();
        for (Post p : posts) { titles.add(p.getTitle()); }
        comboPost.setItems(FXCollections.observableArrayList(titles));
        if (!titles.isEmpty()) comboPost.getSelectionModel().select(0);
        refreshReplies();
        updatePostDetails();
        updateRecipientLabel();
    }

    /**********
     * <p> Method: refreshReplies() </p>
     *
     * <p> Description: Rebuilds the reply combo for the selected post, with a
     * "None" option at the top so the reply remains optional. </p>
     */
    protected static void refreshReplies() {
        String postTitle = comboPost.getSelectionModel().getSelectedItem();
        List<String> replyTexts = new ArrayList<>();
        replyTexts.add("None");   // always first — reply is optional
        if (postTitle != null) {
            ArrayList<Reply> replies = theDatabase.getReplies(postTitle);
            for (Reply r : replies) {
                replyTexts.add(r.getAuthor().getUserName() + ": " + r.getDescription());
            }
        }
        comboReply.setItems(FXCollections.observableArrayList(replyTexts));
        comboReply.getSelectionModel().select(0); // default to "None"
        updatePostDetails();
    }

    /**********
     * <p> Method: updateRecipientLabel() </p>
     *
     * <p> Description: Automatically resolves and displays the recipient based on
     * the selected reply author, or falls back to the post author if no reply is
     * selected. </p>
     */
    protected static void updateRecipientLabel() {
        String replyText = comboReply.getSelectionModel().getSelectedItem();
        boolean replySelected = replyText != null && !replyText.isEmpty() && !replyText.equals("None");

        if (replySelected) {
            // Extract username from "username: reply text"
            int colonIdx = replyText.indexOf(": ");
            if (colonIdx > 0) {
                label_RecipientValue.setText(replyText.substring(0, colonIdx));
            } else {
                label_RecipientValue.setText("—");
            }
        } else {
            // Fall back to post author
            String postTitle = comboPost.getSelectionModel().getSelectedItem();
            if (postTitle != null) {
                ArrayList<Post> posts = theDatabase.getPosts();
                for (Post p : posts) {
                    if (p.getTitle().equals(postTitle) && p.getAuthor() != null) {
                        label_RecipientValue.setText(p.getAuthor().getUserName());
                        return;
                    }
                }
            }
            label_RecipientValue.setText("—");
        }
    }

    private static void updatePostDetails() {
        String postTitle = comboPost.getSelectionModel().getSelectedItem();
        if (postTitle == null) { areaPostDetails.setText(""); return; }
        ArrayList<Post> posts = theDatabase.getPosts();
        for (Post p : posts) {
            if (p.getTitle().equals(postTitle)) {
                StringBuilder sb = new StringBuilder();
                sb.append("Title: ").append(p.getTitle()).append("\n");
                if (p.getAuthor() != null) sb.append("Author: ").append(p.getAuthor().getUserName()).append("\n");
                sb.append("Thread: ").append(p.getThread()).append("\n\n");
                sb.append(p.getDescription());
                areaPostDetails.setText(sb.toString());
                return;
            }
        }
        areaPostDetails.setText("");
    }

    protected static void showInfo(String header, String message) {
        alertInfo.setTitle("Feedback");
        alertInfo.setHeaderText(header);
        alertInfo.setContentText(message);
        alertInfo.showAndWait();
    }

    protected static void showError(String header, String message) {
        alertError.setTitle("Feedback Error");
        alertError.setHeaderText(header);
        alertError.setContentText(message);
        alertError.showAndWait();
    }

    protected static String getSelectedPost()      { return comboPost.getSelectionModel().getSelectedItem(); }
    protected static String getSelectedReply()     { return comboReply.getSelectionModel().getSelectedItem(); }
    protected static String getMessageText()       { return areaMessage.getText(); }
    protected static User getCurrentUser()         { return theUser; }
    protected static Stage getStage()              { return theStage; }

    private static void setupLabel(Label l, String ff, double f, double w, Pos p, double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    private static void setupCombo(ComboBox<String> c, double x, double y, double w) {
        c.setLayoutX(x);
        c.setLayoutY(y);
        c.setMinWidth(w);
    }
}
