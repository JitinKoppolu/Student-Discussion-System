package testAutomations;

/*******
 * <p> Title: EmailTestingAutomation Class. </p>
 * 
 * <p> Description: A Java demonstration for semi-automated testing of email validation.
 * This class verifies that valid email addresses are accepted and invalid email
 * addresses are rejected using the EmailRecognizer FSM. </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00 2026-02-07 Initial version
 */

public class EmailTestingAutomation {
	
	static int numPassed = 0;	// Counter of passed tests
	static int numFailed = 0;	// Counter of failed tests

	/*
	 * This mainline displays a header, performs test cases,
	 * and displays a summary footer.
	 */
	public static void main(String[] args) {

		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nEmail Testing Automation");

		/************** Start of the test cases **************/

		// Proper positive test
		performTestCase(1, "abcde@gmail.com", true);

		// Proper negative tests
		performTestCase(2, "abcde@", false);
		performTestCase(3, "@gmail.com", false);
		performTestCase(4, "abcde@@gmail.com", false);
		performTestCase(5, "", false);

		/************** End of the test cases **************/

		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	}
	
	/*
	 * This method executes a single test case by invoking the EmailRecognizer
	 * and comparing the result against the expected outcome.
	 */
	private static void performTestCase(int testCase, String inputText, boolean expectedPass) {

		System.out.println("\n______________________________________");
		System.out.println("Test case: " + testCase);
		System.out.println("Input: \"" + inputText + "\"");

		String result = emailRecognizer.EmailRecognizer.checkForValidEmail(inputText);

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

