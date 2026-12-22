package guiViewRequest;

import java.util.Optional;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.shape.Line;
import entityClasses.Request;
import entityClasses.RequestList;
import guiViewPost.ViewPost;
import javafx.scene.layout.HBox;

/*******
 * <p> Title: ControllerPost Class. </p>
 * 
 * <p> Description: The Java/FX-based Post Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * @author Joshua Whipple
 * @author Angelina Simon
 * 
 * @version 1.00		2026-02-17 Initial version
 * 
 */

public class ControllerViewRequest {

	/**********
	 * <p> Method: repaintTheWindow() </p>
	 * 
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 * 
	 * @param r	is the Request that has been selected to display (unless null, in which the Request box is empty)
	 * 
	 */
	public static void repaintTheWindow(Request r) {
		// Clear what has been displayed
		ViewRequest.theRootPane.getChildren().clear();
		
		ViewRequest.requests = new RequestList(ViewRequest.theDatabase, ViewRequest.showClosed);
		
		ViewRequest.tableRows.getChildren().clear();
		for (int i = 0; i < ViewRequest.requests.getRequests().size(); ++i) {
			Request request = ViewRequest.requests.getRequests().get(i);
			ViewRequest.row = new HBox(2);
			ViewRequest.setupHBoxUI(ViewRequest.row, "Noto Sans", 12, 250, Pos.BASELINE_LEFT, request);
			ViewRequest.tableRows.getChildren().add(ViewRequest.row);
		}
		
		if (r == null) {
			ViewRequest.theRootPane.getChildren().addAll(
					ViewRequest.label_PageTitle, ViewRequest.label_UserDetails,
					ViewRequest.button_UpdateThisUser, ViewRequest.line_Separator1,
					ViewRequest.scrollPane, ViewRequest.line_Separator2,
					ViewRequest.button_MakeRequest, ViewRequest.button_ToggleClosed,
					ViewRequest.button_Return, ViewRequest.button_Logout,
					ViewRequest.button_Quit
					);
		}
		else {
			ViewRequest.requestTable.getChildren().clear();
			// Display request information
			ViewRequest.label_RequestTitle.setText(r.getTitle());
			ViewRequest.label_RequestAuthor.setText(r.getAuthor().getUserName());
			ViewRequest.label_RequestDescription.setText(r.getDescription());
			ViewRequest.label_RequestStatus.setText("Status: " + (r.getClosed() ? "Closed" : "Open"));
			ViewRequest.label_ParentRequest.setText("");
			ViewRequest.requestTable.getChildren().addAll(ViewRequest.label_RequestTitle,
					ViewRequest.label_RequestAuthor, ViewRequest.label_RequestStatus,
					ViewRequest.label_RequestDescription);

			// Parent request link and prior action history
			if (r.getParentRequest() > 0) {
				Request parent = ViewRequest.theDatabase.getRequestByID(r.getParentRequest());
				if (parent != null) {
					ViewRequest.label_ParentRequest.setText("Reopened from closed request #" + parent.getID()
							+ ": " + parent.getTitle());
					ViewRequest.requestTable.getChildren().add(ViewRequest.label_ParentRequest);

					Button parentRequestLink = new Button();
					ViewRequest.setupButtonUI(parentRequestLink, "Montserrat", 16, 150, Pos.TOP_LEFT);
					parentRequestLink.setText("View Parent Request");
					parentRequestLink.setOnAction((_) -> {
						Request parentRequest = ViewRequest.theDatabase.getRequestByID(r.getParentRequest());
						ViewRequest.showClosed = true;
						repaintTheWindow(parentRequest);
					});
					ViewRequest.requestTable.getChildren().add(parentRequestLink);
					addActionLabels(parent.getID(), "Prior actions:");
				}
			}
			addActionLabels(r.getID(), "Actions:");

			// Close description section displayed inline for closed requests
			if (r.getClosed()) {
				Label closeSection = new Label();
				Line sectionSeparator = new Line(20, 480, 480, 480);
				ViewRequest.setupLabelUI(closeSection, "Noto Sans", 20, 500, Pos.TOP_LEFT);
				closeSection.setText("Close Description: ");
				ViewRequest.requestTable.getChildren().addAll(sectionSeparator, closeSection);

				Label closeDescriptionLabel = new Label();
				ViewRequest.setupLabelUI(closeDescriptionLabel, "Noto Sans", 16, 480, Pos.TOP_LEFT);
				closeDescriptionLabel.setText(r.getCloseDescription());
				ViewRequest.requestTable.getChildren().add(closeDescriptionLabel);
			}

			ViewRequest.theRootPane.getChildren().addAll(
					ViewRequest.label_PageTitle, ViewRequest.label_UserDetails,
					ViewRequest.button_UpdateThisUser, ViewRequest.line_Separator1,
					ViewRequest.scrollPane, ViewRequest.requestPane,
					ViewRequest.button_MakeRequest, ViewRequest.button_ToggleClosed,
					ViewRequest.line_Separator2,
					ViewRequest.button_Return, ViewRequest.button_Logout,
					ViewRequest.button_Quit
					);

			// Conditional action buttons based on role and request state
			if (!r.getClosed() && r.getAuthor().getUserName().compareTo(ViewRequest.theUser.getUserName()) == 0) {
				ViewRequest.button_CloseRequest.setText("Close Request");
				ViewRequest.theRootPane.getChildren().addAll(ViewRequest.button_UpdateRequest, ViewRequest.button_CloseRequest);
			}
			else if (!r.getClosed() && ViewRequest.theUser.getAdminRole()) {
				ViewRequest.button_CloseRequest.setText("Close Request");
				ViewRequest.theRootPane.getChildren().addAll(ViewRequest.button_AddNote, ViewRequest.button_CloseRequest);
			}
			else if (r.getClosed() && ViewRequest.theUser.getAdminRole()) {
				ViewRequest.theRootPane.getChildren().add(ViewRequest.button_ReopenRequest);
			}
			else if (r.getClosed() && ViewRequest.theUser.getStaff()) {
				ViewRequest.button_CloseRequest.setText("Reopen Request");
				ViewRequest.button_CloseRequest.setOnAction((_) -> { ControllerViewRequest.performReopen(r); });
				ViewRequest.theRootPane.getChildren().add(ViewRequest.button_CloseRequest);
			}
		}
		ViewRequest.theStage.setTitle("CSE 360 Project: Staff Operations Page");
		ViewRequest.theStage.setScene(ViewRequest.theRequestScene);
		ViewRequest.theStage.show();
	}

	/**********
	 * <p> Method: addActionLabels(int requestID, String header) </p>
	 *
	 * <p> Description: This method adds stored admin action notes to the selected request display.
	 * It is validated by appendRequestActionTest and reopenRequestLinksToOriginalTest. </p>
	 *
	 * @param requestID is the database id of the request whose actions should be displayed
	 *
	 * @param header is the label shown before the action notes
	 *
	 * @return none
	 *
	 */
	private static void addActionLabels(int requestID, String header) {
		java.util.ArrayList<String> actions = ViewRequest.theDatabase.getRequestActions(requestID);
		if (actions.size() > 0) {
			Label headerLabel = new Label(header);
			ViewRequest.setupLabelUI(headerLabel, "Noto Sans", 16, 480, Pos.TOP_LEFT);
			ViewRequest.requestTable.getChildren().add(headerLabel);
			for (int i = 0; i < actions.size(); ++i) {
				Label actionLabel = new Label(actions.get(i));
				ViewRequest.setupLabelUI(actionLabel, "Noto Sans", 12, 480, Pos.TOP_LEFT);
				actionLabel.setWrapText(true);
				ViewRequest.requestTable.getChildren().add(actionLabel);
			}
		}
	}

	/**********
	 * <p> Method: refreshRequestList() </p>
	 *
	 * <p> Description: Rebuilds the scroll pane's header and data rows from the current
	 * request list without performing a full repaint. </p>
	 *
	 */
	protected static void refreshRequestList() {
		ViewRequest.requests.update();
		javafx.scene.layout.VBox tableContain = (javafx.scene.layout.VBox) ViewRequest.scrollPane.getContent();
		if (tableContain != null && tableContain.getChildren().size() > 1) {
			// Rebuild header with 4 columns
			HBox newHeader = (HBox) tableContain.getChildren().get(0);
			newHeader.getChildren().clear();
			ViewRequest.setupHBoxHeader(newHeader, "Noto Sans", 14, 250, Pos.BASELINE_LEFT,
					"Request", "Author");

			// Rebuild data rows
			javafx.scene.layout.VBox tableRows = (javafx.scene.layout.VBox) tableContain.getChildren().get(1);
			tableRows.getChildren().clear();
			for (int i = 0; i < ViewRequest.requests.getRequests().size(); ++i) {
				Request request = ViewRequest.requests.getRequests().get(i);
				HBox row = new HBox(2);
				ViewRequest.setupHBoxUI(row, "Noto Sans", 12, 250, Pos.BASELINE_LEFT, request);
				tableRows.getChildren().add(row);
			}
		}
	}

	/**********
	 * <p> Method: performClose() </p>
	 * 
	 * <p> Description: This method performs all the operations necessary to close a request,
	 * such as prompting the user for close description and performing appropriate input validation. </p>
	 * 
	 * @param rqst is the Request that is to be closed
	 */
	protected static void performClose(Request rqst) {
		ViewRequest.input_CloseDescription.setTitle("Write Close Description");
		ViewRequest.input_CloseDescription.setHeaderText("Write your close description below:");
		ViewRequest.input_CloseDescription.setContentText("Close Description:");
		
		ViewRequest.alert_OversizeCloseDescription.setTitle("Close Description Invalid");
		ViewRequest.alert_OversizeCloseDescription.setHeaderText("Your close description was over 4000 characters.");
		ViewRequest.alert_OversizeCloseDescription.setContentText("Correct and try again!");
		
		ViewRequest.alert_EmptyCloseDescription.setTitle("Empty Close Description");
		ViewRequest.alert_EmptyCloseDescription.setHeaderText("Close Description cannot be empty.");
		ViewRequest.alert_EmptyCloseDescription.setContentText("Please enter some text before submitting your close description.");
		
		Optional<String> result = ViewRequest.input_CloseDescription.showAndWait();
		
		if (!result.isPresent()) {
			return;
		}
		
		String closeDescription = result.get().trim();
		if (closeDescription.isEmpty()) {
			ViewRequest.alert_EmptyCloseDescription.showAndWait();
			return;
		}
		
		if (closeDescription.length() > 4000) {
			ViewRequest.alert_OversizeCloseDescription.showAndWait();
			return;
		}
		
		rqst.setCloseDescription(closeDescription);
		rqst.setClosed(true);
		ViewRequest.theDatabase.closeRequest(rqst);
		repaintTheWindow((Request) null);
	}

	/**********
	 * <p> Method: appendNote(Request r) </p>
	 *
	 * <p> Description: This method prompts an admin for an action note and appends it to an open
	 * request. It is validated by appendRequestActionTest. </p>
	 *
	 * @param r is the open Request receiving the admin note
	 *
	 * @return none
	 *
	 */
	protected static void appendNote(Request r) {
		Optional<String> resultNote = ViewRequest.input_RequestAction.showAndWait();
		
		if (!resultNote.isPresent()) {
			return;
		}
		
		String note = resultNote.get().trim();
		
		if (note.isEmpty()) {
			ViewRequest.alert_EmptyRequest.setHeaderText("Action note cannot be empty.");
			ViewRequest.alert_EmptyRequest.showAndWait();
			return;
		}
		else if (note.length() > 4000) {
			ViewRequest.alert_OversizeRequest.setHeaderText("Action note was over 4000 characters.");
			ViewRequest.alert_OversizeRequest.showAndWait();
			return;
		}
		
		ViewRequest.theDatabase.appendRequestAction(r, ViewRequest.theUser, note);
		repaintTheWindow(r);
	}

	/**********
	 * <p> Method: closeRequest(Request r) </p>
	 *
	 * <p> Description: This method closes an open request and refreshes the visible request list.
	 * It is validated by closeRequestTest. </p>
	 *
	 * @param r is the open Request to close
	 *
	 * @return none
	 *
	 */
	protected static void closeRequest(Request r) {
		ViewRequest.theDatabase.closeRequest(r);
		ViewRequest.showClosed = true;
		ViewRequest.requests = new RequestList(ViewRequest.theDatabase, ViewRequest.showClosed);
		ViewRequest.button_ToggleClosed.setText("Show Open");
		refreshRequestList();
		repaintTheWindow(r);
	}

	/**********
	 * <p> Method: reopenRequest(Request r) </p>
	 *
	 * <p> Description: This method creates a new open request linked to the selected closed
	 * request so prior actions remain visible. It is validated by reopenRequestLinksToOriginalTest.
	 * </p>
	 *
	 * @param r is the closed Request being reopened
	 *
	 * @return none
	 *
	 */
	protected static void reopenRequest(Request r) {
		Request reopened = new Request(r.getAuthor(), r.getTitle(), r.getDescription(), false, r.getID());
		reopened.makeRequest(ViewRequest.theDatabase);
		ViewRequest.showClosed = false;
		ViewRequest.requests = new RequestList(ViewRequest.theDatabase, ViewRequest.showClosed);
		ViewRequest.button_ToggleClosed.setText("Show Closed");
		refreshRequestList();
		repaintTheWindow(reopened);
	}

	/**********
	 * <p> Method: performReopen() </p>
	 * 
	 * <p> Description: This method performs all the operations necessary to reopen a request,
	 * such as prompting the user for new description and performing appropriate input validation. </p>
	 *
	 * @param rqst is the Request that is to be reopened
	 */
	protected static void performReopen(Request rqst) {
		ViewRequest.input_CloseDescription.setTitle("Write New Description");
		ViewRequest.input_CloseDescription.setHeaderText("Write your updated description below:");
		ViewRequest.input_CloseDescription.setContentText("Description:");
		
		ViewRequest.alert_OversizeCloseDescription.setTitle("New Description Invalid");
		ViewRequest.alert_OversizeCloseDescription.setHeaderText("Your updated description was over 4000 characters.");
		ViewRequest.alert_OversizeCloseDescription.setContentText("Correct and try again!");
		
		ViewRequest.alert_EmptyCloseDescription.setTitle("Empty Description");
		ViewRequest.alert_EmptyCloseDescription.setHeaderText("Updated Description cannot be empty.");
		ViewRequest.alert_EmptyCloseDescription.setContentText("Please enter some text before submitting your new description.");
		
		Optional<String> result = ViewRequest.input_CloseDescription.showAndWait();
		
		if (!result.isPresent()) {
			return;
		}
		
		String reopenDescription = result.get().trim();
		if (reopenDescription.isEmpty()) {
			ViewRequest.alert_EmptyCloseDescription.showAndWait();
			return;
		}
		
		if (reopenDescription.length() > 4000) {
			ViewRequest.alert_OversizeCloseDescription.showAndWait();
			return;
		}
		
		Request newRequest = new Request(ViewRequest.theUser, rqst.getTitle(), reopenDescription, false, rqst.getID());
		newRequest.makeRequest(ViewRequest.theDatabase);
		ViewRequest.showClosed = false;
		repaintTheWindow(newRequest);
	}

	/**********
	 * <p> Method: performReturn() </p>
	 * 
	 * <p> Description: This method returns the user to the appropriate home page based on their
	 * role (Admin or Staff). </p>
	 * 
	 */
	protected static void performReturn() {
		if (ViewRequest.theUser.getAdminRole()) {
			guiAdminHome.ViewAdminHome.displayAdminHome(ViewRequest.theStage,
					ViewRequest.theUser);
		}
		else {
			guiStaff.ViewStaffHome.displayStaffHome(ViewRequest.theStage,
					ViewRequest.theUser);
		}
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
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewRequest.theStage);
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