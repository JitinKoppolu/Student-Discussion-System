package guiDeleteUser;

import java.util.List;

import database.Database;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;         
import javafx.scene.control.ButtonType; 
import java.util.Optional;      


/*******
 * <p> Title: ControllerDeleteUser Class. </p>
 * 
 * <p> Description: The Java/FX-based Delete User Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * This page has one of the more complex Controller Classes due to the fact that the changing the
 * values of widgets changes the layout of the page.  It is up to the Controller to determine what
 * to do and it involves the proper elements from View Class for this GUI page.
 * 
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 * 
 * @author Joshua Whipple
 * @author Nayana Nona Dinamoni
 * 
 * @version 1.00		2026-02-03 Initial version  
 * @version 1.01		2026-02-05 Added "Are you sure?" confirmation dialog
 */

public class ControllerDeleteUser {
	
	/*-********************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	 */

	/**
	 * Default constructor is not used.
	 */
	public ControllerDeleteUser() {
	}
	
	// Reference for the in-memory database so this package has access
	private static Database theDatabase = applicationMain.FoundationsMain.database;		

	/**********
	 * <p> Method: doSelectUser() </p>
	 * 
	 * <p> Description: This method uses the ComboBox widget, fetches which item in the ComboBox
	 * was selected (a user in this case), and establishes that user and the current user, setting
	 * easily accessible values without needing to do a query. </p>
	 * 
	 */
	protected static void doSelectUser() {
		ViewDeleteUser.theSelectedUser = 
				(String) ViewDeleteUser.combobox_SelectUser.getValue();
		theDatabase.getUserAccountDetails(ViewDeleteUser.theSelectedUser);
		setupSelectedUser();
	}
	
	
	/**********
	 * <p> Method: repaintTheWindow() </p>
	 * 
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 * 
	 */
	protected static void repaintTheWindow() {
		// Clear what had been displayed
		ViewDeleteUser.theRootPane.getChildren().clear();
		
		// Defermine which of the two views to show to the user
		if (ViewDeleteUser.theSelectedUser.compareTo("<Select a User>") == 0) {
			// Only show the request to select a user to be updated and the ComboBox
			ViewDeleteUser.theRootPane.getChildren().addAll(
					ViewDeleteUser.label_PageTitle, ViewDeleteUser.label_UserDetails, 
					ViewDeleteUser.button_UpdateThisUser, ViewDeleteUser.line_Separator1,
					ViewDeleteUser.label_SelectUser, ViewDeleteUser.combobox_SelectUser, 
					ViewDeleteUser.line_Separator2, ViewDeleteUser.button_Return,
					ViewDeleteUser.button_Logout, ViewDeleteUser.button_Quit);
		}
		else {
			// Show all the fields as there is a selected user (as opposed to the prompt)
			ViewDeleteUser.theRootPane.getChildren().addAll(
					ViewDeleteUser.label_PageTitle, ViewDeleteUser.label_UserDetails,
					ViewDeleteUser.button_UpdateThisUser, ViewDeleteUser.line_Separator1,
					ViewDeleteUser.label_SelectUser,
					ViewDeleteUser.combobox_SelectUser, 
					ViewDeleteUser.label_Username,
					ViewDeleteUser.label_FirstName,
					ViewDeleteUser.label_MiddleName,
					ViewDeleteUser.label_LastName,
					ViewDeleteUser.label_EmailAddress,
					ViewDeleteUser.label_CurrentUsername,
					ViewDeleteUser.label_CurrentFirstName,
					ViewDeleteUser.label_CurrentMiddleName,
					ViewDeleteUser.label_CurrentLastName,
					ViewDeleteUser.label_CurrentEmailAddress,
					ViewDeleteUser.button_DeleteUser,
					ViewDeleteUser.line_Separator2, 
					ViewDeleteUser.button_Return,
					ViewDeleteUser.button_Logout,
					ViewDeleteUser.button_Quit);
		}
		
		// Add the list of widgets to the stage and show it
		
		// Set the title for the window
		ViewDeleteUser.theStage.setTitle("CSE 360 Project: Admin Operations Page");
		ViewDeleteUser.theStage.setScene(ViewDeleteUser.theDeleteUserScene);
		ViewDeleteUser.theStage.show();
	}
	
	/**********
	 * <p> Method: setupSelectedUser() </p>
	 * 
	 * <p> Description: This method fetches the current values for the widgets whose values change
	 * based on which user has been selected and any actions that the admin takes. </p>
	 * 
	 */
	private static void setupSelectedUser() {
		System.out.println("*** Entering setupSelectedUser");
		
		// Set the dynamic aspects of the window based on the user selected and the current state
		// of the various account elements.
		
		String s = null;
		
		s = theDatabase.getCurrentUsername();
		if (s == null || s.length() < 1)ViewDeleteUser.label_CurrentUsername.setText("<none>");
    	else ViewDeleteUser.label_CurrentUsername.setText(s);
		
		s = theDatabase.getCurrentFirstName();
		if (s == null || s.length() < 1)ViewDeleteUser.label_CurrentFirstName.setText("<none>");
    	else ViewDeleteUser.label_CurrentFirstName.setText(s);
		
		s = theDatabase.getCurrentMiddleName();
		if (s == null || s.length() < 1)ViewDeleteUser.label_CurrentMiddleName.setText("<none>");
    	else ViewDeleteUser.label_CurrentMiddleName.setText(s);
		
		s = theDatabase.getCurrentLastName();
		if (s == null || s.length() < 1)ViewDeleteUser.label_CurrentLastName.setText("<none>");
    	else ViewDeleteUser.label_CurrentLastName.setText(s);
		
		s = theDatabase.getCurrentEmailAddress();
		if (s == null || s.length() < 1)ViewDeleteUser.label_CurrentEmailAddress.setText("<none>");
    	else ViewDeleteUser.label_CurrentEmailAddress.setText(s);

		// Repaint the window showing this new values
		repaintTheWindow();

	}
	
	/**********
	 * <p> Method: performDeleteUser() </p>
	 * 
	 * <p> Description: This method will provide a confirmation dialogue before removing the selected user from the database. </p>
	 * 
	 */
	protected static void performDeleteUser() {
		if ((theDatabase.getNumberOfAdmins() > 1 && theDatabase.getCurrentAdminRole()) ||
				theDatabase.getNumberOfUsers() > 1 && !theDatabase.getCurrentAdminRole()) {
			//Storing user name information to use in dialogue pop up
			String usernameToDelete = theDatabase.getCurrentUsername();
			
			// Updating confirmation alert
			ViewDeleteUser.confirmAlert.setContentText(
				    "This will permanently delete the account for:\n\n" +
				    "Username: " + usernameToDelete + "\n\n" +
				    "This action cannot be undone."
			);
			
			
			Optional<ButtonType> result = ViewDeleteUser.confirmAlert.showAndWait();
			
			if (result.isPresent() && result.get() == ViewDeleteUser.yesButton){
				// Remove the user
				theDatabase.removeUser(theDatabase.getCurrentUsername());			
				
				// Reset Selected User
				ViewDeleteUser.theSelectedUser = "<Select a User>";
				
				// Update Select User box
				ViewDeleteUser.combobox_SelectUser = new ComboBox<String>();
				List<String> userList = theDatabase.getUserList();
				ViewDeleteUser.combobox_SelectUser.setItems(FXCollections.
						observableArrayList(userList));
				ViewDeleteUser.combobox_SelectUser.getSelectionModel().clearAndSelect(0);
				ViewDeleteUser.setupComboBoxUI(ViewDeleteUser.combobox_SelectUser, "Montserrat", 16, 250, 280, 125);
				ViewDeleteUser.combobox_SelectUser.getSelectionModel().selectedItemProperty()
				.addListener((@SuppressWarnings("unused") ObservableValue<? extends String> observable, 
						@SuppressWarnings("unused") String oldvalue, 
						@SuppressWarnings("unused") String newValue) -> {ControllerDeleteUser.doSelectUser();});
				
				// Update dynamic elements
				setupSelectedUser();
			}
		}
		else {
			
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
		guiAdminHome.ViewAdminHome.displayAdminHome(ViewDeleteUser.theStage,
				ViewDeleteUser.theUser);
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
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewDeleteUser.theStage);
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
