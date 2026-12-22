package guiRubric;

import java.util.ArrayList;
import java.util.Optional;

import database.Database;
import entityClasses.Rubric;
import entityClasses.User;
import guiStaff.ViewStaffHome;
import guiUserLogin.ViewUserLogin;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.ButtonBar;
/*******
 * <p> Title: ViewRubric Class </p>
 * 
 * <p> Description: The Java/FX-based Rubric Management Page.  This class provides
 * the UI for staff to view rubrics, inspect their criteria, and create new rubrics
 * using a simple dialog flow.
 * </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Venkata Koppolu
 * 
 * @version 1.00		2026-04-14 Initial version
 * 
 */
public class ViewRubric {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	protected static Stage theStage;
	protected static User theUser;
	protected static Pane theRootPane;
	protected static ControllerRubric controller;

	protected static Label label_PageTitle = new Label();
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");

	protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);
	protected static Line line_Separator2 = new Line(20, 525, width - 20, 525);

	protected static ListView<String> rubricList = new ListView<>();

	protected static VBox rubricDetailsBox = new VBox(6);
	protected static ScrollPane rubricDetailsPane = new ScrollPane(rubricDetailsBox);
	protected static Label label_RubricName = new Label();
	protected static Label label_RubricHint = new Label();

	protected static Button button_CreateRubric = new Button("Create Rubric");
	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");
	protected static Button button_DeleteRubric = new Button("Delete Rubric");
	protected static Button button_UpdateRubric = new Button("Update Rubric");

	private static ViewRubric theView;

	/*****
	 * <p> Method: void displayRubric(Stage stage, User user, Database db) </p>
	 * 
	 * <p> Description: This method is the single entry point from outside this package to cause
	 * the Rubric page to be displayed.  It sets the current stage, user, and database,
	 * then loads the rubric list and shows the details for the selected rubric.
	 * </p>
	 * 
	 * @param stage is the main application stage
	 * 
	 * @param user is the currently logged-in user
	 * 
	 * @param db is the database instance
	 * 
	 */
	public static void displayRubric(Stage stage, User user, Database db) {
		theStage = stage;
		theUser = user;
		controller = new ControllerRubric(db);

		if (theView == null) {
			theView = new ViewRubric();
		}

		label_UserDetails.setText("User: " + theUser.getUserName());
		loadRubrics();

		theStage.setTitle("CSE 360 Project: Staff Operations Page");
		theStage.setScene(theViewScene);
		theStage.show();
	}

	private static Scene theViewScene;

	/*****
	 * <p> Method: ViewRubric() </p>
	 * 
	 * <p> Description: This method initializes all the GUI elements once.
	 * </p>
	 * 
	 */
	private ViewRubric() {
		theRootPane = new Pane();
		theViewScene = new Scene(theRootPane, width, height);

		label_PageTitle.setText("Rubrics");
		setupLabelUI(label_PageTitle, "Noto Sans", 28, width, Pos.CENTER, 0, 5);

		setupLabelUI(label_UserDetails, "Noto Sans", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		setupButtonUI(button_UpdateRubric, "Montserrat", 18, 200, Pos.CENTER, 580, 435);
		button_UpdateRubric.setOnAction((_) -> {

		    String selected = rubricList.getSelectionModel().getSelectedItem();

		    if (selected == null) return;

		    int id = Integer.parseInt(selected.split(":")[0].trim());

		    ViewCreateRubric.displayCreateRubric(
		        theStage,
		        theUser,
		        id,
		        controller
		    );
		});
		
		setupButtonUI(button_DeleteRubric, "Montserrat", 18, 200, Pos.CENTER, 580, 395);
		button_DeleteRubric.setOnAction((_) -> {

		    String selected = rubricList.getSelectionModel().getSelectedItem();

		    if (selected == null) return;

		    int id = Integer.parseInt(selected.split(":")[0].trim());

		    Alert confirm = new Alert(AlertType.CONFIRMATION);
		    confirm.setTitle("Delete Rubric");
		    confirm.setHeaderText("Are you sure you want to delete this rubric?");

		    Optional<ButtonType> result = confirm.showAndWait();

		    if (result.isPresent() && result.get() == ButtonType.OK) {
		        controller.deleteRubric(id);
		        loadRubrics();
		        showRubricDetails(null);
		    }
		});

		setupButtonUI(button_UpdateThisUser, "Montserrat", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction((_) -> {
			guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser);
		});

		// Left side: rubric list
		rubricList.setLayoutX(20);
		rubricList.setLayoutY(105);
		rubricList.setPrefSize(550, 410);

		rubricList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
			if (newVal != null) {
				int rubricID = Integer.parseInt(newVal.split(":")[0].trim());
				Rubric rubric = findRubricByID(rubricID);
				showRubricDetails(rubric);
			}
		});

		// Right side: rubric details
		rubricDetailsBox.setLayoutX(580);
		rubricDetailsBox.setLayoutY(105);
		rubricDetailsBox.setPrefSize(360, 320);
		rubricDetailsBox.setSpacing(6);

		rubricDetailsPane.setLayoutX(580);
		rubricDetailsPane.setLayoutY(105);
		rubricDetailsPane.setPrefSize(360,280);
		rubricDetailsPane.setFitToWidth(true);

		
		setupLabelUI(label_RubricName, "Noto Sans", 18, 340, Pos.BASELINE_LEFT, 0, 0);
		setupLabelUI(label_RubricHint, "Noto Sans", 14, 340, Pos.BASELINE_LEFT, 0, 0);
		label_RubricHint.setWrapText(true);

		rubricDetailsBox.getChildren().addAll(label_RubricName, label_RubricHint);

		setupButtonUI(button_CreateRubric, "Montserrat", 18, 200, Pos.CENTER, 580, 475);
		button_CreateRubric.setOnAction((_) -> {
			createRubricFromDialogs();
		});

		// Navigation
		setupButtonUI(button_Return, "Montserrat", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction((_) -> {
			ViewStaffHome.displayStaffHome(theStage, theUser);
		});

		setupButtonUI(button_Logout, "Montserrat", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction((_) -> {
			ViewUserLogin.displayUserLogin(theStage);
		});

		setupButtonUI(button_Quit, "Montserrat", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction((_) -> {
			System.exit(0);
		});

		theRootPane.getChildren().addAll(
				label_PageTitle, label_UserDetails, button_UpdateThisUser,
				line_Separator1, rubricList, rubricDetailsPane, button_CreateRubric,button_DeleteRubric,
				line_Separator2, button_Return, button_UpdateRubric, button_Logout, button_Quit);

		showRubricDetails(null);
	}

	/*****
	 * <p> Method: void loadRubrics() </p>
	 * 
	 * <p> Description: This method loads all rubrics from the database and displays
	 * them in the rubric list.
	 * </p>
	 * 
	 */
	private static void loadRubrics() {
		rubricList.getItems().clear();

		ArrayList<Rubric> rubrics = controller.getAllRubrics();
		for (Rubric r : rubrics) {
			rubricList.getItems().add(r.getRubricID() + ": " + r.getDisplayName());
		}
	}

	/*****
	 * <p> Method: Rubric findRubricByID(int rubricID) </p>
	 * 
	 * <p> Description: This method searches the loaded rubrics for the rubric with the
	 * specified ID and returns it if found.
	 * </p>
	 * 
	 * @param rubricID is the rubric identifier
	 * 
	 * @return the matching Rubric, or null if none is found
	 * 
	 */
	private static Rubric findRubricByID(int rubricID) {
		ArrayList<Rubric> rubrics = controller.getAllRubrics();

		for (Rubric rubric : rubrics) {
			if (rubric.getRubricID() == rubricID) {
				return rubric;
			}
		}
		return null;
	}

	/*****
	 * <p> Method: void showRubricDetails(Rubric rubric) </p>
	 * 
	 * <p> Description: This method updates the rubric detail panel so the selected
	 * rubric's criteria are visible on the right side of the screen.
	 * </p>
	 * 
	 * @param rubric is the rubric to display
	 * 
	 */
	private static void showRubricDetails(Rubric rubric) {
		rubricDetailsBox.getChildren().clear();

		if (rubric == null) {
			label_RubricName.setText("");
			label_RubricHint.setText("");
			rubricDetailsBox.getChildren().addAll( label_RubricName, label_RubricHint);
			return;
		}

		//label_RubricHeader.setText("Rubric Details");
		label_RubricName.setText("Rubric: " + rubric.getDisplayName());

		StringBuilder builder = new StringBuilder();
		builder.append("Criteria:\n\n");

		ArrayList<String> criteria = rubric.getCriteria();
		if (criteria == null || criteria.isEmpty()) {
			builder.append("No criteria have been added yet.");
		}
		else {
			for (int i = 0; i < criteria.size(); ++i) {
				builder.append(i + 1).append(". ").append(criteria.get(i)).append("\n");
			}
		}

		label_RubricHint.setText(builder.toString());
		rubricDetailsBox.getChildren().addAll(label_RubricName, label_RubricHint);
	}

	/*****
	 * <p> Method: void createRubricFromDialogs() </p>
	 * 
	 * <p> Description: This method creates a rubric by using a small dialog flow.
	 * The user enters the rubric name, then enters one or more criteria name/value
	 * pairs, and finishes when they choose to stop.
	 * </p>
	 * 
	 */
	private static void createRubricFromDialogs() {
		TextInputDialog nameDialog = new TextInputDialog();
		nameDialog.setTitle("Create Rubric");
		nameDialog.setHeaderText("Enter the rubric name:");
		nameDialog.setContentText("Rubric Name:");

		Optional<String> nameResult = nameDialog.showAndWait();
		if (!nameResult.isPresent()) {
			return;
		}

		String rubricName = nameResult.get().trim();
		if (rubricName.isEmpty()) {
			Alert emptyName = new Alert(AlertType.WARNING);
			emptyName.setTitle("Create Rubric");
			emptyName.setHeaderText("Rubric name cannot be empty.");
			emptyName.setContentText("Please try again.");
			emptyName.showAndWait();
			return;
		}

		ArrayList<String> criteria = new ArrayList<>();
		boolean keepGoing = true;

		while (keepGoing) {
			TextInputDialog criterionNameDialog = new TextInputDialog();
			criterionNameDialog.setTitle("Create Rubric");
			criterionNameDialog.setHeaderText("Enter the criterion name:");
			criterionNameDialog.setContentText("Criterion Name:");

			Optional<String> criterionNameResult = criterionNameDialog.showAndWait();
			if (!criterionNameResult.isPresent()) {
				break;
			}

			String criterionName = criterionNameResult.get().trim();
			if (criterionName.isEmpty()) {
				break;
			}

			TextInputDialog criterionValueDialog = new TextInputDialog();
			criterionValueDialog.setTitle("Create Rubric");
			criterionValueDialog.setHeaderText("Enter the value for: " + criterionName);
			criterionValueDialog.setContentText("Criterion Value:");

			Optional<String> criterionValueResult = criterionValueDialog.showAndWait();
			if (!criterionValueResult.isPresent()) {
				break;
			}

			String criterionValue = criterionValueResult.get().trim();
			if (criterionValue.isEmpty()) {
				break;
			}

			criteria.add(criterionName + ": " + criterionValue);

			ButtonType addAnother = new ButtonType("Add Another", ButtonBar.ButtonData.YES);
			ButtonType finish = new ButtonType("Finish", ButtonBar.ButtonData.NO);
			ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

			Alert nextStep = new Alert(AlertType.CONFIRMATION);
			nextStep.setTitle("Create Rubric");
			nextStep.setHeaderText("Add another criterion?");
			nextStep.getButtonTypes().setAll(addAnother, finish, cancel);

			Optional<ButtonType> nextChoice = nextStep.showAndWait();
			if (!nextChoice.isPresent() || nextChoice.get() != addAnother) {
				keepGoing = false;
			}
		}

		if (criteria.isEmpty()) {
			Alert noCriteria = new Alert(AlertType.WARNING);
			noCriteria.setTitle("Create Rubric");
			noCriteria.setHeaderText("A rubric must have at least one criterion.");
			noCriteria.setContentText("No rubric was created.");
			noCriteria.showAndWait();
			return;
		}

		controller.createRubric(rubricName, criteria);
		loadRubrics();
		showRubricDetails(findRubricByID(getLastRubricID()));
	}

	/*****
	 * <p> Method: int getLastRubricID() </p>
	 * 
	 * <p> Description: This method returns the highest rubric ID currently in the database.
	 * It is used so the newly created rubric can be highlighted after creation.
	 * </p>
	 * 
	 * @return the most recent rubric ID
	 * 
	 */
	private static int getLastRubricID() {
		ArrayList<Rubric> rubrics = controller.getAllRubrics();
		int maxID = -1;

		for (Rubric rubric : rubrics) {
			if (rubric.getRubricID() > maxID) {
				maxID = rubric.getRubricID();
			}
		}
		return maxID;
	}

	/**********
	 * Private local method to initialize the standard fields for a label
	 */
	private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x,
			double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	/**********
	 * Private local method to initialize the standard fields for a button
	 */
	private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x,
			double y) {
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}
}