package testAutomations;

import database.Database;
import entityClasses.Rubric;

import java.util.ArrayList;

/*******
 * <p> Title: RubricTestingAutomation Class. </p>
 * 
 * <p> Description: A semi-automated testing class for verifying rubric CRUD
 * functionality  </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00 2026-04-18 Initial version
 */
public class RubricTestingAutomation {

    static int numPassed = 0;
    static int numFailed = 0;

    static Database db = new Database();

    /*****
     * <p> Method: main(String[] args) </p>
     *
     * <p> Description: Entry point for rubric CRUD semi-automated tests.
     * This method connects to the database, creates a unique rubric, then runs
     * all rubric test cases and prints a summary footer.
     * </p>
     *
     * @param args are not used
     */
    public static void main(String[] args) {
        System.out.println("______________________________________");
        System.out.println("\nRubric Testing Automation");

        try {
            db.connectToDatabase();
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return;
        }

        String unique = String.valueOf(System.currentTimeMillis() % 100000);
        String rubricName = "AutoRubric_" + unique;
        String updatedName = rubricName + "_Updated";

        ArrayList<String> criteria = new ArrayList<>();
        criteria.add("length: 50");
        criteria.add("content: 50");

        ArrayList<String> updatedCriteria = new ArrayList<>();
        updatedCriteria.add("length: 40");
        updatedCriteria.add("content: 40");
        updatedCriteria.add("organization: 20");

        Rubric createdRubric = null;

        testCreateRubric(1, rubricName, criteria);
        createdRubric = findRubricByName(rubricName);

        if (createdRubric != null) {
            testReadRubric(2, createdRubric.getRubricID(), rubricName, criteria);
            testUpdateRubric(3, createdRubric.getRubricID(), updatedName, updatedCriteria);
            testDeleteRubric(4, createdRubric.getRubricID());
        } else {
            System.out.println("\n______________________________________");
            System.out.println("Rubric creation failed, skipping update/delete tests.");
            numFailed++;
        }

        System.out.println("______________________________________");
        System.out.println();
        System.out.println("Number of tests passed: " + numPassed);
        System.out.println("Number of tests failed: " + numFailed);
    }

    /*****
     * <p> Method: testCreateRubric(int testCase, String rubricName, ArrayList<String> criteria) </p>
     *
     * <p> Description: Verifies that createRubric stores a new rubric and that
     * it can be found afterwards by name.
     * </p>
     *
     * @param testCase is the test case number
     * @param rubricName is the rubric name to create
     * @param criteria is the rubric criteria list
     */
    private static void testCreateRubric(int testCase, String rubricName, ArrayList<String> criteria) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — createRubric stores a rubric");

        try {
            Rubric created = db.createRubric(rubricName, criteria);

            Rubric retrieved = (created != null) ? db.getRubricByID(created.getRubricID())
                                                  : findRubricByName(rubricName);

            boolean passed = retrieved != null
                    && rubricName.equals(getRubricName(retrieved))
                    && criteria.equals(retrieved.getCriteria());

            if (passed) {
                System.out.println("***Success*** Rubric was created and retrieved correctly.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Rubric was not stored correctly.");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*****
     * <p> Method: testReadRubric(int testCase, int rubricID, String expectedName, ArrayList<String> expectedCriteria) </p>
     *
     * <p> Description: Verifies that getRubricByID returns the correct rubric
     * name and criteria after creation.
     * </p>
     *
     * @param testCase is the test case number
     * @param rubricID is the rubric identifier
     * @param expectedName is the expected rubric name
     * @param expectedCriteria is the expected rubric criteria
     */
    private static void testReadRubric(int testCase, int rubricID, String expectedName,
            ArrayList<String> expectedCriteria) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — getRubricByID returns the rubric");

        try {
            Rubric rubric = db.getRubricByID(rubricID);

            boolean passed = rubric != null
                    && expectedName.equals(getRubricName(rubric))
                    && expectedCriteria.equals(rubric.getCriteria());

            if (passed) {
                System.out.println("***Success*** getRubricByID returned the expected rubric.");
                numPassed++;
            } else {
                System.out.println("***Failure*** getRubricByID did not return the expected rubric.");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*****
     * <p> Method: testUpdateRubric(int testCase, int rubricID, String updatedName, ArrayList<String> updatedCriteria) </p>
     *
     * <p> Description: Verifies that updateRubric changes both the rubric name
     * and the stored criteria.
     * </p>
     *
     * @param testCase is the test case number
     * @param rubricID is the rubric identifier
     * @param updatedName is the new rubric name
     * @param updatedCriteria is the new rubric criteria list
     */
    private static void testUpdateRubric(int testCase, int rubricID, String updatedName,
            ArrayList<String> updatedCriteria) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — updateRubric changes the rubric");

        try {
            db.updateRubric(rubricID, updatedName, updatedCriteria);

            Rubric rubric = db.getRubricByID(rubricID);

            boolean passed = rubric != null
                    && updatedName.equals(getRubricName(rubric))
                    && updatedCriteria.equals(rubric.getCriteria());

            if (passed) {
                System.out.println("***Success*** Rubric was updated correctly.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Rubric update did not persist correctly.");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*****
     * <p> Method: testDeleteRubric(int testCase, int rubricID) </p>
     *
     * <p> Description: Verifies that deleteRubric marks the rubric as deleted.
     * </p>
     *
     * @param testCase is the test case number
     * @param rubricID is the rubric identifier
     */
    private static void testDeleteRubric(int testCase, int rubricID) {
        System.out.println("\n______________________________________");
        System.out.println("Test case: " + testCase + " — deleteRubric marks the rubric deleted");

        try {
            db.deleteRubric(rubricID);

            Rubric rubric = db.getRubricByID(rubricID);

            boolean passed = rubric != null && rubric.isDeleted();

            if (passed) {
                System.out.println("***Success*** Rubric was marked deleted.");
                numPassed++;
            } else {
                System.out.println("***Failure*** Rubric was not marked deleted.");
                numFailed++;
            }
        } catch (Exception e) {
            System.out.println("***Failure*** Exception: " + e.getMessage());
            numFailed++;
        }
    }

    /*****
     * <p> Method: Rubric findRubricByName(String rubricName) </p>
     *
     * <p> Description: Searches the current rubrics in the database for a rubric
     * with the specified name.
     * </p>
     *
     * @param rubricName is the rubric name to search for
     *
     * @return the matching Rubric, or null if not found
     */
    private static Rubric findRubricByName(String rubricName) {
        ArrayList<Rubric> rubrics = db.getAllRubrics();

        for (Rubric rubric : rubrics) {
            if (rubricName.equals(getRubricName(rubric))) {
                return rubric;
            }
        }
        return null;
    }

    /*****
     * <p> Method: String getRubricName(Rubric rubric) </p>
     *
     * <p> Description: Returns the rubric's display name. If your Rubric class
     * uses getName() instead of getDisplayName(), change this one line.
     * </p>
     *
     * @param rubric is the rubric object
     *
     * @return the rubric name
     */
    private static String getRubricName(Rubric rubric) {
        return rubric.getDisplayName();
    }
}