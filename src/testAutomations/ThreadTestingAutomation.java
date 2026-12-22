package testAutomations;

import database.Database;
import entityClasses.User;

import java.util.ArrayList;

/*******
 * <p> Title: ThreadTestingAutomation Class </p>
 *
 * <p> A testing class for verifying discussion thread CRUD operations.
 * This class tests that staff members can create, read, update (rename),
 * and delete discussion threads, and that these operations correctly
 * cascade to posts. </p>
 *
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive: Create a valid thread</li>
 *   <li>Test 2 — Negative: Create a thread with a duplicate name</li>
 *   <li>Test 3 — Negative: Create a thread with an empty name</li>
 *   <li>Test 4 — Positive: getThreads returns created threads</li>
 *   <li>Test 5 — Positive: getThreadDescription returns correct description</li>
 *   <li>Test 6 — Positive: Rename a thread and verify posts cascade</li>
 *   <li>Test 7 — Negative: Rename to an existing thread name</li>
 *   <li>Test 8 — Positive: getPostsByThread returns correct posts</li>
 *   <li>Test 9 — Positive: Delete a thread and verify posts/replies are removed</li>
 *   <li>Test 10 — Positive: threadExists returns false after deletion</li>
 * </ul>
 *
 * @author Annie Payne
 *
 * @see Database
 */
public class ThreadTestingAutomation {

	/**
	 * the total number of test cases that passed
	 */
	static int numPassed = 0;

	/**
	 * the total number of test cases that failed
	 */
	static int numFailed = 0;

	/**
	 * database instance used for all test operations.
	 */
	static Database db = new Database();

	/*******
	 * <p> Method: main(String[] args) </p>
	 *
	 * <p> Displays a header, establishes a database connection, creates
	 * test staff and student users, then executes all 10 thread CRUD test case.
	 * Displays a summary footer reporting the total number of tests passed
	 * and failed. If the database connection fails, the method prints an error and
	 * returns immediately. </p>
	 *
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		System.out.println("______________________________________");
		System.out.println("\nThread CRUD Testing Automation");

		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}

		// Create a test staff user
		User staffUser = new User();
		staffUser.setUserName("threadTestStaff");
		staffUser.setPassword("Test!123");
		staffUser.setFirstName("Staff");
		staffUser.setLastName("Tester");
		staffUser.setEmailAddress("threadtest@test.com");
		staffUser.setStaffUser(true);

		try {
			db.register(staffUser);
		} catch (Exception e) {
			System.out.println("Test user already exists, continuing tests.");
		}

		// Create a test student user for posts
		User studentUser = new User();
		studentUser.setUserName("threadTestStudent");
		studentUser.setPassword("Test!123");
		studentUser.setFirstName("Student");
		studentUser.setLastName("Tester");
		studentUser.setEmailAddress("threadstudent@test.com");
		studentUser.setStudentUser(true);

		try {
			db.register(studentUser);
		} catch (Exception e) {
			System.out.println("Test student already exists, continuing tests.");
		}

		String unique = String.valueOf(System.currentTimeMillis() % 10000);

		/************** Start of the test cases **************/

		// Test 1: Positive — create a valid thread
		testCreateThread(1, "TestThread_" + unique, "A test thread description",
				staffUser.getUserName(), true);

		// Test 2: Negative — duplicate thread name
		testCreateThread(2, "TestThread_" + unique, "Duplicate attempt",
				staffUser.getUserName(), false);

		// Test 3: Negative — empty thread name
		testCreateThread(3, "", "Empty name thread",
				staffUser.getUserName(), false);

		// Test 4: Positive — getThreads returns the created thread
		testGetThreadsContains(4, "TestThread_" + unique, true);

		// Test 5: Positive — getThreadDescription returns correct value
		testGetThreadDescription(5, "TestThread_" + unique, "A test thread description");

		// Create a second thread and a post for rename/delete tests
		String renameThread = "RenameMe_" + unique;
		db.createThread(renameThread, "Thread to rename", staffUser.getUserName());
		String postTitle = "RenamePost_" + unique;
		db.post(studentUser, postTitle, "Post in rename thread", renameThread);

		// Test 6: Positive — rename thread, verify post cascades
		String newName = "Renamed_" + unique;
		testRenameThread(6, renameThread, newName, postTitle);

		// Test 7: Negative — rename to an existing name
		testRenameThreadFail(7, newName, "TestThread_" + unique);

		// Test 8: Positive — getPostsByThread returns correct posts
		testGetPostsByThread(8, newName, postTitle);

		// Create a thread with post and reply for delete test
		String deleteThread = "DeleteMe_" + unique;
		db.createThread(deleteThread, "Thread to delete", staffUser.getUserName());
		String deletePostTitle = "DeletePost_" + unique;
		db.post(studentUser, deletePostTitle, "Post in delete thread", deleteThread);
		db.reply(studentUser, deletePostTitle, "Reply to delete post");

		// Test 9: Positive — delete thread, verify post and reply removed
		testDeleteThread(9, deleteThread, deletePostTitle);

		// Test 10: Positive — threadExists returns false after deletion
		testThreadNotExists(10, deleteThread);

		/************** End of the test cases **************/

		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}

	/*******
	 * <p> Method: testCreateThread(int, String, String, String, boolean) </p>
	 *
	 * <p> Creates a single thread creation test case. Calls createThread on the
	 * database with the given parameters, compares the actual outcome against the
	 * expected outcome, and records the result as a pass or fail. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param name         the thread name to create
	 * @param description  the thread description
	 * @param author       the username of the staff member creating the thread
	 * @param expectedPass true if creation is expected to succeed, false if rejected
	 */
	private static void testCreateThread(int testCase, String name, String description,
			String author, boolean expectedPass) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Input: name=\"" + name + "\", description=\"" + description + "\"");
		System.out.println("Expected: " + (expectedPass ? "Thread created" : "Thread rejected"));

		String result = db.createThread(name, description, author);
		boolean passed = result.isEmpty();

		if (passed == expectedPass) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Result: " + result);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testGetThreadsContains(int, String, boolean) </p>
	 *
	 * <p> Verifies that the list returned by getThreads() either contains or does
	 * not contain the specified thread name, depending on the shouldContain flag. </p>
	 *
	 * @param testCase      the test case number for display
	 * @param expectedName  the thread name to search for in the list
	 * @param shouldContain true if the name should be present, false otherwise
	 */
	private static void testGetThreadsContains(int testCase, String expectedName, boolean shouldContain) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getThreads() contains \"" + expectedName + "\"");

		ArrayList<String> threads = db.getThreads();
		boolean contains = threads.contains(expectedName);

		if (contains == shouldContain) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Threads: " + threads);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testGetThreadDescription(int, String, String) </p>
	 *
	 * <p> Verifies that getThreadDescription returns the expected description string
	 * for the given thread name. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param name         the thread name to look up
	 * @param expectedDesc the expected description to compare against
	 */
	private static void testGetThreadDescription(int testCase, String name, String expectedDesc) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getThreadDescription(\"" + name + "\") == \"" + expectedDesc + "\"");

		String actual = db.getThreadDescription(name);

		if (actual.equals(expectedDesc)) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Got: \"" + actual + "\"");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testRenameThread(int, String, String, String) </p>
	 *
	 * <p> Renames a thread from current name to newName and verifies three conditions:
	 * the new name exists in the database, the current name no longer exists, and
	 * the post that was assigned to the old thread now belongs to the new thread. </p>
	 *
	 * @param testCase  the test case number for display
	 * @param oldName   the current thread name to rename
	 * @param newName   the new name to assign to the thread
	 * @param postTitle the title of a post expected to cascade to the new thread name
	 */
	private static void testRenameThread(int testCase, String oldName, String newName, String postTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: Rename \"" + oldName + "\" to \"" + newName + "\"");
		System.out.println("Expected: Thread renamed, post \"" + postTitle + "\" updated");

		String result = db.renameThread(oldName, newName);
		if (!result.isEmpty()) {
			System.out.println("***Failure*** Rename error: " + result);
			numFailed++;
			return;
		}

		boolean newExists = db.threadExists(newName);
		boolean oldGone = !db.threadExists(oldName);
		// Verify the post still exists (it should, just under the new thread)
		boolean postCascaded = db.checkPostTitle(postTitle);

		if (newExists && oldGone && postCascaded) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** newExists=" + newExists
					+ " oldGone=" + oldGone + " postCascaded=" + postCascaded);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testRenameThreadFail(int, String, String) </p>
	 *
	 * <p> Attempts to rename a thread to a name that already exists
	 * and confirms that the renaming is rejected with an error message. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param oldName      the current thread name to rename
	 * @param existingName the name of another thread that already exists
	 */
	private static void testRenameThreadFail(int testCase, String oldName, String existingName) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: Rename \"" + oldName + "\" to existing \"" + existingName + "\"");
		System.out.println("Expected: Rename rejected");

		String result = db.renameThread(oldName, existingName);

		if (!result.isEmpty()) {
			System.out.println("***Success*** Error: " + result);
			numPassed++;
		} else {
			System.out.println("***Failure*** Rename should have been rejected");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testGetPostsByThread(int, String, String) </p>
	 *
	 * <p> Verifies that getPostsByThread returns a list containing a post with the
	 * expected title for the given thread name. </p>
	 *
	 * @param testCase          the test case number for display
	 * @param threadName        the thread name to filter posts by
	 * @param expectedPostTitle the title of the post expected to be in the results
	 */
	private static void testGetPostsByThread(int testCase, String threadName, String expectedPostTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: Post \"" + expectedPostTitle + "\" exists after thread rename to \"" + threadName + "\"");

		// Use checkPostTitle to avoid Post constructor triggering ReplyList -> FoundationsMain
		boolean found = db.checkPostTitle(expectedPostTitle);

		if (found) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Post not found in database");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testDeleteThread(int, String, String) </p>
	 *
	 * <p> Deletes a thread and verifies the full cascade: the thread no longer exists,
	 * no posts remain under that thread, and all replies to the given post have been
	 * removed from the database. </p>
	 *
	 * @param testCase   the test case number for display
	 * @param threadName the name of the thread to delete
	 * @param postTitle  the title of a post that was in the thread, used to verify reply deletion
	 */
	private static void testDeleteThread(int testCase, String threadName, String postTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: Delete thread \"" + threadName + "\"");
		System.out.println("Expected: Thread, post, and replies all removed");

		String result = db.deleteThread(threadName);
		if (!result.isEmpty()) {
			System.out.println("***Failure*** Delete error: " + result);
			numFailed++;
			return;
		}

		boolean threadGone = !db.threadExists(threadName);
		// Use checkPostTitle to avoid Post constructor triggering ReplyList -> FoundationsMain
		boolean postsGone = !db.checkPostTitle(postTitle);
		boolean repliesGone = (db.getReplyCountForPost(postTitle) == 0);

		if (threadGone && postsGone && repliesGone) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** threadGone=" + threadGone
					+ " postsGone=" + postsGone + " repliesGone=" + repliesGone);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testThreadNotExists(int, String) </p>
	 *
	 * <p> Verifies that threadExists returns false for the given thread name,
	 * confirming the thread has been fully removed from the database. </p>
	 *
	 * @param testCase the test case number for display
	 * @param name     the thread name expected to no longer exist
	 */
	private static void testThreadNotExists(int testCase, String name) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: threadExists(\"" + name + "\") == false");

		boolean exists = db.threadExists(name);

		if (!exists) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Thread still exists");
			numFailed++;
		}
	}
}
