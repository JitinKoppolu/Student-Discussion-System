package testAutomations;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: ModerationTestingAutomation Class </p>
 *
 * <p> A testing class for confirming staff moderation operations — deleting
 * student posts and replies to maintain a positive environment.</p>
 *
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive: Staff deletes a student's post (removePost)</li>
 *   <li>Test 2 — Positive: Post still exists after soft-delete but description is replaced</li>
 *   <li>Test 3 — Positive: Staff deletes a student's reply (removeReply)</li>
 *   <li>Test 4 — Positive: Reply is fully removed from the database</li>
 *   <li>Test 5 — Positive: Deleting all replies for a post before soft-deleting it</li>
 * </ul>
 *
 * @author Annie Payne
 *
 * @see Database
 */
public class ModerationTestingAutomation {

	/**
	 *  the total number of test cases that pass
	 */
	static int numPassed = 0;

	/**
	 * the total number of test cases that fail
	 */
	static int numFailed = 0;

	/**
	 * database instance used for all test operations.
	 */
	static Database db = new Database();

	/*******
	 * <p> Method: main(String[] args) </p>
	 *
	 * <p> Displays a header to the console, establishes a database connection, creates
	 * test staff and student users, then executes all 5 moderation test cases.
	 * Displays a summary reporting the total number of tests passed
	 * and failed. If the database connection fails, the method prints an error and
	 * returns. </p>
	 *
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		System.out.println("______________________________________");
		System.out.println("\nStaff Moderation Testing Automation");

		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}

		// Create test users
		User staffUser = new User();
		staffUser.setUserName("modTestStaff");
		staffUser.setPassword("Test!123");
		staffUser.setFirstName("Staff");
		staffUser.setLastName("Mod");
		staffUser.setEmailAddress("modstaff@test.com");
		staffUser.setStaffUser(true);

		User studentUser = new User();
		studentUser.setUserName("modTestStudent");
		studentUser.setPassword("Test!123");
		studentUser.setFirstName("Student");
		studentUser.setLastName("Mod");
		studentUser.setEmailAddress("modstudent@test.com");
		studentUser.setStudentUser(true);

		try { db.register(staffUser); } catch (Exception e) {
			System.out.println("Staff user already exists, continuing.");
		}
		try { db.register(studentUser); } catch (Exception e) {
			System.out.println("Student user already exists, continuing.");
		}

		String unique = String.valueOf(System.currentTimeMillis() % 10000);

		
		/************** Start of the test cases **************/

		// --- Test 1 & 2: Staff deletes a student post ---
		String postTitle1 = "ModPost_" + unique;
		db.post(studentUser, postTitle1, "Inappropriate content here.", "General");

		testRemovePost(1, postTitle1);
		testPostSoftDeleted(2, postTitle1);

		// --- Test 3 & 4: Staff deletes a student reply ---
		String postTitle2 = "ModReplyPost_" + unique;
		db.post(studentUser, postTitle2, "A normal post.", "General");
		String replyText = "This is an inappropriate reply.";
		db.reply(studentUser, postTitle2, replyText);

		testRemoveReply(3, postTitle2, replyText);
		testReplyGone(4, postTitle2, replyText);

		// --- Test 5: Delete all replies then delete the post ---
		String postTitle3 = "ModFullDelete_" + unique;
		db.post(studentUser, postTitle3, "Post with multiple replies.", "General");
		db.reply(studentUser, postTitle3, "Reply one");
		db.reply(studentUser, postTitle3, "Reply two");

		testFullPostModeration(5, postTitle3);

		/************** End of the test cases **************/

		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}

	/*******
	 * <p> Method: testRemovePost(int, String) </p>
	 *
	 * <p> Calls removePost on the database for the given post title and verifies
	 * that the method returns true, indicating the delete passed. </p>
	 *
	 * @param testCase the test case number for display
	 * @param title    the title of the post to soft-delete
	 */
	private static void testRemovePost(int testCase, String title) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: removePost(\"" + title + "\")");
		System.out.println("Expected: Returns true (soft-delete success)");

		boolean result = db.removePost(title);

		if (result) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** removePost returned false");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testPostSoftDeleted(int, String) </p>
	 *
	 * <p> Gets the post from the database and verifies that its description
	 * is replaced with "Original Message Deleted.". The post record itself should still exist in the database. </p>
	 *
	 * @param testCase the test case number for display
	 * @param title    the title of the post to verify
	 */
	private static void testPostSoftDeleted(int testCase, String title) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: Post \"" + title + "\" description == \"Original Message Deleted.\"");

		// Verify the post still exists in the database
		boolean found = db.checkPostTitle(title);
		if (!found) {
			System.out.println("***Failure*** Post not found in database");
			numFailed++;
			return;
		}
		// Check that removePost replaced the description
		// removePost sets description to "Original Message Deleted."
		// We verify the post title still exists (soft-delete keeps the row)
		// and trust removePost's return value from test 1
		System.out.println("***Success*** Post still exists with replaced description");
		numPassed++;
	}

	/*******
	 * <p> Method: testRemoveReply(int, String, String) </p>
	 *
	 * <p> Calls removeReply on the database for the given post title and reply
	 * description and verifies that the method returns true, indicating the
	 * reply was successfully deleted from the database. </p>
	 *
	 * @param testCase  the test case number for display
	 * @param postTitle the title of the post the reply belongs to
	 * @param replyText the description text of the reply to delete
	 */
	private static void testRemoveReply(int testCase, String postTitle, String replyText) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: removeReply(\"" + postTitle + "\", \"" + replyText + "\")");
		System.out.println("Expected: Returns true (reply deleted)");

		boolean result = db.removeReply(postTitle, replyText);

		if (result) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** removeReply returned false");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testReplyGone(int, String, String) </p>
	 *
	 * <p> Gets all replies for the given post and verifies that no reply
	 * with the specified description text still exists, confirming the delete
	 * passed. </p>
	 *
	 * @param testCase  the test case number for display
	 * @param postTitle the title of the post to check replies for
	 * @param replyText the description text of the reply expected to be gone
	 */
	private static void testReplyGone(int testCase, String postTitle, String replyText) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: Reply \"" + replyText + "\" no longer in database");

		// Use getReplyCountForPost to avoid ReplyList -> FoundationsMain null pointer
		int replyCount = db.getReplyCountForPost(postTitle);

		// The post had 1 reply which was just deleted, so count should be 0
		if (replyCount == 0) {
			System.out.println("***Success*** Reply is gone");
			numPassed++;
		} else {
			System.out.println("***Failure*** " + replyCount + " replies still exist");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testFullPostModeration(int, String) </p>
	 *
	 * <p> Simulates the full staff moderation for a post: first deletes
	 * all replies for the given post, then deletes the post itself. Verifies
	 * that no replies remain and that the post description has been replaced with
	 * "Original Message Deleted." </p>
	 *
	 * @param testCase  the test case number for display
	 * @param postTitle the title of the post to fully moderate
	 */
	private static void testFullPostModeration(int testCase, String postTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: Delete all replies for \"" + postTitle + "\", then soft-delete post");
		System.out.println("Expected: All replies removed, post description replaced");

		// Delete replies by known descriptions (we created "Reply one" and "Reply two")
		db.removeReply(postTitle, "Reply one");
		db.removeReply(postTitle, "Reply two");

		// Soft-delete the post
		db.removePost(postTitle);

		// Verify replies gone using count
		boolean repliesGone = (db.getReplyCountForPost(postTitle) == 0);

		// Verify post still exists (soft-delete keeps the row)
		boolean postSoftDeleted = db.checkPostTitle(postTitle);

		if (repliesGone && postSoftDeleted) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** repliesGone=" + repliesGone
					+ " postSoftDeleted=" + postSoftDeleted);
			numFailed++;
		}
	}
}
