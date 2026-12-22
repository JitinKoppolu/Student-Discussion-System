package testAutomations;

import java.util.List;

import database.Database;
import entityClasses.Feedback;
import entityClasses.User;

/*******
 * <p> Title: PrivateFeedbackTestingAutomation Class </p>
 *
 * <p> A testing class for confirming staff private feedback operations.
 * These tests verify that feedback can be saved for posts and replies, and
 * then retrieved from both the recipient inbox and sender history. </p>
 *
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 - Positive: Staff sends private feedback on a student's post</li>
 *   <li>Test 2 - Positive: Student can retrieve feedback sent to them</li>
 *   <li>Test 3 - Positive: Staff sends private feedback on a student's reply</li>
 *   <li>Test 4 - Positive: Staff sender history contains sent feedback</li>
 *   <li>Test 5 - Positive: Unknown user has no feedback entries</li>
 * </ul>
 *
 * @author Angelina Simon
 *
 * @see Database
 * @see Feedback
 */
public class PrivateFeedbackTestingAutomation {

	/**
	 * The total number of test cases that pass.
	 */
	static int numPassed = 0;

	/**
	 * The total number of test cases that fail.
	 */
	static int numFailed = 0;

	/**
	 * Database instance used for all test operations.
	 */
	static Database db = new Database();

	/**
	 * Test users shared by the test cases.
	 */
	static User staffUser;
	static User studentUser;

	/*******
	 * <p> Method: main(String[] args) </p>
	 *
	 * <p> Establishes a database connection, creates staff and student test
	 * users, seeds a post and reply, then runs all private feedback test cases. </p>
	 *
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		System.out.println("______________________________________");
		System.out.println("\nPrivate Feedback Testing Automation");

		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}

		String unique = String.valueOf(System.currentTimeMillis() % 100000);

		staffUser = new User();
		staffUser.setUserName("pfStaff" + unique);
		staffUser.setPassword("Test!123");
		staffUser.setFirstName("Private");
		staffUser.setLastName("Staff");
		staffUser.setEmailAddress("pfstaff" + unique + "@test.com");
		staffUser.setStaffUser(true);

		studentUser = new User();
		studentUser.setUserName("pfStudent" + unique);
		studentUser.setPassword("Test!123");
		studentUser.setFirstName("Private");
		studentUser.setLastName("Student");
		studentUser.setEmailAddress("pfstudent" + unique + "@test.com");
		studentUser.setStudentUser(true);

		try { db.register(staffUser); } catch (Exception e) {
			System.out.println("Staff user already exists, continuing.");
		}
		try { db.register(studentUser); } catch (Exception e) {
			System.out.println("Student user already exists, continuing.");
		}

		String postTitle = "PrivateFeedbackPost_" + unique;
		String replyText = "Student reply for private feedback " + unique;
		String postFeedback = "Private coaching feedback on post " + unique;
		String replyFeedback = "Private coaching feedback on reply " + unique;

		db.post(studentUser, postTitle, "Post for private feedback testing.", "General");
		db.reply(studentUser, postTitle, replyText);

		/************** Start of the test cases **************/

		testAddFeedbackOnPost(1, postTitle, postFeedback);
		testRecipientCanRetrievePostFeedback(2, postTitle, postFeedback);
		testAddFeedbackOnReply(3, postTitle, replyText, replyFeedback);
		testSenderHistoryContainsFeedback(4, postTitle, postFeedback, replyFeedback);
		testUnknownUserHasNoFeedback(5, "unknownFeedbackUser_" + unique);

		/************** End of the test cases **************/

		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}

	/*******
	 * <p> Method: testAddFeedbackOnPost(int, String, String) </p>
	 *
	 * <p> Stores private feedback for a post. A null reply description means
	 * the feedback is attached to the post itself rather than a specific reply. </p>
	 *
	 * @param testCase the test case number for display
	 * @param postTitle the title of the post receiving feedback
	 * @param message the feedback message
	 */
	private static void testAddFeedbackOnPost(int testCase, String postTitle, String message) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: addFeedback(staff, student, postTitle, null, message)");
		System.out.println("Expected: Returns true");

		boolean result = db.addFeedback(staffUser.getUserName(), studentUser.getUserName(),
				postTitle, null, message);

		if (result) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** addFeedback returned false");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testRecipientCanRetrievePostFeedback(int, String, String) </p>
	 *
	 * <p> Verifies that feedback addressed to the student appears in the
	 * student's private feedback inbox. </p>
	 *
	 * @param testCase the test case number for display
	 * @param postTitle the title of the post receiving feedback
	 * @param message the expected feedback message
	 */
	private static void testRecipientCanRetrievePostFeedback(int testCase, String postTitle,
			String message) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getFeedbackForUser(student) contains post feedback");

		List<Feedback> received = db.getFeedbackForUser(studentUser.getUserName());
		boolean found = containsFeedback(received, staffUser.getUserName(), studentUser.getUserName(),
				postTitle, null, message);

		if (found) {
			System.out.println("***Success*** Student received post feedback.");
			numPassed++;
		} else {
			System.out.println("***Failure*** Student inbox did not contain expected post feedback.");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testAddFeedbackOnReply(int, String, String, String) </p>
	 *
	 * <p> Stores private feedback for a specific reply by saving the reply
	 * description in feedbackDB. </p>
	 *
	 * @param testCase the test case number for display
	 * @param postTitle the title of the post containing the reply
	 * @param replyText the reply text receiving feedback
	 * @param message the feedback message
	 */
	private static void testAddFeedbackOnReply(int testCase, String postTitle, String replyText,
			String message) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: addFeedback(staff, student, postTitle, replyText, message)");
		System.out.println("Expected: Returns true");

		boolean result = db.addFeedback(staffUser.getUserName(), studentUser.getUserName(),
				postTitle, replyText, message);

		if (result) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** addFeedback returned false");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testSenderHistoryContainsFeedback(int, String, String, String) </p>
	 *
	 * <p> Verifies that feedback sent by the staff member appears in the staff
	 * member's sent feedback history. </p>
	 *
	 * @param testCase the test case number for display
	 * @param postTitle the related post title
	 * @param postMessage the expected post feedback message
	 * @param replyMessage the expected reply feedback message
	 */
	private static void testSenderHistoryContainsFeedback(int testCase, String postTitle,
			String postMessage, String replyMessage) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getFeedbackSentBy(staff) contains post and reply feedback");

		List<Feedback> sent = db.getFeedbackSentBy(staffUser.getUserName());
		boolean foundPost = containsFeedback(sent, staffUser.getUserName(),
				studentUser.getUserName(), postTitle, null, postMessage);
		boolean foundReply = containsMessage(sent, replyMessage);

		if (foundPost && foundReply) {
			System.out.println("***Success*** Staff sent history contains both feedback entries.");
			numPassed++;
		} else {
			System.out.println("***Failure*** foundPost=" + foundPost + " foundReply=" + foundReply);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testUnknownUserHasNoFeedback(int, String) </p>
	 *
	 * <p> Verifies that a user with no feedback returns an empty feedback list. </p>
	 *
	 * @param testCase the test case number for display
	 * @param username the username expected to have no feedback
	 */
	private static void testUnknownUserHasNoFeedback(int testCase, String username) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getFeedbackForUser(unknownUser) returns empty list");

		List<Feedback> received = db.getFeedbackForUser(username);

		if (received != null && received.isEmpty()) {
			System.out.println("***Success*** Unknown user has no private feedback.");
			numPassed++;
		} else {
			System.out.println("***Failure*** Expected empty feedback list.");
			numFailed++;
		}
	}

	private static boolean containsFeedback(List<Feedback> feedbackList, String sender,
			String recipient, String postTitle, String replyDescription, String message) {
		for (Feedback feedback : feedbackList) {
			boolean replyMatches = replyDescription == null
					? feedback.getReplyDescription() == null
					: replyDescription.equals(feedback.getReplyDescription());
			if (sender.equals(feedback.getSender())
					&& recipient.equals(feedback.getRecipient())
					&& postTitle.equals(feedback.getPostTitle())
					&& replyMatches
					&& message.equals(feedback.getMessage())) {
				return true;
			}
		}
		return false;
	}

	private static boolean containsMessage(List<Feedback> feedbackList, String message) {
		for (Feedback feedback : feedbackList) {
			if (message.equals(feedback.getMessage())) {
				return true;
			}
		}
		return false;
	}
}
