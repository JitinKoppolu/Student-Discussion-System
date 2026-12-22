package guiRubric;

import entityClasses.Rubric;
import database.Database;

import java.util.ArrayList;

/*******
 * <p> Title: ControllerRubric Class </p>
 * 
 * <p> Description: Handles rubric CRUD operations between the UI and database.
 * </p>
 * @author Venkata Koppolu
 * 
 * @version 1.00		2026-04-14 Initial version
 * 
 */
public class ControllerRubric {

    private Database db;

    public ControllerRubric(Database db) {
        this.db = db;
    }

    /*****
     * <p> Method: ArrayList<Rubric> getAllRubrics() </p>
     * 
     * <p> Description: This method retrieves all rubrics from the database
     * so they can be displayed in the UI.</p>
     * 
     * @return list of all rubrics
     * 
     */
    public ArrayList<Rubric> getAllRubrics() {
        return db.getAllRubrics();
    }

    /*****
     * <p> Method: void createRubric(String name, ArrayList<String> criteria) </p>
     * 
     * <p> Description: This method creates a new rubric and stores it in the database.</p>
     * 
     * @param name rubric name
     * @param criteria rubric criteria list
     * 
     */
    public void createRubric(String name, ArrayList<String> criteria) {
        db.createRubric(name, criteria);
    }

    /*****
     * <p> Method: void deleteRubric(int rubricID) </p>
     * 
     * <p> Description: This method deletes a rubric by marking it as deleted
     * in the database.</p>
     * 
     * @param rubricID rubric identifier
     * 
     */
    public void deleteRubric(int rubricID) {
        db.deleteRubric(rubricID);
    }

    /*****
     * <p> Method: void updateRubric(int rubricID, String name, ArrayList<String> criteria) </p>
     * 
     * <p> Description: This method updates an existing rubric's name and criteria.</p>
     * 
     * @param rubricID rubric identifier
     * @param name updated name
     * @param criteria updated criteria
     * 
     */
    public void updateRubric(int rubricID, String name, ArrayList<String> criteria) {
        db.updateRubric(rubricID, name, criteria);
    }
    /*****
     * <p> Method: Database getDatabase() </p>
     * 
     * <p> Description: This method returns the database instance used by the controller.</p>
     * 
     * @return the database object
     * 
     */
    public Database getDatabase() {
        return db;
    }
}