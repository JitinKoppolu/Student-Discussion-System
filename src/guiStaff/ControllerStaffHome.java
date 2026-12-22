package guiStaff;

import guiStudent.ViewStudentHome;
import guiRubric.ViewRubric;

/*******
 * <p> Title: ControllerStaffHome Class. </p>
 *
 * <p> Description: The Java/FX-based Role 2 Home Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 *
 * This page is a stub for establish future roles for the application.
 *
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 * @version 1.00		2025-08-17 Initial version
 * @version 1.01		2025-09-16 Update Javadoc documentation
 */

public class ControllerStaffHome {

	/*-*******************************************************************************************

	User Interface Actions for this page

	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and
	the Model is often just a stub, or will be a singleton instantiated object.

	 */

	/**
	 * Default constructor is not used.
	 */
	public ControllerStaffHome() {
	}

	/**********
	 * <p> Method: performUpdate() </p>
	 *
	 * <p> Description: This method directs the user to the User Update Page so the user can change
	 * the user account attributes. </p>
	 *
	 */
	protected static void performUpdate() {
		guiUserUpdate.ViewUserUpdate.displayUserUpdate(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: viewRequests() </p>
	 *
	 * <p> Description: Method that loads the View Requests page. </p>
	 */
	protected static void viewRequests() {
		guiViewRequest.ViewRequest.displayRequest(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: createRequests() </p>
	 *
	 * <p> Description: Method that loads the Create Requests page. </p>
	 */
	protected static void createRequests() {
		guiCreateRequest.ViewCreateRequest.displayCreateRequest(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Title: createThread() Method. </p>
	 *
	 * <p> Description: Loads the Create Discussion Thread page so a staff member
	 * can create a thread that students can label and sort their posts by. </p>
	 */
	protected static void createThread() {
		guiCreateThread.ViewCreateThread.displayCreateThread(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Title: manageThreads() Method. </p>
	 *
	 * <p> Description: Loads the Manage Discussion Threads page where staff can
	 * view, rename, or delete the threads they have created. </p>
	 */
	protected static void manageThreads() {
		guiManageThreads.ViewManageThreads.displayManageThreads(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: performPrivateFeedback() </p>
	 *
	 * <p> Description: Opens the staff private feedback page. </p>
	 */
	protected static void performPrivateFeedback() {
		guiStaffFeedback.ViewStaffFeedback.displayStaffFeedback(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: performViewFeedback() </p>
	 *
	 * <p> Description: Opens the feedback inbox for the current staff user. </p>
	 */
	protected static void performViewFeedback() {
		guiFeedbackInbox.ViewFeedbackInbox.displayFeedbackInbox(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: performLogout() </p>
	 *
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with an invitation code can
	 * start the process of setting up an account. </p>
	 *
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewStaffHome.theStage);
	}

	/**********
	 * <p> Method: performQuit() </p>
	 *
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 *
	 */
	protected static void performQuit() {
		System.exit(0);
	}

	/**********
	 * <p> Method: viewStudentActivity() </p>
	 *
	 * <p> Description: Navigates the staff member to the Student Activity page where they can
	 * view a list of each student's posts and replies. </p>
	 */
	protected static void viewStudentActivity() {
	    guiStaff.ViewStudentActivity.displayStudentActivity(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: viewPosts() </p>
	 *
	 * <p> Description: Navigates the staff member to the View Posts page so they can
	 * view posts and grade them.
	 * </p>
	 *
	 */
	protected static void viewPosts() {
	    guiViewPost.ViewPost.displayPost(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: manageFeedback() </p>
	 *
	 * <p> Description: Navigates the staff member to the Manage Feedback page where they can
	 * update or delete private feedback on student posts. </p>
	 */
	protected static void manageFeedback() {
	    guiStaff.ViewManageFeedback.displayManageFeedback(ViewStaffHome.theStage, ViewStaffHome.theUser);
	}

	/**********
	 * <p> Method: manageRubrics() </p>
	 *
	 * <p> Description: Navigates the staff member to the Manage Rubrics page. </p>
	 */
	protected static void manageRubrics() {
	    guiRubric.ViewRubric.displayRubric(
	        ViewStaffHome.theStage,
	        ViewStaffHome.theUser,
	        ViewStaffHome.getDatabase()
	    );
	}
}