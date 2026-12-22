package entityClasses;

import java.util.ArrayList;
/*******
 * <p> Title: Rubric Class </p>
 * 
 * <p> Description: This Rubric class represents a set of parameters used by staff to grade student posts. Supports CRUD operations. </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00		2026-04-14 Initial version
 */
public class Rubric {

    private int rubricID;
    private String name;
    private ArrayList<String> criteria;
    private boolean isDeleted;

    /*****
     * <p> Method: Rubric() </p>
     * 
     * <p> Description: This a Constructor for creating a rubric. </p>
     * 
     * @param rubricID unique ID
     * @param name rubric name
     * 
     */
    public Rubric(int rubricID, String name) {
        this.rubricID = rubricID;
        this.name = name;
        this.criteria = new ArrayList<>();
        this.isDeleted = false;
    }

    /*****
     * <p> Method: void addCriterion(String criterion) </p>
     * 
     * <p> Description: This method adds a criterion to the rubric </p>
     * 
     * @param criterion text description of criterion
     *  
     */

    public void addCriterion(String criterion) {
        if (criterion != null && !criterion.isBlank()) {
            criteria.add(criterion);
        }
    }

    /*****
     * <p> Method: void setName(String name) </p>
     * 
     * <p> Description: This method updates the rubric name </p>
     * 
     * @param criterion text name of criterion
     *  
     */
    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    /*****
     * <p> Method: void setCriteria(ArrayList<String> newCriteria) </p>
     * 
     * <p> Description: This method replaces all criteria </p>
     * 
     * @param a new criteria arraylist.
     *  
     */  
    public void setCriteria(ArrayList<String> newCriteria) {
        this.criteria = newCriteria;
    }

    /*****
     * <p> Method: void void delete() </p>
     * 
     * <p> Description: This method soft deletes rubric </p>
     * 
     * 
     *  
     */ 
    public void delete() {
        this.isDeleted = true;
    }

    /*****
     * <p> Method: int getRubricID() </p>
     * 
     * <p> Description: This getter returns the rubric ID. </p>
     * 
     * @return an int of the rubric ID.
     * 
     */
    public int getRubricID() {
        return rubricID;
    }

    /*****
     * <p> Method: String getName() </p>
     * 
     * <p> Description: This getter returns the rubric's name. </p>
     * 
     * @return a string of the rubric's name.
     * 
     */
    public String getName() {
        return name;
    }

    /*****
     * <p> Method: ArrayList<String> getCriteria() </p>
     * 
     * <p> Description: This getter returns the criteria list. </p>
     * 
     * @return an ArrayList of the criteria.
     * 
     */
    public ArrayList<String> getCriteria() {
        return criteria;
    }

    /*****
     * <p> Method: boolean isDeleted() </p>
     * 
     * <p> Description: This map checks if a rubric has been deleted. </p>
     * 
     * @return a boolean of whether the rubric has been deleted.
     * 
     */
    public boolean isDeleted() {
        return isDeleted;
    }

    /*****
     * <p> Method: String getDisplayName() </p>
     * 
     * <p> Description: This getter returns the display name. </p>
     * 
     * @return a string of the display name.
     * 
     */
    public String getDisplayName() {
        if (isDeleted) {
            return "Original Parameter Deleted";
        }
        return name;
    }

    /*****
     * <p> Method: boolean isValid() </p>
     * 
     * <p> Description: This map checks if a rubric valid. </p>
     * 
     * @return a boolean of whether the rubric is valid.
     * 
     */
    public boolean isValid() {
        return name != null && !name.isBlank() && !criteria.isEmpty();
    }
}