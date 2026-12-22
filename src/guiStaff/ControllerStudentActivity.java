package guiStaff;

import database.Database;
import entityClasses.Post;
import entityClasses.Reply;

import java.util.ArrayList;

/*******
 * <p> Title: ControllerStudentActivity Class. </p>
 *
 * <p> Description: Controller for the Student Activity page. Handles selection events from the
 * student combo box and navigation actions. When a student is selected, this controller queries
 * the database for that student's posts and replies and populates the display area.
 * Satisfies User Story US-S1. </p>
 *
 * <p> Copyright: CSE 360 Team © 2025 </p>
 *
 * @author Nayana Nona Dinamoni
 *
 * @version 1.00    2025-04-20 Initial version for TP3
 */
public class ControllerStudentActivity {

    private static Database theDatabase = applicationMain.FoundationsMain.database;

    /**
     * Default constructor is not used; all methods are static.
     */
    public ControllerStudentActivity() {
    }

    /**********
     * <p> Method: loadStudentActivity() </p>
     *
     * <p> Description: Called when the staff member selects a student from the combo box
     * or changes the thread filter. Retrieves that student's posts (via getUserPosts) and
     * replies (via getUserReplies), filters posts by the selected thread if one is chosen,
     * updates the stats label with counts, and populates the display TextArea with each
     * post title, thread, body, and any replies that post received. If the student has no
     * posts, a "No posts found" message is shown instead. Validated by TestStudentActivity. </p>
     */
    protected static void loadStudentActivity() {
        String selectedUser = ViewStudentActivity.combo_Students.getValue();
        if (selectedUser == null) return;

        String selectedThread = ViewStudentActivity.combo_Threads.getValue();

        ArrayList<Post>  allPosts    = theDatabase.getUserPosts(selectedUser);
        ArrayList<Reply> userReplies = theDatabase.getUserReplies(selectedUser);

        ArrayList<Post> posts = new ArrayList<>();
        for (Post p : allPosts) {
            if (selectedThread == null || selectedThread.equals("All Threads")) {
                posts.add(p);
            } else {
                String t = p.getThread() != null ? p.getThread() : "General";
                if (t.equals(selectedThread)) {
                    posts.add(p);
                }
            }
        }

        String threadLabel = (selectedThread == null || selectedThread.equals("All Threads"))
            ? "" : "  (thread: " + selectedThread + ")";
        ViewStudentActivity.label_ActivityStats.setText(
            "Posts: " + posts.size() + threadLabel
            + "     |     Replies made: " + userReplies.size());

        String display = "=== ACTIVITY FOR: " + selectedUser + " ===\n\n";

        if (posts.size() == 0) {
            display = display + "(No posts found for this student" + threadLabel + ".)\n";
        }

        for (Post p : posts) {
            display = display + "[POST]  " + p.getTitle() + "\n";
            display = display + "Thread: " + p.getThread() + "\n";
            display = display + p.getDescription() + "\n";

            ArrayList<Reply> postReplies = theDatabase.getReplies(p.getTitle());
            if (postReplies.size() > 0) {
                display = display + "\n  -- Replies to this post --\n";
                for (Reply r : postReplies) {
                    display = display
                        + "  [REPLY by " + r.getAuthor().getUserName() + "]  "
                        + r.getDescription() + "\n";
                }
            }
            display = display + "\n--------------------------------------\n\n";
        }

        ViewStudentActivity.area_ActivityDisplay.setText(display);
    }

    /**********
     * <p> Method: performBack() </p>
     *
     * <p> Description: Returns the staff member to the Staff Home page. </p>
     */
    protected static void performBack() {
        ViewStaffHome.displayStaffHome(ViewStudentActivity.theStage, ViewStudentActivity.theUser);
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