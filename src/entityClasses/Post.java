package entityClasses;

import database.Database;

/*******
 * <p> Title: Post Class </p>
 * 
 * <p> Description: This Post class represents a post entity in the system.  It contains the post's
 *  details such as author, title, description, and replies. </p>
 * 
 * @author Joshua Whipple
 * 
 * @version 1.00		2026-02-17 Initial version
 * @version 1.01		2026-03-04 Prepared for staff epics
 * @version 1.02		2026-03-17 Included threads support
 */

public class Post {
	
	/*
	 * These are the private attributes for this entity object
	 */
	// author is the User associated with this post
	private User author;
	
	// title is the String for the title of this post (also used to identify post in database)
    private String title;
    
    // description is the String for the bulk of the text of this post
    private String description;
    
    // thread is the String for the category this post is in
    private String thread;
    
    // replies is the ReplyList for all the replies to this post
    private ReplyList replies;
    
    // grade is the int meant to store the numerical grade of this post 
    // (will be implemented fully in TP3)
    private int grade;
    
    // feedback is the String meant to store the staff's feedback on this post
    // (will be implemented fully in TP3)
    private String feedback;
    
    private int rubricID;
    
    
    /*****
     * <p> Method: Post() </p>
     * 
     * <p> Description: This default constructor is not used in this system. </p>
     */
    public Post() {
    	
    }
    
    /*****
     * <p> Method: Post(User author, String title, String description) </p>
     * 
     * <p> Description: This constructor is used to establish post entity objects. </p>
     * 
     * @param author specifies the author account for this post
     * 
     * @param title specifies the post title
     * 
     * @param description specifies the post's main text
     * 
     * @param thread specifies the post's thread
     * 
     */
    public Post(User author, String title, String description, String thread) {
    	this.author = author;
    	this.title = title;
    	this.description = description;
    	this.replies = new ReplyList();
    	this.replies.getRepliesForPost(title);
    	// Thread defaults to "General"
    	if (thread.isEmpty()) {
    		this.thread = "General";
    	}
    	else {
    		this.thread = thread;
    	}
    }
    
    /*****
     * <p> Method: void updateReplies() </p>
     * 
     * <p> Description: This method refreshes the replylist with the latest info
     * from the database. </p>
     * 
     */
    // Update the replylist.
    public void updateReplies() { 
    	this.replies.getRepliesForPost(title);
    }
    
    /*****
     * <p> Method: void postToDatabase() </p>
     * 
     * <p> Description: This method creates the post in the database and allows other methods to
     * view it. </p>
     * 
     * @param db is the Database in which this post is created
     * 
     * @return String with specific error message, if one exists
     * 
     */
    // Upload the post, confirms Create requirement
    public String postToDatabase(Database db) { 
    	// Must validate before posting
    	String error = this.validatePost(db);
    	if (error.compareTo("") == 0) {
    		db.post(author, title, description, thread);
    	}
    	return error;
    }
    
    /*****
     * <p> Method: void deletePost() </p>
     * 
     * <p> Description: This method deletes the post by replacing the description
     * with "Original Message Deleted" in the database and allows other methods to
     * view this new description.  All other information is saved, only the description
     * is changed.</p>
     * 
     * @param db is the Database in which this post can be found
     * 
     */
    // Delete the post, confirms Delete requirement
    public void deletePost(Database db) { 
    	this.description = "Original Message Deleted.";
    	db.removePost(title);
    }
    
    /*****
     * <p> Method: void validatePost() </p>
     * 
     * <p> Description: This method determines if the posts title and description
     * are within the correct character lengths. The max title length is 400 
     * characters, and the max description length is 4000 characters. The post's
     * title must also be unique. </p>
     * 
     * @param  db is the Database in which this post is checked against
     * 
     * @return String with specific error message, if one exists
     * 
     */
    // Validate the post, confirms input validation requirement
    public String validatePost(Database db) { 
    	String error = "Error: ";
		
		if (title == null || title.trim().isEmpty()) {
			error += "Post Title cannot be empty.";
			return error;
		}
		else if (title.length() > 60) {
			error += "Post Title is over 60 characters.";
			return error;
		}
		else if (description == null || description.trim().isEmpty()) {
			error += "Post Description cannot be empty.";
			return error;
		}
		else if (description.length() > 4000) {
			error += "Post Description is over 4000 characters.";
			return error;
		}
		else if (db.checkPostTitle(title)) {
			error += "Post Title must be unique, see if someone else has already addressed this topic.";
			return error;
		}
		
		if (thread.length() > 60) {
			error += "Thread Title is over 60 characters.";
			return error;
		}
		return "";
    }
    
    // Setters confirm Update requirement
    
    /*****
     * <p> Method: void setAuthor(User author) </p>
     * 
     * <p> Description: This setter defines the author attribute. </p>
     * 
     * @param author is a User that specifies the account posting this post.
     * 
     */
    // Sets the author account of this post
    public void setAuthor(User author) {
    	this.author = author;
    }
    
    /*****
     * <p> Method: void setTitle(String title) </p>
     * 
     * <p> Description: This setter defines the title attribute. </p>
     * 
     * @param title is a String that specifies the title of this post.
     * 
     */
    // Sets the title of this post
    public void setTitle(String title) {
    	this.title = title;
    }
    
    /*****
     * <p> Method: void setDescription(String description) </p>
     * 
     * <p> Description: This setter defines the description attribute. </p>
     * 
     * @param description is a String that specifies the main text of this post.
     * 
     */
    // Sets the description of this post
    public void setDescription(String description) {
    	this.description = description;
    }
    
    /*****
     * <p> Method: void setThread(String thread) </p>
     * 
     * <p> Description: This setter defines the thread attribute. </p>
     * 
     * @param thread is a String that specifies the thread of this post.
     * 
     */
    // Sets the thread of this post
    public void setThread(String thread) {
    	this.thread = thread;
    }
    
    /*****
     * <p> Method: void setReplies(ReplyList replies) </p>
     * 
     * <p> Description: This setter defines the replies attribute. </p>
     * 
     * @param replies is a ReplyList that specifies the list of replies of this post.
     * 
     */
    // Sets the replies of this post
    public void setReplies(ReplyList replies) {
    	this.replies = replies;
    }
    
    /*****
     * <p> Method: void setGrade(int grade) </p>
     * 
     * <p> Description: This setter defines the grade attribute. </p>
     * 
     * @param grade is an int that specifies the grade of this post.
     * 
     */
    // Sets the replies of this post
    public void setGrade(int grade) {
    	this.grade = grade;
    }
    
    /*****
     * <p> Method: void setFeedback(String feedback) </p>
     * 
     * <p> Description: This setter defines the feedback attribute. </p>
     * 
     * @param feedback is a String that specifies the feedback on this post.
     * 
     */
    // Sets the feedback on this post
    public void setFeedback(String feedback) {
    	this.feedback = feedback;
    }
    
    // Getters confirm Read requirement
    
    /*****
     * <p> Method: User getAuthor() </p>
     * 
     * <p> Description: This getter returns the author. </p>
     * 
     * @return a User of the author account
     * 
     */
    // Gets the current value of the author.
    public User getAuthor() { return author; }
    
    /*****
     * <p> Method: String getTitle() </p>
     * 
     * <p> Description: This getter returns the title. </p>
     * 
     * @return a String of the title
     * 
     */
    // Gets the current value of the title.
    public String getTitle() { return title; }
    
    /*****
     * <p> Method: String getDescription() </p>
     * 
     * <p> Description: This getter returns the description. </p>
     * 
     * @return a String of the description
     * 
     */
    // Gets the current value of the description.
    public String getDescription() { return description; }
    
    /*****
     * <p> Method: String getThread() </p>
     * 
     * <p> Description: This getter returns the thread. </p>
     * 
     * @return a String of the thread
     * 
     */
    // Gets the current value of the thread.
    public String getThread() { return thread; }
    
    /*****
     * <p> Method: ReplyList getReplies() </p>
     * 
     * <p> Description: This getter returns the replies list. </p>
     * 
     * @return a ReplyList of the replies
     * 
     */
    // Gets the current list of the replies.
    public ReplyList getReplies() { return replies; }
    
    /*****
     * <p> Method: int getGrade() </p>
     * 
     * <p> Description: This getter returns the grade. </p>
     * 
     * @return an int of the grade
     * 
     */
    // Gets the current grade.
    public int getGrade() { return grade; }
    
    /*****
     * <p> Method: String getFeedback() </p>
     * 
     * <p> Description: This getter returns the feedback. </p>
     * 
     * @return a String of the feedback
     * 
     */
    // Gets the current value of the feedback.
    public String getFeedback() { return feedback; }

    /*****
     * <p> Method: void assignGrade(int grade, String feedback, int rubricID) </p>
     * 
     * <p> Description: This method assigns a grade and feedback to the post
     * using a specific rubric.</p>
     * 
     * @param grade is the numeric score assigned
     * @param feedback is the staff feedback
     * @param rubricID is the rubric used for grading
     * 
     */
    public void assignGrade(int grade, String feedback, int rubricID) {
        this.grade = grade;
        this.feedback = feedback;
        this.rubricID = rubricID;
    }
    
}
