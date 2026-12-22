package guiListUsers;


/*******
 *  <p> Title: ControllerListUsers Class </p>
 *  
 *  <P> Description: The controller for the List Users page. This class handles user interactions
 *  and coordinates between View and Model classes. </p>
 * 
 *  @author Venkata Koppolu
 *  @author Joshua Whipple
 * 
 *  @version 1.00		2026-02-05 Initial version
 */
public class ControllerListUsers {
	
	// constructor
	public ControllerListUsers() {
	}
	
	/**********
	 * <p> Method: performReturn() </p>
	 *
	 * <p> Description: This method returns the user (who must be an Admin as only admins are the
	 * only users who have access to this page) to the Admin Home page. </p>
	 */
	
	protected static void performReturn() {
		guiAdminHome.ViewAdminHome.displayAdminHome(ViewListUsers.theStage, ViewListUsers.theUser);
	}
	
	
}