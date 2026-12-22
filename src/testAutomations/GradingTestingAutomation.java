package testAutomations;

import database.Database;
import entityClasses.Post;
import entityClasses.User;

import java.util.ArrayList;

/*******
 * <p> Title: RubricTestingAutomation Class. </p>
 * 
 * <p> Description: A semi-automated tests for grading functionality.
 * Matches the style of rubric testing  </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00 2026-04-18 Initial version
 */
public class GradingTestingAutomation {

    static int numPassed = 0;
    static int numFailed = 0;

    /*****
     * <p> Method: main(String[] args) </p>
     *
     * <p> Description: Entry point for rubric CRUD semi-automated tests.
     * This method connects to the database, creates a unique rubric, then runs
     * all rubric test cases and prints a summary footer.
     * </p>
     *
     * @param args are not used
     */
    public static void main(String[] args) {

        System.out.println("______________________________________");
        System.out.println("\nGrading Testing Automation");

        testStoreGrade(1);
        testRetrieveGrade(2);
        testOverwriteGrade(3);

        System.out.println("\n______________________________________");
        System.out.println("Number of tests passed: " + numPassed);
        System.out.println("Number of tests failed: " + numFailed);
    }

    /*****
     * <p> Method: testStoreGrade(int testCase) </p>
     * 
     * <p> Description: Verifies that a grade and feedback can be successfully
     * stored for a post using the updatePostGradeAndFeedback method. The test
     * creates a new post, assigns a grade and feedback, and checks whether the
     * stored values match the expected values. </p>
     * 
     * @param testCase is the test case number
     */
    private static void testStoreGrade(int testCase) {

        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — store grade/feedback");

        Database db = new Database();

        try {
            db.connectToDatabase();

            // Setup user
            User student = new User();
            student.setUserName("testStudent");
            student.setPassword("pass");
            student.setStudentUser(true);

            try { db.register(student); } catch (Exception e) {}

            // Unique post title
            String title = "Post_" + System.currentTimeMillis();

            db.post(student, title, "Test Description", "General");

            // Perform grading
            db.updatePostGradeAndFeedback(title, 80, "Good");

            // Verify
            ArrayList<Post> posts = db.getPosts();

            boolean passed = false;

            for (Post p : posts) {
                if (p.getTitle().equals(title) &&
                    p.getGrade() == 80 &&
                    "Good".equals(p.getFeedback())) {
                    passed = true;
                    break;
                }
            }

            if (passed) {
                System.out.println("***Success*** Grade stored correctly.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Grade not stored.");
                numFailed++;
            }

        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*****
     * <p> Method: testRetrieveGrade(int testCase) </p>
     * 
     * <p> Description: Verifies that a previously graded post can be retrieved
     * correctly using the getPosts method. The test ensures that the stored
     * grade is present and matches the expected value. </p>
     * 
     * @param testCase is the test case number
     */
    private static void testRetrieveGrade(int testCase) {

        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — retrieve graded post");

        Database db = new Database();

        try {
            db.connectToDatabase();

            User student = new User();
            student.setUserName("testStudent2");
            student.setPassword("pass");
            student.setStudentUser(true);

            try { db.register(student); } catch (Exception e) {}

            String title = "Post_" + System.currentTimeMillis();

            db.post(student, title, "Test Description", "General");
            db.updatePostGradeAndFeedback(title, 70, "Okay");

            ArrayList<Post> posts = db.getPosts();

            boolean found = false;

            for (Post p : posts) {
                if (p.getTitle().equals(title) && p.getGrade() == 70) {
                    found = true;
                    break;
                }
            }

            if (found) {
                System.out.println("***Success*** Retrieved graded post.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Could not retrieve grade.");
                numFailed++;
            }

        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*****
     * <p> Method: testOverwriteGrade(int testCase) </p>
     * 
     * <p> Description: Verifies that an existing grade and feedback can be
     * overwritten by a new value using the updatePostGradeAndFeedback method.
     * The test checks whether the most recent values replace the previous ones
     * correctly in the database. </p>
     * 
     * @param testCase is the test case number
     */
    private static void testOverwriteGrade(int testCase) {

        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — overwrite grade");

        Database db = new Database();

        try {
            db.connectToDatabase();

            User student = new User();
            student.setUserName("testStudent3");
            student.setPassword("pass");
            student.setStudentUser(true);

            try { db.register(student); } catch (Exception e) {}

            String title = "Post_" + System.currentTimeMillis();

            db.post(student, title, "Test Description", "General");

            db.updatePostGradeAndFeedback(title, 60, "Bad");
            db.updatePostGradeAndFeedback(title, 90, "Excellent");

            ArrayList<Post> posts = db.getPosts();

            boolean passed = false;

            for (Post p : posts) {
                if (p.getTitle().equals(title) &&
                    p.getGrade() == 90 &&
                    "Excellent".equals(p.getFeedback())) {
                    passed = true;
                    break;
                }
            }

            if (passed) {
                System.out.println("***Success*** Grade overwritten correctly.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Overwrite failed.");
                numFailed++;
            }

        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }
}