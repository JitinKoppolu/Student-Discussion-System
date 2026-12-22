package testAutomations;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: ReadUnreadTestingAutomation Class </p>
 * 
 * <p> Testing class for verifying the read/unread reply
 * tracking system in the Student Discussion System. This class tests that replies are
 * initially unread, that they are correctly marked as read using
 * db.markReplyAsRead(), that read status can be queried using
 * db.isReplyRead(), and that unread counts update accordingly using
 * db.getUnreadReplyCountForPost(). These tests directly support the following
 * Student User Stories: </p>
 * 
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive test: New reply is unread (isReplyRead returns false)</li>
 *   <li>Test 2 — Positive test: markReplyAsRead changes isReplyRead to true</li>
 *   <li>Test 3 — Positive test: getUnreadReplyCountForPost returns 0 after marking as read</li>
 *   <li>Test 4 — Positive test: getReplyCountForPost returns correct total count</li>
 * </ul>
 * 

 * @author Annie Payne
 *  * 
 * @see Database
 * @see ReplyTestingAutomation
 */
public class ReadUnreadTestingAutomation {
	/** Tracking the total number of test cases that passed. */
	static int numPassed = 0;
 
	/** Tracking the total number of test cases that failed. */
	static int numFailed = 0;
 
	/** Database instance used for all test operations. */
	static Database db = new Database();
	
	/*******
	 * <p> Method: main(String[] args) </p>
	 * 
	 * <p> Seeds a test post with a reply, then runs all read/unread tracking tests. </p>
	 * 
	 * <ol>
	 *   <li>New reply is unread — isReplyRead returns false</li>
	 *   <li>markReplyAsRead changes status — isReplyRead returns true</li>
	 *   <li>Unread count is 0 after marking as read</li>
	 *   <li>Total reply count is correct</li>
	 * </ol>
	 * 
	 * @param args	The array of command lines parameters.  These are not used.
	 */
	public static void main(String[] args) {
		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nRead/Unread Reply Tracking Testing Automation");
 
		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}
 
		User postAuthor = new User();
		postAuthor.setUserName("readTestPostAuthor");
		postAuthor.setPassword("Test!123");
		postAuthor.setFirstName("Read");
		postAuthor.setLastName("Author");
		postAuthor.setEmailAddress("readpostauthor@test.com");
		postAuthor.setStudentUser(true);
 
		User replyAuthor = new User();
		replyAuthor.setUserName("readTestReplyAuthor");
		replyAuthor.setPassword("Test!123");
		replyAuthor.setFirstName("Reply");
		replyAuthor.setLastName("Writer");
		replyAuthor.setEmailAddress("readreplyauthor@test.com");
		replyAuthor.setStudentUser(true);
		
		try { db.register(postAuthor); } catch (Exception e) {
			System.out.println("Post author already exists, continuing.");
		}
		try { db.register(replyAuthor); } catch (Exception e) {
			System.out.println("Reply author already exists, continuing.");
		}
 
		String unique = String.valueOf(System.currentTimeMillis() % 10000);
		String testPostTitle = "ReadUnreadTest Post " + unique;
		String testReplyDesc = "Reply for read/unread testing " + unique;
		String readerUsername = "readTestPostAuthor";

		db.post(postAuthor, testPostTitle, "Post for testing read/unread tracking.", "General");
		db.reply(replyAuthor, testPostTitle, testReplyDesc);
		
		/************** Start of the test cases **************/
		 
		testNewReplyIsUnread(1, readerUsername, testPostTitle, testReplyDesc);
		testMarkReplyAsRead(2, readerUsername, testPostTitle, testReplyDesc);
		testUnreadCountDecreases(3, readerUsername, testPostTitle, testReplyDesc);
		testTotalReplyCount(4, testPostTitle);
 
		/************** End of the test cases **************/
 
		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
		
		
	}
	
	/*******
	 * <p> Method: testNewReplyIsUnread </p>
	 * 
	 * <p> Description: Tests that a newly created reply is unread for a user by verifying
	 * db.isReplyRead() returns false. </p>
	 * 
	 * @param testCase			the test case number
	 * @param username			the username of the reader
	 * @param postTitle			the title of the post containing the reply
	 * @param replyDescription	the description text of the reply
	 */
	private static void testNewReplyIsUnread(int testCase, String username, String postTitle, String replyDescription) {

		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — New reply is unread by default");
 
		try {
			boolean isRead = db.isReplyRead(username, postTitle, replyDescription);
 
			if (!isRead) {
				System.out.println("***Success*** Reply is unread as expected.");
				numPassed++;
			} else {
				System.out.println("***Failure*** Reply was already marked as read.");
				numFailed++;
			}
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	
	/*******
	 * <p> Method: testMarkReplyAsRead </p>
	 * 
	 * <p> Description: Tests that db.markReplyAsRead()} changes the reply's
	 * read status. After calling markReplyAsRead, verifies isReplyRead() returns true. </p>
	 * 
	 * @param testCase			the test case number
	 * @param username			the username of the reader
	 * @param postTitle			the title of the post
	 * @param replyDescription	the reply text
	 */
	private static void testMarkReplyAsRead(int testCase, String username, String postTitle, String replyDescription) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — Mark reply as read");
 
		try {
			db.markReplyAsRead(username, postTitle, replyDescription);
			boolean isRead = db.isReplyRead(username, postTitle, replyDescription);
 
			if (isRead) {
				System.out.println("***Success*** Reply marked as read successfully.");
				numPassed++;
			} else {
				System.out.println("***Failure*** Reply was not marked as read.");
				numFailed++;
			}
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	
	/*******
	 * <p> Method: testUnreadCountDecreases </p>
	 * 
	 * <p> Description: Tests that db.getUnreadReplyCountForPost() returns 0
	 * after all replies have been marked as read. </p>
	 * 
	 * @param testCase			the test case number
	 * @param username			the username of the reader
	 * @param postTitle			the title of the post
	 * @param replyDescription	the reply text (context only)
	 */
	private static void testUnreadCountDecreases(int testCase, String username, String postTitle, String replyDescription) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — Unread count is 0 after marking as read");
 
		try {
			int unreadCount = db.getUnreadReplyCountForPost(username, postTitle);
 
			if (unreadCount == 0) {
				System.out.println("***Success*** Unread count is 0 after marking reply as read.");
				numPassed++;
			} else {
				System.out.println("***Failure*** Unread count is " + unreadCount + " — expected 0.");
				numFailed++;
			}
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	

	/*******
	 * <p> Method: testTotalReplyCount </p>
	 * 
	 * <p> Description: Tests that db.getReplyCountForPost() returns the
	 * correct total number of replies for a post. </p>
	 * 
	 * @param testCase		the test case number
	 * @param postTitle		the title of the post
	 */
	private static void testTotalReplyCount(int testCase, String postTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — Total reply count is correct");
 
		try {
			int totalCount = db.getReplyCountForPost(postTitle);
 
			if (totalCount >= 1) {
				System.out.println("***Success*** Reply count is " + totalCount + " (expected >= 1).");
				numPassed++;
			} else {
				System.out.println("***Failure*** Reply count is " + totalCount + " — expected >= 1.");
				numFailed++;
			}
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	
}
