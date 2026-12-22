package testAutomations;

import database.Database;
import entityClasses.Request;
import entityClasses.User;

import java.util.ArrayList;

/*******
 * <p> Title: RequestManagementTestingAutomation Class </p>
 *
 * <p> A testing class for confirming admin request management operations —
 * viewing open and closed requests separately, documenting actions taken
 * on a request, and closing completed requests. </p>
 *
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1  — Positive: makeRequest creates a new open request</li>
 *   <li>Test 2  — Positive: getRequests(false) contains the newly created request</li>
 *   <li>Test 3  — Positive: getRequests(true) does NOT contain an open request</li>
 *   <li>Test 4  — Positive: appendRequestAction successfully documents an admin action</li>
 *   <li>Test 5  — Positive: getRequestActions returns the documented action text</li>
 *   <li>Test 6  — Positive: Multiple actions accumulate on the same request</li>
 *   <li>Test 7  — Positive: closeRequest successfully closes an open request</li>
 *   <li>Test 8  — Positive: Closed request getClosed() == true via getRequest(id)</li>
 *   <li>Test 9  — Positive: getRequests(true) contains the closed request</li>
 *   <li>Test 10 — Positive: getRequests(false) no longer contains the closed request</li>
 * </ul>
 *
 * @author Angelina Simon
 *
 * @see Database
 */
public class RequestManagementTestingAutomation {

	/**
	 * the total number of test cases that pass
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
	 * <p> Displays a header to the console, establishes a database connection,
	 * creates test admin and student users, then executes all 10 request
	 * management test cases. Displays a summary reporting the total number of
	 * tests passed and failed. If the database connection fails, the method
	 * prints an error and returns. </p>
	 *
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		System.out.println("______________________________________");
		System.out.println("\nAdmin Request Management Testing Automation");

		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}

		// Create a test admin user
		User adminUser = new User();
		adminUser.setUserName("reqTestAdmin");
		adminUser.setPassword("Test!123");
		adminUser.setFirstName("Admin");
		adminUser.setLastName("Request");
		adminUser.setEmailAddress("reqadmin@test.com");
		adminUser.setAdminRole(true);

		// Create a test student user for submitting requests
		User studentUser = new User();
		studentUser.setUserName("reqTestStudent");
		studentUser.setPassword("Test!123");
		studentUser.setFirstName("Student");
		studentUser.setLastName("Request");
		studentUser.setEmailAddress("reqstudent@test.com");
		studentUser.setStudentUser(true);

		try { db.register(adminUser); } catch (Exception e) {
			System.out.println("Admin user already exists, continuing.");
		}
		try { db.register(studentUser); } catch (Exception e) {
			System.out.println("Student user already exists, continuing.");
		}

		String unique = String.valueOf(System.currentTimeMillis() % 10000);

		/************** Start of the test cases **************/

		// --- Tests 1, 2, 3: Create an open request and verify list placement ---
		String requestTitle1 = "HelpRequest_" + unique;
		Request request1 = new Request(studentUser, requestTitle1, "I need help with my assignment.", false, -1);
		db.makeRequest(request1);

		testRequestCreated(1, request1);
		testOpenRequestsContains(2, requestTitle1);
		testClosedRequestsNotContains(3, requestTitle1);

		// --- Tests 4, 5, 6: Admin documents actions on the request ---
		String actionText1 = "Reviewed the request. Reached out to student via email.";
		String actionText2 = "Follow-up: confirmed issue resolved.";

		testAppendAction(4, request1, adminUser, actionText1, true);
		testActionExistsOnRequest(5, request1.getID(), actionText1);

		db.appendRequestAction(request1, adminUser, actionText2);
		testActionCount(6, request1.getID(), 2);

		// --- Tests 7, 8, 9, 10: Admin closes the request and verify list changes ---
		request1.setCloseDescription("Work is complete. Student confirmed resolution.");

		testCloseRequest(7, request1, true);
		testRequestIsClosed(8, request1.getID());
		testClosedRequestsContains(9, requestTitle1);
		testOpenRequestsNotContains(10, requestTitle1);

		/************** End of the test cases **************/

		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}

	/*******
	 * <p> Method: testRequestCreated(int, Request) </p>
	 *
	 * <p> Verifies that makeRequest correctly assigned a database ID to the
	 * Request object. A positive ID confirms the insert succeeded and the
	 * auto-generated key was written back onto the object. </p>
	 *
	 * @param testCase the test case number for display
	 * @param r        the Request that was passed to makeRequest
	 */
	private static void testRequestCreated(int testCase, Request r) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: makeRequest assigned a positive ID to \"" + r.getTitle() + "\"");
		System.out.println("Expected: Request ID > 0");

		if (r.getID() > 0) {
			System.out.println("***Success*** ID = " + r.getID());
			numPassed++;
		} else {
			System.out.println("***Failure*** ID was " + r.getID() + " (expected > 0)");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testOpenRequestsContains(int, String) </p>
	 *
	 * <p> Retrieves all open requests via getRequests(false) and verifies that
	 * at least one entry has the specified title. Confirms that a newly submitted
	 * request appears in the admin's open queue. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param requestTitle the title of the request expected to be in the open list
	 */
	private static void testOpenRequestsContains(int testCase, String requestTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequests(false) contains \"" + requestTitle + "\"");

		ArrayList<Request> openRequests = db.getRequests(false);
		boolean found = false;
		for (Request r : openRequests) {
			if (requestTitle.equals(r.getTitle())) { found = true; break; }
		}

		if (found) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Request not found in open list");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testClosedRequestsNotContains(int, String) </p>
	 *
	 * <p> Retrieves all closed requests via getRequests(true) and verifies that
	 * no entry has the specified title. Confirms that an open request does not
	 * appear prematurely in the closed list. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param requestTitle the title of the request that should not be in the closed list
	 */
	private static void testClosedRequestsNotContains(int testCase, String requestTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequests(true) does NOT contain open request \"" + requestTitle + "\"");

		ArrayList<Request> closedRequests = db.getRequests(true);
		boolean found = false;
		for (Request r : closedRequests) {
			if (requestTitle.equals(r.getTitle())) { found = true; break; }
		}

		if (!found) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Open request incorrectly appears in closed list");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testAppendAction(int, Request, User, String, boolean) </p>
	 *
	 * <p> Calls appendRequestAction on the database and compares the returned
	 * boolean against the expected outcome. Verifies that an admin can successfully
	 * record a note against an open request. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param r            the Request receiving the action note
	 * @param admin        the admin User recording the action
	 * @param actionText   the action text to document
	 * @param expectedPass true if the operation should succeed, false if rejected
	 */
	private static void testAppendAction(int testCase, Request r, User admin,
			String actionText, boolean expectedPass) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: appendRequestAction(request \"" + r.getTitle()
				+ "\", \"" + admin.getUserName() + "\", \"" + actionText + "\")");
		System.out.println("Expected: " + (expectedPass ? "Action documented" : "Action rejected"));

		boolean result = db.appendRequestAction(r, admin, actionText);

		if (result == expectedPass) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** appendRequestAction returned " + result);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testActionExistsOnRequest(int, int, String) </p>
	 *
	 * <p> Calls getRequestActions with the given request ID and verifies that
	 * at least one returned entry contains the expected action text. Each entry
	 * is formatted as "timestamp - username: actionText", so the check uses
	 * a substring match rather than an exact equality check. </p>
	 *
	 * @param testCase   the test case number for display
	 * @param requestID  the database ID of the request to retrieve actions for
	 * @param actionText the action text expected to appear in at least one entry
	 */
	private static void testActionExistsOnRequest(int testCase, int requestID,
			String actionText) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequestActions(" + requestID
				+ ") contains \"" + actionText + "\"");

		ArrayList<String> actions = db.getRequestActions(requestID);
		boolean found = false;
		for (String entry : actions) {
			if (entry.contains(actionText)) { found = true; break; }
		}

		if (found) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Action not found. Retrieved: " + actions);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testActionCount(int, int, int) </p>
	 *
	 * <p> Retrieves the action history for a request and verifies that the
	 * total number of entries matches the expected count. Confirms that multiple
	 * appendRequestAction calls accumulate rather than overwrite. </p>
	 *
	 * @param testCase      the test case number for display
	 * @param requestID     the database ID of the request to check
	 * @param expectedCount the number of action entries expected
	 */
	private static void testActionCount(int testCase, int requestID, int expectedCount) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequestActions(" + requestID
				+ ") has " + expectedCount + " entries");

		ArrayList<String> actions = db.getRequestActions(requestID);
		int count = actions == null ? 0 : actions.size();

		if (count == expectedCount) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Expected " + expectedCount
					+ " actions, found " + count);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testCloseRequest(int, Request, boolean) </p>
	 *
	 * <p> Calls closeRequest on the database with the given Request and compares
	 * the returned boolean against the expected outcome. The Request's
	 * closeDescription must be set before calling this method. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param r            the Request to close (closeDescription must already be set)
	 * @param expectedPass true if the close operation should succeed, false if rejected
	 */
	private static void testCloseRequest(int testCase, Request r, boolean expectedPass) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Action: closeRequest(\"" + r.getTitle() + "\")");
		System.out.println("Expected: " + (expectedPass ? "Request closed" : "Close rejected"));

		boolean result = db.closeRequest(r);

		if (result == expectedPass) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** closeRequest returned " + result);
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testRequestIsClosed(int, int) </p>
	 *
	 * <p> Reloads the request from the database via getRequest(id) and verifies
	 * that its closed flag is true. Confirms that closeRequest persisted the
	 * status change rather than only updating the in-memory object. </p>
	 *
	 * @param testCase  the test case number for display
	 * @param requestID the database ID of the request to verify
	 */
	private static void testRequestIsClosed(int testCase, int requestID) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequest(" + requestID + ").getClosed() == true");

		Request reloaded = db.getRequest(requestID);
		boolean isClosed = reloaded != null && reloaded.getClosed();

		if (isClosed) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Request is not marked closed in database");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testClosedRequestsContains(int, String) </p>
	 *
	 * <p> Retrieves all closed requests via getRequests(true) and verifies that
	 * at least one entry has the specified title. Confirms that a just-closed
	 * request is correctly surfaced in the admin's closed queue. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param requestTitle the title of the request expected to appear in the closed list
	 */
	private static void testClosedRequestsContains(int testCase, String requestTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequests(true) contains \"" + requestTitle + "\"");

		ArrayList<Request> closedRequests = db.getRequests(true);
		boolean found = false;
		for (Request r : closedRequests) {
			if (requestTitle.equals(r.getTitle())) { found = true; break; }
		}

		if (found) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Request not found in closed list");
			numFailed++;
		}
	}

	/*******
	 * <p> Method: testOpenRequestsNotContains(int, String) </p>
	 *
	 * <p> Retrieves all open requests via getRequests(false) and verifies that
	 * no entry has the specified title. Confirms that closing a request removes
	 * it from the open list so the two views remain separate. </p>
	 *
	 * @param testCase     the test case number for display
	 * @param requestTitle the title of the request that should no longer be in the open list
	 */
	private static void testOpenRequestsNotContains(int testCase, String requestTitle) {
		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Check: getRequests(false) does NOT contain closed request \""
				+ requestTitle + "\"");

		ArrayList<Request> openRequests = db.getRequests(false);
		boolean stillOpen = false;
		for (Request r : openRequests) {
			if (requestTitle.equals(r.getTitle())) { stillOpen = true; break; }
		}

		if (!stillOpen) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure*** Closed request still appears in open list");
			numFailed++;
		}
	}
}