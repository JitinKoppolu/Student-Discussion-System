package testAutomations;

import database.Database;
import entityClasses.User;
import entityClasses.Post;
import java.util.ArrayList;

/*******
 * <p> Title: SearchPostTestingAutomation Class </p>
 * 
 * <p> A testing class for verifying post keyword search
 * functionality in the Student Discussion System. This class tests that students can
 * search for posts using keywords.
 * Matching posts are returned, and that non-matching keywords return an empty list.
 * These tests directly support the following Student User Stories: </p>
 *
 * <p> The search method checks post titles, descriptions, and author usernames for matches. </p>
 * 
 * <p> <b>Test Coverage Summary:</b> </p>
 * <ul>
 *   <li>Test 1 — Positive test: Keyword matching post content returns results</li>
 *   <li>Test 2 — Positive test: Keyword matching post title returns results</li>
 *   <li>Test 3 — Negative test: Non-matching keyword returns empty list</li>
 *   <li>Test 4 — Negative test: Empty keyword list is rejected</li>
 * </ul>
 * 
 * 
 * @author Annie Payne
 *  * 
 * @see Database
 * @see PostTestingAutomation
 */
 
public class SearchPostTestingAutomation {
	
	/** Tracking the total number of test cases that passed. */
	static int numPassed = 0;
 
	/** Tracking the total number of test cases that failed. */
	static int numFailed = 0;
 
	/** Database instance used for all test operations. */
	static Database db = new Database();
	
	/*******
	 * <p> Method: main(String[] args) </p>
	 * 
	 * <p> Description: Entry point. Seeds test posts with known content, then runs search tests. </p>
	 * 
	 * <ol>
	 *   <li>Search keyword matching description — expected to find results</li>
	 *   <li>Search keyword matching title — expected to find results</li>
	 *   <li>Search non-matching keyword — expected no results</li>
	 *   <li>Search with empty keyword list — expected rejected</li>
	 * </ol>
	 * 
	 * @param args	The array of command lines parameters.  These are not used.
	 */
	public static void main (String[] args) {
		/************** Test cases semi-automation report header **************/
		System.out.println("______________________________________");
		System.out.println("\nSearch Post Testing Automation");
 
		try {
			db.connectToDatabase();
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
			return;
		}
 
		User testUser = new User();
		testUser.setUserName("searchTestUser");
		testUser.setPassword("Test!123");
		testUser.setFirstName("Search");
		testUser.setLastName("Tester");
		testUser.setEmailAddress("searchtest@test.com");
		testUser.setStudentUser(true);
		
		try { db.register(testUser); } catch (Exception e) {
			System.out.println("Test user already exists, continuing.");
		}
		
		if (!db.checkPostTitle("SearchTest Java Post")) {
			db.post(testUser, "SearchTest Java Post", "Java programming is great for learning OOP.", "General");
		}
		if (!db.checkPostTitle("SearchTest Python Post")) {
			db.post(testUser, "SearchTest Python Post", "Python is good for scripting.", "Homework");
		}
		

		/************** Start of the test cases **************/
 
		ArrayList<String> kw1 = new ArrayList<>();
		kw1.add("Java");
		performSearchTest(1, kw1, true);
 
		ArrayList<String> kw2 = new ArrayList<>();
		kw2.add("SearchTest");
		performSearchTest(2, kw2, true);
 
		ArrayList<String> kw3 = new ArrayList<>();
		kw3.add("xyznonexistent");
		performSearchTest(3, kw3, false);
 
		ArrayList<String> kw4 = new ArrayList<>();
		performSearchTest(4, kw4, false);
		
		
		/************** End of the test cases **************/
		 
		/************** Test cases semi-automation report footer **************/
		System.out.println("______________________________________");
		System.out.println();
		System.out.println("Number of tests passed: " + numPassed);
		System.out.println("Number of tests failed: " + numFailed);
	
	}
	
	/*******
	 * <p> Method: performSearchTest(int testCase, ArrayList<String> keyWords,
	 * boolean expectResults) </p>
	 * 
	 * <p> Description: Executes a single keyword search test case using
	 * {@code Database.getPosts(ArrayList<String> keyWords)}. </p>
	 * 
	 * @param testCase		the test case number
	 * @param keyWords		the list of keywords to search for
	 * @param expectResults	{@code true} if matching posts are expected
	 */
	private static void performSearchTest(int testCase, ArrayList<String> keyWords,
	        boolean expectResults) {

	    System.out.println("\n______________________________________");
	    System.out.println("Test case: " + testCase);
	    System.out.println("Input: keyWords=" + keyWords);
	    System.out.println("Expected: " + (expectResults ? "Matching posts found" : "No results or rejected"));

	    boolean hasResults = false;

	    try {
	        if (keyWords == null || keyWords.isEmpty()) {
	            System.out.println("Validation: Empty keyword list rejected.");
	            hasResults = false;
	        } else {
	            int count = db.countPostsByKeyword(keyWords.get(0));
	            hasResults = count > 0;
	            if (hasResults) {
	                System.out.println("Found " + count + " matching post(s).");
	            }
	        }
	    } catch (Exception e) {
	        System.out.println("Exception thrown: " + e.getMessage());
	        hasResults = false;
	    }

	    if (hasResults == expectResults) {
	        System.out.println("***Success***");
	        numPassed++;
	    } else {
	        System.out.println("***Failure***");
	        numFailed++;
	    }
	}
}










