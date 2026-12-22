package guiCreatePost;

import entityClasses.Post;
import entityClasses.User;

/*******
 * <p> Title: ControllerCreatePost Class. </p>
 * 
 * <p> Description: The Java/FX-based Create Post Page. This class provides the controller
 * actions based on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * @author Joshua Whipple
 * 
 * @version 1.00        2026-02-18 Initial version
 * 
 */

public class ControllerCreatePost {
	
	/**********
	 * <p> Method: validatePost() </p>
	 * 
	 * <p> Description: This method validates that the post's title is unique and that the title and 
	 * description matches length requirements. If the post passes, it will be posted. </p>
	 * 
	 * @param author is the User that is making the proposed Post
	 * @param title is the String title of the proposed Post
	 * @param description is the String main text of the proposed Post
	 * @param thread is the String thread of the proposed Post
	 * 
	 * @return String with specific error message, if one exists
	 */
	protected static String validatePost(User author, String title, String description, String thread) {

		String error = "Error: ";
		
		if (title == null || title.trim().isEmpty()) {
			error += "Post Title cannot be empty.";
			return error;
		}
		else if (title.length() > 60) {
			error += "Post Title is over 60 characters.";
			return error;
		}
		else if (description == null || description.trim().isEmpty()) {
			error += "Post Description cannot be empty.";
			return error;
		}
		else if (description.length() > 4000) {
			error += "Post Description is over 4000 characters.";
			return error;
		}
		else if (ViewCreatePost.theDatabase.checkPostTitle(title)) {
			error += "Post Title must be unique, see if someone else has already addressed this topic.";
			return error;
		}
		
		if (thread == null || thread.trim().isEmpty()) {
			thread = "General";
		}
		
		ViewCreatePost.theDatabase.post(author, title, description, thread);
		return "";
	}
	
	/**********
	 * <p> Method: updatePost() </p>
	 * 
	 * <p> Description: This method validates that the post's title is unique and the description
	 * matches length requirements. If the post passes, it will be updated. </p>
	 * 
	 * @param author is the User that is making the Post
	 * @param title is the String title of the Post
	 * @param description is the String main text of the Post
	 * @param thread is the String thread of the Post
	 * @param pst is the Post to be updated
	 * 
	 * @return String with specific error message, if one exists
	 */
	protected static String updatePost(User author, String title, String description, String thread, Post pst) {
		String error = "Error: ";
		
		if (title == null || title.trim().isEmpty()) {
			error += "Post Title cannot be empty.";
			return error;
		}
		else if (title.length() > 60) {
			error += "Post Title is over 60 characters.";
			return error;
		}
		else if (description == null || description.trim().isEmpty()) {
			error += "Post Description cannot be empty.";
			return error;
		}
		else if (description.length() > 4000) {
			error += "Post Description is over 4000 characters.";
			return error;
		}
		else if (ViewCreatePost.theDatabase.checkPostTitle(title) && !pst.getTitle().equals(title)) {
			error += "Post Title must be unique, see if someone else has already addressed this topic.";
			return error;
		}
		
		if (thread == null || thread.trim().isEmpty()) {
			thread = "General";
		}
		
		ViewCreatePost.theDatabase.updatePostDescription(pst.getTitle(), description);
		ViewCreatePost.theDatabase.updatePostTitle(pst.getTitle(), title);
		ViewCreatePost.theDatabase.updatePostThread(title, thread);
		
		return "";
	}
	
	/**********
	 * <p> Method: performReturn() </p>
	 * 
	 * <p> Description: This method returns the user to the Student Home page. </p>
	 * 
	 */
	protected static void performReturn() {
		guiStudent.ViewStudentHome.displayStudentHome(
			ViewCreatePost.theStage,
			ViewCreatePost.theUser
		);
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
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewCreatePost.theStage);
	}
	
	/**********
	 * <p> Method: performQuit() </p>
	 * 
	 * <p> Description: This method terminates the execution of the program. </p>
	 * 
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}