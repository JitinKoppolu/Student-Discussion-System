package guiUpdatePost;

import java.util.Optional;

import entityClasses.Post;
import javafx.scene.control.ButtonType;

/*******
 * <p> Title: ControllerPost Class. </p>
 * 
 * <p> Description: The Java/FX-based Post Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * @author Joshua Whipple
 * 
 * @version 1.00		2026-02-17 Initial version
 * 
 */

public class ControllerUpdatePost {
	
	/**********
	 * <p> Method: repaintTheWindow(Post p) </p>
	 * 
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 * 
	 * @param p is the Post that is being focused on
	 */
	protected static void repaintTheWindow(Post p) {
		// Clear what has been displayed
		ViewUpdatePost.theRootPane.getChildren().clear();
		
		if (p == null) {
			ViewUpdatePost.theRootPane.getChildren().addAll(
					ViewUpdatePost.label_PageTitle, ViewUpdatePost.label_UserDetails,
					ViewUpdatePost.button_UpdateThisUser, ViewUpdatePost.line_Separator1,
					ViewUpdatePost.scrollPane, ViewUpdatePost.line_Separator2,
					ViewUpdatePost.button_Return, ViewUpdatePost.button_Logout,
					ViewUpdatePost.button_Quit
					);
		}
		else {
			ViewUpdatePost.label_PostTitle.setText(p.getTitle());
			ViewUpdatePost.label_PostAuthor.setText(p.getAuthor().getUserName());
			ViewUpdatePost.label_PostDescription.setText(p.getDescription());
			ViewUpdatePost.theRootPane.getChildren().addAll(
					ViewUpdatePost.label_PageTitle, ViewUpdatePost.label_UserDetails,
					ViewUpdatePost.button_UpdateThisUser, ViewUpdatePost.line_Separator1,
					ViewUpdatePost.scrollPane, ViewUpdatePost.postPane, 
					ViewUpdatePost.button_Delete, ViewUpdatePost.button_Update,
					ViewUpdatePost.line_Separator2, ViewUpdatePost.button_Return, 
					ViewUpdatePost.button_Logout, ViewUpdatePost.button_Quit
					);
		}
		ViewUpdatePost.theStage.setTitle("CSE 360 Project: Student Operations Page");
		ViewUpdatePost.theStage.setScene(ViewUpdatePost.thePostScene);
		ViewUpdatePost.theStage.show();
	}
	
	/**********
	 * <p> Method: performDeletePost(Post p) </p>
	 * 
	 * <p> Description: This method displays a confirmation alert for deleting the post,
	 * and if confirmed, will delete the specified Post. </p>
	 * 
	 * @param p is the Post that is being deleted
	 */
	
	protected static void performDeletePost(Post p) {
		
		ViewUpdatePost.confirmAlert.setContentText(
				"This will permanently delete the contents of:\n\n" + 
				"Post Title: " + p.getTitle() + "\n\n" +
				"This action cannot be undone."
			);
		
		Optional<ButtonType> result = ViewUpdatePost.confirmAlert.showAndWait();
		
		if (result.isPresent() && result.get() == ViewUpdatePost.yesButton) {			
			p.deletePost(ViewUpdatePost.theDatabase); 
		}
	}
	
	/**********
	 * <p> Method: performReturn() </p>
	 * 
	 * <p> Description: This method returns the user (who must be an Admin as only admins are the
	 * only users who have access to this page) to the Admin Home page. </p>
	 * 
	 */
	protected static void performReturn() {
		guiStudent.ViewStudentHome.displayStudentHome(ViewUpdatePost.theStage,
				ViewUpdatePost.theUser);
	}
	
	
	/**********
	 * <p> Method: performLogout() </p>
	 * 
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 * 
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewUpdatePost.theStage);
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
}
