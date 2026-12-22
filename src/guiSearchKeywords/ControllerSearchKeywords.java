package guiSearchKeywords;

import java.util.Optional; 
import entityClasses.Post;
import entityClasses.PostList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.geometry.Insets;
/*******
 * <p> Title: ControllerSearchKeywords Class. </p>
 * 
 * <p> Description: The Java/FX-based Search Keywords Page.  This class provides the controller
 * actions based on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 *</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00		2026-03-05 Initial version
 *  
 */

public class ControllerSearchKeywords {

	/**
	 * Default constructor is not used.
	 */
	public ControllerSearchKeywords() {
	}

	/**********
	 * <p> Method: performSearch() </p>
	 * 
	 * <p> Description: This method prompts the student to enter a keyword and select a specific thread to search through.
	 * 
	   <p>
	 * 
	 */
	protected static void performSearch() {
		// Create thread dropdown
		ComboBox<String> threadDropdown = new ComboBox<>();
		threadDropdown.getItems().addAll("All Threads", "General", "Homework", "Exams", "Projects");
		threadDropdown.setValue("All Threads");

		// Put dropdown below text field
		TextField keywordField = new TextField();
		VBox content = new VBox(10);
		content.getChildren().addAll(
		    new Label("Keyword(s):"),
		    keywordField,
		    new Label("Thread:"),
		    threadDropdown
		);

		ViewSearchKeywords.input_Keyword.getDialogPane().setContent(content);

		// Show dialog
		Optional<String> result = ViewSearchKeywords.input_Keyword.showAndWait();

		// If the student dismissed the dialog without confirming, do nothing
		if (!result.isPresent()) {
			return;
		}

		String keyword = keywordField.getText().trim();

		if (keyword.isEmpty()) {
			ViewSearchKeywords.alert_EmptyKeyword.showAndWait();
			return;
		}

		if (keyword.length() > 100) {
			ViewSearchKeywords.alert_OversizeKeyword.showAndWait();
			return;
		}
		PostList results = new PostList(keyword);
		
		String selectedThread = threadDropdown.getValue();

		if (selectedThread != null && !selectedThread.equalsIgnoreCase("All Threads")) {
		    PostList filtered = new PostList();
		    filtered.getPosts().clear(); 
		    for (Post p : results.getPosts()) {
		        String postThread = p.getThread();
		        if (postThread != null && postThread.trim().equalsIgnoreCase(selectedThread.trim())) {
		            filtered.getPosts().add(p);
		        }
		    }

		    results = filtered;
		}
		repaintResultsWindow(results, keyword);
	}

	/**********
	 * <p> Method: repaintResultsWindow(PostList results, String keyword) </p>
	 * 
	 * <p> Description: Updates the search results view by displaying posts that match
	 * the given keyword. If no posts are found, a message is shown instead. The keyword
	 * is also displayed in the page title.</p>
	 * 
	 * @param results  the PostList filtered by the keyword entered by the student
	 * @param keyword  the keyword string entered by the student, used for the page title
	 * 
	 */
	protected static void repaintResultsWindow(PostList results, String keyword) {
		// Clear previous rows
		ViewSearchKeywords.tableRows.getChildren().clear();

		if (results == null || results.getPosts().isEmpty()) {
	        // show "no results" message in the left region
	        ViewSearchKeywords.label_NoResults.setText("No posts found for: \"" + keyword + "\"");

	        ViewSearchKeywords.theRootPane.getChildren().clear();
	        ViewSearchKeywords.theRootPane.getChildren().addAll(
	                ViewSearchKeywords.label_PageTitle,
	                ViewSearchKeywords.label_UserDetails,
	                ViewSearchKeywords.button_UpdateThisUser,
	                ViewSearchKeywords.line_Separator1,
	                ViewSearchKeywords.label_NoResults,
	                ViewSearchKeywords.line_Separator2,
	                ViewSearchKeywords.button_NewSearch,
	                ViewSearchKeywords.button_Return,
	                ViewSearchKeywords.button_Logout,
	                ViewSearchKeywords.button_Quit
	        );

	        ViewSearchKeywords.displayPostDetails(null);
	        return;
	    }

	    for (int i = 0; i < results.getPosts().size(); ++i) {
	        Post post = results.getPosts().get(i);
	        HBox row = new HBox(2);
	        ViewSearchKeywords.setupHBoxUI(row, "Noto Sans", 12, 250, Pos.BASELINE_LEFT, post);
	        ViewSearchKeywords.tableRows.getChildren().add(row);
	    }

	    ViewSearchKeywords.theRootPane.getChildren().clear();
	    ViewSearchKeywords.theRootPane.getChildren().addAll(
	            ViewSearchKeywords.label_PageTitle,
	            ViewSearchKeywords.label_UserDetails,
	            ViewSearchKeywords.button_UpdateThisUser,
	            ViewSearchKeywords.line_Separator1,
	            ViewSearchKeywords.scrollPane,    
	            ViewSearchKeywords.postPane,     
	            ViewSearchKeywords.line_Separator2,
	            ViewSearchKeywords.button_NewSearch,
	            ViewSearchKeywords.button_Return,
	            ViewSearchKeywords.button_Logout,
	            ViewSearchKeywords.button_Quit
	    );
		

		// Update the page title to reflect the active keyword so the student always
		// knows which search they are currently viewing
		ViewSearchKeywords.label_PageTitle.setText("Results: \"" + keyword + "\"");

		ViewSearchKeywords.theStage.setTitle("CSE 360 Project: Student Operations Page");
		ViewSearchKeywords.theStage.setScene(ViewSearchKeywords.theSearchScene);
		ViewSearchKeywords.theStage.show();
	}

	/**********
	 * <p> Method: performReturn() </p>
	 * 
	 * <p> Description: This method returns the student to the Student Home page. </p>
	 * 
	 */
	protected static void performReturn() {
		guiStudent.ViewStudentHome.displayStudentHome(
				ViewSearchKeywords.theStage,
				ViewSearchKeywords.theUser);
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
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewSearchKeywords.theStage);
	}

	/**********
	 * <p> Method: performQuit() </p>
	 * 
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application
	 * is restarted.</p>
	 * 
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}