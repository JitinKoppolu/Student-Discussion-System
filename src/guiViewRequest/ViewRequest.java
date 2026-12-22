package guiViewRequest;

import java.util.Optional;

import database.Database;
import entityClasses.Request;
import entityClasses.RequestList;
import entityClasses.User;
import guiViewPost.ViewPost;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewRequest Class. </p>
 * 
 * <p> Description: The Java/FX-based page for viewing, creating, and managing requests. </p>
 * 
 * @author Joshua Whipple
 * 
 * @version 1.00		2026-02-17 Initial version
 *  
 */

public class ViewRequest {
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
	protected static Line line_Separator1 = new Line(20, 95, width-20, 95);
	
	
	// GUI Area 2a: It has a scroll list of all requests, summarized by titles, 
	// and has a button to select each request to inspect it further.
	private static HBox headerRow;
	protected static HBox row;
	protected static VBox tableRows;
	private static VBox tableContain;
	protected static ScrollPane scrollPane;
	
	// GUI Area 2b: It dynamically presents the selected request, including its title, author, and description.
	protected static VBox requestTable = new VBox(5);
	protected static ScrollPane requestPane;
	protected static Label label_RequestTitle = new Label();
	protected static Label label_RequestAuthor = new Label();
	protected static Label label_RequestStatus = new Label();
	protected static Label label_ParentRequest = new Label();
	protected static Label label_RequestDescription = new Label();

	// Always-visible action-area buttons (placed above the scroll list, y=105)
	// button_MakeRequest  x=480 y=105  w=145  — staff only, shown via setVisible
	// button_ToggleClosed x=630 y=105  w=150  — always shown
	protected static Button button_MakeRequest  = new Button("Create Request");
	protected static Button button_ToggleClosed = new Button("Show Closed");

	// Conditional request-detail buttons (placed below requestPane, y=475)
	// Only ONE group is ever added to the pane at a time:
	//   open + author  → button_UpdateRequest (x=480) + button_CloseRequest (x=640)
	//   open + admin   → button_AddNote       (x=480) + button_CloseRequest (x=640)
	//   closed + admin → button_ReopenRequest (x=480)  [alone]
	//   closed + staff → button_CloseRequest  (x=640)  [alone]
	// No combination ever puts two buttons at the same (x,y).
	protected static Button button_UpdateRequest  = new Button("Update Request");
	protected static Button button_AddNote        = new Button("Add Note");
	protected static Button button_CloseRequest   = new Button("Close Request");
	protected static Button button_ReopenRequest  = new Button("Reopen Request");

	// Dialogs and alerts used by performClose / performReopen (HEAD)
	protected static TextInputDialog input_CloseDescription      = new TextInputDialog();
	protected static Alert alert_OversizeCloseDescription        = new Alert(AlertType.INFORMATION);
	protected static Alert alert_EmptyCloseDescription           = new Alert(AlertType.WARNING);

	// Dialogs and alerts used by appendNote / makeRequest flows (angelina)
	protected static TextInputDialog input_RequestTitle          = new TextInputDialog();
	protected static TextInputDialog input_RequestDescription    = new TextInputDialog();
	protected static TextInputDialog input_RequestAction         = new TextInputDialog();
	protected static Alert alert_OversizeRequest                 = new Alert(AlertType.INFORMATION);
	protected static Alert alert_EmptyRequest                    = new Alert(AlertType.WARNING);

	// Track the current filter state (false = show open, true = show closed)
	protected static boolean showClosed = false;
	
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator2 = new Line(20, 525, width-20, 525);
	
	// GUI Area 3: Bottom navigation buttons
	// button_Return  x=20  y=540  w=210
	// button_Logout  x=300 y=540  w=210
	// button_Quit    x=570 y=540  w=210
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit   = new Button("Quit");

	// This is the end of the GUI objects for the page.
	
	// These attributes are used to configure the page and populate it with this user's information
	private static ViewRequest theView;	// Used to determine if instantiation of the class
										// is needed
	// Reference for the in-memory database so this package has access
	protected static Database theDatabase = applicationMain.FoundationsMain.database;		

	protected static RequestList requests;
	
	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets 
	protected static User theUser;				// The current user of the application
		
	public static Scene theRequestScene = null;	// The Scene each invocation populates
	protected static String theSelectedRequest = "";	// The post being viewed
	
	/*-*******************************************************************************************

	Constructors
	
	*/

	/**********
	 * <p> Method: displayRequest(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the RequestHome page to be displayed.
	 * 
	 * It first sets up very shared attributes so we don't have to pass parameters.
	 * 
	 * It then checks to see if the page has been setup.  If not, it instantiates the class, 
	 * initializes all the static aspects of the GUI widgets (e.g., location on the page, font,
	 * size, and any methods to be performed).
	 * 
	 * After the instantiation, the code then populates the elements that change based on the user
	 * and the system's current state.  It then sets the Scene onto the stage, and makes it visible
	 * to the user.</p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User whose roles will be updated
	 *
	 */
	public static void displayRequest(Stage ps, User user) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewRequest();
		
		// Reset the filter state when entering the page
		showClosed = false;
		button_ToggleClosed.setText("Show Closed");

		// Load the initial open-request list
		requests = new RequestList(theDatabase, showClosed);

		// Show Create Request button only to staff members
		button_MakeRequest.setVisible(theUser.getStaff());
		button_MakeRequest.setOnAction((_) -> {
			if (theUser.getStaff()) {
				guiCreateRequest.ViewCreateRequest.displayCreateRequest(theStage, theUser);
			}
		});
		
		// Populate the dynamic aspects of the GUI with the data from the user and the current
		// state of the system.  This page is different from the others.  Since there are two 
		// modes (1: user has not been selected, and 2: user has been selected) there are two
		// lists of widgets to be displayed.  For this reason, we have implemented the following 
		// two controller methods to deal with this dynamic aspect.
		ControllerViewRequest.repaintTheWindow((Request) null);
	}
	
	/**********
	 * <p> Method: ViewRequest() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object. 
	 * 
	 * This is a singleton, so this is performed just one.  Subsequent uses fill in the changeable
	 * fields using the displayAddRempoveRoles method.</p>
	 * 
	 */
	public ViewRequest() {
		
		// This page is used by all roles, so we do not specify the role being used		
			
		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theRequestScene = new Scene(theRootPane, width, height);
		
		// Populate the window with the title and other common widgets and set their static state
		
		// GUI Area 1  (y = 0 – 95)
		label_PageTitle.setText("Requests");
		setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		// button_UpdateThisUser: x=610, y=45, w=170
		setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> 
			{guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser); });
		
		// separator1 at y=95
		
		// -----------------------------------------------------------------------
		// Strip between separator1 (y=95) and scrollPane (y=155): y=105 – 145
		// Two always-visible control buttons sit here on the right side.
		//   button_MakeRequest  : x=480, w=145  → occupies x 480–625
		//   button_ToggleClosed : x=630, w=150  → occupies x 630–780
		// No overlap between them or with anything else in this strip.
		// -----------------------------------------------------------------------
		setupButtonUI(button_MakeRequest, "Montserrat", 16, 145, Pos.CENTER, 480, 105);
		// action is set in displayRequest() because it depends on theUser

		setupButtonUI(button_ToggleClosed, "Montserrat", 16, 150, Pos.CENTER, 630, 105);
		button_ToggleClosed.setOnAction((_) -> {
			showClosed = !showClosed;
			button_ToggleClosed.setText(showClosed ? "Show Open" : "Show Closed");
			requests = new RequestList(theDatabase, showClosed);
			ControllerViewRequest.refreshRequestList();
			ControllerViewRequest.repaintTheWindow((Request) null);
		});

		// GUI Area 2a  (y = 155 – 515)
		headerRow = new HBox(2);
		setupHBoxHeader(headerRow, "Noto Sans", 14, 430, Pos.BASELINE_LEFT, "Request", "Author");

		tableRows = new VBox(2);
		tableRows.setAlignment(Pos.CENTER);
				
		tableContain = new VBox(5, headerRow, tableRows);
		tableContain.setAlignment(Pos.CENTER);
		
		// scrollPane: x=20, y=155, w≥450, h=360  → right edge ≈ 470, bottom = 515
		scrollPane = new ScrollPane(tableContain);
		scrollPane.setLayoutX(20);
		scrollPane.setLayoutY(155);
		scrollPane.setPrefHeight(360);
		scrollPane.setMinWidth(450);
		
		// GUI Area 2b
		setupLabelUI(label_RequestTitle,       "Noto Sans", 20, 480, Pos.TOP_LEFT);
		setupLabelUI(label_RequestAuthor,      "Noto Sans", 18, 480, Pos.TOP_LEFT);
		setupLabelUI(label_RequestStatus,      "Noto Sans", 14, 480, Pos.TOP_LEFT);
		setupLabelUI(label_ParentRequest,      "Noto Sans", 14, 480, Pos.TOP_LEFT);
		setupLabelUI(label_RequestDescription, "Noto Sans", 14, 480, Pos.TOP_LEFT);
		label_ParentRequest.setWrapText(true);
		label_RequestDescription.setWrapText(true);
		
		requestTable.setAlignment(Pos.TOP_LEFT);
		requestTable.getChildren().addAll(label_RequestTitle, label_RequestAuthor,
				label_RequestDescription);
		requestTable.setPrefWidth(500);
		requestTable.setPadding(new Insets(0, 8, 0, 8));
		
		// requestPane: x=480, y=155, w≈320, h=310  → bottom = 465
		requestPane = new ScrollPane(requestTable);
		requestPane.setPrefWidth(width - 500);
		requestPane.setLayoutX(480);
		requestPane.setLayoutY(155);
		requestPane.setPrefHeight(310);
		requestPane.setHbarPolicy(ScrollBarPolicy.NEVER);
		requestPane.setFitToWidth(true);

		// -----------------------------------------------------------------------
		// Conditional request-detail buttons (y = 475, below requestPane bottom at 465).
		// Only one group is ever added to the pane at a time (see controller logic):
		//
		//  Group A  open + author :  button_UpdateRequest (x=480) + button_CloseRequest (x=640)
		//  Group B  open + admin  :  button_AddNote       (x=480) + button_CloseRequest (x=640)
		//  Group C  closed + admin:  button_ReopenRequest (x=480)   [alone]
		//  Group D  closed + staff:  button_CloseRequest  (x=640)   [alone]
		//
		// Groups A & B share the same x-coordinates for their respective buttons.
		// Group D puts CloseRequest alone at x=640 (visible, not overlapping anything at y=475).
		// -----------------------------------------------------------------------
		setupButtonUI(button_UpdateRequest, "Montserrat", 16, 150, Pos.CENTER, 480, 475);
		setupButtonUI(button_AddNote,       "Montserrat", 16, 150, Pos.CENTER, 480, 475);
		setupButtonUI(button_ReopenRequest, "Montserrat", 16, 160, Pos.CENTER, 480, 475);
		setupButtonUI(button_CloseRequest,  "Montserrat", 16, 150, Pos.CENTER, 640, 475);

		// Dialog and alert setup for performClose / performReopen (HEAD flow)
		input_CloseDescription.setTitle("Write Close Description");
		input_CloseDescription.setHeaderText("Write your close description below:");
		input_CloseDescription.setContentText("Close Description:");

		alert_OversizeCloseDescription.setTitle("Close Description Invalid");
		alert_OversizeCloseDescription.setHeaderText("Your close description was over 4000 characters.");
		alert_OversizeCloseDescription.setContentText("Correct and try again!");

		alert_EmptyCloseDescription.setTitle("Empty Close Description");
		alert_EmptyCloseDescription.setHeaderText("Close Description cannot be empty.");
		alert_EmptyCloseDescription.setContentText("Please enter some text before submitting.");

		// Dialog and alert setup for appendNote / makeRequest flows (angelina flow)
		input_RequestTitle.setTitle("Write Request Title");
		input_RequestTitle.setHeaderText("Write your request title below:");
		input_RequestTitle.setContentText("Request Title:");

		input_RequestDescription.setTitle("Write Request");
		input_RequestDescription.setHeaderText("Write your request below:");
		input_RequestDescription.setContentText("Request:");

		input_RequestAction.setTitle("Document Action");
		input_RequestAction.setHeaderText("Write an action note below:");
		input_RequestAction.setContentText("Action Note:");

		alert_OversizeRequest.setTitle("Request Failed");
		alert_OversizeRequest.setHeaderText("Your request was over 4000 characters.");
		alert_OversizeRequest.setContentText("Correct and try again!");

		alert_EmptyRequest.setTitle("Empty Request");
		alert_EmptyRequest.setHeaderText("Request cannot be empty.");
		alert_EmptyRequest.setContentText("Please enter some text before submitting your request.");

		// separator2 at y=525
		
		// GUI Area 3  (y = 540)
		// button_Return  x=20,  w=210  → occupies x  20–230
		// button_Logout  x=300, w=210  → occupies x 300–510
		// button_Quit    x=570, w=210  → occupies x 570–780
		setupButtonUI(button_Return, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {ControllerViewRequest.performReturn(); });

		setupButtonUI(button_Logout, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {ControllerViewRequest.performLogout(); });
	   
		setupButtonUI(button_Quit, "Montserrat", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {ControllerViewRequest.performQuit(); });
		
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
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x,
			double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);		
	}
	
	protected static void setupLabelUI(Label l, String ff, double f, double w, Pos p){
		l.setFont(Font.font(ff, f));
		l.setPrefWidth(w);
		l.setAlignment(p);		
	}
	
	/**********
	 * Protected local method to initialize the standard fields for a button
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
			double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}
	protected static void setupButtonUI(Button b, String ff, double f, double w, Pos p){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
	}
	
	/**********
	 * Protected local method to initialize the standard fields for an HBox header row
	 * with 2 columns: Request, Author
	 * 
	 * @param h		The HBox object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The total width of the HBox
	 * @param p		The alignment (e.g. left, centered, or right)
     * @param c1    The text of column 1 (Request)
     * @param c2    The text of column 2 (Author)
	 */
	protected static void setupHBoxHeader(HBox h, String ff, double f, double w, Pos p, 
			String c1, String c2){
		Label lbl1 = new Label();
		Label lbl2 = new Label();
		lbl1.setText(" " + c1);
		lbl2.setText(c2 + " ");
		lbl1.setMinWidth(215);
		lbl2.setMinWidth(215);
		lbl1.setFont(Font.font(ff, f));
		lbl2.setFont(Font.font(ff, f));
		lbl2.setAlignment(Pos.BASELINE_RIGHT);
		h.getChildren().addAll(lbl1, lbl2);
		h.setAlignment(p);
	}
	
	/**********
	 * Protected local method to initialize the standard fields for an HBox row
	 * 
	 * @param h		The HBox object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the HBox
	 * @param p		The alignment (e.g. left, centered, or right)
     * @param rqst  The request to link to
     * 
	 */
	protected static void setupHBoxUI(HBox h, String ff, double f, double w, Pos p, Request rqst){
		Button btn1 = new Button(rqst.getTitle());
		Label lbl2 = new Label(rqst.getAuthor().getUserName());
		btn1.setMinWidth(120);
		lbl2.setMinWidth(215);
		btn1.setMaxWidth(120);
		btn1.setWrapText(true);
		btn1.setFont(Font.font(ff, f));
		lbl2.setFont(Font.font(ff, f));
		lbl2.setAlignment(Pos.BASELINE_RIGHT);
		
		btn1.setOnAction((_) -> {
			ControllerViewRequest.repaintTheWindow(rqst);
			// HEAD: author can update or close their own open request
			button_UpdateRequest.setOnAction((_) -> {
				guiCreateRequest.ViewCreateRequest.displayCreateRequest(theStage, theUser, rqst);
			});
			button_CloseRequest.setOnAction((_) -> {
				if (rqst.getClosed()) {
					ControllerViewRequest.performReopen(rqst);
				} else {
					ControllerViewRequest.performClose(rqst);
				}
			});
			
			button_AddNote.setOnAction((_) -> {ControllerViewRequest.appendNote(rqst);});
			button_ReopenRequest.setOnAction((_) -> {ControllerViewRequest.reopenRequest(rqst);});
		});
		h.getChildren().addAll(btn1, lbl2);
		h.setAlignment(p);
	}
	
	
}