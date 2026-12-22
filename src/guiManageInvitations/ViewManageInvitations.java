package guiManageInvitations;

import java.util.List;
import database.Database;
import entityClasses.User;
import guiUserUpdate.ViewUserUpdate;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;


/*******
* <p> Title: ViewManageInvitations Class. </p>
* 
* <p> Description: Displays all outstanding invitation codes. The admin can view invitation codes, email addresses,
* roles, and expiration times. A "Return" button brings the admin back to the Admin Home Page. </p>
* 
* @author Annie Payne
* 
* @version 1.00		2026-02-07 Initial version
*/

public class ViewManageInvitations {
	
	/*-*******************************************************************************************

	Attributes
	
	*/
	
	// These are the application values required by the user interface
	
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
	
	private static Database theDatabase = applicationMain.FoundationsMain.database;
	private static ViewManageInvitations theView; // Used to determine if instantiation is required
	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;          // The Pane that holds all the GUI widgets
	protected static User theUser;				// The current user of the application
	
	public static Scene theManageInvitationsScene = null;	// The Scene each invocation populates
	
	
	
	// GUI elements
	
	private static Label titleLabel = new Label("Manage Invitations");
	private static Label userDetailsLabel = new Label();
	private static Button updateUserButton = new Button("Account Update");

	// This is a separator and it is used to partition the GUI for various tasks
	private static Line line_Separator1 = new Line(20, 95, width-20, 95);
	
	private static HBox headerRow;
	private static HBox row;
	private static VBox tableRows;
	private static VBox tableContain;
	private static ScrollPane scrollPane;
	private static Label noData = new Label("No invitations");
	private static Label countLabel = new Label();
	private static Button returnButton = new Button("Return");
	private static Button logoutButton = new Button("Logout");
	private static Button quitButton = new Button("Quit");
	private static Line line_Separator2 = new Line(20, 525, width-20,525);
	
	/*-*******************************************************************************************

	Constructors
	
	*/
	
	/**********
	 * <p> Title: displayManageInvitations() Method. </p>
	 * 
	 * <p> Description: Sets up and displays the Manage Invitations page showing all
	 * outstanding invitations in a table layout. </p>
	 * 
	 * @param ps  the primary stage passed from the Admin Home Page
	 * @param us   the currently logged-in user
	 */
	public static void displayManageInvitations(Stage ps, User us) {
		
		theStage = ps;
		theUser = us;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewManageInvitations();

		// Populate the dynamic aspects of the GUI with the data from the user and the current
		// state of the system.
		userDetailsLabel.setText("User: " + theUser.getUserName());
		countLabel.setText("Total invitations: " + theDatabase.getNumberOfInvitations());
		List<String[]> invitations = theDatabase.getAllInvitations();		
		if ((invitations == null || invitations.isEmpty()) && tableRows.getChildren().indexOf(noData) == -1) {
			noData.setFont(Font.font("Noto Sans", 14));
			tableRows.getChildren().add(noData);
		} else {
			tableRows.getChildren().clear();
			for (String[] inv : invitations) {
				row = createRow(inv[0], inv[1], inv[2], inv[3], false);
				tableRows.getChildren().add(row);
			}
		}
		
		// scene setup
		theStage.setScene(theManageInvitationsScene);
		theStage.setTitle("CSE 360 Project: Admin Operations Page");
		theStage.show();
	}
	
	private ViewManageInvitations() { 
		
		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theManageInvitationsScene = new Scene(theRootPane, width, height);
		
		// page title
		setupLabelUI(titleLabel, "Noto Sans", 24, width, Pos.CENTER, 0, 5);
		titleLabel.setFont(Font.font("Noto Sans", FontWeight.BOLD, 24));
		
		setupLabelUI(userDetailsLabel, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(updateUserButton, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		updateUserButton.setOnAction((_) -> 
			{ViewUserUpdate.displayUserUpdate(theStage, theUser);});
		
		// table header row
		headerRow = createRow("Code", "Email Address", "Role", "Expiration Time", true);
				
		// build invitation rows
		tableRows = new VBox(2);
		tableRows.setAlignment(Pos.CENTER);
				
		tableContain = new VBox(5, headerRow, tableRows);
		tableContain.setAlignment(Pos.CENTER);
		
		scrollPane = new ScrollPane(tableContain);
		scrollPane.setLayoutX(20);
		scrollPane.setLayoutY(135);
		scrollPane.setFitToWidth(true);
		scrollPane.setPrefHeight(380);
		scrollPane.setMinWidth(width - 40);
		
		// number of invitations label
		setupLabelUI(countLabel, "Noto Sans", 16, width, Pos.CENTER, 0, 105);
				
		// return button
		setupButtonUI(returnButton, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
		returnButton.setOnAction((_) -> {ControllerManageInvitations.performReturn(); });

		setupButtonUI(logoutButton, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
		logoutButton.setOnAction((_) -> {ControllerManageInvitations.performLogout(); });
		  
		setupButtonUI(quitButton, "Montserrat", 18, 210, Pos.CENTER, 570, 540);
		quitButton.setOnAction((_) -> {ControllerManageInvitations.performQuit(); });
		
		/*// layout
		layout = new VBox(15, titleLabel, countLabel, scrollPane);
		layout.setAlignment(Pos.CENTER);
		layout.setStyle("-fx-padding: 20;");
		*/
		theRootPane.getChildren().addAll(
			titleLabel,
			userDetailsLabel,
			updateUserButton,
			line_Separator1,
			countLabel,
			scrollPane,
			line_Separator2,
			returnButton,
			logoutButton,
			quitButton
			);
		
	}
	
	private static HBox createRow(String col1, String col2, String col3, String col4, boolean isHeader) {
		Label lbl1 = new Label(col1);
		Label lbl2 = new Label(col2);
		Label lbl3 = new Label(col3);
		Label lbl4 = new Label(col4);
		
		lbl1.setMinWidth(100);
		lbl2.setMinWidth(200);
		lbl3.setMinWidth(80);
		lbl4.setMinWidth(180);
		
		if (isHeader) {
			Font headerFont = Font.font("Noto Sans", FontWeight.BOLD, 14);
			lbl1.setFont(headerFont);
			lbl2.setFont(headerFont);
			lbl3.setFont(headerFont);
			lbl4.setFont(headerFont);
		} else {
			Font dataFont = Font.font("Noto Sans", 13);
			lbl1.setFont(dataFont);
			lbl2.setFont(dataFont);
			lbl3.setFont(dataFont);
			lbl4.setFont(dataFont);
		}
		
		HBox row = new HBox(15, lbl1, lbl2, lbl3, lbl4);
		row.setAlignment(Pos.CENTER_LEFT);
		row.setStyle("-fx-padding: 5 10 5 10;");
		
		return row;
	}
	
	/*-********************************************************************************************

	Helper methods to reduce code length

	 */
	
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
			double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}
	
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
	private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);		
	}
}


	
	
	
	
	
	
	
	
	
	
	
	