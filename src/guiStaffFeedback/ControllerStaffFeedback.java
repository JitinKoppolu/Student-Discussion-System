package guiStaffFeedback;

import database.Database;
import entityClasses.Post;
import entityClasses.Reply;
import java.util.ArrayList;

/*******
 * <p> Title: ControllerStaffFeedback Class. </p>
 *
 * <p> Description: Handles actions for the staff private feedback page. </p>
 *
 * @author Venkata Koppolu
 */
public class ControllerStaffFeedback {

    private static Database theDatabase = applicationMain.FoundationsMain.database;

    /**********
     * <p> Method: sendFeedback() </p>
     *
     * <p> Description: Sends private feedback to the author of the selected post or
     * reply. If a reply is selected, the recipient is the reply's author; otherwise
     * the recipient is the post's author. The reply selection is optional. </p>
     */
    protected static void sendFeedback() {
        if (!ViewStaffFeedback.getCurrentUser().getStaff()) {
            ViewStaffFeedback.showError("Permission Denied", "Only staff members can send private feedback.");
            return;
        }

        String postTitle = ViewStaffFeedback.getSelectedPost();
        String replyText = ViewStaffFeedback.getSelectedReply(); // may be null or "None"
        String message = ViewStaffFeedback.getMessageText();

        if (postTitle == null || postTitle.isEmpty()) {
            ViewStaffFeedback.showError("Missing Post", "Please select a post to give feedback on.");
            return;
        }
        if (message == null || message.trim().isEmpty()) {
            ViewStaffFeedback.showError("Missing Message", "Feedback cannot be blank.");
            return;
        }

        // Derive recipient automatically based on reply or post author
        String recipient = null;
        String replyToSave = null;

        boolean replySelected = replyText != null && !replyText.isEmpty() && !replyText.equals("None");

        if (replySelected) {
            // Extract author from "username: reply text" format
            ArrayList<Reply> replies = theDatabase.getReplies(postTitle);
            for (Reply r : replies) {
                String formatted = r.getAuthor().getUserName() + ": " + r.getDescription();
                if (formatted.equals(replyText)) {
                    recipient = r.getAuthor().getUserName();
                    replyToSave = r.getDescription(); // save just the description, not the prefix
                    break;
                }
            }
            if (recipient == null) {
                ViewStaffFeedback.showError("Reply Error", "Could not resolve reply author. Please try again.");
                return;
            }
        } else {
            // No reply selected — use post author
            ArrayList<Post> posts = theDatabase.getPosts();
            for (Post p : posts) {
                if (p.getTitle().equals(postTitle)) {
                    if (p.getAuthor() == null) {
                        ViewStaffFeedback.showError("Post Error", "This post has no author to send feedback to.");
                        return;
                    }
                    recipient = p.getAuthor().getUserName();
                    break;
                }
            }
            if (recipient == null) {
                ViewStaffFeedback.showError("Post Error", "Could not resolve post author. Please try again.");
                return;
            }
        }

        boolean inserted = theDatabase.addFeedback(
                ViewStaffFeedback.getCurrentUser().getUserName(),
                recipient,
                postTitle,
                replyToSave,
                message.trim());

        if (inserted) {
            ViewStaffFeedback.showInfo("Feedback Sent", "Private feedback was sent to " + recipient + ".");
        } else {
            ViewStaffFeedback.showError("Save Failed", "Unable to store feedback. Please try again.");
        }
    }

    /**********
     * <p> Method: goBack() </p>
     *
     * <p> Description: Returns the staff member to the Staff Home page. </p>
     */
    protected static void goBack() {
        guiStaff.ViewStaffHome.displayStaffHome(ViewStaffFeedback.getStage(), ViewStaffFeedback.getCurrentUser());
    }
}
