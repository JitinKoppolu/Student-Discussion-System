package testAutomations;

import database.Database;
import entityClasses.User;

/*******
 * <p> Title: OneTimePasswordTestingAutomation Class. </p>
 * 
 * <p> Description: A Java demonstration for semi-automated testing of the one-time
 * password functionality. This class verifies that one-time passwords can be
 * generated, stored, and retrieved using the Database class. </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00 2026-02-08 Initial version
 */

public class OtpTestingAutomation {

	static int numPassed = 0;	// Counter of passed tests
	static int numFailed = 0;	// Counter of failed tests

	static Database db = new Database();

	/*
	 * This mainline displays a header, performs test cases,
	 * and displays a summary footer.
	 */
	public static void main(String[] args) {

		System.out.println("______________________________________");
		System.out.println("\nOne-Time Password Testing Automation");

		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed.");
			return;
		}

		// Create a test user
		User testUser = new User();
		testUser.setUserName("User");
		testUser.setPassword("User!2");
		testUser.setFirstName("Test");
		testUser.setLastName("User");
		testUser.setEmailAddress("otp@test.com");

		try {
			db.register(testUser);
		} catch (Exception e) {
			System.out.println("User already exists, continuing tests.");
		}

		/************** Start of test cases **************/

		// Generate OTP
		String otp = db.generateOneTimePassword("otpUser");
		performTestCase(1, otp != null && otp.length() > 0);

		// Verify OTP stored
		db.getUserAccountDetails("otpUser");
		performTestCase(2, otp.equals(db.getCurrentOneTimePassword()));

		// Clear OTP
		db.clearOneTimePassword("otpUser");
		db.getUserAccountDetails("otpUser");
		performTestCase(3, db.getCurrentOneTimePassword() == null);

		/************** End of test cases **************/

		System.out.println("______________________________________");
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}

	/*
	 * Executes a single boolean test case.
	 */
	private static void performTestCase(int testCase, boolean condition) {

		System.out.println("\nTest case: " + testCase);

		if (condition) {
			System.out.println("***Success***");
			numPassed++;
		} else {
			System.out.println("***Failure***");
			numFailed++;
		}
	}
}
