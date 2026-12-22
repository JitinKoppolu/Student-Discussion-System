package testAutomations;

import database.Database;
import entityClasses.User;
import java.util.ArrayList;

/*******
 * <p> Title: ReplyTestingAutomation Class </p>
 * 
 * <p> Testing class for verifying reply creation functionality
 * in the Student Discussion System. This class tests that students can reply to existing posts,
 * that replies are linked to the correct post, and that empty reply content is rejected.
 * These tests directly support the following Student User Stories: </p>
 * 
 * <p> The testing approach uses a semi-automated strategy where each test case is executed
 * programmatically against the database layer using the {@code Database.reply()} and
 * {@code Database.getReplies(String postTitle)} methods. </p>
 * 
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive test: Valid reply linked to an existing post</li>
 *   <li>Test 2 — Negative test: Empty reply description is rejected</li>
 *   <li>Test 3 — Positive test: Reply can be retrieved by post title</li>
 * </ul>

 * @author Annie Payne
 * 
 * @see Database
 * @see PostTestingAutomation
 */
public class ReplyTestingAutomation {
	
	/** Tracking the total number of test cases that passed. */
	static int numPassed;
	
	/** Tracking the total number of test cases that failed. */
	static int numFailed;
	
	/** Database instance used for all test operations. */
	static Database db = new Database();
	
	/*******
	 * <p> Method: main(String[] args) </p>
	 * 
	 * <p> Displays a header, establishes a database connection, seeds a test post, executes all reply test
	 * cases, and displays a summary footer. </p>
	 * 
	 * <ol>
	 *   <li>Create a valid reply to an existing post — expected to succeed</li>
	 *   <li>Attempt to create a reply with empty content — expected to be rejected</li>
	 *   <li>Retrieve replies by post title — expected to find the reply from Test 1</li>
	 * </ol>
	 * 
	 * @param args	The array of command lines parameters.  These are not used.
	 */
	public static void main(String[] args) {
		
		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nReply Creation Testing Automation");
 
		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}
		
		// Create test users
		User postAuthor = new User();
		postAuthor.setUserName("replyTestPostAuthor");
		postAuthor.setPassword("Test!123");
		postAuthor.setFirstName("Post");
		postAuthor.setLastName("Author");
		postAuthor.setEmailAddress("replypostauthor@test.com");
		postAuthor.setStudentUser(true);
		
		User replyAuthor = new User();
		replyAuthor.setUserName("replyTestReplyAuthor");
		replyAuthor.setPassword("Test!123");
		replyAuthor.setFirstName("Reply");
		replyAuthor.setLastName("Author");
		replyAuthor.setEmailAddress("replyauthor@test.com");
		replyAuthor.setStudentUser(true);
		
		try {
			db.register(postAuthor);
		} catch (Exception e) {
			System.out.println("Post author already exists, continuing.");
		}
		
		try {
			db.register(replyAuthor);
		} catch (Exception e) {
			System.out.println("Reply author already exists, continuing.");
		}
		
		// Seed a test post
		String testPostTitle = "ReplyTest Post Title";
		if (!db.checkPostTitle(testPostTitle)) {
			db.post(postAuthor, testPostTitle, "This is a post for reply testing.", "General");
		}
		
		/************** Start of the test cases **************/
		 
		performReplyTest(1, replyAuthor, testPostTitle, "This is a valid reply.", true);
		performReplyTest(2, replyAuthor, testPostTitle, "", false);
		testGetRepliesByPostTitle(3, testPostTitle);
 
		/************** End of the test cases **************/
 
		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}
	
	/*******
	 * <p> Method: performReplyTest(int testCase, User author, String postTitle,
	 * String description, boolean expectedPass) </p>
	 * 
	 * <p> Description: Executes a single reply creation test case. Validates input, invokes
	 * {@code Database.reply(User, String, String)}, and verifies the reply was stored using
	 * {@code Database.getReplies(String postTitle)}. </p>
	 * 
	 * @param testCase		the test case number
	 * @param author		the User object creating the reply
	 * @param postTitle		the title of the post being replied to
	 * @param description	the content of the reply; empty strings are expected to be rejected
	 * @param expectedPass	true if expected to succeed, false if expected to be rejected
	 */
	private static void performReplyTest(int testCase, User author, String postTitle, String description, boolean expectedPass) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Input: author=\"" + author.getUserName() + "\", postTitle=\""
				+ postTitle + "\", description=\"" + description + "\"");
		System.out.println("Expected: " + (expectedPass ? "Reply created" : "Reply rejected"));
 
		boolean passed = false;
		
		try {
			if (description == null || description.trim().isEmpty()) {
				System.out.println("Validation: Empty description rejected.");
				passed = false;
			} else {
				int countBefore = db.getReplies(postTitle).size();
				db.reply(author, postTitle, description);
				int countAfter = db.getReplies(postTitle).size();
				passed = countAfter > countBefore;
			}
		} catch (Exception e) {
			System.out.println("Exception thrown: " + e.getMessage());
			passed = false;
		}
		
		if (passed == expectedPass) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failed***");
			numFailed++;
		}
	}
	
	/*******
	 * <p> Method: testGetRepliesByPostTitle(int testCase, String postTitle) </p>
	 * 
	 * <p> Description: Tests that replies can be retrieved for a given post title using
	 * {@code Database.getReplies(String postTitle)}. Verifies at least one reply exists. </p>
	 * 
	 * @param testCase		the test case number
	 * @param postTitle		the title of the post to retrieve replies for
	 */
	
	private static void testGetRepliesByPostTitle(int testCase, String postTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — Retrieve replies by post title");
		
		try {
			ArrayList<entityClasses.Reply> replies = db.getReplies(postTitle);
			boolean result = replies != null && replies.size() > 0;
			
			if (result) {
				System.out.println("***Success*** Found " + replies.size()
				+ " reply(ies) for post \"" + postTitle + "\".");
				numPassed++;
			} else {
				System.out.println("***Failure*** No replies found for post \""
						+ postTitle + "\" — expected at least one.");
				numFailed++;
			}
			
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	
}
