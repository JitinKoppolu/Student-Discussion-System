package guiUserLogin;
import database.Database;
import entityClasses.User;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
/*******
* <p> Title: ControllerUserLogin Class. </p>
*
* <p> Description: The Java/FX-based User Login Page.  This class provides the controller
* actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
*
* This controller determines if the log in is valid.  If so set up the link to the database,
* determines how many roles this user is authorized to play, and the calls one the of the array of
* role home pages if there is only one role.  If there are more than one role, it setup up and
* calls the multiple roles dispatch page for the user to determine which role the user wants to
* play.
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
* @version 1.01		2025-09-16 Update Javadoc documentation * 
*/
public class ControllerUserLogin {
	
	/*-********************************************************************************************
	The User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and
	the Model is often just a stub, or will be a singleton instantiated object.
	
	*/
	/**
	 * Default constructor is not used.
	 */
	public ControllerUserLogin() {
	}
	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;
	private static Stage theStage;	
	
	/**********
	 * <p> Method: public doLogin() </p>
	 *
	 * <p> Description: This method is called when the user has clicked on the Login button. This
	 * method checks the username and password to see if they are valid.  If so, it then logs that
	 * user in determining which role to use. Additionally, it prompts the user to update theri apssword and login again if the password they entered was a one time password.
	 *
	 * The method reaches batch to the view page and to fetch the information needed rather than
	 * passing that information as parameters.
	 *
	 */	
	protected static void doLogin(Stage ts) {
		theStage = ts;
		String username = ViewUserLogin.text_Username.getText();
		String password = ViewUserLogin.text_Password.getText();

    	boolean loginResult = false;
    	
		
   	
	   	// Validate Username
	   	if (userNameRecognizer.UserNameRecognizer.checkForValidUserName(username).compareTo("") != 0) {
	   		// Don't provide too much information.  Don't say the username is invalid or the
	    		// password is invalid.  Just say the pair is invalid.
	   		ViewUserLogin.alertUsernamePasswordError.setContentText(
	   				"Incorrect username/password. Try again!");
	   		ViewUserLogin.alertUsernamePasswordError.showAndWait();
	   		return;
	   	}
	   	
			// Fetch the user and verify the username
	    if (theDatabase.getUserAccountDetails(username) == false) {
	    	// Don't provide too much information.  Don't say the username is invalid or the
	    	// password is invalid.  Just say the pair is invalid.
	   		ViewUserLogin.alertUsernamePasswordError.setContentText(
	   			"Incorrect username/password. Try again!");
	   		ViewUserLogin.alertUsernamePasswordError.showAndWait();
	   		return;
	   	}
	    		
	    // Validate Password
	    if ((passwordPopUpWindow.Model.evaluatePassword(password).compareTo("") != 0) && (theDatabase.getCurrentOneTimePassword() == null)) {
	    	// Don't provide too much information.  Don't say the username is invalid or the
	        // password is invalid.  Just say the pair is invalid.
	       	ViewUserLogin.alertUsernamePasswordError.setContentText(
	       		"Incorrect username/password. Try again!");
	       	ViewUserLogin.alertUsernamePasswordError.showAndWait();
	       	return;
	    }
		
		// Check to see that the login password matches the account password
	   	String actualPassword = theDatabase.getCurrentPassword();
	   	String oneTimePassword = theDatabase.getCurrentOneTimePassword();
	   	
	   	boolean isNormalMatch = password.compareTo(actualPassword) == 0;
	   	boolean hasOtp = oneTimePassword != null;
	   	boolean isOtpMatch = (hasOtp && (password.equals(oneTimePassword)));
	   	
	   	if (!isNormalMatch && !isOtpMatch) {
	   		ViewUserLogin.alertUsernamePasswordError.setContentText(
	   				"Incorrect username/password. Try again!");
	   		ViewUserLogin.alertUsernamePasswordError.showAndWait();
	   		return;
	   	}
   	
   	
   	
   	
   	
		// System.out.println("*** Password is valid for this user");
		
		// Establish this user's details
	   	if (isNormalMatch) {
	       	User user = new User(username, password, theDatabase.getCurrentFirstName(),
	       			theDatabase.getCurrentMiddleName(), theDatabase.getCurrentLastName(),
	       			theDatabase.getCurrentPreferredFirstName(), theDatabase.getCurrentEmailAddress(),
	       			theDatabase.getCurrentAdminRole(),
	       			theDatabase.getCurrentStudent(), theDatabase.getCurrentStaff());
	       	
	       	// Clear one-time password if user has one
	       	if (hasOtp) {
	       		theDatabase.clearOneTimePassword(username);
	       	}
	       	
	       	// See which home page dispatch to use
	   		int numberOfRoles = theDatabase.getNumberOfRoles(user);		
	   		// System.out.println("*** The number of roles: "+ numberOfRoles);
	   		if (numberOfRoles == 1) {
	   			// Single Account Home Page - The user has no choice here
	   			
	   			// Admin role
	   			if (user.getAdminRole()) {
	   				loginResult = theDatabase.loginAdmin(user);
	   				if (loginResult) {
	   					guiAdminHome.ViewAdminHome.displayAdminHome(theStage, user);
	   				}
	   			} else if (user.getStudent()) {
	   				loginResult = theDatabase.loginStudent(user);
	   				if (loginResult) {
	   					guiStudent.ViewStudentHome.displayStudentHome(theStage, user);
	   				}
	   			} else if (user.getStaff()) {
	   				loginResult = theDatabase.loginStaff(user);
	   				if (loginResult) {
	   					guiStaff.ViewStaffHome.displayStaffHome(theStage, user);
	   				}
	   				// Other roles
	   			} else {
	   				System.out.println("***** UserLogin goToUserHome request has an invalid role");
	   			}
	   		} else if (numberOfRoles > 1) {
	   			// Multiple Account Home Page - The user chooses which role to play
	   			// System.out.println("*** Going to displayMultipleRoleDispatch");
	   			guiMultipleRoleDispatch.ViewMultipleRoleDispatch.
	   				displayMultipleRoleDispatch(theStage, user);
	   		}
	   	}
	   	
	   	if (isOtpMatch) {
	   		theDatabase.clearOneTimePassword(username);
	   		
	       	User user = new User(username, password, theDatabase.getCurrentFirstName(),
	       			theDatabase.getCurrentMiddleName(), theDatabase.getCurrentLastName(),
	       			theDatabase.getCurrentPreferredFirstName(), theDatabase.getCurrentEmailAddress(),
	       			theDatabase.getCurrentAdminRole(),
	       			theDatabase.getCurrentStudent(), theDatabase.getCurrentStaff());
	       	
	       	ViewUserLogin.alertUsernamePasswordError.setAlertType(Alert.AlertType.INFORMATION);
	       	ViewUserLogin.alertUsernamePasswordError.setTitle("One TIme Password");
	       	ViewUserLogin.alertUsernamePasswordError.setHeaderText("One-time password accepted");
	       	ViewUserLogin.alertUsernamePasswordError.setContentText("After logging in with a One Time Password, you must set a new password now and re-login.");
	       	ViewUserLogin.alertUsernamePasswordError.showAndWait();
	       	
	        // show password update popup, which will redirect them to login afterwards
	       	
	       	passwordPopUpWindow.View.setOTPFlow(true);
	       	passwordPopUpWindow.View.view(theStage, user);
	       	
	       	
	       
	       	
	       	return;
	   		
		
	   	}
   	}
   	
	/**********
	 * <p> Method: public login() </p>
	 *
	 * <p> Description: This method is used exclusively for JUnit Tests. This
	 * method checks the username and password to see if they are valid.  If so, it then logs that
	 * user in determining which role to use. Additionally, it prompts the user to update their password and login again 
	 * if the password they entered was a one time password.
	 *
	 * The method reaches batch to the view page and to fetch the information needed rather than
	 * passing that information as parameters.
	 *
	 */	
	protected static int login(String username, String password, Database db) {

    	boolean loginResult = false;
    	
		
   	
	   	// Validate Username
	   	if (userNameRecognizer.UserNameRecognizer.checkForValidUserName(username).compareTo("") != 0) {
	   		// Don't provide too much information.  Don't say the username is invalid or the
	    		// password is invalid.  Just say the pair is invalid.
	   		return 0;
	   	}
	   	
			// Fetch the user and verify the username
	    if (db.getUserAccountDetails(username) == false) {
	    	// Don't provide too much information.  Don't say the username is invalid or the
	    	// password is invalid.  Just say the pair is invalid.
	   		return 1;
	   	}
	    		
	    // Validate Password
	    if ((passwordPopUpWindow.Model.evaluatePassword(password).compareTo("") != 0) && (db.getCurrentOneTimePassword() == null)) {
	    	// Don't provide too much information.  Don't say the username is invalid or the
	        // password is invalid.  Just say the pair is invalid.
	       	return 2;
	    }
		
		// Check to see that the login password matches the account password
	   	String actualPassword = db.getCurrentPassword();
	   	String oneTimePassword = db.getCurrentOneTimePassword();
	   	
	   	boolean isNormalMatch = password.compareTo(actualPassword) == 0;
	   	boolean hasOtp = oneTimePassword != null;
	   	boolean isOtpMatch = (hasOtp && (password.equals(oneTimePassword)));
	   	
	   	if (!isNormalMatch && !isOtpMatch) {
	   		return 3;
	   	}
   	
   	
   	
   	
   	
		// System.out.println("*** Password is valid for this user");
		
		// Establish this user's details
	   	if (isNormalMatch) {
	       	User user = new User(username, password, db.getCurrentFirstName(),
	       			db.getCurrentMiddleName(), db.getCurrentLastName(),
	       			db.getCurrentPreferredFirstName(), db.getCurrentEmailAddress(),
	       			db.getCurrentAdminRole(),
	       			db.getCurrentStudent(), db.getCurrentStaff());
	       	
	       	// Clear one-time password if user has one
	       	if (hasOtp) {
	       		db.clearOneTimePassword(username);
	       	}
	       	
	       	// See which home page dispatch to use
	   		int numberOfRoles = db.getNumberOfRoles(user);		
	   		// System.out.println("*** The number of roles: "+ numberOfRoles);
	   		if (numberOfRoles == 1) {
	   			// Single Account Home Page - The user has no choice here
	   			
	   			// Admin role
	   			if (user.getAdminRole()) {
	   				loginResult = db.loginAdmin(user);
	   				if (loginResult) {
	   					return 4;
	   				}
	   			} else if (user.getStudent()) {
	   				loginResult = db.loginStudent(user);
	   				if (loginResult) {
	   					return 5;
	   				}
	   			} else if (user.getStaff()) {
	   				loginResult = db.loginStaff(user);
	   				if (loginResult) {
	   					return 6;
	   				}
	   				// Other roles
	   			} else {
	   				System.out.println("***** UserLogin goToUserHome request has an invalid role");
	   			}
	   		} else if (numberOfRoles > 1) {
	   			// Multiple Account Home Page - The user chooses which role to play
	   			// System.out.println("*** Going to displayMultipleRoleDispatch");
	   			return 7;
	   		}
	   	}
	   	
	   	if (isOtpMatch) {
	   		db.clearOneTimePassword(username);
	   		
	       	//User user = new User(username, password, db.getCurrentFirstName(),
	       			//db.getCurrentMiddleName(), db.getCurrentLastName(),
	       			//db.getCurrentPreferredFirstName(), db.getCurrentEmailAddress(),
	       			//db.getCurrentAdminRole(),
	       			//db.getCurrentStudent(), db.getCurrentStaff());
	       	
	       	//ViewUserLogin.alertUsernamePasswordError.setAlertType(Alert.AlertType.INFORMATION);
	       	//ViewUserLogin.alertUsernamePasswordError.setTitle("One Time Password");
	       	//ViewUserLogin.alertUsernamePasswordError.setHeaderText("One-time password accepted");
	       	//ViewUserLogin.alertUsernamePasswordError.setContentText("After logging in with a One Time Password, you must set a new password now and re-login.");
	       	//ViewUserLogin.alertUsernamePasswordError.showAndWait();
	       	
	        // show password update popup, which will redirect them to login afterwards
	       	
	       	//passwordPopUpWindow.View.setOTPFlow(true);
	       	//passwordPopUpWindow.View.view(theStage, user);
	       	
	       	
	       
	       	
	       	return 8;
	   		
		
	   	}
	   	// Should be impossible to reach, but Eclipse was freaking out due to structure of if statements above
	   	return 9;
   	}
		
	/**********
	 * <p> Method: setup() </p>
	 *
	 * <p> Description: This method is called to reset the page and then populate it with new
	 * content for the new user.</p>
	 *
	 */
	protected static void doSetupAccount(Stage theStage, String invitationCode) {
		guiNewAccount.ViewNewAccount.displayNewAccount(theStage, invitationCode);
	}
	
	/**********
	 * <p> Method: public performQuit() </p>
	 *
	 * <p> Description: This method is called when the user has clicked on the Quit button.  Doing
	 * this terminates the execution of the application.  All important data must be stored in the
	 * database, so there is no cleanup required.  (This is important so we can minimize the impact
	 * of crashed.)
	 *
	 */	
	protected static void performQuit() {
		System.out.println("Perform Quit");
		System.exit(0);
	}	
}

