package guiStaff;

import database.Database;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/*******
 * <p> Title: ControllerManageFeedback Class. </p>
 *
 * <p> Description: Controller for the Manage Feedback page. Handles post selection, saving
 * updated feedback (US-S2), and deleting feedback after an "Are you sure?" confirmation dialog
 * (US-S3). Also handles Back and Quit navigation. </p>
 *
 * <p> Copyright: CSE 360 Team © 2025 </p>
 *
 * @author Venkata Koppolu
 *
 * @version 1.00    2025-04-20 Initial version for TP3
 */
public class ControllerManageFeedback {

    private static Database theDatabase = applicationMain.FoundationsMain.database;

    /**
     * Default constructor is not used; all methods are static.
     */
    public ControllerManageFeedback() {
    }

    /**********
     * <p> Method: loadPostFeedback() </p>
     *
     * <p> Description: Called when the staff member selects a post from the combo box.
     * Retrieves the current feedback text for that post via getPostFeedback and populates
     * the feedback TextArea. Clears the status message on each new selection.
     * Validated by TestManageFeedback. </p>
     */
    protected static void loadPostFeedback() {
        String selectedTitle = ViewManageFeedback.combo_Posts.getValue();
        if (selectedTitle == null) return;

        String currentFeedback = theDatabase.getPostFeedback(selectedTitle);
        ViewManageFeedback.area_Feedback.setText(currentFeedback);
        ViewManageFeedback.label_StatusMessage.setText("");
    }

    /**********
     * <p> Method: saveFeedback() </p>
     *
     * <p> Description: Called when the staff member clicks "Save Feedback". Reads the current
     * text from the feedback TextArea and persists it to the database via updatePostFeedback.
     * Sets a confirmation message in the status label on success, or a warning if no post is
     * selected. Satisfies User Story US-S2. Validated by TestManageFeedback. </p>
     */
    protected static void saveFeedback() {
        String selectedTitle = ViewManageFeedback.combo_Posts.getValue();
        if (selectedTitle == null) {
            ViewManageFeedback.label_StatusMessage.setText("Please select a post before saving.");
            return;
        }
        String feedbackText = ViewManageFeedback.area_Feedback.getText();
        theDatabase.updatePostFeedback(selectedTitle, feedbackText);
        ViewManageFeedback.label_StatusMessage.setText("Feedback saved successfully.");
    }

    /**********
     * <p> Method: deleteFeedback() </p>
     *
     * <p> Description: Called when the staff member clicks "Delete Feedback". First checks that
     * a post is selected. Then displays a CONFIRMATION Alert asking "Are you sure you want to
     * delete this feedback? This action cannot be undone." If the staff member confirms, the
     * feedback is cleared via deletePostFeedback and the TextArea is cleared. If cancelled,
     * no change is made. Satisfies User Story US-S3. Validated by TestManageFeedback. </p>
     */
    protected static void deleteFeedback() {
        String selectedTitle = ViewManageFeedback.combo_Posts.getValue();
        if (selectedTitle == null) {
            ViewManageFeedback.label_StatusMessage.setText("Please select a post before deleting.");
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Delete");
        confirmDialog.setHeaderText("Delete Feedback");
        confirmDialog.setContentText(
            "Are you sure you want to delete this feedback? This action cannot be undone.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            theDatabase.deletePostFeedback(selectedTitle);
            ViewManageFeedback.area_Feedback.clear();
            ViewManageFeedback.label_StatusMessage.setText("Feedback deleted.");
        }
    }

    /**********
     * <p> Method: performBack() </p>
     *
     * <p> Description: Returns the staff member to the Staff Home page. </p>
     */
    protected static void performBack() {
        ViewStaffHome.displayStaffHome(ViewManageFeedback.theStage, ViewManageFeedback.theUser);
    }

    /**********
     * <p> Method: performQuit() </p>
     *
     * <p> Description: Terminates the application. </p>
     */
    protected static void performQuit() {
        System.exit(0);
    }
}