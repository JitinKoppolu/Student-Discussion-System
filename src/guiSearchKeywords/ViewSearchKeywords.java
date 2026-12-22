package guiSearchKeywords;

import database.Database;
import entityClasses.Post;
import entityClasses.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.text.FontWeight;

/*******
 * <p> Title: ViewSearchKeywords Class. </p>
 * 
 * <p> Description: The Java/FX-based page for search keywords.This page allows the user to enter
 * one or more comma separated keywords and then view all posts whose title or description
 * contains at least one of those keywords. Each result row shows the post title, author,
 * total number of replies, and number of unread replies for the current user. Posts with
 * unread replies are visually emphasized so users can quickly identify new activity.
 * </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Venkata Koppolu, Nayana Nona Dinamoni
 * 
 * @version 1.00		2026-03-05 Initial version
 * @version 1.01        2026-03-18 Added replies and unread tracking with visual indicators
 */

public class ViewSearchKeywords {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	// GUI Area 1: It informs the user about the purpose of this page, whose account is being
	// used, and a button to allow this user to update the account settings.
	protected static Label label_PageTitle = new Label();
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");

	// Separator partitioning the header from the content area
	protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);

	// GUI Area 2: The scrollable results table.  tableRows holds one HBox per matching post;
	// tableContain wraps the header row and tableRows inside a VBox for vertical layout;
	// scrollPane makes the table scrollable when there are many results.
	private static HBox headerRow;
	protected static VBox tableRows;
	private static VBox tableContain;
	protected static ScrollPane scrollPane;
	protected static VBox postTable;              
	protected static ScrollPane postPane;         
	protected static Label label_PostTitle;       
	protected static Label label_PostAuthor;      
	protected static Label label_PostDescription; 

	// Label shown in place of the table when no posts match the keyword
	protected static Label label_NoResults = new Label();

	// Separator partitioning the content area from the action buttons
	protected static Line line_Separator2 = new Line(20, 525, width - 20, 525);

	// GUI Area 3: Action buttons.  button_NewSearch re-shows the keyword input dialog so
	// the student can immediately refine or change the search without returning home first.
	protected static Button button_NewSearch = new Button("New Search");
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	protected static TextInputDialog input_Keyword = new TextInputDialog();

	protected static Alert alert_EmptyKeyword = new Alert(AlertType.INFORMATION);

	protected static Alert alert_OversizeKeyword = new Alert(AlertType.INFORMATION);

	private static ViewSearchKeywords theView;

	protected static Database theDatabase = applicationMain.FoundationsMain.database;

	protected static Stage theStage;        
	protected static Pane theRootPane;     
	protected static User theUser;          

	protected static Scene theSearchScene; 



	/**********
	 * <p> Method: displaySearchKeywords(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the Search Keywords page to be displayed.
	 * 
	 * It stores the Stage and User references so controller methods can access them without
	 * needing parameters.  It then builds the singleton GUI on the first call, clears the
	 * keyword input field so previous text does not persist between visits, and immediately
	 * shows the keyword input dialog so the student can begin searching without an extra
	 * button press.</p>
	 * 
	 * @param ps   specifies the JavaFX Stage to be used for this GUI and its methods
	 * @param user specifies the User for this GUI and its methods
	 * 
	 */
	public static void displaySearchKeywords(Stage ps, User user) {
		// Store shared references so controller and view helpers can access them
		theStage = ps;
		theUser = user;

		// Build the singleton GUI on the first invocation only
		if (theView == null) theView = new ViewSearchKeywords();

		// Update the dynamic user label in case a different user has logged in
		label_UserDetails.setText("User: " + theUser.getUserName());

		// Clear the keyword field so the previous search term does not pre-populate
		// the dialog on the next visit -- this avoids confusing the student
		input_Keyword.getEditor().clear();

		// Show the initial empty state of the page before the dialog appears so the
		// student can see the context of where they are
		label_PageTitle.setText("Search Posts");
		theRootPane.getChildren().clear();
		theRootPane.getChildren().addAll(
				label_PageTitle, label_UserDetails, button_UpdateThisUser,
				line_Separator1, line_Separator2,
				button_NewSearch, button_Return, button_Logout, button_Quit
				);
		theStage.setTitle("CSE 360 Project: Student Operations Page");
		theStage.setScene(theSearchScene);
		theStage.show();

		// Immediately prompt for the keyword so the student does not need an extra click
		ControllerSearchKeywords.performSearch();
	}
	
	public static void displayPostDetails(entityClasses.Post p) {
	    if (p == null) {
	        label_PostTitle.setText("");
	        label_PostAuthor.setText("");
	        label_PostDescription.setText("");
	        return;
	    }
	    label_PostTitle.setText(p.getTitle() == null ? "" : p.getTitle());
	    label_PostAuthor.setText(p.getAuthor() == null ? "" : p.getAuthor().getUserName());
	    label_PostDescription.setText(p.getDescription() == null ? "" : p.getDescription());
	}


	/**********
	 * <p> Method: ViewSearchKeywords() </p>
	 * 
	 * <p> Description: Initializes the GUI for the search keywords page. This constructor
	 * is called once, and the same UI components are reused on subsequent visits.</p>
	 * 
	 */
	private ViewSearchKeywords() {

		// Create the root Pane and the Scene that holds it
		theRootPane = new Pane();
		theSearchScene = new Scene(theRootPane, width, height);

		// GUI Area 1 ------------------------------------------------------------------

		label_PageTitle.setText("Search Posts");
		setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);

		setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) ->
			{ guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser); });

		// GUI Area 2 ------------------------------------------------------------------

		// Header row labels match the "Post" / "Author" column headers in ViewPost so
		// the student immediately recognises the layout
		headerRow = new HBox(2);
		setupHBoxHeader(headerRow, "Noto Sans", 14, 430, Pos.BASELINE_LEFT,
			    "Post", "Author", "Replies", "Unread");

		tableRows = new VBox(2);
		tableRows.setAlignment(Pos.BASELINE_LEFT);

		tableContain = new VBox(5, headerRow, tableRows);
		tableContain.setAlignment(Pos.CENTER);

		scrollPane = new ScrollPane(tableContain);
		scrollPane.setLayoutX(20);
		scrollPane.setLayoutY(105);
		scrollPane.setPrefHeight(410);
		scrollPane.setMinWidth(750);

		// "No results" label is shown only when the filtered PostList is empty;
		// it is placed in the same region as the scroll pane so the layout stays tidy
		setupLabelUI(label_NoResults, "Noto Sans", 16, width - 40, Pos.CENTER, 20, 200);
		
		label_PostTitle = new Label();
		label_PostAuthor = new Label();
		label_PostDescription = new Label();
		label_PostDescription.setWrapText(true);

		// Style using the same pattern as ViewPost
		setupLabelUI(label_PostTitle, "Noto Sans", 20, 480, Pos.TOP_LEFT, 0 ,0);
		setupLabelUI(label_PostAuthor, "Noto Sans", 18, 480, Pos.TOP_LEFT, 0 ,0);
		setupLabelUI(label_PostDescription, "Noto Sans", 14, 480, Pos.TOP_LEFT, 0 ,0);

		postTable = new VBox(8, label_PostTitle, label_PostAuthor, label_PostDescription);
		postTable.setAlignment(Pos.TOP_LEFT);
		postTable.setPrefWidth(width - 400);
		postTable.setPadding(new Insets(0, 8, 0, 8));

		postPane = new ScrollPane(postTable);
		postPane.setPrefWidth(width - 400);
		postPane.setLayoutX(400);
		postPane.setLayoutY(105);
		postPane.setPrefHeight(360);
		postPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		postPane.setFitToWidth(true);
		

		input_Keyword.setTitle("Search Posts");
		input_Keyword.setHeaderText("Enter keyword(s) to search posts:");
		input_Keyword.setContentText("Keyword(s):");

		alert_EmptyKeyword.setTitle("Search Failed");
		alert_EmptyKeyword.setHeaderText("Keyword cannot be empty.");
		alert_EmptyKeyword.setContentText("Please enter at least one keyword and try again.");

		alert_OversizeKeyword.setTitle("Search Failed");
		alert_OversizeKeyword.setHeaderText("Keyword exceeds 100 characters.");
		alert_OversizeKeyword.setContentText("Please shorten your keyword and try again.");

		// GUI Area 3 ------------------------------------------------------------------

		setupButtonUI(button_NewSearch, "Montserrat", 18, 160, Pos.CENTER, 20, 540);
		button_NewSearch.setOnAction((_) -> {
			input_Keyword.getEditor().clear();
			ControllerSearchKeywords.performSearch();
			});

		setupButtonUI(button_Return, "Montserrat", 18, 160, Pos.CENTER, 200, 540);
		button_Return.setOnAction((_) -> { ControllerSearchKeywords.performReturn(); });

		setupButtonUI(button_Logout, "Montserrat", 18, 160, Pos.CENTER, 380, 540);
		button_Logout.setOnAction((_) -> { ControllerSearchKeywords.performLogout(); });

		setupButtonUI(button_Quit, "Montserrat", 18, 160, Pos.CENTER, 560, 540);
		button_Quit.setOnAction((_) -> { ControllerSearchKeywords.performQuit(); });
	}

	/*-*******************************************************************************************

	Helper methods — package-private so ControllerSearchKeywords can call setupHBoxUI

	 */

	/**********
	 * Package-private helper to initialize the standard fields for a Label with x/y position.
	 * 
	 * @param l   the Label to configure
	 * @param ff  font family name
	 * @param f   font size
	 * @param w   minimum width
	 * @param p   text alignment
	 * @param x   layout X position
	 * @param y   layout Y position
	 */
	static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	/**********
	 * Package-private helper to initialize the standard fields for a Button.
	 * 
	 * @param b   the Button to configure
	 * @param ff  font family name
	 * @param f   font size
	 * @param w   minimum width
	 * @param p   alignment
	 * @param x   layout X position
	 * @param y   layout Y position
	 */
	static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}

	/**********
	 * Package-private helper to build the two-column header HBox row.
	 * Matches the setupHBoxHeader pattern in ViewPost so column widths are consistent
	 * across pages, extended here to include Replies and Unread columns. 
	 * @param h   the HBox to configure
	 * @param ff  font family name
	 * @param f   font size
	 * @param w   total width shared between the two columns
	 * @param p   alignment of the HBox itself
	 * @param c1  text for the left column header
	 * @param c2  text for the right column header
	 */
	static void setupHBoxHeader(HBox h, String ff, double f, double w, Pos p,
	        String c1, String c2, String c3, String c4) {

	    Label lbl1 = new Label(" " + c1);
	    Label lbl2 = new Label(c2 + " ");
	    Label lbl3 = new Label(c3);
	    Label lbl4 = new Label(c4);

	    lbl1.setMinWidth(125);
	    lbl2.setMinWidth(125);
	    lbl3.setMinWidth(60);
	    lbl4.setMinWidth(60);

	    lbl1.setFont(Font.font(ff, f));
	    lbl2.setFont(Font.font(ff, f));
	    lbl3.setFont(Font.font(ff, f));
	    lbl4.setFont(Font.font(ff, f));

	    lbl2.setAlignment(Pos.BASELINE_RIGHT);
	    lbl3.setAlignment(Pos.CENTER);
	    lbl4.setAlignment(Pos.CENTER);

	    h.getChildren().addAll(lbl1, lbl2, lbl3, lbl4);
	    h.setAlignment(p);
	}

	/**********
	 * Package-private helper to build one data row HBox for a post.
	 * Each cell is a Button so the student can click either the title or the author name
	 * to navigate to the full post view -- matching the interaction pattern in ViewPost.
	 * 
	 * @param h    the HBox to configure
	 * @param ff   font family name
	 * @param f    font size
	 * @param w    total width shared between the two columns
	 * @param p    alignment of the HBox itself
	 * @param pst  the Post whose title and author name populate the two buttons
	 */
	static void setupHBoxUI(HBox h, String ff, double f, double w, Pos p, Post pst) {

	    int replyCount = theDatabase.getReplyCountForPost(pst.getTitle());
	    int unreadCount = theDatabase.getUnreadReplyCountForPost(
	        theUser.getUserName(), pst.getTitle()
	    );

	    boolean hasUnread = unreadCount > 0;

	    Button btn1 = new Button(pst.getTitle());
	    Label lblAuthor = new Label(pst.getAuthor().getUserName());
	    Label lblReplies = new Label(String.valueOf(replyCount));
	    Label lblUnread = new Label(String.valueOf(unreadCount));

	    btn1.setMinWidth(125);
	    lblAuthor.setMinWidth(125);
	    lblReplies.setMinWidth(60);
	    lblUnread.setMinWidth(60);

	    btn1.setMaxWidth(125);
	    lblAuthor.setMaxWidth(125);
	    btn1.setWrapText(true);

	    // Bold if unread
	    btn1.setFont(hasUnread ? Font.font(ff, FontWeight.BOLD, f) : Font.font(ff, f));
	    lblAuthor.setFont(hasUnread ? Font.font(ff, FontWeight.BOLD, f) : Font.font(ff, f));

	    lblAuthor.setAlignment(Pos.BASELINE_RIGHT);
	    lblReplies.setAlignment(Pos.CENTER);
	    lblUnread.setAlignment(Pos.CENTER);

	    lblReplies.setFont(Font.font(ff, f));

	    if (hasUnread) {
	        lblUnread.setFont(Font.font(ff, FontWeight.BOLD, f));
	        lblUnread.setStyle("-fx-text-fill: red;");
	    } else {
	        lblUnread.setFont(Font.font(ff, f));
	    }

	    btn1.setOnAction((_) -> {
	        displayPostDetails(pst);
	    });

	    h.getChildren().addAll(btn1, lblAuthor, lblReplies, lblUnread);
	    h.setAlignment(p);
	}
}