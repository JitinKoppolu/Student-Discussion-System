package entityClasses;

/*******
* <p> Title: Request Class </p>
* 
* <p> Description: This Request class represents a request entity in the system.  It contains the request's
*  details such as author, title, description, closed state, and linked parent Request id. </p>
* 
* @author Joshua Whipple
* 
* @version 1.00		2026-03-31 Initial version
*/

public class Request {
	
	/**
	 * The integer id that the database associates with this request.
	 */
	private int id;
	/**
	 * The author User that made this request.
	 */
	private User author;
	/**
	 * The brief header for this request
	 */
	private String title;
	/**
	 * The lengthy and specific description of this request
	 */
	private String description;
	/**
	 * Whether or not this request has been closed
	 */
	private boolean closed;
	/**
	 * Description of why this request was closed and what was done
	 */
	private String closeDescription;
	/**
	 * The integer id for the parent of this request (only for reopened requests)
	 */
	private int linkedID;
	
	/*****
     * <p> Method: Request() </p>
     * 
     * <p> Description: This default constructor is not used in this system. </p>
     */
	public Request() {
		
	}
	
	/*****
     * <p> Method: Request(User author, String title, String description, boolean closed, int linkedID) </p>
     * 
     * <p> Description: This constructor is used to establish request entity objects that haven't been
     * posted to the database yet. </p>
     * 
     * @param author specifies the author account for this request
     * 
     * @param title specifies the request title
     * 
     * @param description specifies the request's main text
     * 
     * @param closed specifies whether the request is closed or not
     * 
     * @param linkedID specifies the parent Request ID
     * 
     */
    public Request(User author, String title, String description, boolean closed, int linkedID) {
    	this.id = -1;
    	this.author = author;
    	this.title = title;
    	this.description = description;
    	this.closed = closed;
    	this.closeDescription = "";
    	this.linkedID = linkedID;
    }
	
    /*****
     * <p> Method: Request(int id, User author, String title, String description, boolean closed, int linkedID) </p>
     * 
     * <p> Description: This constructor is used to establish request entity objects that exist within
     * the database. </p>
     * 
     * @param id specifies the database id of this request
     * 
     * @param author specifies the author account for this request
     * 
     * @param title specifies the request title
     * 
     * @param description specifies the request's main text
     * 
     * @param closed specifies whether the request is closed or not
     * 
     * @param linkedID specifies the parent Request ID
     * 
     */
    public Request(int id, User author, String title, String description, boolean closed, int linkedID) {
    	this.id = id;
    	this.author = author;
    	this.title = title;
    	this.description = description;
    	this.closed = closed;
    	this.closeDescription = "";
    	this.linkedID = linkedID;
    }

    /**
     * <p> Method: boolean makeRequest(database.Database db) </p>
     * 
     * <p> Description: This method will attempt to put this request into the supplied database
     * after running input validation and will return a String describing any error this finds
     * (if one exists). </p>
     * 
     * @param db is the Database this request will be uploaded to
     * 
     * @return a String of the error with this request (if one exists)
     */
    public String makeRequest(database.Database db) {
    	String error = this.validateRequest();
    	if (error.compareTo("") == 0) {
    		db.makeRequest(this);
    		return "";
    	}
    	return error;
    }
    
    /**
     * <p> Method: String validateRequest() </p>
     * 
     * <p> Description: This method runs input validation on the request's attributes. The
     * title needs to be under 60 characters and the description must be under 4000 characters. 
     * The title and description also both need to have at least 1 character. </p>
     * 
     * @return a String with the error that this request's attributes has
     * 
     */
    private String validateRequest() {
    	String error = "Error: ";
		
		if (title == null || title.trim().isEmpty()) {
			error += "Request Title cannot be empty.";
			return error;
		}
		else if (title.length() > 60) {
			error += "Request Title is over 60 characters.";
			return error;
		}
		else if (description == null || description.trim().isEmpty()) {
			error += "Request Description cannot be empty.";
			return error;
		}
		else if (description.length() > 4000) {
			error += "Request Description is over 4000 characters.";
			return error;
		}
		
		return "";
    }
    
    /*****
     * <p> Method: void setID(int id) </p>
     * 
     * <p> Description: This setter defines the id attribute. </p>
     * 
     * @param id is the integer that the database associates this post with.
     * 
     */
	public void setID(int id) {
    	this.id = id;
    }
    
    /*****
     * <p> Method: void setAuthor(User author) </p>
     * 
     * <p> Description: This setter defines the author attribute. </p>
     * 
     * @param author is a User that specifies the account creating this request.
     * 
     */
    public void setAuthor(User author) {
    	this.author = author;
    }
    
    /*****
     * <p> Method: void setTitle(String title) </p>
     * 
     * <p> Description: This setter defines the title attribute. </p>
     * 
     * @param title is a String that specifies the title of this request.
     * 
     */
    public void setTitle(String title) {
    	this.title = title;
    }
    
    /*****
     * <p> Method: void setDescription(String description) </p>
     * 
     * <p> Description: This setter defines the description attribute. </p>
     * 
     * @param description is a String that specifies the main text of this request.
     * 
     */
    public void setDescription(String description) {
    	this.description = description;
    }
	
    /*****
     * <p> Method: void setClosed(boolean closed) </p>
     * 
     * <p> Description: This setter defines the closed attribute. </p>
     * 
     * @param closed is a boolean that specifies the closed status of this request.
     * 
     */
    public void setClosed(boolean closed) {
    	this.closed = closed;
    }
    
    /*****
     * <p> Method: void setCloseDescription(String closeDescription) </p>
     * 
     * <p> Description: This setter defines the close description attribute. </p>
     * 
     * @param closeDescription is a string that specifies the description of why this request was closed.
     * 
     */
    // Sets the close description of this post
    public void setCloseDescription(String closeDescription) {
    	this.closeDescription = closeDescription;
    }
    
    /*****
     * <p> Method: void setParentRequest(int linkedID) </p>
     * 
     * <p> Description: This setter defines the linked attribute. </p>
     * 
     * @param linkedID is an integer that specifies the linked request id of this request.
     * 
     */
    public void setParentRequest(int linkedID) {
    	this.linkedID = linkedID;
    }
    
    /*****
     * <p> Method: int getID() </p>
     * 
     * <p> Description: This getter returns the id. </p>
     * 
     * @return an integer of the id that the database associates with this request.
     * 
     */
    public int getID() {
    	if (id < 0) {
    		System.out.println("This post has a negative ID, which likely means it hasn't been sent to the database yet.");
    	}
    	return id;
    }
    
    /*****
     * <p> Method: User getAuthor() </p>
     * 
     * <p> Description: This getter returns the author. </p>
     * 
     * @return a User of the author account
     * 
     */
    public User getAuthor() { return author; }
    
    /*****
     * <p> Method: String getTitle() </p>
     * 
     * <p> Description: This getter returns the title. </p>
     * 
     * @return a String of the title
     * 
     */
    public String getTitle() { return title; }
    
    /*****
     * <p> Method: String getDescription() </p>
     * 
     * <p> Description: This getter returns the description. </p>
     * 
     * @return a String of the description
     * 
     */
    public String getDescription() { return description; }
    
    /*****
     * <p> Method: boolean getClosed() </p>
     * 
     * <p> Description: This getter returns the closed status. </p>
     * 
     * @return a boolean of the closed status
     * 
     */
    public boolean getClosed() { return closed; }
    
    /*****
     * <p> Method: String getCloseDescription() </p>
     * 
     * <p> Description: This getter returns the close description. </p>
     * 
     * @return a String of the description why this request was closed
     * 
     */
    // Gets the current value of the close description String.
    public String getCloseDescription() { return closeDescription; }
    
    /*****
     * <p> Method: int getParentRequest() </p>
     * 
     * <p> Description: This getter returns the linked request id. </p>
     * 
     * @return an integer that is the id of the linked request to this request
     * 
     */
    public int getParentRequest() { return linkedID; }
}