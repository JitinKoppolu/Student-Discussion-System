package testAutomations;

import database.Database;
import entityClasses.Reply;
import entityClasses.User;
import java.util.ArrayList;

/*******
 * <p> Title: TestStudentActivity Class </p>
 *
 * <p> Description: A testing class for verifying the getUserReplies database method
 * that supports the Student Activity page (User Story US-S1). Tests cover correct
 * filtering by author username, non-empty results for active users, and empty results
 * for users with no replies. </p>
 *
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive: getUserReplies returns only replies by the specified author</li>
 *   <li>Test 2 — Positive: getUserReplies returns at least one reply for an active user</li>
 *   <li>Test 3 — Positive: getUserReplies returns empty list for user with no replies</li>
 *   <li>Test 4 — Positive: getUserReplies does not include other users' replies</li>
 * </ul>
 *
 * @author Nayana Nona Dinamoni
 *
 * @version 1.00    2025-04-20 Initial version for TP3
 */
public class TestStudentActivity {

    /** Tracking the total number of test cases that passed. */
    static int numPassed;

    /** Tracking the total number of test cases that failed. */
    static int numFailed;

    /** Database instance used for all test operations. */
    static Database db = new Database();

    /*******
     * <p> Method: main(String[] args) </p>
     *
     * <p> Description: Entry point for the TestStudentActivity test suite. Seeds two
     * test users and replies, then runs all test cases for getUserReplies. </p>
     *
     * @param args The array of command line parameters. These are not used.
     */
    public static void main(String[] args) {

        System.out.println("______________________________________");
        System.out.println("\nStudent Activity Testing Automation");

        try {
            db.connectToDatabase();
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return;
        }

        // Set up two users for filtering tests
        User testStudent = new User();
        testStudent.setUserName("activityTestStudent");
        testStudent.setPassword("Test!123");
        testStudent.setFirstName("Activity");
        testStudent.setLastName("Student");
        testStudent.setEmailAddress("activitystudent@test.com");
        testStudent.setStudentUser(true);

        User otherStudent = new User();
        otherStudent.setUserName("activityOtherStudent");
        otherStudent.setPassword("Test!123");
        otherStudent.setFirstName("Other");
        otherStudent.setLastName("Student");
        otherStudent.setEmailAddress("otherstudent@test.com");
        otherStudent.setStudentUser(true);

        try { db.register(testStudent); } catch (Exception e) {
            System.out.println("testStudent already exists, continuing.");
        }
        try { db.register(otherStudent); } catch (Exception e) {
            System.out.println("otherStudent already exists, continuing.");
        }

        // Create a post and seed replies from both users
        String testTitle = "ActivityTest Post Title";
        if (!db.checkPostTitle(testTitle)) {
            db.post(testStudent, testTitle, "Post for activity testing.", "General");
        }
        db.reply(testStudent,  testTitle, "Reply from activityTestStudent.");
        db.reply(otherStudent, testTitle, "Reply from activityOtherStudent.");

        // Run test cases
        testGetUserReplies_returnsOnlyAuthorReplies(1, "activityTestStudent");
        testGetUserReplies_countIsAtLeastOne(2, "activityTestStudent");
        testGetUserReplies_emptyForUnknownUser(3, "nonExistentUser999");
        testGetUserReplies_doesNotReturnOtherUsersReplies(4, "activityTestStudent", "activityOtherStudent");

        System.out.println("______________________________________");
        System.out.println();
        System.out.println("Number of tests passed: " + numPassed);
        System.out.println("Number of tests failed: " + numFailed);
    }

    /*******
     * <p> Method: testGetUserReplies_returnsOnlyAuthorReplies(int testCase, String username) </p>
     *
     * <p> Description: Verifies that every reply returned by getUserReplies is authored
     * by the specified username, confirming the WHERE clause filters correctly. </p>
     *
     * @param testCase the test case number
     * @param username the username to query replies for
     */
    private static void testGetUserReplies_returnsOnlyAuthorReplies(int testCase, String username) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getUserReplies returns only author's replies");

        try {
            ArrayList<Reply> replies = db.getUserReplies(username);
            boolean allMatch = true;
            for (Reply r : replies) {
                if (!r.getAuthor().getUserName().equals(username)) {
                    allMatch = false;
                }
            }
            if (allMatch) {
                System.out.println("***Success*** All replies belong to " + username + ".");
                numPassed++;
            } else {
                System.out.println("***Failure*** Some replies do not belong to " + username + ".");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testGetUserReplies_countIsAtLeastOne(int testCase, String username) </p>
     *
     * <p> Description: Verifies that getUserReplies returns at least one reply for a user
     * who has posted replies, confirming the method is not returning an empty list
     * due to a query error. </p>
     *
     * @param testCase the test case number
     * @param username the username to query replies for
     */
    private static void testGetUserReplies_countIsAtLeastOne(int testCase, String username) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getUserReplies returns at least one reply");

        try {
            ArrayList<Reply> replies = db.getUserReplies(username);
            if (replies != null && replies.size() >= 1) {
                System.out.println("***Success*** Found " + replies.size() + " reply(ies) for " + username + ".");
                numPassed++;
            } else {
                System.out.println("***Failure*** No replies returned for " + username + ".");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testGetUserReplies_emptyForUnknownUser(int testCase, String username) </p>
     *
     * <p> Description: Verifies that getUserReplies returns an empty list for a username
     * that does not exist, confirming no exception is thrown and the result is a valid
     * empty collection. </p>
     *
     * @param testCase the test case number
     * @param username a username known not to exist in the database
     */
    private static void testGetUserReplies_emptyForUnknownUser(int testCase, String username) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getUserReplies returns empty list for unknown user");

        try {
            ArrayList<Reply> replies = db.getUserReplies(username);
            if (replies != null && replies.size() == 0) {
                System.out.println("***Success*** Empty list returned for unknown user " + username + ".");
                numPassed++;
            } else {
                System.out.println("***Failure*** Unexpected replies returned for unknown user " + username + ".");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*******
     * <p> Method: testGetUserReplies_doesNotReturnOtherUsersReplies(int testCase, String username, String otherUsername) </p>
     *
     * <p> Description: Verifies that replies authored by otherUsername are not included
     * in the results when querying for username, confirming the filter is not returning
     * all replies from the database regardless of author. </p>
     *
     * @param testCase      the test case number
     * @param username      the username to query replies for
     * @param otherUsername a different username whose replies should not appear
     */
    private static void testGetUserReplies_doesNotReturnOtherUsersReplies(int testCase, String username, String otherUsername) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getUserReplies excludes other users' replies");

        try {
            ArrayList<Reply> replies = db.getUserReplies(username);
            boolean foundOther = false;
            for (Reply r : replies) {
                if (r.getAuthor().getUserName().equals(otherUsername)) {
                    foundOther = true;
                }
            }
            if (!foundOther) {
                System.out.println("***Success*** No replies from " + otherUsername + " found in results for " + username + ".");
                numPassed++;
            } else {
                System.out.println("***Failure*** Found replies from " + otherUsername + " in results for " + username + ".");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }
}