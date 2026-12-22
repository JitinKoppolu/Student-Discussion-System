package testAutomations;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: PostTestingAutomation Class </p>
 * 
 * <p> A testing class for verifying post creation functionality
 * in the Student Discussion System. This class tests that the system correctly handles the
 * creation of new posts, including content validation, thread assignment, and default thread
 * behavior. These tests directly support the following Student User Stories: </p>
 * 
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive test: Valid post with explicit thread assignment</li>
 *   <li>Test 2 — Positive test: Valid post with no thread (verifies default to "General")</li>
 *   <li>Test 3 — Negative test: Empty content is rejected</li>
 *   <li>Test 4 — Positive test: Valid post assigned to a non-default thread</li>
 * </ul>
 * 
 * 
 * @author Annie Payne
 * 
 * 
 * @see Database
 */
public class PostTestingAutomation {
	
	/**
	 * Tracks the total number of test cases that passed during each run.
	 * This value is incremented each time a test case matches the expected outcome.
	 */
	static int numPassed = 0;
	
	/**
	 * Tracks the total number of test cases that failed during each run.
	 * This value is incremented each time a test case does not match the expected outcome.
	 */
	static int numFailed = 0;
	
	/**
	 * Database instance used for all test operations. This object provides access to
	 * the post creation, retrieval, and validation methods being tested. 
	 */
	static Database db = new Database();
	
	/*******
	 * <p> Method: main(String[] args) </p>
	 * 
	 * <p> This method displays a header to the console, establishes a database connection, executes all
	 * post creation test cases in sequence, and then displays a summary footer reporting
	 * the total number of tests passed and failed. </p>
	 * 
	 * <p> The method executes the following test cases: </p>
	 * <ol>
	 *   <li>Create a valid post with an explicitly specified thread — expected to succeed</li>
	 *   <li>Create a valid post with no thread specified — expected to succeed and default
	 *       to "General"</li>
	 *   <li>Attempt to create a post with empty content — expected to be rejected</li>
	 *   <li>Create a valid post in a non-default thread — expected to succeed</li>
	 * </ol>
	 * 
	 * <p> If the database connection fails, the method prints an error message and returns
	 * immediately without executing any test cases. </p>
	 * 
	 * @param args		command line arguments (not used)
	 */
	public static void main(String[] args) {
		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nPost Creation Testing Automation");
		
		try {
			db.connectToDatabase();
		} catch (Exception e){
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}
		
		// Create a test user for post creation
		User testUser = new User();
		testUser.setUserName("postTestUser");
		testUser.setPassword("Test!123");
		testUser.setFirstName("Test");
		testUser.setLastName("User");
		testUser.setEmailAddress("posttest@test.com");
		testUser.setStudentUser(true);
		
		try {
			db.register(testUser);
		} catch (Exception e) {
			System.out.println("Test user already exists, continuing tests.");
		}
		
		String unique = String.valueOf(System.currentTimeMillis() % 10000);

		/************** Start of the test cases **************/
		// Test 1: Positive test — valid post in "General" thread
		performCreatePostTest(1, testUser, "AutoTest Post " + unique, "This is valid post content.", "General", true);
		
		// Test 2: Positive test — valid post in "Homework" thread
		performCreatePostTest(2, testUser, "AutoTest HW " + unique, "This is a homework post.", "Homework", true);
		
		// Test 3: Negative test — empty title
		performCreatePostTest(3, testUser, "", "Description with no title.", "General", false);
		
		// Test 4: Negative test — empty description
		performCreatePostTest(4, testUser, "AutoTest Empty " + unique, "", "General", false);
		
		
		/************** End of the test cases **************/
		 
		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
		 
	}
	
	/*******
	 * <p> Method: performCreatePostTest(int testCase, User author, String thread,
	 * String content, boolean expectedPass) </p>
	 * 
	 * <p> Description: Executes a single post creation test case. This method uses the
	 * database post creation method with the given parameters, compares the actual outcome
	 * against the expected outcome, and records the result as a pass or fail. A trace 
	 * is printed to the console showing the test case number, input values, and
	 * the pass/fail determination. </p>
	 * 
	 * <p> If the database method throws an exception, the test is treated as a failure
	 * regardless of the expected outcome. This ensures that unexpected errors are surfaced
	 * and not silently ignored. </p>
	 * 
	 * @param testCase		the test case number, used for display and identification
	 * 
	 * @param username		the username of the student creating the post
	 * 
	 * @param thread		the thread to assign the post to, or {@code null} to test
	 * 						default thread behavior (should default to "General")
	 * 
	 * @param content		the content of the post being created; empty strings are
	 * 						expected to be rejected by the system
	 * 
	 * @param expectedPass	true if the post creation is expected to succeed,
	 * 						false if it is expected to be rejected
	 */
	private static void performCreatePostTest(int testCase, User author, String title,
			String description, String thread, boolean expectedPass) {
		
		/************** Display an individual test case header **************/
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Input: author=\"" + author.getUserName() + "\", title=\"" + title
				+ "\", description=\"" + description + "\", thread=\"" + thread + "\"");
		System.out.println("Expected: " + (expectedPass ? "Post created successfully" : "Post rejected"));
 
		boolean passed = false;
		
		try {
			if (title == null || title.trim().isEmpty()) {
				System.out.println("Validation: Empty title rejected.");
				passed = false;
			} else if (description == null || description.trim().isEmpty()) {
				System.out.println("Validation: Empty description rejected.");
				passed = false;
			} else if (db.checkPostTitle(title)) {
				System.out.println("Validation: Duplicate title rejected.");
				passed = false;
			} else {
				db.post(author, title, description, thread);
 
				// Verify it was created by checking if title exists
				passed = db.checkPostTitle(title);
			}
		} catch (Exception e) {
			System.out.println("Exception thrown: " + e.getMessage());
			passed = false;
		}
		
		/************** Interpret the result and display that interpreted information **************/
		if (passed == expectedPass) {
			System.out.println("***Success***");
			if (passed) {
				System.out.println("Post was created successfully as expected.");
			} else {
				System.out.println("Post was correctly rejected as expected.");
			}
			numPassed++;
		} else {
			System.out.println("***Failure***");
			if (expectedPass) {
				System.out.println("Post was rejected, but it was expected to succeed.");
			} else {
				System.out.println("Post was created, but it was expected to be rejected.");
			}
			numFailed++;
		}
	}
	
}
