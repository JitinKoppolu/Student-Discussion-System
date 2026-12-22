package guiUpdatePost;

import database.Database;
import entityClasses.Post;
import entityClasses.PostList;
import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.geometry.Insets;

/*******
 * <p> Title: ViewPost Class. </p>
 * 
 * <p> Description: The Java/FX-based page for viewing and creating new posts. </p>
 * 
 * @author Joshua Whipple
 * 
 * @version 1.00		2026-02-17 Initial version
 *  
 */

public class ViewUpdatePost {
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
	
	
	// GUI Area 2a: It has a scroll list of all posts (that abide by search terms), summarized by titles, 
	// and has a button to select each post to inspect it further.
	private static HBox headerRow;
	private static HBox row;
	private static VBox tableRows;
	private static VBox tableContain;
	protected static ScrollPane scrollPane;
	
	// GUI Area 2b: It dynamically presents the selected post, including its title, author, and description.
	protected static VBox postTable = new VBox(5);
	protected static ScrollPane postPane;
	protected static Label label_PostTitle = new Label();
	protected static Label label_PostAuthor = new Label();
	protected static Label label_PostDescription = new Label();
	protected static Button button_Delete = new Button("Delete");
	protected static Button button_Update = new Button("Update");
	
	// Confirmation Alert before deleting post
	protected static Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
	protected static ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.OK_DONE);
	protected static ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
	
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator2 = new Line(20, 525, width-20,525);
	
	// GUI Area 3: This is last of the GUI areas.  It is used for quitting the application, logging
	// out, and on other pages a return is provided so the user can return to a previous page when
	// the actions on that page are complete.  Be advised that in most cases in this code, the 
	// return is to a fixed page as opposed to the actual page that invoked the pages.
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	// This is the end of the GUI objects for the page.
	
	// These attributes are used to configure the page and populate it with this user's information
	private static ViewUpdatePost theView;	// Used to determine if instantiation of the class
										// is needed
	// Reference for the in-memory database so this package has access
	protected static Database theDatabase = applicationMain.FoundationsMain.database;		

	protected static PostList posts;
	
	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets 
	protected static User theUser;				// The current user of the application
		
	public static Scene thePostScene = null;	// The Scene each invocation populates
	protected static String theSelectedPost = "";	// The post being viewed
	
	/*-*******************************************************************************************

	Constructors
	
	*/

	/**********
	 * <p> Method: displayPost(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the DeletePost page to be displayed.
	 * 
	 * It first sets up very shared attributes so we don't have to pass parameters.
	 * 
	 * It then checks to see if the page has been setup.  If not, it instantiates the class, 
	 * initializes all the static aspects of the GUI widgets (e.g., location on the page, font,
	 * size, and any methods to be performed).
	 * 
	 * After the instantiation, the code then populates the elements that change based on the user
	 * and the system's current state.  It then sets the Scene onto the stage, and makes it visible
	 * to the user.
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User whose roles will be updated
	 *
	 */
	public static void displayUpdatePost(Stage ps, User user) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewUpdatePost();
		
		posts = new PostList(theUser);
		
		tableRows.getChildren().clear();
		for (int i = 0; i < posts.getPosts().size(); ++i) {
			Post post = posts.getPosts().get(i);
			row = new HBox(2);
			setupHBoxUI(row, "Noto Sans", 14, 250, Pos.BASELINE_LEFT, post);
			tableRows.getChildren().add(row);
		}
		
		// Populate the dynamic aspects of the GUI with the data from the user and the current
		// state of the system.  This page is different from the others.  Since there are two 
		// modes (1: user has not been selected, and 2: user has been selected) there are two
		// lists of widgets to be displayed.  For this reason, we have implemented the following 
		// two controller methods to deal with this dynamic aspect.
		ControllerUpdatePost.repaintTheWindow((Post) null);
	}
	
	/**********
	 * <p> Method: ViewUpdatePost() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object.
	 * 
	 * This is a singleton, so this is performed just one.  Subsequent uses fill in the changeable
	 * fields using the displayUpdatePost method.</p>
	 * 
	 */
	public ViewUpdatePost() {
		
		// This page is used by all roles, so we do not specify the role being used		
			
		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		thePostScene = new Scene(theRootPane, width, height);
		
		// Populate the window with the title and other common widgets and set their static state
		
		// GUI Area 1
		label_PageTitle.setText("Posts");
		setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> 
			{guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser); });
		
		// GUI Area 2a
		headerRow = new HBox(2);
		setupHBoxHeader(headerRow, "Noto Sans", 14, 250, Pos.BASELINE_LEFT, "Post", "Author");

		tableRows = new VBox(2);
		tableRows.setAlignment(Pos.CENTER);
				
		tableContain = new VBox(5, headerRow, tableRows);
		tableContain.setAlignment(Pos.CENTER);
		
		scrollPane = new ScrollPane(tableContain);
		scrollPane.setLayoutX(20);
		scrollPane.setLayoutY(105);
		scrollPane.setPrefHeight(410);
		scrollPane.setMinWidth(250);
		
		// GUI Area 2b
		setupLabelUI(label_PostTitle, "Noto Sans", 20, 495, Pos.TOP_LEFT);
		setupLabelUI(label_PostAuthor, "Noto Sans", 18, 495, Pos.TOP_LEFT);
		setupLabelUI(label_PostDescription, "Noto Sans", 14, 495, Pos.TOP_LEFT);
		label_PostDescription.setWrapText(true);
		
		postTable.setAlignment(Pos.TOP_LEFT);
		postTable.getChildren().addAll(label_PostTitle, label_PostAuthor, label_PostDescription);
		postTable.setPrefWidth(500);
		postTable.setPadding(new Insets(0, 0, 0, 5));
		
		postPane = new ScrollPane(postTable);
		postPane.setMaxWidth(500);
		postPane.setLayoutX(280);
		postPane.setLayoutY(105);
		postPane.setPrefHeight(360);
		setupButtonUI(button_Delete, "Montserrat", 18, 210, Pos.CENTER, 300, 475);
		setupButtonUI(button_Update, "Montserrat", 18, 210, Pos.CENTER, 570, 475);
		
		// Creating confirmation dialogue
		confirmAlert.setTitle("Delete Post");
		confirmAlert.setHeaderText("Are you sure?");
		confirmAlert.getButtonTypes().setAll(yesButton, noButton);
		
		// GUI Area 3		
		setupButtonUI(button_Return, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {ControllerUpdatePost.performReturn(); });

		setupButtonUI(button_Logout, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {ControllerUpdatePost.performLogout(); });
	   
		setupButtonUI(button_Quit, "Montserrat", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {ControllerUpdatePost.performQuit(); });
		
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
	
	/**********
	 * Private local method to initialize the standard fields for a label in a HBox
	 * 
	 * @param l		The Label object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 */
	
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);		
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
			double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);		
	}
	
	/**********
	 * Private local method to initialize the standard fields for an HBox header row
	 * 
	 * @param h		The HBox object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the HBox
	 * @param p		The alignment (e.g. left, centered, or right)
     * @param c1    The text of the left column
     * @param c2    The text of the right column
	 */
	protected static void setupHBoxHeader(HBox h, String ff, double f, double w, Pos p, String c1,
			String c2){
		Label lbl1 = new Label();
		Label lbl2 = new Label();
		lbl1.setText(" " + c1);
		lbl2.setText(c2 + " ");
		lbl1.setMinWidth(w / 2.0);
		lbl2.setMinWidth(w / 2.0);
		lbl1.setFont(Font.font(ff, f));
		lbl2.setFont(Font.font(ff, f));
		lbl2.setAlignment(Pos.BASELINE_RIGHT);
		h.getChildren().addAll(lbl1, lbl2);
		h.setAlignment(p);
	}
	
	/**********
	 * Private local method to initialize the standard fields for an HBox row
	 * 
	 * @param h		The HBox object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the HBox
	 * @param p		The alignment (e.g. left, centered, or right)
     * @param pst   The post to link to
     * 
	 */
	protected static void setupHBoxUI(HBox h, String ff, double f, double w, Pos p, Post pst){
		Button btn1 = new Button(pst.getTitle());
		Button btn2 = new Button(pst.getAuthor().getUserName());
		btn1.setMinWidth(w / 2.0);
		btn2.setMinWidth(w / 2.0);
		btn1.setMaxWidth(w / 2.0);
		btn2.setMaxWidth(w / 2.0);
		btn1.setWrapText(true);
		btn2.setWrapText(true);
		btn1.setFont(Font.font(ff, f));
		btn2.setFont(Font.font(ff, f));
		btn1.setOnAction((_) -> {ControllerUpdatePost.repaintTheWindow(pst); 
			button_Delete.setOnAction((_) -> {
				ControllerUpdatePost.performDeletePost(pst);
				displayUpdatePost(theStage, theUser);
				});
			button_Update.setOnAction((_) -> {
				guiCreatePost.ViewCreatePost.displayCreatePost(theStage, theUser, pst);
				});
			});
		btn2.setOnAction((_) -> {ControllerUpdatePost.repaintTheWindow(pst);
			button_Delete.setOnAction((_) -> {
				ControllerUpdatePost.performDeletePost(pst);
				displayUpdatePost(theStage, theUser);
				});
			button_Update.setOnAction((_) -> {
				guiCreatePost.ViewCreatePost.displayCreatePost(theStage, theUser, pst);
				});
		});
		h.getChildren().addAll(btn1, btn2);
		h.setAlignment(p);
	}
}