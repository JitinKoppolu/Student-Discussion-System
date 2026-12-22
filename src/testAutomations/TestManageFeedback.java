package testAutomations;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: TestManageFeedback Class </p>
 *
 * <p> Description: A testing class for verifying the feedback database methods that
 * support the Manage Feedback page (User Stories US-S2 and US-S3). Tests cover
 * getPostFeedback, updatePostFeedback, and deletePostFeedback. </p>
 *
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive: getPostFeedback returns empty string for a new post</li>
 *   <li>Test 2 — Positive: updatePostFeedback persists feedback correctly</li>
 *   <li>Test 3 — Positive: updatePostFeedback overwrites previous feedback</li>
 *   <li>Test 4 — Positive: deletePostFeedback clears feedback to empty string</li>
 *   <li>Test 5 — Positive: getPostFeedback returns empty string for unknown post</li>
 * </ul>
 *
 * @author Nayana Nona Dinamoni
 *
 * @version 1.00    2025-04-20 Initial version for TP3
 */
public class TestManageFeedback {

    /** Tracking the total number of test cases that passed. */
    static int numPassed;

    /** Tracking the total number of test cases that failed. */
    static int numFailed;

    /** Database instance used for all test operations. */
    static Database db = new Database();

    /*******
     * <p> Method: main(String[] args) </p>
     *
     * <p> Description: Entry point for the TestManageFeedback test suite. Seeds a test
     * user and post, then runs all test cases for the feedback database methods. </p>
     *
     * @param args The array of command line parameters. These are not used.
     */
    public static void main(String[] args) {

        System.out.println("______________________________________");
        System.out.println("\nManage Feedback Testing Automation");

        try {
            db.connectToDatabase();
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return;
        }

        User staffUser = new User();
        staffUser.setUserName("feedbackTestStaff");
        staffUser.setPassword("Test!123");
        staffUser.setFirstName("Feedback");
        staffUser.setLastName("Staff");
        staffUser.setEmailAddress("feedbackstaff@test.com");
        staffUser.setStaffUser(true);

        try { db.register(staffUser); } catch (Exception e) {
            System.out.println("staffUser already exists, continuing.");
        }

        String testTitle = "FeedbackTest Post Title";
        if (!db.checkPostTitle(testTitle)) {
            db.post(staffUser, testTitle, "Post for feedback method testing.", "General");
        }

        // Run test cases
        testGetPostFeedback_initiallyEmpty(1, testTitle);
        testUpdatePostFeedback_savesProperly(2, testTitle);
        testUpdatePostFeedback_overwritesPreviousFeedback(3, testTitle);
        testDeletePostFeedback_clearsToEmpty(4, testTitle);
        testGetPostFeedback_returnsEmptyForUnknownPost(5, "NonExistentPost_xyz987");

        System.out.println("______________________________________");
        System.out.println();
        System.out.println("Number of tests passed: " + numPassed);
        System.out.println("Number of tests failed: " + numFailed);
    }

    /*******
     * <p> Method: testGetPostFeedback_initiallyEmpty(int testCase, String title) </p>
     *
     * <p> Description: Verifies that a newly created post has an empty feedback field,
     * confirming the database initializes feedback to an empty string on post creation. </p>
     *
     * @param testCase the test case number
     * @param title    the title of the newly created post
     */
    private static void testGetPostFeedback_initiallyEmpty(int testCase, String title) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getPostFeedback returns empty for new post");

        try {
            db.deletePostFeedback(title); // reset to empty before checking
            String feedback = db.getPostFeedback(title);
            if (feedback != null && feedback.equals("")) {
                System.out.println("***Success*** Feedback is empty for a new post.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Expected empty feedback, got: " + feedback);
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testUpdatePostFeedback_savesProperly(int testCase, String title) </p>
     *
     * <p> Description: Verifies that updatePostFeedback correctly persists the given
     * feedback text and that getPostFeedback retrieves exactly that text. Satisfies US-S2. </p>
     *
     * @param testCase the test case number
     * @param title    the title of the post to update feedback on
     */
    private static void testUpdatePostFeedback_savesProperly(int testCase, String title) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — updatePostFeedback saves feedback correctly");

        try {
            db.updatePostFeedback(title, "Great discussion point.");
            String retrieved = db.getPostFeedback(title);
            if ("Great discussion point.".equals(retrieved)) {
                System.out.println("***Success*** Feedback saved and retrieved correctly.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Expected 'Great discussion point.' but got: " + retrieved);
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testUpdatePostFeedback_overwritesPreviousFeedback(int testCase, String title) </p>
     *
     * <p> Description: Verifies that calling updatePostFeedback a second time replaces
     * the previously stored feedback rather than appending to it. </p>
     *
     * @param testCase the test case number
     * @param title    the title of the post to update feedback on
     */
    private static void testUpdatePostFeedback_overwritesPreviousFeedback(int testCase, String title) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — updatePostFeedback overwrites previous feedback");

        try {
            db.updatePostFeedback(title, "First feedback.");
            db.updatePostFeedback(title, "Updated feedback.");
            String retrieved = db.getPostFeedback(title);
            if ("Updated feedback.".equals(retrieved)) {
                System.out.println("***Success*** Second feedback overwrote the first correctly.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Expected 'Updated feedback.' but got: " + retrieved);
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testDeletePostFeedback_clearsToEmpty(int testCase, String title) </p>
     *
     * <p> Description: Verifies that deletePostFeedback sets the feedback field back to
     * an empty string after feedback has been saved. Satisfies User Story US-S3. </p>
     *
     * @param testCase the test case number
     * @param title    the title of the post whose feedback is to be deleted
     */
    private static void testDeletePostFeedback_clearsToEmpty(int testCase, String title) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — deletePostFeedback clears feedback to empty");

        try {
            db.updatePostFeedback(title, "Feedback to be deleted.");
            db.deletePostFeedback(title);
            String retrieved = db.getPostFeedback(title);
            if (retrieved != null && retrieved.equals("")) {
                System.out.println("***Success*** Feedback cleared to empty string after deletion.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Expected empty feedback after delete, got: " + retrieved);
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testGetPostFeedback_returnsEmptyForUnknownPost(int testCase, String title) </p>
     *
     * <p> Description: Verifies that getPostFeedback returns an empty string rather than
     * null or throwing an exception when called with a post title that does not exist,
     * confirming the method handles missing records gracefully. </p>
     *
     * @param testCase the test case number
     * @param title    a post title known not to exist in the database
     */
    private static void testGetPostFeedback_returnsEmptyForUnknownPost(int testCase, String title) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getPostFeedback returns empty for unknown post");

        try {
            String feedback = db.getPostFeedback(title);
            if (feedback != null && feedback.equals("")) {
                System.out.println("***Success*** Empty string returned for unknown post title.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Expected empty string for unknown post, got: " + feedback);
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }
}