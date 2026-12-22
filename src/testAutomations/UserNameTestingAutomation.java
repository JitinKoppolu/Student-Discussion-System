package testAutomations;

/*******
 * <p> Title: UserNameTestingAutomation Class. </p>
 * 
 * <p> Description: A Java demonstration for semi-automated testing of username validation.
 * This class verifies that valid usernames are accepted and invalid usernames
 * are rejected using the UserNameRecognizer FSM. </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00 2026-02-07 Initial version
 */

public class UserNameTestingAutomation {

	static int numPassed = 0;	// Counter of passed tests
	static int numFailed = 0;	// Counter of failed tests

	/*
	 * This mainline displays a header, performs test cases,
	 * and displays a summary footer.
	 */
	public static void main(String[] args) {

		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nUsername Testing Automation");

		/************** Start of the test cases **************/

		// Proper positive tests
		performTestCase(1, "Qwerty1", true);
		performTestCase(2, "Qwerty_1", true);

		// Proper negative tests
		performTestCase(3, "1abcde", false);				 // Starts with digit
		performTestCase(4, "ab", false);				 // Too short
		performTestCase(5, "averyveryverylongname", false); // Too long
		performTestCase(6, "_qwerty", false);				 // Starts with special
		performTestCase(7, "user..name", false);			 // Double special characters

		/************** End of the test cases **************/

		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}

	/*
	 * This method executes a single test case by invoking the UserNameRecognizer
	 * and comparing the result against the expected outcome.
	 */
	private static void performTestCase(int testCase, String inputText, boolean expectedPass) {

		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Input: \"" + inputText + "\"");

		String result = userNameRecognizer.UserNameRecognizer.checkForValidUserName(inputText);

		boolean passed = result.equals("");

		if (passed == expectedPass) {
			System.out.println("***Success***");
			numPassed++;
		}
		else {
			System.out.println("***Failure***");
			if (!result.equals(""))
				System.out.println("Error message: " + result);
			numFailed++;
		}
	}
}
