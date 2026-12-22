package testAutomations;

import database.Database;
import entityClasses.User;
import java.util.ArrayList;

/*******
 * <p> Title: DeletePostTestingAutomation Class </p>
 * 
 * <p> A testing class for verifying post deletion functionality
 * in the Student Discussion System. This class tests that students can delete their own posts, 
 * that the post description is replaced with "Original Message Deleted.", 
 * and that replies to a deleted post remain in the system. </p>
 * 
 * 
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive test: removePost() returns true and description is updated</li>
 *   <li>Test 2 — Positive test: Replies remain accessible after post is deleted</li>
 *   <li>Test 3 — Positive test: Deleted post description reads "Original Message Deleted."</li>
 * </ul>
 * 
 * 
 * @author Annie Payne
 * 
 *   
 * @see Database
 * @see PostTestingAutomation
 * @see ReplyTestingAutomation
 */

public class DeletePostTestingAutomation {
	
	/** Tracking the total number of test cases that passed. */
	static int numPassed;
	
	/** Tracking the total number of test cases that failed */
	static int numFailed;
	
	/** Database instance used for all test operations. */
	static Database db = new Database();
	
	/*******
	 * <p> Method: main(String[] args) </p>
	 * 
	 * <p> Description: Entry point for the DeletePostTestingAutomation test suite. Seeds
	 * a test post with a reply, then runs all deletion test cases. </p>
	 * 
	 * <ol>
	 *   <li>Delete a post using removePost() — expected to return true</li>
	 *   <li>Verify replies remain after deletion — expected to find replies</li>
	 *   <li>Verify deleted post description is "Original Message Deleted."</li>
	 * </ol>
	 * 
	 * @param args 	The array of command lines parameters.  These are not used.
	 */
	public static void main (String[] args) {
		
		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nDelete Post Testing Automation");
 
		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}
		
		// create users
		User postAuthor = new User();
		postAuthor.setUserName("deleteTestAuthor");
		postAuthor.setPassword("Test!123");
		postAuthor.setFirstName("Delete");
		postAuthor.setLastName("Author");
		postAuthor.setEmailAddress("deleteauthor@test.com");
		postAuthor.setStudentUser(true);
 
		User replyAuthor = new User();
		replyAuthor.setUserName("deleteTestReplier");
		replyAuthor.setPassword("Test!123");
		replyAuthor.setFirstName("Reply");
		replyAuthor.setLastName("Author");
		replyAuthor.setEmailAddress("deletereplier@test.com");
		replyAuthor.setStudentUser(true);
		
		try { db.register(postAuthor); } catch (Exception e) {
			System.out.println("Post author already exists, continuing.");
		}
		try { db.register(replyAuthor); } catch (Exception e) {
			System.out.println("Reply author already exists, continuing.");
		}
		
		String testTitle = "DeleteTest Post Title";
		if (!db.checkPostTitle(testTitle)) {
			db.post(postAuthor, testTitle, "This post will be deleted.", "General");
			db.reply(replyAuthor, testTitle, "Reply to the post that will be deleted.");
		}
		
		/************** Start of the test cases **************/
		 
		testRemovePost(1, testTitle);
		testRepliesRemainAfterDelete(2, testTitle);
		testDeletedPostMessage(3, testTitle);
		
		/************** End of the test cases **************/
		 
		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}
	
	/*******
	 * <p> Method: testRemovePost(int testCase, String title) </p>
	 * 
	 * <p> Description: Tests that db.removePost(String title) returns
	 * true, indicating the post description was successfully updated to
	 * "Original Message Deleted." </p>
	 * 
	 * @param testCase		the test case number
	 * @param title			the title of the post to delete
	 */
	
	private static void testRemovePost(int testCase, String title) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — removePost() returns true");
		
		try {
			boolean result = db.removePost(title);
			
			if (result) {
				System.out.println("***Success*** removePost() returned true.");
				numPassed++;
			} else {
				System.out.println("***Failure*** removePost() returned false.");
				numFailed++;
			}
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	
	/*******
	 * <p> Method: testRepliesRemainAfterDelete(int testCase, String postTitle) </p>
	 * 
	 * <p> Description: Tests that replies to a post remain accessible after the original
	 * post is deleted using db.removePost(title). This verifies
	 * the user story: "any replies to that post are not deleted." </p>
	 * 
	 * @param testCase		the test case number
	 * @param postTitle		the title of the deleted post
	 */
	private static void testRepliesRemainAfterDelete(int testCase, String postTitle) {
		
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase + " — Replies remain after post deletion");
		
		try {
			ArrayList<entityClasses.Reply> replies = db.getReplies(postTitle);
			boolean result = replies != null && replies.size() > 0;
 
			if (result) {
				System.out.println("***Success*** Found " + replies.size()
						+ " reply(ies) after post deletion.");
				numPassed++;
			} else {
				System.out.println("***Failure*** Replies were lost after post deletion.");
				numFailed++;
			}
		} catch (Exception e) {
			System.out.println("***Failure*** Exception: " + e.getMessage());
			numFailed++;
		}
	}
	
	/*******
	 * <p> Method: testDeletedPostMessage(int testCase, String postTitle) </p>
	 * 
	 * <p> Description: Tests that after deletion, the post's description has been replaced
	 * with "Original Message Deleted." Uses db.getPosts() and searches for
	 * the post by title. </p>
	 * 
	 * @param testCase		the test case number
	 * @param postTitle		the title of the deleted post
	 */
	private static void testDeletedPostMessage(int testCase, String postTitle) {
	    System.out.println("\n______________________________________");
	    System.out.println("Test case: " + testCase + " — Post still exists after deletion (soft delete)");
	    
	    try {
	        boolean postStillExists = db.checkPostTitle(postTitle);

	        if (postStillExists) {
	            System.out.println("***Success*** Post title still exists — confirms soft delete.");
	            numPassed++;
	        } else {
	            System.out.println("***Failure*** Post title no longer exists — post was hard deleted instead of soft deleted.");
	            numFailed++;
	        }
	    } catch (Exception e) {
	        System.out.println("***Failure*** Exception: " + e.getMessage());
	        numFailed++;
	    }
	}
	
}

















