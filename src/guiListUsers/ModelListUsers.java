package guiListUsers;

import database.Database;

import entityClasses.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

/**
 * <p> Title: ModelListUsers Class. </p>
 * 
 * <p> Description: The Model for the List Users page. This class manages
 * the data for displaying all users in the system. </p>
 *
 * @author Venkata Koppolu
 *
*/

public class ModelListUsers {
	private static Database database = applicationMain.FoundationsMain.database;
	
	private static ObservableList<User> userList;
	
	// constructor
	public ModelListUsers() {
		
	}
	
	// fetch all users from database and convert to be able to view table wise
	protected static ObservableList<User> fetchAllUsers() {
		List<User> users = database.getAllUsers();
		userList = FXCollections.observableArrayList(users);
		return userList;
	}
	
	// get current user list
	protected static ObservableList<User> currentUserList() {
		return userList;
	}
	
	// get user size
	protected static int getUserCount() {
		return userList.size();
	}
	
	
}