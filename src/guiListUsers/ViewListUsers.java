package guiListUsers;

import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import entityClasses.User;
import database.Database;

/**
 * <p> Title: viewListUsers Class </p>
 * 
 * <p> Description: The view for the list users page. 
 * This class creates the UI layout and displays all users in a table
 * 
 * @author Venkata Koppolu
 * @author Joshua Whipple
 * 
 * @version 1.00		2026-02-05 Initial version
 * 
 */

public class ViewListUsers {
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
	
	protected static Stage theStage;
	protected static User theUser;
	
	private static Database database = applicationMain.FoundationsMain.database;
	
	
	// display list Users page
	public static void displayListUsers(Stage stage, User user) {
		theStage = stage;
		theUser = user;
		
		// page title
		Label titleLabel = new Label("User List");
		titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
		titleLabel.setAlignment(Pos.CENTER);
		
		// table header row
		HBox headerRow = createRow("Username", "First Name", "Last Name", "Email", 
				"Admin", "Student", "Staff", true);
		
		// build user rows
		VBox tableRows = new VBox(2);
		tableRows.setAlignment(Pos.CENTER);
		
		List<User> users = ModelListUsers.fetchAllUsers();
		
		if (users == null || users.isEmpty()) {
			Label noData = new Label("No users found in system");
			noData.setFont(Font.font("Arial", 14));
			tableRows.getChildren().add(noData);
		} else {
			for (User u : users) {
				String username = safe(u.getUserName());
				String firstName = safe(u.getFirstName());
				String lastName = safe(u.getLastName());
				String email = safe(u.getEmailAddress());
				String admin = u.getAdminRole() ? "Yes" : "No";
				String Student = u.getStudent() ? "Yes" : "No";
				String Staff = u.getStaff() ? "Yes" : "No";
				
				HBox row = createRow(username, firstName, lastName, email, admin, Student, Staff, false);
				tableRows.getChildren().add(row);
			}
		}
		
		// wrap table in scrollPane
		VBox tableContainer = new VBox(5, headerRow, tableRows);
		tableContainer.setAlignment(Pos.CENTER);
		
		ScrollPane scrollPane = new ScrollPane(tableContainer);
		scrollPane.setFitToWidth(true);
		scrollPane.setPrefHeight(400);
		
		
		// user count label
		Label countLabel = new Label("Total users: " + database.getNumberOfUsers());
		countLabel.setFont(Font.font("Arial", 14));
		
		// return button
		Button returnButton = new Button("Return to Admin Home");
		returnButton.setMinWidth(200);
		returnButton.setOnAction((_) -> ControllerListUsers.performReturn());
		
		// layout
		VBox layout = new VBox(15, titleLabel, countLabel, scrollPane, returnButton);
		layout.setAlignment(Pos.CENTER);
		layout.setStyle("-fx-padding: 20;");
		
		// scene setup
		Scene scene = new Scene(layout, width, height);
		theStage.setTitle("User List");
		theStage.setScene(scene);
		theStage.show();
		
	}
	
	// method that returns an empty string if value is null
	private static String safe(String value) {
		return value != null ? value : "";
	}
	
	private static HBox createRow(String col1, String col2, String col3, String col4,
			String col5, String col6, String col7, boolean isHeader) {
		Label lbl1 = new Label(col1);
		Label lbl2 = new Label(col2);
		Label lbl3 = new Label(col3);
		Label lbl4 = new Label(col4);
		Label lbl5 = new Label(col5);
		Label lbl6 = new Label(col6);
		Label lbl7 = new Label(col7);
		
		lbl1.setMinWidth(100);
		lbl2.setMinWidth(100);
		lbl3.setMinWidth(100);
		lbl4.setMinWidth(180);
		lbl5.setMinWidth(60);
		lbl6.setMinWidth(60);
		lbl7.setMinWidth(60);
		
		if (isHeader) {
			Font headerFont = Font.font("Arial", FontWeight.BOLD, 14);
			lbl1.setFont(headerFont);
			lbl2.setFont(headerFont);
			lbl3.setFont(headerFont);
			lbl4.setFont(headerFont);
			lbl5.setFont(headerFont);
			lbl6.setFont(headerFont);
			lbl7.setFont(headerFont);
		} else {
			Font dataFont = Font.font("Arial", 13);
			lbl1.setFont(dataFont);
			lbl2.setFont(dataFont);
			lbl3.setFont(dataFont);
			lbl4.setFont(dataFont);
			lbl5.setFont(dataFont);
			lbl6.setFont(dataFont);
			lbl7.setFont(dataFont);
		}
		
		HBox row = new HBox(15, lbl1, lbl2, lbl3, lbl4, lbl5, lbl6, lbl7);
		row.setAlignment(Pos.CENTER_LEFT);
		row.setStyle("-fx-padding: 5 10 5 10;");
		
		return row;
	}
	
	
}