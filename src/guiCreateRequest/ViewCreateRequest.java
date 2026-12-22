package guiCreateRequest;
 
import database.Database;
import entityClasses.Request;
import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
/*******
 * <p> Title: ViewCreateRequest Class. </p>
 * 
 * <p> Description: The Java/FX-based page for creating new requests. </p>
 * 
 * @author Joshua Whipple, Nayana Nona Dinamoni
 * 
 * @version 1.00        2026-04-12 Initial version
 */

public class ViewCreateRequest {
	/*-*******************************************************************************************

	Attributes
	
	*/
	
	// These are the application values required by the user interface
	
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	
	// These are the widget attributes for the GUI. There are 3 areas for this GUI.
	
	// GUI Area 1: It informs the user about the purpose of this page, whose account is being used,
	// and a button to allow this user to update the account settings.
	protected static Label label_PageTitle = new Label();
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");
	
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);
	
	// GUI Area 2: It holds the text boxes for writing the request title and description.
	protected static TextField text_RequestTitle = new TextField();
	protected static TextArea text_RequestDescription = new TextArea();
	protected static Button button_Request = new Button("Request");
	
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator2 = new Line(20, 525, width - 20, 525);
		
	// GUI Area 3: This is last of the GUI areas.  It is used for quitting the application, logging
	// out, and on other pages a return is provided so the user can return to a previous page when
	// the actions on that page are complete.  Be advised that in most cases in this code, the 
	// return is to a fixed page as opposed to the actual page that invoked the pages.
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	protected static Alert alert_requestPosted = new Alert(AlertType.INFORMATION);
	protected static Alert alert_requestFailed = new Alert(AlertType.INFORMATION);
	
	// This is the end of the GUI objects for the page.
	
	// These attributes are used to configure the page and populate it with this user's information
	private static ViewCreateRequest theView;	// Used to determine if instantiation of the class
										// is needed
	// Reference for the in-memory database so this package has access
	protected static Database theDatabase = applicationMain.FoundationsMain.database;		
	
	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets 
	protected static User theUser;				// The current user of the application
		
	public static Scene theCreateRequestScene = null;	// The Scene each invocation populates
	protected static String theSelectedRequest = "";	// The request being viewed
	
	/*-*******************************************************************************************

	Constructors
	
	*/

	/**********
	 * <p> Method: displayCreateRequest(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the CreateRequest page to be displayed.
	 * 
	 * It first sets up very shared attributes so we don't have to pass parameters.
	 * 
	 * It then checks to see if the page has been setup.  If not, it instantiates the class, 
	 * initializes all the static aspects of the GUI widgets (e.g., location on the page, font,
	 * size, and any methods to be performed).
	 * 
	 * After the instantiation, the code then populates the elements that change based on the user
	 * and the system's current state.  It then sets the Scene onto the stage, and makes it visible
	 * to the user. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User who will be creating a Request
	 *
	 */
	public static void displayCreateRequest(Stage ps, User user) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewCreateRequest();
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		label_PageTitle.setText("Create Request");
		
		alert_requestPosted.setHeaderText("Your request has been posted.");
		
		text_RequestTitle.setText("");
		text_RequestDescription.setText("");
		
		button_Request.setText("Request");
		button_Request.setOnAction((_) -> {
			String error = new Request(user, text_RequestTitle.getText(), text_RequestDescription.getText(), false, -1).makeRequest(theDatabase);
			
			if (error.compareTo("") == 0) {
				alert_requestPosted.showAndWait();
				guiStaff.ViewStaffHome.displayStaffHome(theStage, theUser);
			} 
			else {
				alert_requestFailed.setHeaderText(error);
				alert_requestFailed.showAndWait();
			}
		});

		button_Return.setOnAction((_) -> {
			ControllerCreateRequest.performReturn();
		});
		
		theRootPane.getChildren().clear();
		theRootPane.getChildren().addAll(
			label_PageTitle, label_UserDetails, button_UpdateThisUser,
			line_Separator1,
			text_RequestTitle, text_RequestDescription,
			button_Request,
			line_Separator2, button_Return, button_Logout, button_Quit
		);
		
		theStage.setTitle("CSE 360 Project: Staff Operations Page");
		theStage.setScene(theCreateRequestScene);
		theStage.show();
	}
	
	/**********
	 * <p> Method: displayCreateRequest(Stage ps, User user, Request pst) </p>
	 * 
	 * <p> Description: This overloaded method is the entry point from outside this package to cause
	 * the CreateRequest page to be displayed in update mode for an existing request.
	 * 
	 * It first sets up very shared attributes so we don't have to pass parameters.
	 * 
	 * It then checks to see if the page has been setup.  If not, it instantiates the class, 
	 * initializes all the static aspects of the GUI widgets (e.g., location on the page, font,
	 * size, and any methods to be performed).
	 * 
	 * After the instantiation, the code then populates the elements that change based on the user
	 * and the system's current state, pre-filling the fields with the existing request's data.  It
	 * then sets the Scene onto the stage, and makes it visible to the user. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User whose Request will be updated
	 * 
	 * @param pst specifies the Request to be updated
	 *
	 */
	public static void displayCreateRequest(Stage ps, User user, Request rst) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewCreateRequest();
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		label_PageTitle.setText("Update Request");
		
		alert_requestPosted.setHeaderText("Your request has been updated.");
		
		text_RequestTitle.setText(rst.getTitle());
		text_RequestDescription.setText(rst.getDescription());
		
		button_Request.setText("Update");
		button_Request.setOnAction((_) -> {
			String error = ControllerCreateRequest.updateRequest(
				theUser,
				text_RequestTitle.getText(),
				text_RequestDescription.getText(),
				rst
			);
			
			if (error.compareTo("") == 0) {
				alert_requestPosted.showAndWait();
				guiViewRequest.ViewRequest.displayRequest(theStage, theUser);
			} 
			else {
				alert_requestFailed.setHeaderText(error);
				alert_requestFailed.showAndWait();
			}
		});
		
		button_Return.setOnAction((_) -> {
			guiViewRequest.ViewRequest.displayRequest(theStage, theUser);
		});
		
		theRootPane.getChildren().clear();
		theRootPane.getChildren().addAll(
			    label_PageTitle, label_UserDetails, button_UpdateThisUser,
			    line_Separator1,
			    text_RequestTitle, text_RequestDescription,
			    button_Request,
			    line_Separator2, button_Return, button_Logout, button_Quit
		);
		
		theStage.setTitle("CSE 360 Project: Staff Operations Page");
		theStage.setScene(theCreateRequestScene);
		theStage.show();
	}
	
	/**********
	 * <p> Method: ViewCreateRequest() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object.
	 * 
	 * This is a singleton, so this is performed just once.  Subsequent uses fill in the changeable
	 * fields using the displayCreateRequest method.</p>
	 * 
	 */
	public ViewCreateRequest() {
		
		// This page is used by all roles, so we do not specify the role being used		
			
		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theCreateRequestScene = new Scene(theRootPane, width, height);
		
		// Populate the window with the title and other common widgets and set their static state
		
		// GUI Area 1
		label_PageTitle.setText("Create Request");
		setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);

		setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> {
			guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser);
		});
		
		// GUI Area 2
		setupTextUI(text_RequestTitle, "Noto Sans", 20, 250, Pos.BASELINE_LEFT, 20, 105, true);

		setupTextAreaUI(text_RequestDescription, "Noto Sans", 14, 350, 20, 170, true);

		text_RequestDescription.setMinHeight(275);
		text_RequestDescription.setWrapText(true);
		
		setupButtonUI(button_Request, "Montserrat", 18, 210, Pos.CENTER, 280, 465);

		alert_requestPosted.setTitle("Request Received");
		alert_requestPosted.setHeaderText("Your request has been posted.");
		alert_requestPosted.setContentText("See it and its replies via \"View Requests\".");
		
		alert_requestFailed.setTitle("Request Failed");
		alert_requestFailed.setContentText("Correct and try again!");
		
		// GUI Area 3		
		setupButtonUI(button_Return, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {
			ControllerCreateRequest.performReturn();
		});

		setupButtonUI(button_Logout, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {
			ControllerCreateRequest.performLogout();
		});
	   
		setupButtonUI(button_Quit, "Montserrat", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {
			ControllerCreateRequest.performQuit();
		});
	}
	
	/*-*******************************************************************************************

	Helper methods used to minimizes the number of lines of code needed above
	
	*/

	/**********
	 * Private local method to initialize the standard fields for a label
	 * 
	 * @param l		The Label object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p,
	        double x, double y) {
	    l.setFont(Font.font(ff, f));
	    l.setMinWidth(w);
	    l.setAlignment(p);
	    l.setLayoutX(x);
	    l.setLayoutY(y);
	}
	
	/**********
	 * Private local method to initialize the standard fields for a button
	 * 
	 * @param b		The Button object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	protected static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x,
			double y) {
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}
	
	/**********
	 * Private local method to initialize the standard fields for a text field
	 * 
	 * @param t		The TextField object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the TextField
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 * @param e		Specifies if the TextField is editable
	 */
	private void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x, double y, boolean e) {
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);		
		t.setEditable(e);
	}
	
	/**********
	 * Private local method to initialize the standard fields for a text area
	 * 
	 * @param t		The TextArea object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the TextArea
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 * @param e		Specifies if the TextArea is editable
	 */
	private void setupTextAreaUI(TextArea t, String ff, double f, double w, double x, double y, boolean e) {
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setLayoutX(x);
		t.setLayoutY(y);		
		t.setEditable(e);
	}
}