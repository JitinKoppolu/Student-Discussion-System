package guiViewPost;

import java.util.Optional; 

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.shape.Line;
import entityClasses.Post;
import entityClasses.Reply;
import entityClasses.ReplyList;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import java.util.ArrayList;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import entityClasses.Rubric;

/*******
 * <p> Title: ControllerPost Class. </p>
 * 
 * <p> Description: The Java/FX-based Post Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * @author Joshua Whipple
 * 
 * @version 1.00		2026-02-17 Initial version
 * 
 */

public class ControllerPost {
	
	/**********
	 * <p> Method: repaintTheWindow() </p>
	 * 
	 * <p> Description: This method determines the current state of the window and then establishes
	 * the appropriate list of widgets in the Pane to show the proper set of current values. </p>
	 * 
	 * @param p	is the Post that has been selected to display (unless null, in which the Post box is empty)
	 * 
	 */
	public static void repaintTheWindow(Post p) {
		// Clear what has been displayed
		ViewPost.theRootPane.getChildren().clear();
		
		if (p == null) {
			ViewPost.theRootPane.getChildren().addAll(
					ViewPost.label_PageTitle, ViewPost.label_UserDetails,
					ViewPost.button_UpdateThisUser, ViewPost.line_Separator1,
					ViewPost.scrollPane, ViewPost.line_Separator2,
					ViewPost.button_Return, ViewPost.button_Logout,
					ViewPost.button_Quit
					);
		}
		else {
			ViewPost.postTable.getChildren().clear();
			// Display post information
			ViewPost.label_PostTitle.setText(p.getTitle());
			ViewPost.label_PostAuthor.setText(p.getAuthor().getUserName());
			ViewPost.label_PostDescription.setText(p.getDescription());
			ViewPost.label_PostTitle.setMaxWidth(330);
			ViewPost.label_PostAuthor.setMaxWidth(330);
			ViewPost.label_PostDescription.setMaxWidth(330);

			ViewPost.label_PostTitle.setWrapText(true);
			ViewPost.label_PostAuthor.setWrapText(true);
			ViewPost.label_PostDescription.setWrapText(true);
			ViewPost.postTable.getChildren().addAll(ViewPost.label_PostTitle, 
					ViewPost.label_PostAuthor, ViewPost.label_PostDescription);
			// Display replies
			ReplyList replies = new ReplyList();
			// Count how many replies belong to this post
			int postReplyCount = 0;
			for (int i = 0; i < replies.getReplyCount(); ++i) {
				if (replies.getReply(i).getPostTitle().equals(p.getTitle())) {
					postReplyCount++;
				}
			}
				if (postReplyCount > 0) {
				// Label Reply Section
				Label replySection = new Label();
				Line sectionSeparator = new Line(20, 480, 480, 480);
				ViewPost.setupLabelUI(replySection, "Noto Sans", 20, 500, Pos.TOP_LEFT);
				replySection.setText("Replies: ");
				ViewPost.postTable.getChildren().addAll(sectionSeparator, replySection);
				
				// Add replies
				for (int i = 0; i < replies.getReplyCount(); ++i) {
					Reply reply = replies.getReply(i);
					if (reply.getPostTitle().equals(p.getTitle())) {
						
						// Check if this reply has been read by the current user
						boolean isRead = ViewPost.theDatabase.isReplyRead(
								ViewPost.theUser.getUserName(), 
								p.getTitle(), 
								reply.getDescription());
						
						// If filtering to show unread only, skip read replies
						if (ViewPost.showUnreadOnly && isRead) {
							continue;
						}
						
						Line replySeparator = new Line(20, 480, 480, 480);
						
						Label replyAuthor = new Label();
						Label replyText = new Label();
						
						ViewPost.setupLabelUI(replyAuthor, "Noto Sans", 18, 480, Pos.TOP_LEFT);
						replyAuthor.setText(replies.getReply(i).getAuthor().getUserName());
						
						ViewPost.setupLabelUI(replyText, "Noto Sans", 16, 480, Pos.TOP_LEFT);
						replyText.setText(reply.getDescription());
						replyText.setWrapText(true);
						
						// Style unread replies in bold
						if (!isRead) {
							replyAuthor.setStyle("-fx-font-weight: bold;");
							replyText.setStyle("-fx-font-weight: bold;");
						}
						
						ViewPost.postTable.getChildren().addAll(replySeparator, replyAuthor, replyText);
						boolean isOwnReply = replyAuthor.getText().compareTo(ViewPost.theUser.getUserName()) == 0;
						boolean isStaff = ViewPost.theUser.getStaff();
						if (isOwnReply || isStaff) {
							HBox replyButtons = new HBox(2);

							if (isOwnReply) {
								Button button_UpdateReply = new Button("Update");
								ViewPost.setupButtonUI(button_UpdateReply, "Montserrat", 14, 100, Pos.CENTER, 0, 0);
								button_UpdateReply.setOnAction((_) -> {
									ControllerPost.updateReply(p, reply);
									repaintTheWindow(p);
								});
								replyButtons.getChildren().add(button_UpdateReply);
							}

							Button button_DeleteReply = new Button("Delete");
							ViewPost.setupButtonUI(button_DeleteReply, "Montserrat", 14, 100, Pos.CENTER, 0, 0);
							button_DeleteReply.setOnAction((_) -> {
								if (isStaff && !isOwnReply) {
									Alert confirm = new Alert(AlertType.CONFIRMATION,
										"Delete this reply by " + reply.getAuthor().getUserName() + "?",
										javafx.scene.control.ButtonType.OK, javafx.scene.control.ButtonType.CANCEL);
									confirm.setHeaderText("Delete Reply");
									java.util.Optional<javafx.scene.control.ButtonType> choice = confirm.showAndWait();
									if (!choice.isPresent() || choice.get() != javafx.scene.control.ButtonType.OK) return;
								}
								ViewPost.theDatabase.removeReply(p.getTitle(), reply.getDescription());
								repaintTheWindow(p);
							});
							replyButtons.getChildren().add(button_DeleteReply);

							replyButtons.setAlignment(Pos.BASELINE_LEFT);
							ViewPost.postTable.getChildren().add(replyButtons);
						}
						
						// Only mark as read when viewing all replies, not when filtering
						if (!ViewPost.showUnreadOnly) {
							ViewPost.theDatabase.markReplyAsRead(
									ViewPost.theUser.getUserName(), 
									p.getTitle(), 
									reply.getDescription());
						}
					}
				}
			} else {
				Label noReplies = new Label();
				Line sectionSeparator = new Line(20, 480, 480, 480);
				ViewPost.setupLabelUI(noReplies, "Noto Sans", 16, 500, Pos.TOP_LEFT);
				noReplies.setText("No replies yet.");
				ViewPost.postTable.getChildren().addAll(sectionSeparator, noReplies);
			}
			
			// Refresh the post list to update unread counts
			refreshPostList();
			
			ViewPost.theRootPane.getChildren().addAll(
					ViewPost.label_PageTitle, ViewPost.label_UserDetails,
					ViewPost.button_UpdateThisUser, ViewPost.line_Separator1,
					ViewPost.scrollPane, ViewPost.postPane,
					ViewPost.button_Reply, ViewPost.button_ToggleUnread,
					ViewPost.line_Separator2,
					ViewPost.button_Return, ViewPost.button_Logout,
					ViewPost.button_Quit
					);
			//only staff has access to grade and delete post buttons
			if (ViewPost.theUser.getStaff()) {
			    ViewPost.theRootPane.getChildren().add(ViewPost.button_Grade);

			    ViewPost.button_DeletePost.setOnAction((_) -> {
			        Alert confirm = new Alert(AlertType.CONFIRMATION,
			            "This will delete the post \"" + p.getTitle()
			            + "\" and all its replies. This cannot be undone.",
			            javafx.scene.control.ButtonType.OK, javafx.scene.control.ButtonType.CANCEL);
			        confirm.setHeaderText("Delete Post?");
			        java.util.Optional<javafx.scene.control.ButtonType> choice = confirm.showAndWait();
			        if (choice.isPresent() && choice.get() == javafx.scene.control.ButtonType.OK) {
			            // Delete all replies for this post
			            ArrayList<Reply> postReplies = ViewPost.theDatabase.getReplies(p.getTitle());
			            for (Reply r : postReplies) {
			                ViewPost.theDatabase.removeReply(p.getTitle(), r.getDescription());
			            }
			            // Soft-delete the post
			            p.deletePost(ViewPost.theDatabase);
			            repaintTheWindow((Post) null);
			        }
			    });
			    ViewPost.theRootPane.getChildren().add(ViewPost.button_DeletePost);
			} else {
			    ViewPost.theRootPane.getChildren().add(ViewPost.button_ViewGrade);
			}
		}
		ViewPost.theStage.setTitle("CSE 360 Project: Student Operations Page");
		ViewPost.theStage.setScene(ViewPost.thePostScene);
		ViewPost.theStage.show();
	}
	/**********
	 * <p> Method: refreshPostList() </p>
	 * 
	 * <p> Description: This method refreshes the post list table to update the reply counts
	 *      and unread reply counts displayed next to each post. This is called after replies
	 *      have been marked as read so the unread count reflects the current state. </p>
	 * 
	 */
	private static void refreshPostList() {
		ViewPost.posts = new entityClasses.PostList();
		javafx.scene.layout.VBox tableContain = (javafx.scene.layout.VBox) ViewPost.scrollPane.getContent();
		if (tableContain != null && tableContain.getChildren().size() > 1) {
			// Rebuild header with 4 columns
			HBox newHeader = (HBox) tableContain.getChildren().get(0);
			newHeader.getChildren().clear();
			ViewPost.setupHBoxHeader(newHeader, "Noto Sans", 14, 250, Pos.BASELINE_LEFT,
					"Post", "Author", "Thread", "Replies", "Unread");
			
			// Rebuild data rows
			javafx.scene.layout.VBox tableRows = (javafx.scene.layout.VBox) tableContain.getChildren().get(1);
			tableRows.getChildren().clear();
			for (int i = 0; i < ViewPost.posts.getPosts().size(); ++i) {
				entityClasses.Post post = ViewPost.posts.getPosts().get(i);
				HBox row = new HBox(2);
				ViewPost.setupHBoxUI(row, "Noto Sans", 12, 250, Pos.BASELINE_LEFT, post);
				tableRows.getChildren().add(row);
			}
		}
	}
	
	/**********
	 * <p>
	 *
	 * Title: performReply() Method. </p>
	 *
	 * <p> Description: This method prompts the student to enter a reply to the selected post. </p>
	 * 
	 * @param p is the Post to which the student will reply.
	 */
	protected static void performReply(Post p) {
		Optional<String> result = ViewPost.input_Reply.showAndWait();
		
		
		if (!result.isPresent()) {
			return;
		}
		
		String reply = result.get().trim();
		if (reply.isEmpty()) {
			ViewPost.alert_EmptyReply.showAndWait();
			return;
		}
		
		if (reply.length() > 4000) {
			ViewPost.alert_OversizeReply.showAndWait();
			return;
		}
		
		ViewPost.theDatabase.reply(ViewPost.theUser, p.getTitle(), reply);
		ViewPost.theDatabase.markReplyAsRead(
				ViewPost.theUser.getUserName(), 
				p.getTitle(), 
				reply);
		p.updateReplies();
		repaintTheWindow(p);
	}
	
	/**********
	 * <p>
	 *
	 * Title: updateReply () Method. </p>
	 *
	 * <p> Description: This method prompts the student to update a reply to the selected post. </p>
	 * 
	 * @param p is the Post to which is being replied
	 * @param r is the Reply to be updated
	 */
	protected static void updateReply(Post p, Reply r) {
		Optional<String> result = ViewPost.input_Reply.showAndWait();
		
		if (!result.isPresent()) {
			return;
		}
		
		String reply = result.get().trim();
		
		if (reply.length() > 4000) {
			ViewPost.alert_OversizeReply.showAndWait();
			return;
		}
		
		ViewPost.theDatabase.updateReplyDescription(p.getTitle(), r.getDescription(), reply);
		p.updateReplies();
		repaintTheWindow(p);
	}
	
	/**********
	 * <p> Method: performReturn() </p>
	 * 
	 * <p> Description: This method returns the user (who must be an Admin as only admins are the
	 * only users who have access to this page) to the Admin Home page. </p>
	 * 
	 */
	protected static void performReturn() {
		guiStudent.ViewStudentHome.displayStudentHome(ViewPost.theStage,
				ViewPost.theUser);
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
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewPost.theStage);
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
	/**********
	 * <p> Method: void performGrade(Post p) </p>
	 * 
	 * <p> Description: This method allows a staff user to grade a post by selecting a rubric,
	 * entering a score for each criterion, and then saving the final grade and feedback.
	 * </p>
	 * 
	 * @param p is the Post to be graded
	 * 
	 */
	/*****
	 * <p> Method: void viewGrade(Post p) </p>
	 * 
	 * <p> Description: This method displays the grade and feedback for a selected post
	 * in a dialog window for staff to review.</p>
	 * 
	 * @param p is the Post whose grade and feedback are to be viewed
	 * 
	 */
	protected static void viewGrade(Post p) {

	    if (p == null) {
	        return;
	    }

	    if (p.getGrade() < 0) {
	        Alert alert = new Alert(Alert.AlertType.INFORMATION);
	        alert.setTitle("View Grade");
	        alert.setHeaderText("No grade available.");
	        alert.setContentText("This post has not been graded yet.");
	        alert.showAndWait();
	        return;
	    }

	    String content = "Final Grade: " + p.getGrade() + "%\n\n";

	    if (p.getFeedback() != null && !p.getFeedback().isBlank()) {
	        content += p.getFeedback();
	    } else {
	        content += "No feedback available.";
	    }

	    Alert alert = new Alert(Alert.AlertType.INFORMATION);
	    alert.setTitle("Post Grade");
	    alert.setHeaderText("Grade Details");
	    alert.setContentText(content);
	    alert.showAndWait();
	}
	protected static void performGrade(Post p) {
		if (p == null) {
			return;
		}

		if (!ViewPost.theUser.getStaff()) {
			return;
		}

		ArrayList<Rubric> rubrics = ViewPost.theDatabase.getAllRubrics();
		ArrayList<String> rubricOptions = new ArrayList<>();

		for (Rubric rubric : rubrics) {
			if (!rubric.isDeleted()) {
				rubricOptions.add(rubric.getRubricID() + ": " + rubric.getDisplayName());
			}
		}

		if (rubricOptions.isEmpty()) {
			Alert alert = new Alert(AlertType.INFORMATION);
			alert.setTitle("Grade Post");
			alert.setHeaderText("No rubrics are available.");
			alert.setContentText("Create a rubric first.");
			alert.showAndWait();
			return;
		}

		ChoiceDialog<String> rubricDialog = new ChoiceDialog<>(rubricOptions.get(0), rubricOptions);
		rubricDialog.setTitle("Grade Post");
		rubricDialog.setHeaderText("Select a rubric:");
		rubricDialog.setContentText("Rubric:");

		java.util.Optional<String> rubricChoice = rubricDialog.showAndWait();
		if (!rubricChoice.isPresent()) {
			return;
		}

		int rubricID = Integer.parseInt(rubricChoice.get().split(":")[0].trim());
		Rubric rubric = ViewPost.theDatabase.getRubricByID(rubricID);

		if (rubric == null || rubric.isDeleted()) {
			return;
		}

		StringBuilder feedbackBuilder = new StringBuilder();
		int totalEarned = 0;
		int totalPossible = 0;

		for (String criterionText : rubric.getCriteria()) {
			String criterionName = criterionText;
			int maxPoints = 100;

			if (criterionText.contains(":")) {
				String[] parts = criterionText.split(":", 2);
				criterionName = parts[0].trim();
				try {
					maxPoints = Integer.parseInt(parts[1].trim());
				} catch (NumberFormatException ex) {
					maxPoints = 100;
				}
			}

			boolean valid = false;
			int earned = 0;

			while (!valid) {
				TextInputDialog scoreDialog = new TextInputDialog();
				scoreDialog.setTitle("Grade Criterion");
				scoreDialog.setHeaderText("Enter score for: " + criterionName + " (0-" + maxPoints + ")");
				scoreDialog.setContentText("Score:");

				java.util.Optional<String> scoreResult = scoreDialog.showAndWait();
				if (!scoreResult.isPresent()) {
					return;
				}

				try {
					earned = Integer.parseInt(scoreResult.get().trim());
					if (earned < 0 || earned > maxPoints) {
						throw new NumberFormatException();
					}
					valid = true;
				} catch (NumberFormatException ex) {
					Alert alert = new Alert(AlertType.WARNING);
					alert.setTitle("Invalid Score");
					alert.setHeaderText("Enter a number between 0 and " + maxPoints + ".");
					alert.setContentText("Try again.");
					alert.showAndWait();
				}
			}

			totalEarned += earned;
			totalPossible += maxPoints;
			feedbackBuilder.append(criterionName)
					.append(": ")
					.append(earned)
					.append("/")
					.append(maxPoints)
					.append("\n");
		}

		TextInputDialog overallFeedbackDialog = new TextInputDialog();
		overallFeedbackDialog.setTitle("Grade Post");
		overallFeedbackDialog.setHeaderText("Enter overall feedback:");
		overallFeedbackDialog.setContentText("Feedback:");

		java.util.Optional<String> overallFeedbackResult = overallFeedbackDialog.showAndWait();
		String overallFeedback = overallFeedbackResult.isPresent() ? overallFeedbackResult.get().trim() : "";

		int finalGrade = (totalPossible == 0) ? totalEarned : Math.round((totalEarned * 100.0f) / totalPossible);

		String finalFeedback = "Rubric: " + rubric.getDisplayName() + "\n\n"
				+ feedbackBuilder.toString()
				+ (overallFeedback.isBlank() ? "" : "\nOverall Feedback:\n" + overallFeedback);

		p.assignGrade(finalGrade, finalFeedback, rubricID);
		ViewPost.theDatabase.updatePostGradeAndFeedback(p.getTitle(), finalGrade, finalFeedback);

		repaintTheWindow(p);
	}
}
