package guiCreatePost;
 
import database.Database;
import entityClasses.Post;
import entityClasses.PostList;
import entityClasses.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
/*******
 * <p> Title: ViewCreatePost Class. </p>
 * 
 * <p> Description: The Java/FX-based page for creating new posts. </p>
 * 
 * @author Joshua Whipple, Nayana Nona Dinamoni
 * 
 * @version 1.00        2026-02-18 Initial version
 * @version 1.01		2026-03-18 Added related-posts-while-typing feature
 */

public class ViewCreatePost {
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
	
	
	// GUI Area 2a: It has a scroll list of all posts (that abide by search terms), summarized by titles, 
	// and has a button to select each post to inspect it further.
	
	// GUI Area 2b: It dynamically presents the selected post, including its title, author, description, and thread.
	protected static TextField text_PostTitle = new TextField();
	protected static TextArea text_PostDescription = new TextArea();
	protected static Button button_Post = new Button("Post");
	protected static Label label_Thread = new Label("Thread:");
	protected static ComboBox<String> combo_Thread = new ComboBox<>();
	
	
	// Related Posts panel
	protected static Label label_RelatedHeader = new Label("Related Posts While Typing:");
	protected static Label label_RelatedHint = new Label("Start typing to see similar posts.");
	protected static VBox relatedRows = new VBox(6);
	protected static ScrollPane relatedPane = new ScrollPane();
	
	// This is a separator and it is used to partition the GUI for various tasks
	protected static Line line_Separator2 = new Line(20, 525, width - 20, 525);
		
	// GUI Area 3: This is last of the GUI areas.  It is used for quitting the application, logging
	// out, and on other pages a return is provided so the user can return to a previous page when
	// the actions on that page are complete.  Be advised that in most cases in this code, the 
	// return is to a fixed page as opposed to the actual page that invoked the pages.
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	protected static Alert alert_postPosted = new Alert(AlertType.INFORMATION);
	protected static Alert alert_postFailed = new Alert(AlertType.INFORMATION);
	
	// This is the end of the GUI objects for the page.
	
	// These attributes are used to configure the page and populate it with this user's information
	private static ViewCreatePost theView;	// Used to determine if instantiation of the class
										// is needed
	// Reference for the in-memory database so this package has access
	protected static Database theDatabase = applicationMain.FoundationsMain.database;		

	protected static PostList posts;
	
	protected static Stage theStage;			// The Stage that JavaFX has established for us
	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets 
	protected static User theUser;				// The current user of the application
		
	public static Scene theCreatePostScene = null;	// The Scene each invocation populates
	protected static String theSelectedPost = "";	// The post being viewed
	
	/*-*******************************************************************************************

	Constructors
	
	*/

	/**********
	 * <p> Method: displayCreatePost(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the CreatePost page to be displayed.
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
	 * @param user specifies the User who will be creating a Post
	 *
	 */
	public static void displayCreatePost(Stage ps, User user) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewCreatePost();
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		label_PageTitle.setText("Create Post");
		
		alert_postPosted.setHeaderText("Your post has been posted.");
		
		text_PostTitle.setText("");
		text_PostDescription.setText("");
		combo_Thread.getSelectionModel().select("General");
		relatedRows.getChildren().clear();
		relatedRows.getChildren().add(label_RelatedHint);
		
		button_Post.setText("Post");
		button_Post.setOnAction((_) -> {
			String error = ControllerCreatePost.validatePost(
				theUser,
				text_PostTitle.getText(),
				text_PostDescription.getText(),
				combo_Thread.getValue()
			);
			
			if (error.compareTo("") == 0) {
				alert_postPosted.showAndWait();
				guiStudent.ViewStudentHome.displayStudentHome(theStage, theUser);
			} 
			else {
				alert_postFailed.setHeaderText(error);
				alert_postFailed.showAndWait();
			}
		});

		button_Return.setOnAction((_) -> {
			guiStudent.ViewStudentHome.displayStudentHome(theStage, theUser);
		});
		
		theRootPane.getChildren().clear();
		theRootPane.getChildren().addAll(
			label_PageTitle, label_UserDetails, button_UpdateThisUser,
			line_Separator1,
			text_PostTitle, label_Thread, combo_Thread, text_PostDescription,
			button_Post,
			label_RelatedHeader, relatedPane,
			line_Separator2, button_Return, button_Logout, button_Quit
		);
		
		theStage.setTitle("CSE 360 Project: Student Operations Page");
		theStage.setScene(theCreatePostScene);
		theStage.show();
	}
	
	/**********
	 * <p> Method: displayCreatePost(Stage ps, User user, Post pst) </p>
	 * 
	 * <p> Description: This overloaded method is the entry point from outside this package to cause
	 * the CreatePost page to be displayed in update mode for an existing post.
	 * 
	 * It first sets up very shared attributes so we don't have to pass parameters.
	 * 
	 * It then checks to see if the page has been setup.  If not, it instantiates the class, 
	 * initializes all the static aspects of the GUI widgets (e.g., location on the page, font,
	 * size, and any methods to be performed).
	 * 
	 * After the instantiation, the code then populates the elements that change based on the user
	 * and the system's current state, pre-filling the fields with the existing post's data.  It
	 * then sets the Scene onto the stage, and makes it visible to the user. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User whose Post will be updated
	 * 
	 * @param pst specifies the Post to be updated
	 *
	 */
	public static void displayCreatePost(Stage ps, User user, Post pst) {
		
		// Establish the references to the GUI and the current user
		theStage = ps;
		theUser = user;
		relatedRows.getChildren().clear();
		relatedRows.getChildren().add(label_RelatedHint);
		// If not yet established, populate the static aspects of the GUI by creating the 
		// singleton instance of this class
		if (theView == null) theView = new ViewCreatePost();
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		label_PageTitle.setText("Update Post");
		
		alert_postPosted.setHeaderText("Your post has been updated.");
		
		text_PostTitle.setText(pst.getTitle());
		text_PostDescription.setText(pst.getDescription());
		
		if (pst.getThread() == null || pst.getThread().trim().isEmpty()) {
			combo_Thread.getSelectionModel().select("General");
		}
		else {
			combo_Thread.getSelectionModel().select(pst.getThread());
		}
		
		button_Post.setText("Update");
		button_Post.setOnAction((_) -> {
			String error = ControllerCreatePost.updatePost(
				theUser,
				text_PostTitle.getText(),
				text_PostDescription.getText(),
				combo_Thread.getValue(),
				pst
			);
			
			if (error.compareTo("") == 0) {
				alert_postPosted.showAndWait();
				guiUpdatePost.ViewUpdatePost.displayUpdatePost(theStage, theUser);
			} 
			else {
				alert_postFailed.setHeaderText(error);
				alert_postFailed.showAndWait();
			}
		});
		
		button_Return.setOnAction((_) -> {
			guiUpdatePost.ViewUpdatePost.displayUpdatePost(theStage, theUser);
		});
		
		theRootPane.getChildren().clear();
		theRootPane.getChildren().addAll(
			    label_PageTitle, label_UserDetails, button_UpdateThisUser,
			    line_Separator1,
			    text_PostTitle, label_Thread, combo_Thread, text_PostDescription,
			    button_Post,
			    label_RelatedHeader, relatedPane,   // 🔥 ADD THIS
			    line_Separator2, button_Return, button_Logout, button_Quit
		);
		
		theStage.setTitle("CSE 360 Project: Student Operations Page");
		theStage.setScene(theCreatePostScene);
		theStage.show();
	}
	
	/**********
	 * <p> Method: ViewCreatePost() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface.
	 * This method determines the location, size, font, color, and change and event handlers for
	 * each GUI object.
	 * 
	 * This is a singleton, so this is performed just once.  Subsequent uses fill in the changeable
	 * fields using the displayCreatePost method.</p>
	 * 
	 */
	public ViewCreatePost() {
		
		// This page is used by all roles, so we do not specify the role being used		
			
		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theCreatePostScene = new Scene(theRootPane, width, height);
		
		// Populate the window with the title and other common widgets and set their static state
		
		// GUI Area 1
		label_PageTitle.setText("Create Post");
		setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);

		setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> {
			guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser);
		});
		
		// GUI Area 2 — LEFT column: title, thread, description, post button
		setupTextUI(text_PostTitle, "Noto Sans", 18, 350, Pos.BASELINE_LEFT, 20, 105, true);

		setupLabelUI(label_Thread, "Noto Sans", 16, 80, Pos.BASELINE_LEFT, 20, 150);

		java.util.ArrayList<String> threadOptions = new java.util.ArrayList<>();
		for (String s : new String[] {"General", "Homework", "Exams", "Projects"}) {
			threadOptions.add(s);
		}
		for (String s : theDatabase.getThreads()) {
			if (!threadOptions.contains(s)) threadOptions.add(s);
		}
		combo_Thread.setItems(FXCollections.observableArrayList(threadOptions));
		combo_Thread.setLayoutX(100);
		combo_Thread.setLayoutY(145);
		combo_Thread.setMinWidth(270);
		combo_Thread.getSelectionModel().select("General");

		setupTextAreaUI(text_PostDescription, "Noto Sans", 14, 350, 20, 185, true);
		text_PostDescription.setMinHeight(250);
		text_PostDescription.setWrapText(true);

		setupButtonUI(button_Post, "Montserrat", 18, 210, Pos.CENTER, 90, 460);

		// GUI Area 2 — RIGHT column: related posts panel
		setupLabelUI(label_RelatedHeader, "Noto Sans", FontWeight.BOLD, 14, 350, Pos.BASELINE_LEFT, 400, 105);
		relatedRows.setPadding(new Insets(5));
		relatedRows.getChildren().add(label_RelatedHint);

		relatedPane.setContent(relatedRows);
		relatedPane.setLayoutX(400);
		relatedPane.setLayoutY(135);
		relatedPane.setPrefSize(370, 370);
		relatedPane.setFitToWidth(true);

		// LIVE LISTENERS
		text_PostTitle.textProperty().addListener((obs, oldVal, newVal) -> updateRelatedPosts());
		text_PostDescription.textProperty().addListener((obs, oldVal, newVal) -> updateRelatedPosts());

		alert_postPosted.setTitle("Post Received");
		alert_postPosted.setHeaderText("Your post has been posted.");
		alert_postPosted.setContentText("See it and its replies via \"View Posts\".");
		
		alert_postFailed.setTitle("Post Failed");
		alert_postFailed.setContentText("Correct and try again!");
		
		// GUI Area 3		
		setupButtonUI(button_Return, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {
			ControllerCreatePost.performReturn();
		});

		setupButtonUI(button_Logout, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {
			ControllerCreatePost.performLogout();
		});
	   
		setupButtonUI(button_Quit, "Montserrat", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {
			ControllerCreatePost.performQuit();
		});
	}
	/*-*******************************************************************************************

	Related Posts Feature Logic

	*/

	/**********
	 * <p> Method: updateRelatedPosts() </p>
	 * 
	 * <p> Description: Updates the related posts panel dynamically as the user types
	 * in the title or description fields. It searches for posts with similar keywords
	 * and displays up to 5 results. </p>
	 */
	protected static void updateRelatedPosts() {

		String combined = (text_PostTitle.getText() + " " + text_PostDescription.getText()).trim();

		relatedRows.getChildren().clear();

		if (combined.isEmpty()) {
			relatedRows.getChildren().add(label_RelatedHint);
			return;
		}

		String keywords = combined.replaceAll("\\s+", ",");

		PostList related = new PostList(keywords);

		int shown = 0;

		for (Post p : related.getPosts()) {

			if (shown >= 5) break;

			Label title = new Label(p.getTitle());
			title.setFont(Font.font("Noto Sans", FontWeight.BOLD, 13));
			title.setWrapText(true);

			Label meta = new Label("by " + p.getAuthor().getUserName());
			meta.setFont(Font.font("Noto Sans", 12));

			VBox row = new VBox(2, title, meta);
			row.setPadding(new Insets(4, 0, 4, 0));

			relatedRows.getChildren().add(row);
			shown++;
		}

		if (shown == 0) {
			Label none = new Label("No similar posts found.");
			none.setStyle("-fx-text-fill: grey;");
			relatedRows.getChildren().add(none);
		}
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
	private static void setupLabelUI(Label l, String ff, FontWeight fw, double f, double w, Pos p,
	        double x, double y) {
	    l.setFont(Font.font(ff, fw, f));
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