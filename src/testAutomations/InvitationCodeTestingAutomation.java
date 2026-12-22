package testAutomations;
import database.Database;
/**
 * <p> Title: InvitationCodeTestingAutomation Class. </p>
 * 
 * <p> Description:  Java demonstration for semi-automated testing of invitation code validation.
 * This class verifies that valid invitation codes are accepted and invalid codes (too long or
 * nonexistent) are rejected.</p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00		2026-02-07	Initial version
 * 
 */


public class InvitationCodeTestingAutomation {
	static int numPassed=0; //Counter of the number of passed tests.
	static int numFailed=0; //Counter of the number of failed tests.
	
	static Database db = new Database();
	
	/*
	 * This mainline displays a header to the console, performs a sequence of
	 * test cases, and then displays a footer with a summary of the results.
	 */
	public static void main(String[] args) {
		
		/************** Test cases semi-automation report header **************/
        System.out.println("______________________________________");
        System.out.println("\nInvitation Code Testing Automation");

        try {
            db.connectToDatabase();
        } catch (Exception e) {
            System.out.println("Database connection failed.");
            return;
        }

        // Create a real invitation code for testing
        String validCode = db.generateInvitationCode("test@email.com", "Student");
        System.out.println("Generated Invitation Code: " + validCode);

        /************** Start of the test cases **************/
        // Proper positive test
        performTestCase(1, validCode, true);     
        
        // Proper negative test: code too long
        performTestCase(2, "ABCDEFG", false);  
        
        // Proper negative test: fake code
        performTestCase(3, "XXXXXX", false);    

        /************** End of the test cases **************/

        /************** Test cases semi-automation report footer **************/
        System.out.println("______________________________________");
        System.out.println("Number Passed: " + numPassed);
        System.out.println("Number Failed: " + numFailed);
    }
	
	
	/*
	 * This method sets up the input value for the test from the input parameters,
	 * validates the invitation code using the same database logic as the GUI,
	 * interprets the result, and records pass/fail outcomes.
	 */
	

	 private static void performTestCase(int num, String code, boolean expectedPass) {

	        boolean passed = true;

	        // Length validation
	        if (code.length() > 6)
	            passed = false;
	        else {
	        	// Database validation
	            String role = db.getRoleGivenAnInvitationCode(code);
	            if (role.length() == 0)
	                passed = false;
	        }

	        System.out.println("\nTest " + num);

	        if (passed == expectedPass) {
	            System.out.println("***Success***");
	            numPassed++;
	        } else {
	            System.out.println("***Failure***");
	            numFailed++;
	        }
	    }
}
